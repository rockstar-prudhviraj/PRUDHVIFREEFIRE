package com.prudhviraj.prudhvidionstrike.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.PrintWriter
import java.net.Inet4Address
import java.net.InetSocketAddress
import java.net.NetworkInterface
import java.net.ServerSocket
import java.net.Socket
import java.util.concurrent.ArrayBlockingQueue
import java.util.concurrent.ExecutorService
import java.util.concurrent.ThreadPoolExecutor
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger

enum class LanRole {
    IDLE,
    HOSTING,
    JOINING,
    CONNECTED
}

enum class LanTeamMode(val label: String) {
    COOP_WITH_BOTS("Co-op + Bots"),
    VERSUS_WITH_BOTS("Versus + Bots")
}

data class LanRoomConfig(
    val enemyBotCount: Int = 6,
    val allyBotCount: Int = 2,
    val botBackfillEnabled: Boolean = true,
    val teamMode: LanTeamMode = LanTeamMode.COOP_WITH_BOTS,
    val matchSeed: Int = 42
) {
    fun sanitized(): LanRoomConfig = copy(
        enemyBotCount = enemyBotCount.coerceIn(MIN_ENEMY_BOTS, MAX_ENEMY_BOTS),
        allyBotCount = allyBotCount.coerceIn(MIN_ALLY_BOTS, MAX_ALLY_BOTS),
        matchSeed = matchSeed.coerceIn(1, 999_999)
    )

    /**
     * Computes effective (enemyBots, allyBots) for a match, automatically backfilling
     * an AI teammate or rival when a second human player has not connected yet.
     */
    fun computeEffectiveBots(peerConnected: Boolean): Pair<Int, Int> {
        val safe = sanitized()
        if (peerConnected || !safe.botBackfillEnabled) {
            return safe.enemyBotCount to safe.allyBotCount
        }
        return when (safe.teamMode) {
            LanTeamMode.COOP_WITH_BOTS -> {
                safe.enemyBotCount to (safe.allyBotCount + 1).coerceAtMost(MAX_ALLY_BOTS)
            }
            LanTeamMode.VERSUS_WITH_BOTS -> {
                (safe.enemyBotCount + 1).coerceAtMost(MAX_ENEMY_BOTS) to safe.allyBotCount
            }
        }
    }

    companion object {
        const val MIN_ENEMY_BOTS = 1
        const val MAX_ENEMY_BOTS = 12
        const val MIN_ALLY_BOTS = 0
        const val MAX_ALLY_BOTS = 4
    }
}

data class LanPeerState(
    val x: Float = 200f,
    val y: Float = 0f,
    val hp: Float = 100f,
    val kills: Int = 0,
    val knocks: Int = 0,
    val callsign: String = "PEER-02"
)

data class LanSessionStatus(
    val role: LanRole = LanRole.IDLE,
    val isHost: Boolean = false,
    val localIp: String = "127.0.0.1",
    val port: Int = LocalLanMultiplayerEngine.DEFAULT_PORT,
    val statusText: String = "Ready for offline Wi-Fi / Hotspot room with AI bots",
    val peerConnected: Boolean = false,
    val peerCallsign: String? = null,
    val matchStarted: Boolean = false,
    val roomConfig: LanRoomConfig = LanRoomConfig(),
    val errorText: String? = null
)

/**
 * Strictly local-network (offline hotspot / Wi-Fi LAN) multiplayer transport supporting
 * both human peers and AI bot backfill in the same match.
 * Refuses non-private public IP addresses so zero traffic can ever leave the local network.
 * Dispatches all socket I/O off the main thread so NetworkOnMainThreadException cannot occur.
 */
class LocalLanMultiplayerEngine {

    private val _status = MutableStateFlow(LanSessionStatus(localIp = findLocalPrivateIp()))
    val status: StateFlow<LanSessionStatus> = _status.asStateFlow()

    private val _peerState = MutableStateFlow(LanPeerState())
    val peerState: StateFlow<LanPeerState> = _peerState.asStateFlow()

    private val active = AtomicBoolean(false)
    private val sessionGen = AtomicInteger(0)
    @Volatile private var serverSocket: ServerSocket? = null
    @Volatile private var clientSocket: Socket? = null
    @Volatile private var writer: PrintWriter? = null
    @Volatile private var workerThread: Thread? = null
    @Volatile private var sendExecutor: ExecutorService? = null

