package com.samir.galxplay.ui.components

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.SoundPool
import android.view.HapticFeedbackConstants
import android.view.View
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.min
import kotlin.math.sin

/**
 * Synthesizes a subtle, warm mechanical dial/regulator detent click in memory
 * and plays it via SoundPool with zero latency alongside CLOCK_TICK haptics.
 */
object DialFeedback {
    private var soundPool: SoundPool? = null
    private var tickSoundId: Int = 0
    @Volatile
    private var isLoaded: Boolean = false
    private var lastTickMs: Long = 0L

    @Synchronized
    fun init(context: Context) {
        if (soundPool != null) return
        val appContext = context.applicationContext
        try {
            val wavFile = File(appContext.cacheDir, "galx_dial_tick_v1.wav")
            if (!wavFile.exists() || wavFile.length() < 100L) {
                writeSweetDialWav(wavFile)
            }
            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            val pool = SoundPool.Builder()
                .setMaxStreams(4)
                .setAudioAttributes(attrs)
                .build()
            pool.setOnLoadCompleteListener { _, sampleId, status ->
                if (status == 0 && sampleId == tickSoundId) {
                    isLoaded = true
                }
            }
            tickSoundId = pool.load(wavFile.absolutePath, 1)
            soundPool = pool
        } catch (_: Exception) {
            // Gracefully fall back to haptics if audio cannot initialize
        }
    }

    fun playDetent(
        context: Context,
        view: View,
        enabled: Boolean,
        pitch: Float = 1.0f,
        volume: Float = 0.44f
    ) {
        if (!enabled) return
        val now = System.currentTimeMillis()
        if (now - lastTickMs < 28L) return
        lastTickMs = now

        try {
            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
        } catch (_: Exception) {
        }

        try {
            val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            if (audioManager != null && audioManager.ringerMode != AudioManager.RINGER_MODE_NORMAL) {
                return
            }
            if (soundPool == null) {
                init(context)
            }
            if (isLoaded && tickSoundId != 0) {
                soundPool?.play(tickSoundId, volume, volume, 1, 0, pitch)
            }
        } catch (_: Exception) {
        }
    }

    private fun writeSweetDialWav(file: File) {
        val sampleRate = 44100
        val numSamples = 1058 // ~24 ms warm mechanical detent
        val dataSize = numSamples * 2
        val buffer = ByteBuffer.allocate(44 + dataSize).order(ByteOrder.LITTLE_ENDIAN)

        buffer.put("RIFF".toByteArray(Charsets.US_ASCII))
        buffer.putInt(36 + dataSize)
        buffer.put("WAVE".toByteArray(Charsets.US_ASCII))
        buffer.put("fmt ".toByteArray(Charsets.US_ASCII))
        buffer.putInt(16)
        buffer.putShort(1) // PCM
        buffer.putShort(1) // Mono
        buffer.putInt(sampleRate)
        buffer.putInt(sampleRate * 2)
        buffer.putShort(2)
        buffer.putShort(16)
        buffer.put("data".toByteArray(Charsets.US_ASCII))
        buffer.putInt(dataSize)

        for (i in 0 until numSamples) {
            val t = i.toDouble() / sampleRate.toDouble()
            val attack = min(1.0, t / 0.00045)
            val release = min(1.0, (numSamples - 1 - i).toDouble() / 90.0)
            val clickSnap = sin(2.0 * PI * 2550.0 * t) * exp(-t * 1350.0) * 0.42
            val warmBody = sin(2.0 * PI * 960.0 * t) * exp(-t * 240.0) * 0.46
            val sweetOvertone = sin(2.0 * PI * 1920.0 * t) * exp(-t * 420.0) * 0.22
            val subWeight = sin(2.0 * PI * 270.0 * t) * exp(-t * 320.0) * 0.18
            val sampleVal = ((clickSnap + warmBody + sweetOvertone + subWeight) * attack * release * 0.68)
                .coerceIn(-1.0, 1.0)
            buffer.putShort((sampleVal * Short.MAX_VALUE).toInt().toShort())
        }

        FileOutputStream(file).use { out ->
            out.write(buffer.array())
        }
    }
}
