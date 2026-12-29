package com.prudhviraj.prudhvidionstrike

import com.prudhviraj.prudhvidionstrike.data.LanRole
import com.prudhviraj.prudhvidionstrike.data.LanRoomConfig
import com.prudhviraj.prudhvidionstrike.data.LanTeamMode
import com.prudhviraj.prudhvidionstrike.data.LocalLanMultiplayerEngine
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
    fun roomConfigSanitizesOutOfBoundsValues() {
        val clampedLow = LanRoomConfig(
            enemyBotCount = -5,
            allyBotCount = -3,
            matchSeed = 0
        ).sanitized()
        assertEquals(LanRoomConfig.MIN_ENEMY_BOTS, clampedLow.enemyBotCount)
        assertEquals(LanRoomConfig.MIN_ALLY_BOTS, clampedLow.allyBotCount)
        assertEquals(1, clampedLow.matchSeed)

        val clampedHigh = LanRoomConfig(
            enemyBotCount = 999,
            allyBotCount = 42,
            matchSeed = 99_999_999
        ).sanitized()
        assertEquals(LanRoomConfig.MAX_ENEMY_BOTS, clampedHigh.enemyBotCount)
        assertEquals(LanRoomConfig.MAX_ALLY_BOTS, clampedHigh.allyBotCount)
        assertEquals(999_999, clampedHigh.matchSeed)
    }

    @Test
    fun computeEffectiveBotsBackfillsProperlyForCoopAndVersus() {
        val coop = LanRoomConfig(
            enemyBotCount = 6,
            allyBotCount = 2,
            botBackfillEnabled = true,
            teamMode = LanTeamMode.COOP_WITH_BOTS
        )
        assertEquals(6 to 3, coop.computeEffectiveBots(peerConnected = false))
        assertEquals(6 to 2, coop.computeEffectiveBots(peerConnected = true))
        assertEquals(6 to 2, coop.copy(botBackfillEnabled = false).computeEffectiveBots(peerConnected = false))

        val versus = LanRoomConfig(
            enemyBotCount = 6,
            allyBotCount = 1,
            botBackfillEnabled = true,
            teamMode = LanTeamMode.VERSUS_WITH_BOTS
        )
        assertEquals(7 to 1, versus.computeEffectiveBots(peerConnected = false))
        assertEquals(6 to 1, versus.computeEffectiveBots(peerConnected = true))
        assertEquals(12 to 1, versus.copy(enemyBotCount = 12).computeEffectiveBots(peerConnected = false))
    }

    @Test
    fun parsePacketHandlesMalformedAndNonFinitePacketsSafely() {
        val engine = LocalLanMultiplayerEngine()
        val beforePeer = engine.peerState.value
        engine.parsePacketForTest("")
        engine.parsePacketForTest("UNKNOWN|foo|bar")
        engine.parsePacketForTest("STATE|NaN|Infinity|-50|abc|def")
        engine.parsePacketForTest("STATE|10|20|NaN|1|1")
        engine.parsePacketForTest("ROOM|notnum|2|1|VERSUS_WITH_BOTS|99")
        engine.parsePacketForTest("START|notnum")
        assertEquals(beforePeer.x, engine.peerState.value.x, 0.01f)
        assertEquals(beforePeer.y, engine.peerState.value.y, 0.01f)
        assertEquals(beforePeer.hp, engine.peerState.value.hp, 0.01f)

        // Valid clamping checks
        engine.parsePacketForTest("STATE|99999|-99999|999|-5|1200")
        assertEquals(2000f, engine.peerState.value.x, 0.01f)
        assertEquals(-2000f, engine.peerState.value.y, 0.01f)
        assertEquals(150f, engine.peerState.value.hp, 0.01f)
        assertEquals(0, engine.peerState.value.kills)
        assertEquals(999, engine.peerState.value.knocks)

        engine.parsePacketForTest("ROOM|8|3|0|INVALID_MODE|777")
        assertEquals(8, engine.status.value.roomConfig.enemyBotCount)
        assertEquals(3, engine.status.value.roomConfig.allyBotCount)
        assertFalse(engine.status.value.roomConfig.botBackfillEnabled)
        assertEquals(LanTeamMode.COOP_WITH_BOTS, engine.status.value.roomConfig.teamMode)
        assertEquals(777, engine.status.value.roomConfig.matchSeed)

        engine.parsePacketForTest("HELLO|  RIVAL|EXTRA  ")
        assertEquals("RIVAL", engine.status.value.peerCallsign)

        engine.parsePacketForTest("HELLO|   ")
        assertEquals("PEER-02", engine.status.value.peerCallsign)
    }

    @Test
    fun loopbackHostAndClientExchangeRoomStartAndStatePackets() {
        val port = 47899
        val host = LocalLanMultiplayerEngine()
        val client = LocalLanMultiplayerEngine()
        try {
            host.updateRoomConfig(
                LanRoomConfig(
                    enemyBotCount = 8,
                    allyBotCount = 3,
                    botBackfillEnabled = true,
                    teamMode = LanTeamMode.VERSUS_WITH_BOTS,
                    matchSeed = 314
                )
            )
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

            // Wait for ROOM config sync from host to client
            var roomSynced = false
            repeat(20) {
                val cfg = client.status.value.roomConfig
                if (!roomSynced && cfg.enemyBotCount == 8 && cfg.allyBotCount == 3 &&
                    cfg.teamMode == LanTeamMode.VERSUS_WITH_BOTS && cfg.matchSeed == 314
                ) {
                    roomSynced = true
                }
                if (!roomSynced) Thread.sleep(50)
            }
            assertTrue("Client should receive host ROOM config", roomSynced)

            // Host broadcasts START with a new seed
            host.broadcastStartMatch(seed = 777)
            var startReceived = false
            repeat(20) {
                if (!startReceived && client.status.value.matchStarted && client.status.value.roomConfig.matchSeed == 777) {
                    startReceived = true
                }
                if (!startReceived) Thread.sleep(50)
            }
            assertTrue("Client should receive START packet with synced seed", startReceived)
            client.clearMatchStartedFlag()
            assertFalse(client.status.value.matchStarted)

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
