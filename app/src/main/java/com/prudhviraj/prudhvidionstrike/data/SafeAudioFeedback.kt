package com.prudhviraj.prudhvidionstrike.data

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.prudhviraj.prudhvidionstrike.model.SeasonThemeId
import java.util.concurrent.ArrayBlockingQueue
import java.util.concurrent.ThreadPoolExecutor
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * 100% offline, zero-asset procedural Music & SFX Synthesizer.
 * Generates seasonal tactical background loops and combat sound effects via AudioTrack PCM.
 * Every audio call is wrapped defensively so devices/emulators without audio never crash.
 */
class SafeAudioFeedback {

    private val sampleRate = 22050
    private val sfxExecutor = ThreadPoolExecutor(
        1,
        1,
        0L,
        TimeUnit.MILLISECONDS,
        ArrayBlockingQueue(8),
        { r -> Thread(r, "PDS-SfxThread").apply { isDaemon = true } },
        ThreadPoolExecutor.DiscardOldestPolicy()
    )

    private val musicRunning = AtomicBoolean(false)
    private val musicGeneration = AtomicInteger(0)
    @Volatile private var musicThread: Thread? = null
    @Volatile private var musicTrack: AudioTrack? = null
    @Volatile private var currentSeason: SeasonThemeId = SeasonThemeId.IGNITE_CORE
    @Volatile private var currentMusicVolume: Float = 0.45f
    @Volatile private var inMatchMood: Boolean = false
    @Volatile private var released: Boolean = false

    fun updateMusicState(
        enabled: Boolean,
        volume: Float,
        season: SeasonThemeId,
        inMatch: Boolean
    ) {
        if (released) return
        currentMusicVolume = volume.coerceIn(0f, 1f)
        currentSeason = season
        inMatchMood = inMatch

        if (enabled && currentMusicVolume > 0.01f) {
            startMusicLoop()
        } else {
            stopMusicLoop()
        }
    }

    private fun startMusicLoop() {
        if (musicRunning.getAndSet(true)) return
        val myGen = musicGeneration.incrementAndGet()
        musicThread = Thread({
            var track: AudioTrack? = null
            try {
                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(4096)

                track = createTrack(minBuf * 2, AudioTrack.MODE_STREAM) ?: return@Thread
                if (musicGeneration.get() != myGen || released) return@Thread
                musicTrack = track
                track.play()

                var step = 0
                val stepSamples = (sampleRate * 0.24).toInt() // ~125 BPM 8th notes
                val buffer = ShortArray(stepSamples)

                while (musicRunning.get() && musicGeneration.get() == myGen && !released) {
                    val season = currentSeason
                    val vol = currentMusicVolume
                    val intense = inMatchMood

                    val bassNotes = when (season) {
                        SeasonThemeId.IGNITE_CORE -> doubleArrayOf(82.41, 82.41, 98.00, 82.41, 110.00, 98.00, 73.42, 65.41)
                        SeasonThemeId.DIWALI_BLAZE -> doubleArrayOf(110.00, 123.47, 138.59, 146.83, 164.81, 146.83, 123.47, 110.00)
                        SeasonThemeId.WINTER_FROST -> doubleArrayOf(98.00, 116.54, 130.81, 146.83, 130.81, 116.54, 87.31, 98.00)
                        SeasonThemeId.CYBER_NEON -> doubleArrayOf(65.41, 65.41, 77.78, 87.31, 98.00, 87.31, 77.78, 65.41)
                    }
                    val leadNotes = when (season) {
                        SeasonThemeId.IGNITE_CORE -> doubleArrayOf(329.63, 392.00, 440.00, 392.00, 493.88, 440.00, 392.00, 329.63)
                        SeasonThemeId.DIWALI_BLAZE -> doubleArrayOf(440.00, 493.88, 554.37, 659.25, 587.33, 554.37, 493.88, 440.00)
                        SeasonThemeId.WINTER_FROST -> doubleArrayOf(392.00, 466.16, 523.25, 587.33, 523.25, 466.16, 392.00, 349.23)
                        SeasonThemeId.CYBER_NEON -> doubleArrayOf(261.63, 311.13, 392.00, 466.16, 523.25, 392.00, 311.13, 261.63)
                    }

                    val bassFreq = bassNotes[step % bassNotes.size]
                    val leadFreq = leadNotes[(step / (if (intense) 1 else 2)) % leadNotes.size]
                    val kickHit = (step % 2 == 0) || (intense && step % 4 == 3)
                    val hatHit = intense || (step % 2 == 1)

                    for (i in 0 until stepSamples) {
                        val t = i.toDouble() / sampleRate
                        val env = exp(-t * (if (intense) 9.0 else 5.5))
                        val bass = sin(2.0 * PI * bassFreq * t) * 0.42 * exp(-t * 4.0)
                        val pad = if (step % 2 == 0 || intense) {
                            sin(2.0 * PI * leadFreq * t) * (if (intense) 0.22 else 0.14) * env
                        } else 0.0
                        val kick = if (kickHit && t < 0.12) {
                            val sweep = 130.0 * exp(-t * 28.0) + 46.0
                            sin(2.0 * PI * sweep * t) * 0.45 * exp(-t * 20.0)
                        } else 0.0
                        val hat = if (hatHit && t < 0.04) {
                            (Random.nextDouble(-1.0, 1.0)) * 0.10 * exp(-t * 75.0)
                        } else 0.0

                        val mixed = ((bass + pad + kick + hat) * vol * 0.38).coerceIn(-0.95, 0.95)
                        buffer[i] = (mixed * 32767.0).toInt().toShort()
                    }
                    track.write(buffer, 0, buffer.size)
                    step++
                }
            } catch (_: Throwable) {
                // Gracefully exit loop if audio service is unavailable
            } finally {
                try {
                    track?.stop()
                } catch (_: Throwable) {}
                try {
                    track?.release()
                } catch (_: Throwable) {}
                if (musicTrack === track) musicTrack = null
                if (musicGeneration.get() == myGen) {
                    musicRunning.set(false)
                }
            }
        }, "PDS-MusicLoop").apply { isDaemon = true }
        musicThread?.start()
    }

