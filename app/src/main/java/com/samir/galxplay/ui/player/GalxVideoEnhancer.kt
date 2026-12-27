package com.samir.galxplay.ui.player

import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.view.TextureView
import android.view.View
import androidx.annotation.OptIn
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.PlayerView

enum class VideoEnhancePreset(
    val shortLabel: String,
    val title: String,
    val description: String
) {
    OFF("Original", "Original (SurfaceView)", "Native decoding · best battery & true HDR"),
    CINEMA("Cinema", "Cinema Contrast", "Subtle contrast lift & deeper blacks"),
    VIVID("Vivid", "Vivid Color", "Richer saturation & punchier highlights"),
    NIGHT("Night", "Night Boost", "Brightens dark scenes for low-light rooms"),
    WARM("Warm", "Warm Eye-Care", "Gentle warm cinema tint · less blue glare");

    companion object {
        fun fromName(raw: String?): VideoEnhancePreset {
            val clean = raw?.trim().orEmpty()
            return entries.firstOrNull { it.name.equals(clean, ignoreCase = true) } ?: OFF
        }
    }
}

object GalxVideoEnhancer {

    internal fun buildColorMatrixValues(preset: VideoEnhancePreset): FloatArray {
        val m = identityMatrix()
        when (preset) {
            VideoEnhancePreset.OFF -> return m
            VideoEnhancePreset.CINEMA -> {
                multiplyInPlace(m, saturationMatrix(1.10f))
                multiplyInPlace(m, contrastBrightnessMatrix(contrast = 1.09f, brightness = -6f))
            }
            VideoEnhancePreset.VIVID -> {
                multiplyInPlace(m, saturationMatrix(1.26f))
                multiplyInPlace(m, contrastBrightnessMatrix(contrast = 1.07f, brightness = 4f))
            }
            VideoEnhancePreset.NIGHT -> {
                multiplyInPlace(m, saturationMatrix(1.06f))
                multiplyInPlace(m, contrastBrightnessMatrix(contrast = 1.12f, brightness = 16f))
            }
            VideoEnhancePreset.WARM -> {
                multiplyInPlace(m, saturationMatrix(1.05f))
                multiplyInPlace(m, rgbScaleMatrix(r = 1.06f, g = 1.01f, b = 0.90f))
                multiplyInPlace(m, contrastBrightnessMatrix(contrast = 1.03f, brightness = 0f))
            }
        }
        return m
    }

    @OptIn(UnstableApi::class)
    fun apply(playerView: PlayerView?, preset: VideoEnhancePreset) {
        runCatching {
            val tv = playerView?.videoSurfaceView as? TextureView ?: return
            if (preset == VideoEnhancePreset.OFF) {
                tv.setLayerType(View.LAYER_TYPE_NONE, null)
            } else {
                val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
                    colorFilter = ColorMatrixColorFilter(ColorMatrix(buildColorMatrixValues(preset)))
                }
                tv.setLayerType(View.LAYER_TYPE_HARDWARE, paint)
            }
            tv.invalidate()
        }
    }

    private fun identityMatrix(): FloatArray = floatArrayOf(
        1f, 0f, 0f, 0f, 0f,
        0f, 1f, 0f, 0f, 0f,
        0f, 0f, 1f, 0f, 0f,
        0f, 0f, 0f, 1f, 0f
    )

    private fun contrastBrightnessMatrix(contrast: Float, brightness: Float): FloatArray {
        val t = (1f - contrast) * 128f + brightness
        return floatArrayOf(
            contrast, 0f, 0f, 0f, t,
            0f, contrast, 0f, 0f, t,
            0f, 0f, contrast, 0f, t,
            0f, 0f, 0f, 1f, 0f
        )
    }

    private fun rgbScaleMatrix(r: Float, g: Float, b: Float): FloatArray = floatArrayOf(
        r, 0f, 0f, 0f, 0f,
        0f, g, 0f, 0f, 0f,
        0f, 0f, b, 0f, 0f,
        0f, 0f, 0f, 1f, 0f
    )

    private fun saturationMatrix(sat: Float): FloatArray {
        val inv = 1f - sat
        val r = 0.213f * inv
        val g = 0.715f * inv
        val b = 0.072f * inv
        return floatArrayOf(
            r + sat, g, b, 0f, 0f,
            r, g + sat, b, 0f, 0f,
            r, g, b + sat, 0f, 0f,
            0f, 0f, 0f, 1f, 0f
        )
    }

    private fun multiplyInPlace(dst: FloatArray, src: FloatArray) {
        val out = FloatArray(20)
        for (row in 0 until 4) {
            val rOff = row * 5
            for (col in 0 until 4) {
                out[rOff + col] =
                    src[rOff + 0] * dst[0 + col] +
                    src[rOff + 1] * dst[5 + col] +
                    src[rOff + 2] * dst[10 + col] +
                    src[rOff + 3] * dst[15 + col]
            }
            out[rOff + 4] =
                src[rOff + 0] * dst[4] +
                src[rOff + 1] * dst[9] +
                src[rOff + 2] * dst[14] +
                src[rOff + 3] * dst[19] +
                src[rOff + 4]
        }
        out.copyInto(dst)
    }
}