    fun refreshLocalIp() {
        _status.value = _status.value.copy(localIp = findLocalPrivateIp())
    }

    fun updateRoomConfig(config: LanRoomConfig) {
        val safe = config.sanitized()
        val current = _status.value
        _status.value = current.copy(roomConfig = safe)
        if (current.peerConnected && current.isHost) {
            enqueueSend(formatRoomPacket(safe))
        }
    }

    fun clearMatchStartedFlag() {
        _status.value = _status.value.copy(matchStarted = false)
    }

    fun broadcastStartMatch(seed: Int? = null) {
        val safeConfig = _status.value.roomConfig.let {
            if (seed != null) it.copy(matchSeed = seed).sanitized() else it.sanitized()
        }
        _status.value = _status.value.copy(roomConfig = safeConfig, matchStarted = true)
        if (_status.value.peerConnected) {
            enqueueSend(formatRoomPacket(safeConfig))
            enqueueSend("START|${safeConfig.matchSeed}")
        }
    }

    private fun ensureSendExecutor(): ExecutorService {
        val current = sendExecutor
        if (current != null && !current.isShutdown) return current
        val created = ThreadPoolExecutor(
            1,
            1,
            0L,
            TimeUnit.MILLISECONDS,
            ArrayBlockingQueue(12),
            { r -> Thread(r, "PDS-LanSend").apply { isDaemon = true } },
            ThreadPoolExecutor.DiscardOldestPolicy()
        )
        sendExecutor = created
        return created
    }

    private fun enqueueSend(payload: String) {
        if (!active.get()) return
        AntiCrashGuard.safeLaunch("LAN.enqueueSend") {
            ensureSendExecutor().execute {
                try {
                    if (active.get()) {
                        writer?.println(payload)
                    }
                } catch (_: Throwable) {
                    // Ignore transient write failures while closing socket
                }
            }
        }
    }

    fun startHost(callsign: String, port: Int = DEFAULT_PORT) {
        val preservedConfig = _status.value.roomConfig.sanitized()
        val prevThread = stop()
        val myGen = sessionGen.incrementAndGet()
        active.set(true)
        val ip = findLocalPrivateIp()
        _status.value = LanSessionStatus(
            role = LanRole.HOSTING,
            isHost = true,
            localIp = ip,
            port = port,
            roomConfig = preservedConfig,
            statusText = "Hosting offline room on $ip:$port · waiting for peer (bot backfill ready)..."
        )
        workerThread = Thread({
            var ss: ServerSocket? = null
            var socket: Socket? = null
            try {
                if (prevThread != null && prevThread !== Thread.currentThread()) {
                    try { prevThread.join(500) } catch (_: InterruptedException) {}
                }
                if (!active.get() || sessionGen.get() != myGen) return@Thread
                ss = ServerSocket().apply {
                    reuseAddress = true
                    bind(InetSocketAddress(port))
                }
                if (!active.get() || sessionGen.get() != myGen) {
                    closeQuietly(ss)
                    return@Thread
                }
                serverSocket = ss
                socket = ss.accept()
                if (!active.get() || sessionGen.get() != myGen) {
                    closeQuietly(socket)
                    return@Thread
                }
                clientSocket = socket
                setupStreamsAndLoop(socket, callsign, myGen, isHostRole = true)
            } catch (_: Throwable) {
                if (active.get() && sessionGen.get() == myGen) {
                    _status.value = _status.value.copy(
                        role = LanRole.IDLE,
                        isHost = false,
                        peerConnected = false,
                        statusText = "Host stopped",
                        errorText = "Could not open local LAN port $port. Use 2P + Bots Same-Device mode instead."
                    )
                }
            } finally {
                closeQuietly(socket)
                closeQuietly(ss)
                if (sessionGen.get() == myGen) {
                    writer = null
                    clientSocket = null
                    serverSocket = null
                }
            }
        }, "PDS-LanHost").apply { isDaemon = true }
        workerThread?.start()
    }

