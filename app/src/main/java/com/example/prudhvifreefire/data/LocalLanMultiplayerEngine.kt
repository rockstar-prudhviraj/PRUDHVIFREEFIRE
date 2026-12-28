package com.example.prudhvifreefire.data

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
    val localIp: String = "127.0.0.1",
    val port: Int = LocalLanMultiplayerEngine.DEFAULT_PORT,
    val statusText: String = "Ready for offline Wi-Fi / Hotspot room",
    val peerConnected: Boolean = false,
    val peerCallsign: String? = null,
    val errorText: String? = null
)

/**
 * Strictly local-network (offline hotspot / Wi-Fi LAN) multiplayer transport.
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

    private fun ensureSendExecutor(): ExecutorService {
        val current = sendExecutor
        if (current != null && !current.isShutdown) return current
        val created = ThreadPoolExecutor(
            1,
            1,
            0L,
            TimeUnit.MILLISECONDS,
            ArrayBlockingQueue(8),
            { r -> Thread(r, "PFF-LanSend").apply { isDaemon = true } },
            ThreadPoolExecutor.DiscardOldestPolicy()
        )
        sendExecutor = created
        return created
    }

    fun startHost(callsign: String, port: Int = DEFAULT_PORT) {
        val prevThread = stop()
        val myGen = sessionGen.incrementAndGet()
        active.set(true)
        val ip = findLocalPrivateIp()
        _status.value = LanSessionStatus(
            role = LanRole.HOSTING,
            localIp = ip,
            port = port,
            statusText = "Hosting offline room on $ip:$port · waiting for peer..."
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
                setupStreamsAndLoop(socket, callsign, myGen)
            } catch (_: Throwable) {
                if (active.get() && sessionGen.get() == myGen) {
                    _status.value = _status.value.copy(
                        role = LanRole.IDLE,
                        peerConnected = false,
                        statusText = "Host stopped",
                        errorText = "Could not open local LAN port $port. Use 2P Offline Duel instead."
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
        }, "PFF-LanHost").apply { isDaemon = true }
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
        val prevThread = stop()
        val myGen = sessionGen.incrementAndGet()
        active.set(true)
        val myIp = findLocalPrivateIp()
        _status.value = LanSessionStatus(
            role = LanRole.JOINING,
            localIp = myIp,
            port = port,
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
                setupStreamsAndLoop(socket, callsign, myGen)
            } catch (_: Throwable) {
                if (active.get() && sessionGen.get() == myGen) {
                    _status.value = _status.value.copy(
                        role = LanRole.IDLE,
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
        }, "PFF-LanJoin").apply { isDaemon = true }
        workerThread?.start()
    }

    private fun setupStreamsAndLoop(socket: Socket, myCallsign: String, myGen: Int) {
        socket.tcpNoDelay = true
        val out = PrintWriter(socket.getOutputStream(), true)
        writer = out
        val reader = BufferedReader(InputStreamReader(socket.getInputStream()))
        out.println("HELLO|$myCallsign")
        _status.value = _status.value.copy(
            role = LanRole.CONNECTED,
            peerConnected = true,
            statusText = "Connected to local peer · Ready to drop!",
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
                statusText = "Local peer disconnected"
            )
        }
    }

    private fun parsePacket(line: String) {
        try {
            val parts = line.split("|")
            when (parts.firstOrNull()) {
                "HELLO" -> {
                    val peerName = parts.getOrNull(1)?.take(16).orEmpty().ifBlank { "PEER-02" }
                    _status.value = _status.value.copy(peerCallsign = peerName)
                    _peerState.value = _peerState.value.copy(callsign = peerName)
                }
                "STATE" -> {
                    if (parts.size >= 6) {
                        val px = parts[1].toFloatOrNull()?.takeIf { it.isFinite() } ?: return
                        val py = parts[2].toFloatOrNull()?.takeIf { it.isFinite() } ?: return
                        val php = parts[3].toFloatOrNull()?.takeIf { it.isFinite() } ?: return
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
        } catch (_: Throwable) {
            // Drop malformed local packets safely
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
        val payload = "STATE|$sx|$sy|$shp|${kills.coerceAtLeast(0)}|${knocks.coerceAtLeast(0)}"
        try {
            ensureSendExecutor().execute {
                try {
                    if (active.get()) {
                        writer?.println(payload)
                    }
                } catch (_: Throwable) {
                    // Ignore transient write failures while closing socket
                }
            }
        } catch (_: Throwable) {
            // Executor rejected/shutdown cleanly
        }
    }

    fun stop(): Thread? {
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
        _status.value = LanSessionStatus(localIp = findLocalPrivateIp())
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
