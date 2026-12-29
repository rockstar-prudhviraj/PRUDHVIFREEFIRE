package com.prudhviraj.prudhvidionstrike

import com.prudhviraj.prudhvidionstrike.data.AntiCrashGuard
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AntiCrashGuardTest {
    @Test
    fun safeRunReturnsResultWhenBlockSucceeds() {
        val result = AntiCrashGuard.safeRun("ok", -1) { 42 }
        assertEquals(42, result)
    }

    @Test
    fun safeRunReturnsFallbackWhenExceptionOccurs() {
        val before = AntiCrashGuard.getHandledErrorCount()
        val result = AntiCrashGuard.safeRun("boom", 99) {
            throw IllegalStateException("Simulated fault")
        }
        assertEquals(99, result)
        assertTrue(AntiCrashGuard.getHandledErrorCount() > before)
    }

    @Test
    fun safeLaunchSwallowsExceptionSafely() {
        val before = AntiCrashGuard.getHandledErrorCount()
        AntiCrashGuard.safeLaunch("safeVoid") {
            throw RuntimeException("Simulated background fault")
        }
        assertTrue(AntiCrashGuard.getHandledErrorCount() > before)
    }
}
