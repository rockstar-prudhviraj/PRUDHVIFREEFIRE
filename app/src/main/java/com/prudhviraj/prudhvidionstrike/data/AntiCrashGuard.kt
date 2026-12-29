package com.prudhviraj.prudhvidionstrike.data

import android.content.Context
import android.os.Build
import android.os.Looper
import android.util.Log
import java.io.File
import java.io.PrintWriter
import java.io.StringWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger

/**
 * Local offline Anti-Crash Shield for Prudhvi Dion Strike.
 *
 * - Installs a guarded global UncaughtExceptionHandler before any UI or audio thread starts.
 * - Isolates background worker thread exceptions so transient audio/LAN glitches cannot kill the game.
 * - Persists a capped local rotating diagnostic log (max 64 KB) inside app-private storage (zero network upload).
 * - Exposes [safeRun] / [safeLaunch] helpers for resilient execution across all subsystems.
 */
object AntiCrashGuard {
    private const val TAG = "PDS-AntiCrashGuard"
    private const val LOG_FILE_NAME = "anti_crash_guard.log"
    private const val MAX_LOG_BYTES = 64 * 1024L

    private val installed = AtomicBoolean(false)
    private val handling = AtomicBoolean(false)
    private val handledCount = AtomicInteger(0)
    private val workerContainedCount = AtomicInteger(0)
    private val fileLock = Any()

    @Volatile
    private var appFilesDir: File? = null

    @Volatile
    private var previousHandler: Thread.UncaughtExceptionHandler? = null

    fun install(context: Context) {
        appFilesDir = context.applicationContext.filesDir
        if (!installed.compareAndSet(false, true)) return

        previousHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            // Prevent recursive crash handler loops
            if (!handling.compareAndSet(false, true)) return@setDefaultUncaughtExceptionHandler
            try {
                val isMainThread = try {
                    thread === Looper.getMainLooper()?.thread
                } catch (_: Throwable) {
                    thread.name.equals("main", ignoreCase = true)
                }

                persistIncident(
                    kind = if (isMainThread) "FATAL_MAIN" else "CONTAINED_WORKER",
                    tag = "Thread:${thread.name}",
                    throwable = throwable
                )

                if (!isMainThread) {
                    // Keep the game alive if a background audio/LAN worker hits an unexpected error
                    workerContainedCount.incrementAndGet()
                    Log.w(TAG, "Contained background thread exception on ${thread.name}", throwable)
                    return@setDefaultUncaughtExceptionHandler
                }

                // For main-thread fatal errors, forward to Android default handler after logging
                previousHandler?.uncaughtException(thread, throwable)
            } catch (_: Throwable) {
                // Never throw from inside the crash guard
            } finally {
                handling.set(false)
            }
        }
        Log.i(TAG, "Anti-Crash Shield installed")
    }

    fun isActive(): Boolean = installed.get()

    fun getHandledErrorCount(): Int = handledCount.get()

    fun getContainedWorkerCount(): Int = workerContainedCount.get()

    inline fun <T> safeRun(tag: String, fallback: T, block: () -> T): T {
        return try {
            block()
        } catch (t: Throwable) {
            recordHandled(tag, t)
            fallback
        }
    }

    inline fun safeLaunch(tag: String, block: () -> Unit) {
        try {
            block()
        } catch (t: Throwable) {
            recordHandled(tag, t)
        }
    }

    fun recordHandled(tag: String, throwable: Throwable) {
        handledCount.incrementAndGet()
        try {
            Log.w(TAG, "Handled exception in $tag: ${throwable.javaClass.simpleName}: ${throwable.message}")
        } catch (_: Throwable) {
            // Ignored when running inside pure JVM unit tests without android.util.Log
        }
        persistIncident(kind = "HANDLED", tag = tag, throwable = throwable)
    }

    fun getHealthSummary(context: Context? = null): String {
        val dir = context?.applicationContext?.filesDir ?: appFilesDir
        val recordedEntries = try {
            synchronized(fileLock) {
                val file = dir?.let { File(it, LOG_FILE_NAME) }
                if (file != null && file.exists()) {
                    file.readLines().count { it.startsWith("[") && it.contains("] ") }
                } else {
                    0
                }
            }
        } catch (_: Throwable) {
            0
        }
        val state = if (isActive()) "ACTIVE" else "READY"
        val contained = workerContainedCount.get()
        return if (recordedEntries == 0) {
            "Shield $state · 0 crashes recorded · Offline Log Clean"
        } else {
            "Shield $state · $recordedEntries logged · $contained worker errors isolated"
        }
    }

    fun readRecentLog(context: Context, maxLines: Int = 25): String {
        return safeRun("readRecentLog", "No crash logs recorded.") {
            synchronized(fileLock) {
                val file = File(context.applicationContext.filesDir, LOG_FILE_NAME)
                if (!file.exists()) return@safeRun "No crash logs recorded."
                val lines = file.readLines()
                if (lines.isEmpty()) "No crash logs recorded." else lines.takeLast(maxLines).joinToString("\n")
            }
        }
    }

    fun clearLogs(context: Context) {
        safeLaunch("clearLogs") {
            synchronized(fileLock) {
                val file = File(context.applicationContext.filesDir, LOG_FILE_NAME)
                if (file.exists()) file.delete()
                handledCount.set(0)
                workerContainedCount.set(0)
            }
        }
    }

    private fun persistIncident(kind: String, tag: String, throwable: Throwable) {
        val dir = appFilesDir ?: return
        try {
            synchronized(fileLock) {
                val file = File(dir, LOG_FILE_NAME)
                if (file.exists() && file.length() > MAX_LOG_BYTES) {
                    val tail = file.readText().takeLast((MAX_LOG_BYTES / 2).toInt())
                    file.writeText(tail)
                }
                val timestamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
                val sw = StringWriter()
                throwable.printStackTrace(PrintWriter(sw))
                val trace = sw.toString().lineSequence().take(12).joinToString("\n")
                val entry = buildString {
                    append('[').append(timestamp).append("] ")
                    append(kind).append(" | ").append(tag)
                    append(" | SDK ").append(Build.VERSION.SDK_INT)
                    append(" | ").append(throwable.javaClass.simpleName)
                    append(": ").append(throwable.message ?: "none")
                    append('\n').append(trace).append("\n---\n")
                }
                file.appendText(entry)
            }
        } catch (_: Throwable) {
            // Never propagate I/O errors from the crash logger
        }
    }
}
