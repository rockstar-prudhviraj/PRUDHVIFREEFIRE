package com.example.prudhvifreefire

import android.content.Context
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.prudhvifreefire.data.AntiCrashGuard
import com.example.prudhvifreefire.data.LocalPersistenceStore
import com.example.prudhvifreefire.model.PlayerProfile
import com.example.prudhvifreefire.model.SeasonThemeId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ExampleInstrumentedTest {

    @Test
    fun useAppContextAndAntiCrashShieldActive() {
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals("com.prudhviraj.prudhvifreefire", appContext.packageName)
        assertTrue("AntiCrashGuard should be active from Application.onCreate", AntiCrashGuard.isActive())
        assertTrue(AntiCrashGuard.getHealthSummary(appContext).contains("ACTIVE"))
    }

    @Test
    fun persistenceRoundTripAndIntegrityCheck() {
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        val store = LocalPersistenceStore(appContext)
        try {
            val saved = PlayerProfile(
                callsign = "QA-TESTER",
                goldCoins = 3456,
                verifiedDiamonds = 210,
                provisionalDiamonds = 45,
                totalDions = 75,
                activeSeason = SeasonThemeId.DIWALI_BLAZE
            )
            store.saveProfile(saved)
            val loaded = store.loadProfile()
            assertTrue(loaded.integrityOk)
            assertEquals("QA-TESTER", loaded.callsign)
            assertEquals(3456, loaded.goldCoins)
            assertEquals(210, loaded.verifiedDiamonds)
            assertEquals(45, loaded.provisionalDiamonds)
            assertEquals(SeasonThemeId.DIWALI_BLAZE, loaded.activeSeason)
        } finally {
            store.resetProfile()
        }
    }

    @Test
    fun corruptedLocalStorageRecoversSafelyWithoutCrash() {
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        val prefs = appContext.getSharedPreferences("prudhvifreefire_local_store", Context.MODE_PRIVATE)
        val store = LocalPersistenceStore(appContext)
        try {
            prefs.edit()
                .putString("profile_json", "{broken-json-payload!!!")
                .putString("profile_digest", "bad")
                .commit()
            val recovered = store.loadProfile()
            assertFalse(recovered.integrityOk)
            assertEquals(PlayerProfile().goldCoins, recovered.goldCoins)
        } finally {
            store.resetProfile()
        }
    }
}
