package com.prudhviraj.prudhvidionstrike

import android.app.Application
import com.prudhviraj.prudhvidionstrike.data.AntiCrashGuard

/**
 * Custom Application entry point that activates the local Anti-Crash Shield
 * before any Activity, Compose UI, audio synthesizer, or LAN socket initializes.
 */
class PrudhviDionStrikeApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        AntiCrashGuard.install(this)
    }
}