    fun stopMusicLoop() {
        musicGeneration.incrementAndGet()
        musicRunning.set(false)
        try {
            musicTrack?.pause()
            musicTrack?.flush()
        } catch (_: Throwable) {
        }
    }

    fun playKillCue(enabled: Boolean, volume: Float) {
        if (!enabled || released) return
        // Triumphant ascending double-chord fanfare for +10 Dions
        playSequence(
            listOf(
                SynthNote(587.33, 90, 0.85),
                SynthNote(783.99, 100, 0.90),
                SynthNote(1046.50, 180, 1.0)
            ),
            volume
        )
    }

    fun playKnockCue(enabled: Boolean, volume: Float) {
        if (!enabled || released) return
        // Crisp tactical confirmation ping for +5 Dions
        playSequence(
            listOf(
                SynthNote(523.25, 75, 0.75),
                SynthNote(659.25, 110, 0.85)
            ),
            volume
        )
    }

    fun playHazardCue(enabled: Boolean, volume: Float) {
        if (!enabled || released) return
        // Low warning buzz for 0 Dions self-knock/hazard
        playSequence(
            listOf(
                SynthNote(155.56, 130, 0.75),
                SynthNote(123.47, 170, 0.80)
            ),
            volume,
            isBuzz = true
        )
    }

    fun playShotCue(enabled: Boolean, volume: Float, weaponClass: String = "AR") {
        if (!enabled || released) return
        val (freq, ms, noiseMix) = when (weaponClass) {
            "SMG" -> Triple(260.0, 55, 0.65)
            "SR" -> Triple(120.0, 145, 0.80)
            "SG" -> Triple(95.0, 130, 0.90)
            else -> Triple(190.0, 75, 0.70)
        }
        playBurst(freq, ms, noiseMix, volume * 0.65f)
    }

    fun playExplosionCue(enabled: Boolean, volume: Float) {
        if (!enabled || released) return
        playBurst(68.0, 260, 0.88, volume * 0.9f)
    }

    fun playGlooDeployCue(enabled: Boolean, volume: Float) {
        if (!enabled || released) return
        playSequence(
            listOf(
                SynthNote(220.0, 55, 0.7),
                SynthNote(330.0, 80, 0.6)
            ),
            volume * 0.75f
        )
    }

    fun playHealCue(enabled: Boolean, volume: Float) {
        if (!enabled || released) return
        playSequence(
            listOf(
                SynthNote(440.0, 70, 0.6),
                SynthNote(554.37, 70, 0.65),
                SynthNote(659.25, 110, 0.7)
            ),
            volume * 0.7f
        )
    }

