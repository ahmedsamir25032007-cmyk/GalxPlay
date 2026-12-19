package com.samir.galxplay.shelf

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.sin
import kotlin.random.Random

/**
 * Tactile antique library sound engine for Galx Shelf.
 * Uses physical stick-slip wooden hinge modeling + brass latch acoustics,
 * and automatically uses res/raw/door_open if a real recorded audio file is provided.
 */
class GalxShelfSoundEngine(private val context: Context? = null) {
    private val sampleRate = 22050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Volatile
    var enabled: Boolean = true

    private val doorOpenPcm: ShortArray by lazy { synthRealisticWoodenDoor() }
    private val bookPullPcm: ShortArray by lazy { synthBookPull() }
    private val envelopeRevealPcm: ShortArray by lazy { synthEnvelopeReveal() }
    private val waxSealPcm: ShortArray by lazy { synthWaxSeal() }
    private val compassTickPcm: ShortArray by lazy { synthCompassTick() }

    fun playDoorOpen() {
        if (!enabled) return
        if (tryPlayRawAudio("door_open")) return
        playBuffer(doorOpenPcm)
    }

    fun playBookPull() = playBuffer(bookPullPcm)
    fun playEnvelopeReveal() = playBuffer(envelopeRevealPcm)
    fun playWaxSeal() = playBuffer(waxSealPcm)
    fun playCompassTick() = playBuffer(compassTickPcm)

    fun release() {
        scope.cancel()
    }

    private fun tryPlayRawAudio(rawName: String): Boolean {
        val ctx = context ?: return false
        val resId = ctx.resources.getIdentifier(rawName, "raw", ctx.packageName)
        if (resId == 0) return false
        return try {
            val mp = MediaPlayer.create(ctx, resId) ?: return false
            mp.setOnCompletionListener { player ->
                runCatching { player.release() }
            }
            mp.setOnErrorListener { player, _, _ ->
                runCatching { player.release() }
                true
            }
            mp.start()
            true
        } catch (_: Exception) {
            false
        }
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
                val durationMs = (pcm.size * 1000L) / sampleRate + 70L
                delay(durationMs)
            } catch (_: Exception) {
                // Ignore audio hardware limitations cleanly
            } finally {
                runCatching { track?.stop() }
                runCatching { track?.release() }
            }
        }
    }

    private class BiquadBandpass(freqHz: Double, q: Double, sampleRate: Int) {
        private val b0: Double
        private val b2: Double
        private val a1: Double
        private val a2: Double
        private var x1 = 0.0
        private var x2 = 0.0
        private var y1 = 0.0
        private var y2 = 0.0

        init {
            val w0 = 2.0 * PI * freqHz / sampleRate
            val alpha = sin(w0) / (2.0 * q)
            val a0 = 1.0 + alpha
            b0 = alpha / a0
            b2 = -alpha / a0
            a1 = (-2.0 * cos(w0)) / a0
            a2 = (1.0 - alpha) / a0
        }

        fun process(x: Double): Double {
            val y = b0 * x + b2 * x2 - a1 * y1 - a2 * y2
            x2 = x1
            x1 = x
            y2 = y1
            y1 = y
            return y
        }
    }

    private fun synthRealisticWoodenDoor(): ShortArray {
        val durationSec = 0.78
        val count = (sampleRate * durationSec).toInt()
        val raw = DoubleArray(count)
        val rng = Random(8419)

        val latchHigh = BiquadBandpass(2350.0, 9.0, sampleRate)
        val latchMid = BiquadBandpass(1180.0, 7.0, sampleRate)

        val woodBody1 = BiquadBandpass(295.0, 7.5, sampleRate)
        val woodBody2 = BiquadBandpass(640.0, 10.5, sampleRate)
        val woodBody3 = BiquadBandpass(1290.0, 12.0, sampleRate)
        val woodAir = BiquadBandpass(190.0, 2.2, sampleRate)

        var slipPhase = 0.0
        var slipImpulse = 0.0
        var peak = 0.0001

        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            var sample = 0.0

            val click1 = if (t in 0.005..0.025) exp(-(t - 0.005) * 190.0) * (rng.nextDouble() * 2.0 - 1.0) else 0.0
            val click2 = if (t in 0.042..0.075) exp(-(t - 0.042) * 145.0) * (rng.nextDouble() * 2.0 - 1.0) * 1.25 else 0.0
            val latchExc = click1 + click2
            val latchSound = latchHigh.process(latchExc) * 2.1 + latchMid.process(latchExc) * 1.6
            val latchThump = if (t in 0.042..0.11) {
                sin(2.0 * PI * 135.0 * (t - 0.042)) * exp(-(t - 0.042) * 52.0) * 0.35
            } else 0.0
            sample += latchSound + latchThump

            if (t in 0.085..0.69) {
                val u = (t - 0.085) / (0.69 - 0.085)
                val phraseEnv = (
                    sin(u * PI) *
                    (0.55 + 0.45 * sin(u * PI * 2.6).coerceAtLeast(-0.35))
                ).coerceIn(0.0, 1.0)

                val slipRateHz = 24.0 + 34.0 * sin(u * PI * 1.35) + 9.0 * sin(u * PI * 4.2) + (rng.nextDouble() - 0.5) * 4.5
                slipPhase += (slipRateHz.coerceIn(14.0, 68.0)) / sampleRate
                if (slipPhase >= 1.0) {
                    slipPhase -= 1.0
                    slipImpulse = (0.72 + rng.nextDouble() * 0.45) * phraseEnv
                }
                slipImpulse *= 0.86

                val grit = (rng.nextDouble() * 2.0 - 1.0) * 0.14 * phraseEnv
                val exc = slipImpulse + grit
                val creak =
                    woodBody1.process(exc) * 1.85 +
                    woodBody2.process(exc) * 2.35 +
                    woodBody3.process(exc) * 1.45

                val airNoise = (rng.nextDouble() * 2.0 - 1.0) * sin(u * PI) * 0.42
                val air = woodAir.process(airNoise) * 1.2

                sample += creak * 0.72 + air * 0.45
            }

            if (t >= 0.635) {
                val dt = t - 0.635
                val settleEnv = exp(-dt * 26.0)
                val thud = sin(2.0 * PI * (74.0 * exp(-dt * 6.0) + 42.0) * dt) * settleEnv * 0.48
                sample += thud
            }

            raw[i] = sample
            peak = max(peak, abs(sample))
        }

        val norm = 0.84 / peak
        val out = ShortArray(count)
        for (i in 0 until count) {
            val v = (raw[i] * norm).coerceIn(-1.0, 1.0)
            out[i] = (v * 32767.0).toInt().toShort()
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
