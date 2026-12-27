package com.example.prudhvifreefire

import android.app.Application
import com.example.prudhvifreefire.data.AntiCrashGuard

/**
 * Custom Application entry point that activates the local Anti-Crash Shield
 * before any Activity, Compose UI, audio synthesizer, or LAN socket initializes.
 */
class PrudhviFreeFireApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        AntiCrashGuard.install(this)
    }
}