    fun playRewardCue(enabled: Boolean, volume: Float) {
        if (!enabled || released) return
        playSequence(
            listOf(
                SynthNote(523.25, 70, 0.7),
                SynthNote(659.25, 70, 0.75),
                SynthNote(783.99, 80, 0.82),
                SynthNote(1046.50, 160, 0.9)
            ),
            volume
        )
    }

    fun playUiClick(enabled: Boolean, volume: Float) {
        if (!enabled || released) return
        playSequence(listOf(SynthNote(680.0, 28, 0.45)), volume * 0.5f)
    }

    private data class SynthNote(val freq: Double, val ms: Int, val gain: Double)

    private fun playSequence(notes: List<SynthNote>, volume: Float, isBuzz: Boolean = false) {
        val safeVol = volume.coerceIn(0f, 1f)
        if (safeVol <= 0.01f) return
        try {
            sfxExecutor.execute {
                val totalSamples = notes.sumOf { (sampleRate * it.ms / 1000.0).toInt().coerceAtLeast(1) }
                val pcm = ShortArray(totalSamples)
                var cursor = 0
                for (note in notes) {
                    val count = (sampleRate * note.ms / 1000.0).toInt().coerceAtLeast(1)
                    for (i in 0 until count) {
                        val t = i.toDouble() / sampleRate
                        val env = exp(-t * 14.0).coerceAtLeast(0.08)
                        val wave = if (isBuzz) {
                            val s = sin(2.0 * PI * note.freq * t)
                            if (s >= 0) 0.75 else -0.75
                        } else {
                            sin(2.0 * PI * note.freq * t) * 0.78 +
                                sin(4.0 * PI * note.freq * t) * 0.22
                        }
                        val sample = (wave * env * note.gain * safeVol * 0.55).coerceIn(-0.95, 0.95)
                        if (cursor < pcm.size) pcm[cursor++] = (sample * 32767.0).toInt().toShort()
                    }
                }
                playStaticPcm(pcm)
            }
        } catch (_: Throwable) {
        }
    }

    private fun playBurst(baseFreq: Double, ms: Int, noiseMix: Double, volume: Float) {
        val safeVol = volume.coerceIn(0f, 1f)
        if (safeVol <= 0.01f) return
        try {
            sfxExecutor.execute {
                val count = (sampleRate * ms / 1000.0).toInt().coerceAtLeast(1)
                val pcm = ShortArray(count)
                for (i in 0 until count) {
                    val t = i.toDouble() / sampleRate
                    val env = exp(-t * (1600.0 / ms.coerceAtLeast(30)))
                    val thump = sin(2.0 * PI * (baseFreq * exp(-t * 12.0)) * t)
                    val noise = Random.nextDouble(-1.0, 1.0)
                    val mixed = ((thump * (1.0 - noiseMix) + noise * noiseMix) * env * safeVol * 0.65)
                        .coerceIn(-0.95, 0.95)
                    pcm[i] = (mixed * 32767.0).toInt().toShort()
                }
                playStaticPcm(pcm)
            }
        } catch (_: Throwable) {
        }
    }

    private fun playStaticPcm(pcm: ShortArray) {
        if (pcm.isEmpty() || released) return
        var track: AudioTrack? = null
        try {
            val byteSize = pcm.size * 2
            track = createTrack(byteSize, AudioTrack.MODE_STATIC) ?: return
            track.write(pcm, 0, pcm.size)
            track.play()
            val waitMs = ((pcm.size.toLong() * 1000L) / sampleRate) + 40L
            Thread.sleep(waitMs.coerceAtMost(900L))
        } catch (_: Throwable) {
        } finally {
            try {
                track?.stop()
            } catch (_: Throwable) {}
            try {
                track?.release()
            } catch (_: Throwable) {}
        }
    }

    private fun createTrack(bufferBytes: Int, mode: Int): AudioTrack? {
        return try {
            AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(bufferBytes.coerceAtLeast(1024))
                .setTransferMode(mode)
                .build()
        } catch (_: Throwable) {
            null
        }
    }

    fun release() {
        released = true
        stopMusicLoop()
        try {
            sfxExecutor.shutdownNow()
        } catch (_: Throwable) {
        }
    }
}