    fun joinRoom(targetIp: String, callsign: String, port: Int = DEFAULT_PORT) {
        val cleanedIp = targetIp.trim()
        if (!isPrivateLocalIp(cleanedIp)) {
            _status.value = _status.value.copy(
                role = LanRole.IDLE,
                errorText = "Blocked non-LAN IP. Enter a private Wi-Fi/Hotspot address (e.g., 192.168.43.1)."
            )
            return
        }
        val preservedConfig = _status.value.roomConfig.sanitized()
        val prevThread = stop()
        val myGen = sessionGen.incrementAndGet()
        active.set(true)
        val myIp = findLocalPrivateIp()
        _status.value = LanSessionStatus(
            role = LanRole.JOINING,
            isHost = false,
            localIp = myIp,
            port = port,
            roomConfig = preservedConfig,
            statusText = "Connecting to offline host $cleanedIp:$port..."
        )
        workerThread = Thread({
            var socket: Socket? = null
            try {
                if (prevThread != null && prevThread !== Thread.currentThread()) {
                    try { prevThread.join(500) } catch (_: InterruptedException) {}
                }
                if (!active.get() || sessionGen.get() != myGen) return@Thread
                socket = Socket()
                socket.connect(InetSocketAddress(cleanedIp, port), 3500)
                if (!active.get() || sessionGen.get() != myGen) {
                    closeQuietly(socket)
                    return@Thread
                }
                clientSocket = socket
                setupStreamsAndLoop(socket, callsign, myGen, isHostRole = false)
            } catch (_: Throwable) {
                if (active.get() && sessionGen.get() == myGen) {
                    _status.value = _status.value.copy(
                        role = LanRole.IDLE,
                        isHost = false,
                        peerConnected = false,
                        statusText = "Connection failed",
                        errorText = "No host found at $cleanedIp:$port on local Wi-Fi/Hotspot."
                    )
                }
            } finally {
                closeQuietly(socket)
                if (sessionGen.get() == myGen) {
                    writer = null
                    clientSocket = null
                }
            }
        }, "PDS-LanJoin").apply { isDaemon = true }
        workerThread?.start()
    }

    private fun setupStreamsAndLoop(socket: Socket, myCallsign: String, myGen: Int, isHostRole: Boolean) {
        socket.tcpNoDelay = true
        val out = PrintWriter(socket.getOutputStream(), true)
        writer = out
        val reader = BufferedReader(InputStreamReader(socket.getInputStream()))
        out.println("HELLO|${sanitizeCallsign(myCallsign)}")
        if (isHostRole) {
            out.println(formatRoomPacket(_status.value.roomConfig.sanitized()))
        }
        _status.value = _status.value.copy(
            role = LanRole.CONNECTED,
            isHost = isHostRole,
            peerConnected = true,
            statusText = "Connected to local peer · Bots synced & ready!",
            errorText = null
        )

        while (active.get() && sessionGen.get() == myGen && !socket.isClosed) {
            val line = reader.readLine() ?: break
            parsePacket(line)
        }

        if (active.get() && sessionGen.get() == myGen) {
            active.set(false)
            _status.value = _status.value.copy(
                role = LanRole.IDLE,
                peerConnected = false,
                statusText = "Local peer disconnected — AI bot backfill available"
            )
        }
    }

    internal fun parsePacketForTest(line: String) {
        parsePacket(line)
    }

    private fun parsePacket(line: String) {
        AntiCrashGuard.safeLaunch("LAN.parsePacket") {
            val parts = line.split("|")
            when (parts.firstOrNull()) {
                "HELLO" -> {
                    val peerName = sanitizeCallsign(parts.getOrNull(1).orEmpty())
                    _status.value = _status.value.copy(peerCallsign = peerName)
                    _peerState.value = _peerState.value.copy(callsign = peerName)
                }
                "ROOM" -> {
                    if (parts.size >= 6) {
                        val enemy = parts[1].toIntOrNull() ?: return@safeLaunch
                        val ally = parts[2].toIntOrNull() ?: return@safeLaunch
                        val backfill = parts[3] == "1"
                        val mode = LanTeamMode.entries.firstOrNull { it.name == parts[4] }
                            ?: LanTeamMode.COOP_WITH_BOTS
                        val seed = parts[5].toIntOrNull() ?: 42
                        val synced = LanRoomConfig(
                            enemyBotCount = enemy,
                            allyBotCount = ally,
                            botBackfillEnabled = backfill,
                            teamMode = mode,
                            matchSeed = seed
                        ).sanitized()
                        _status.value = _status.value.copy(roomConfig = synced)
                    }
                }
                "START" -> {
                    val seed = parts.getOrNull(1)?.toIntOrNull() ?: _status.value.roomConfig.matchSeed
                    val synced = _status.value.roomConfig.copy(matchSeed = seed).sanitized()
                    _status.value = _status.value.copy(
                        roomConfig = synced,
                        matchStarted = true
                    )
                }
                "STATE" -> {
                    if (parts.size >= 6) {
                        val px = parts[1].toFloatOrNull()?.takeIf { it.isFinite() } ?: return@safeLaunch
                        val py = parts[2].toFloatOrNull()?.takeIf { it.isFinite() } ?: return@safeLaunch
                        val php = parts[3].toFloatOrNull()?.takeIf { it.isFinite() } ?: return@safeLaunch
                        _peerState.value = _peerState.value.copy(
                            x = px.coerceIn(-2000f, 2000f),
                            y = py.coerceIn(-2000f, 2000f),
                            hp = php.coerceIn(0f, 150f),
                            kills = (parts[4].toIntOrNull() ?: 0).coerceIn(0, 999),
                            knocks = (parts[5].toIntOrNull() ?: 0).coerceIn(0, 999)
                        )
                    }
                }
            }
        }
    }

