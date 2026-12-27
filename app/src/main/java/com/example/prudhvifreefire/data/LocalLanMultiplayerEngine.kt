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
import java.util.concurrent.atomic.AtomicBoolean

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
 */
class LocalLanMultiplayerEngine {

    private val _status = MutableStateFlow(LanSessionStatus(localIp = findLocalPrivateIp()))
    val status: StateFlow<LanSessionStatus> = _status.asStateFlow()

    private val _peerState = MutableStateFlow(LanPeerState())
    val peerState: StateFlow<LanPeerState> = _peerState.asStateFlow()

    private val active = AtomicBoolean(false)
    private var serverSocket: ServerSocket? = null
    private var clientSocket: Socket? = null
    private var writer: PrintWriter? = null
    private var workerThread: Thread? = null

    fun refreshLocalIp() {
        _status.value = _status.value.copy(localIp = findLocalPrivateIp())
    }

    fun startHost(callsign: String, port: Int = DEFAULT_PORT) {
        stop()
        active.set(true)
        val ip = findLocalPrivateIp()
        _status.value = LanSessionStatus(
            role = LanRole.HOSTING,
            localIp = ip,
            port = port,
            statusText = "Hosting offline room on $ip:$port · waiting for peer..."
        )
        workerThread = Thread({
            try {
                val ss = ServerSocket()
                ss.reuseAddress = true
                ss.bind(InetSocketAddress(port))
                serverSocket = ss
                val socket = ss.accept()
                if (!active.get()) {
                    socket.close()
                    return@Thread
                }
                clientSocket = socket
                setupStreamsAndLoop(socket, callsign)
            } catch (_: Throwable) {
                if (active.get()) {
                    _status.value = _status.value.copy(
                        role = LanRole.IDLE,
                        statusText = "Host stopped",
                        errorText = "Could not open local LAN port $port. Use 2P Offline Duel instead."
                    )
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
        stop()
        active.set(true)
        val myIp = findLocalPrivateIp()
        _status.value = LanSessionStatus(
            role = LanRole.JOINING,
            localIp = myIp,
            port = port,
            statusText = "Connecting to offline host $cleanedIp:$port..."
        )
        workerThread = Thread({
            try {
                val socket = Socket()
                socket.connect(InetSocketAddress(cleanedIp, port), 3500)
                if (!active.get()) {
                    socket.close()
                    return@Thread
                }
                clientSocket = socket
                setupStreamsAndLoop(socket, callsign)
            } catch (_: Throwable) {
                if (active.get()) {
                    _status.value = _status.value.copy(
                        role = LanRole.IDLE,
                        statusText = "Connection failed",
                        errorText = "No host found at $cleanedIp:$port on local Wi-Fi/Hotspot."
                    )
                }
            }
        }, "PFF-LanJoin").apply { isDaemon = true }
        workerThread?.start()
    }

    private fun setupStreamsAndLoop(socket: Socket, myCallsign: String) {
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

        while (active.get() && !socket.isClosed) {
            val line = reader.readLine() ?: break
            parsePacket(line)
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
                        _peerState.value = _peerState.value.copy(
                            x = parts[1].toFloatOrNull() ?: 0f,
                            y = parts[2].toFloatOrNull() ?: 0f,
                            hp = (parts[3].toFloatOrNull() ?: 100f).coerceIn(0f, 150f),
                            kills = (parts[4].toIntOrNull() ?: 0).coerceAtLeast(0),
                            knocks = (parts[5].toIntOrNull() ?: 0).coerceAtLeast(0)
                        )
                    }
                }
            }
        } catch (_: Throwable) {
            // Drop malformed local packets safely
        }
    }

    fun sendState(x: Float, y: Float, hp: Float, kills: Int, knocks: Int) {
        if (!active.get()) return
        try {
            writer?.println("STATE|$x|$y|$hp|$kills|$knocks")
        } catch (_: Throwable) {
        }
    }

    fun stop() {
        active.set(false)
        try { writer?.close() } catch (_: Throwable) {}
        try { clientSocket?.close() } catch (_: Throwable) {}
        try { serverSocket?.close() } catch (_: Throwable) {}
        writer = null
        clientSocket = null
        serverSocket = null
        _status.value = LanSessionStatus(localIp = findLocalPrivateIp())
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
