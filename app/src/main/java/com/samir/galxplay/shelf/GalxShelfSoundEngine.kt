package com.samir.galxplay.shelf

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Zero-asset procedural tactile ASMR audio engine for Galx Shelf.
 * Synthesizes subtle antique library sound effects in memory (~0 KB APK footprint).
 */
class GalxShelfSoundEngine {
    private val sampleRate = 22050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Volatile
    var enabled: Boolean = true

    private val doorOpenPcm: ShortArray by lazy { synthDoorOpen() }
    private val bookPullPcm: ShortArray by lazy { synthBookPull() }
    private val envelopeRevealPcm: ShortArray by lazy { synthEnvelopeReveal() }
    private val waxSealPcm: ShortArray by lazy { synthWaxSeal() }
    private val compassTickPcm: ShortArray by lazy { synthCompassTick() }

    fun playDoorOpen() = playBuffer(doorOpenPcm)
    fun playBookPull() = playBuffer(bookPullPcm)
    fun playEnvelopeReveal() = playBuffer(envelopeRevealPcm)
    fun playWaxSeal() = playBuffer(waxSealPcm)
    fun playCompassTick() = playBuffer(compassTickPcm)

    fun release() {
        scope.cancel()
    }

    private fun playBuffer(pcm: ShortArray) {
        if (!enabled || pcm.isEmpty()) return
        scope.launch {
            var track: AudioTrack? = null
            try {
                val byteCount = pcm.size * 2
                track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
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
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .setBufferSizeInBytes(byteCount)
                    .build()

                track.write(pcm, 0, pcm.size)
                track.play()
                val durationMs = (pcm.size * 1000L) / sampleRate + 60L
                kotlinx.coroutines.delay(durationMs)
            } catch (_: Exception) {
                // Ignore audio hardware limitations cleanly
            } finally {
                runCatching { track?.stop() }
                runCatching { track?.release() }
            }
        }
    }

    private fun synthDoorOpen(): ShortArray {
        val count = (sampleRate * 0.36f).toInt()
        val out = ShortArray(count)
        val rng = Random(101)
        var lp = 0f
        for (i in 0 until count) {
            val t = i.toFloat() / sampleRate
            // Brass latch click at start + warm resonant wood sweep
            val latchEnv = exp(-t * 58f)
            val latch = sin(2.0 * PI * 420.0 * t).toFloat() * latchEnv * 0.45f
            val sweepFreq = 95.0 + 70.0 * sin(t * 7.5)
            val woodEnv = if (t < 0.03f) t / 0.03f else exp(-(t - 0.03f) * 6.5f)
            val wood = (sin(2.0 * PI * sweepFreq * t) * 0.5 + sin(2.0 * PI * sweepFreq * 1.97 * t) * 0.25).toFloat()
            val noise = (rng.nextFloat() * 2f - 1f)
            lp = lp * 0.88f + noise * 0.12f
            val sample = (latch + (wood * 0.30f + lp * 0.22f) * woodEnv) * 0.42f
            out[i] = (sample.coerceIn(-1f, 1f) * 32767f).toInt().toShort()
        }
        return out
    }

    private fun synthBookPull(): ShortArray {
        val count = (sampleRate * 0.16f).toInt()
        val out = ShortArray(count)
        val rng = Random(202)
        var prev = 0f
        var lp = 0f
        for (i in 0 until count) {
            val t = i.toFloat() / sampleRate
            val env = sin((i.toFloat() / count) * PI).toFloat() * exp(-t * 6f)
            val white = rng.nextFloat() * 2f - 1f
            val hp = white - prev * 0.72f
            prev = white
            lp = lp * 0.65f + hp * 0.35f
            val thump = sin(2.0 * PI * 145.0 * t).toFloat() * exp(-t * 32f) * 0.35f
            val sample = (lp * 0.45f * env + thump) * 0.40f
            out[i] = (sample.coerceIn(-1f, 1f) * 32767f).toInt().toShort()
        }
        return out
    }

    private fun synthEnvelopeReveal(): ShortArray {
        val count = (sampleRate * 0.23f).toInt()
        val out = ShortArray(count)
        val rng = Random(303)
        var prev = 0f
        var band = 0f
        for (i in 0 until count) {
            val t = i.toFloat() / sampleRate
            val progress = i.toFloat() / count
            val env = sin(progress * PI).toFloat() * (0.4f + 0.6f * (1f - progress))
            val white = rng.nextFloat() * 2f - 1f
            val hp = white - prev * 0.85f
            prev = white
            band = band * 0.45f + hp * 0.55f
            val shimmer = sin(2.0 * PI * (680.0 + progress * 240.0) * t).toFloat() * env * 0.08f
            val sample = (band * 0.42f * env + shimmer) * 0.38f
            out[i] = (sample.coerceIn(-1f, 1f) * 32767f).toInt().toShort()
        }
        return out
    }

    private fun synthWaxSeal(): ShortArray {
        val count = (sampleRate * 0.15f).toInt()
        val out = ShortArray(count)
        val rng = Random(404)
        var lp = 0f
        for (i in 0 until count) {
            val t = i.toFloat() / sampleRate
            val env = exp(-t * 28f)
            val body = sin(2.0 * PI * (120.0 * exp(-t * 8f) + 55.0) * t).toFloat()
            val noise = rng.nextFloat() * 2f - 1f
            lp = lp * 0.80f + noise * 0.20f
            val sample = (body * 0.65f + lp * 0.35f) * env * 0.50f
            out[i] = (sample.coerceIn(-1f, 1f) * 32767f).toInt().toShort()
        }
        return out
    }

    private fun synthCompassTick(): ShortArray {
        val count = (sampleRate * 0.045f).toInt()
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toFloat() / sampleRate
            val env = exp(-t * 95f)
            val chime = (sin(2.0 * PI * 1480.0 * t) * 0.6 + sin(2.0 * PI * 2210.0 * t) * 0.4).toFloat()
            val sample = chime * env * 0.34f
            out[i] = (sample.coerceIn(-1f, 1f) * 32767f).toInt().toShort()
        }
        return out
    }
}