    /**
     * Thread-safe non-blocking send; dispatches socket writes to a bounded background daemon executor
     * so calling this from a 60 FPS Compose loop can never throw NetworkOnMainThreadException or stall UI.
     */
    fun sendState(x: Float, y: Float, hp: Float, kills: Int, knocks: Int) {
        if (!active.get()) return
        val sx = if (x.isFinite()) x else 0f
        val sy = if (y.isFinite()) y else 0f
        val shp = if (hp.isFinite()) hp.coerceIn(0f, 150f) else 0f
        enqueueSend("STATE|$sx|$sy|$shp|${kills.coerceAtLeast(0)}|${knocks.coerceAtLeast(0)}")
    }

    fun stop(): Thread? {
        val preservedConfig = _status.value.roomConfig.sanitized()
        sessionGen.incrementAndGet()
        active.set(false)
        val exec = sendExecutor
        sendExecutor = null
        try { exec?.shutdownNow() } catch (_: Throwable) {}
        val w = writer
        val c = clientSocket
        val s = serverSocket
        val t = workerThread
        writer = null
        clientSocket = null
        serverSocket = null
        workerThread = null
        try { w?.close() } catch (_: Throwable) {}
        closeQuietly(c)
        closeQuietly(s)
        try { t?.interrupt() } catch (_: Throwable) {}
        _status.value = LanSessionStatus(
            localIp = findLocalPrivateIp(),
            roomConfig = preservedConfig
        )
        return t
    }

    private fun closeQuietly(socket: Socket?) {
        try { socket?.close() } catch (_: Throwable) {}
    }

    private fun closeQuietly(server: ServerSocket?) {
        try { server?.close() } catch (_: Throwable) {}
    }

    companion object {
        const val DEFAULT_PORT = 47891

        fun formatRoomPacket(config: LanRoomConfig): String {
            val safe = config.sanitized()
            val backfillFlag = if (safe.botBackfillEnabled) "1" else "0"
            return "ROOM|${safe.enemyBotCount}|${safe.allyBotCount}|$backfillFlag|${safe.teamMode.name}|${safe.matchSeed}"
        }

        private fun sanitizeCallsign(raw: String): String {
            return raw.replace("|", "").trim().take(16).ifBlank { "PEER-02" }
        }

        fun isPrivateLocalIp(ip: String): Boolean {
            if (ip == "127.0.0.1" || ip.equals("localhost", ignoreCase = true)) return true
            val octets = ip.split(".")
            if (octets.size != 4) return false
            val nums = octets.map { it.toIntOrNull() ?: return false }
            if (nums.any { it !in 0..255 }) return false
            val a = nums[0]
            val b = nums[1]
            return a == 10 ||
                (a == 172 && b in 16..31) ||
                (a == 192 && b == 168) ||
                (a == 169 && b == 254)
        }

        fun findLocalPrivateIp(): String {
            return try {
                val interfaces = NetworkInterface.getNetworkInterfaces() ?: return "127.0.0.1"
                while (interfaces.hasMoreElements()) {
                    val nif = interfaces.nextElement()
                    if (!nif.isUp || nif.isLoopback) continue
                    val addrs = nif.inetAddresses
                    while (addrs.hasMoreElements()) {
                        val addr = addrs.nextElement()
                        if (addr is Inet4Address && !addr.isLoopbackAddress) {
                            val host = addr.hostAddress ?: continue
                            if (isPrivateLocalIp(host)) return host
                        }
                    }
                }
                "127.0.0.1"
            } catch (_: Throwable) {
                "127.0.0.1"
            }
        }
    }
}
