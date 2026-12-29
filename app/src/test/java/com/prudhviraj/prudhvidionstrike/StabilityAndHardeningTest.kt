package com.prudhviraj.prudhvidionstrike

import com.prudhviraj.prudhvidionstrike.data.AntiCrashGuard
import com.prudhviraj.prudhvidionstrike.data.LocalLanMultiplayerEngine
import com.prudhviraj.prudhvidionstrike.data.SafeAudioFeedback
import com.prudhviraj.prudhvidionstrike.model.SeasonThemeId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.PrintWriter
import java.net.Socket

class StabilityAndHardeningTest {

    @Test
    fun lanEngineDropsNonFinitePacketsAndClampsOutOfRangeValues() {
        val port = 47898
        val host = LocalLanMultiplayerEngine()
        var rogueClient: Socket? = null
        try {
            host.startHost("HOST-SAFE", port)
            Thread.sleep(150)

            rogueClient = Socket("127.0.0.1", port)
            val out = PrintWriter(rogueClient.getOutputStream(), true)

            // Wait for connection
            var connected = false
            repeat(25) {
                if (!connected && host.status.value.peerConnected) connected = true
                if (!connected) Thread.sleep(80)
            }
            assertTrue("Host should accept local loopback peer", connected)

            // Send valid baseline first
            out.println("HELLO|   ")
            out.println("STATE|10.5|20.5|75.0|2|1")
            Thread.sleep(120)
            assertEquals("PEER-02", host.peerState.value.callsign)
            assertEquals(10.5f, host.peerState.value.x, 0.01f)
            assertEquals(20.5f, host.peerState.value.y, 0.01f)
            assertEquals(75.0f, host.peerState.value.hp, 0.01f)

            // Malformed / non-finite packets must be dropped without altering valid state
            out.println("STATE|NaN|0|50|9|9")
            out.println("STATE|0|Infinity|50|9|9")
            out.println("STATE|0|0|-Infinity|9|9")
            out.println("STATE|bad|data")
            out.println("UNKNOWN|payload|123")
            Thread.sleep(120)
            assertEquals(10.5f, host.peerState.value.x, 0.01f)
            assertEquals(20.5f, host.peerState.value.y, 0.01f)
            assertEquals(75.0f, host.peerState.value.hp, 0.01f)
            assertEquals(2, host.peerState.value.kills)

            // Out-of-range finite values must be clamped cleanly
            out.println("STATE|99999|-99999|999|5000|2000")
            Thread.sleep(120)
            assertEquals(2000f, host.peerState.value.x, 0.01f)
            assertEquals(-2000f, host.peerState.value.y, 0.01f)
            assertEquals(150f, host.peerState.value.hp, 0.01f)
            assertEquals(999, host.peerState.value.kills)
            assertEquals(999, host.peerState.value.knocks)

            // sendState with NaN/Infinity must never throw
            host.sendState(Float.NaN, Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY, -4, -2)
            Thread.sleep(80)
        } finally {
            try { rogueClient?.close() } catch (_: Throwable) {}
            host.stop()
        }
    }

    @Test
    fun lanEngineRapidRestartAndDisconnectDoesNotLeakOrThrow() {
        val port = 47897
        val host = LocalLanMultiplayerEngine()
        var client: Socket? = null
        try {
            host.startHost("H1", port)
            host.startHost("H2", port)
            Thread.sleep(150)
            client = Socket("127.0.0.1", port)
            var connected = false
            repeat(20) {
                if (!connected && host.status.value.peerConnected) connected = true
                if (!connected) Thread.sleep(80)
            }
            assertTrue("Host should connect cleanly after rapid restart", connected)

            // Close peer socket and confirm host transitions out of connected state
            client.close()
            client = null
            var disconnected = false
            repeat(20) {
                if (!disconnected && !host.status.value.peerConnected) disconnected = true
                if (!disconnected) Thread.sleep(80)
            }
            assertTrue("Host should detect local peer disconnect", disconnected)
        } finally {
            try { client?.close() } catch (_: Throwable) {}
            host.stop()
            host.stop() // Double stop must be idempotent
        }
    }

    @Test
    fun safeAudioFeedbackHandlesRapidLifecycleAndBurstCalls() {
        val audio = SafeAudioFeedback()
        repeat(10) { i ->
            audio.updateMusicState(
                enabled = i % 2 == 0,
                volume = 0.5f,
                season = SeasonThemeId.entries[i % SeasonThemeId.entries.size],
                inMatch = i % 3 == 0
            )
            audio.playShotCue(enabled = true, volume = 0.7f, weaponClass = "SMG")
            audio.playUiClick(enabled = true, volume = 0.5f)
        }
        // Release must be idempotent and block subsequent playback safely
        audio.release()
        audio.release()
        audio.updateMusicState(enabled = true, volume = 1f, season = SeasonThemeId.CYBER_NEON, inMatch = true)
        audio.playKillCue(enabled = true, volume = 1f)
        audio.playExplosionCue(enabled = true, volume = 1f)
    }

    @Test
    fun antiCrashGuardSummaryAndSafeRunRemainResilient() {
        val before = AntiCrashGuard.getHandledErrorCount()
        val result = AntiCrashGuard.safeRun("unit_test_fallback", fallback = 42) {
            throw IllegalStateException("Simulated fault")
        }
        assertEquals(42, result)
        assertTrue(AntiCrashGuard.getHandledErrorCount() >= before + 1)

        val summary = AntiCrashGuard.getHealthSummary(null)
        assertTrue(summary.contains("Shield"))
    }
}
