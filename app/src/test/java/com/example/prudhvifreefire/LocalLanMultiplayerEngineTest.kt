package com.example.prudhvifreefire

import com.example.prudhvifreefire.data.LanRole
import com.example.prudhvifreefire.data.LocalLanMultiplayerEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalLanMultiplayerEngineTest {

    @Test
    fun privateLanIpsAreAllowed() {
        assertTrue(LocalLanMultiplayerEngine.isPrivateLocalIp("127.0.0.1"))
        assertTrue(LocalLanMultiplayerEngine.isPrivateLocalIp("localhost"))
        assertTrue(LocalLanMultiplayerEngine.isPrivateLocalIp("192.168.43.1"))
        assertTrue(LocalLanMultiplayerEngine.isPrivateLocalIp("192.168.1.9"))
        assertTrue(LocalLanMultiplayerEngine.isPrivateLocalIp("10.0.2.15"))
        assertTrue(LocalLanMultiplayerEngine.isPrivateLocalIp("172.16.0.5"))
        assertTrue(LocalLanMultiplayerEngine.isPrivateLocalIp("172.31.255.254"))
        assertTrue(LocalLanMultiplayerEngine.isPrivateLocalIp("169.254.10.2"))
    }

    @Test
    fun publicAndMalformedIpsAreBlocked() {
        assertFalse(LocalLanMultiplayerEngine.isPrivateLocalIp("8.8.8.8"))
        assertFalse(LocalLanMultiplayerEngine.isPrivateLocalIp("1.1.1.1"))
        assertFalse(LocalLanMultiplayerEngine.isPrivateLocalIp("142.250.190.78"))
        assertFalse(LocalLanMultiplayerEngine.isPrivateLocalIp("172.15.255.255"))
        assertFalse(LocalLanMultiplayerEngine.isPrivateLocalIp("172.32.0.1"))
        assertFalse(LocalLanMultiplayerEngine.isPrivateLocalIp("192.169.1.1"))
        assertFalse(LocalLanMultiplayerEngine.isPrivateLocalIp("256.0.0.1"))
        assertFalse(LocalLanMultiplayerEngine.isPrivateLocalIp("example.com"))
        assertFalse(LocalLanMultiplayerEngine.isPrivateLocalIp(""))
        assertFalse(LocalLanMultiplayerEngine.isPrivateLocalIp("10.0.0"))
    }

    @Test
    fun joinRoomRejectsPublicIpWithoutConnecting() {
        val engine = LocalLanMultiplayerEngine()
        engine.joinRoom("8.8.8.8", "TESTER")
        assertEquals(LanRole.IDLE, engine.status.value.role)
        assertNotNull(engine.status.value.errorText)
        assertTrue(engine.status.value.errorText!!.contains("Blocked non-LAN IP"))
    }

    @Test
    fun loopbackHostAndClientExchangeStatePackets() {
        val port = 47899
        val host = LocalLanMultiplayerEngine()
        val client = LocalLanMultiplayerEngine()
        try {
            host.startHost("HOST-P1", port)
            Thread.sleep(150)
            client.joinRoom("127.0.0.1", "CLIENT-P2", port)

            var connected = false
            repeat(25) {
                if (!connected && host.status.value.peerConnected && client.status.value.peerConnected) {
                    connected = true
                }
                if (!connected) Thread.sleep(100)
            }
            assertTrue("Host and client should connect over loopback LAN", connected)

            host.sendState(x = 123.5f, y = -45.25f, hp = 88f, kills = 3, knocks = 2)
            var received = false
            repeat(20) {
                if (!received && client.peerState.value.kills == 3 && client.peerState.value.knocks == 2) {
                    received = true
                }
                if (!received) Thread.sleep(50)
            }
            assertTrue("Client should receive host state packet", received)
            assertEquals(123.5f, client.peerState.value.x, 0.01f)
            assertEquals(-45.25f, client.peerState.value.y, 0.01f)
            assertEquals(88f, client.peerState.value.hp, 0.01f)
        } finally {
            client.stop()
            host.stop()
        }
    }
}
