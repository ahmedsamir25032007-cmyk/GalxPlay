package com.samir.galxplay.ui.components

import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import android.graphics.drawable.BitmapDrawable
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import coil.imageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import com.samir.galxplay.engine.OkHttpGalxFetcher
import com.samir.galxplay.ui.theme.GalxColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap

private object PosterGlowCache {
    private val cache = ConcurrentHashMap<String, Color>()

    fun get(url: String): Color? = cache[url]

    fun put(url: String, color: Color) {
        if (cache.size > 160) {
            cache.clear()
        }
        cache[url] = color
    }
}

/**
 * Extracts a rich, dark-UI-safe dominant accent color from a movie/series poster
 * using Coil's existing cache (downsampled to 48x48 so memory & CPU cost is negligible).
 */
@Composable
fun rememberAdaptivePosterGlow(
    posterUrl: String,
    fallback: Color = GalxColors.CosmicViolet
): State<Color> {
    val context = LocalContext.current
    val cleanUrl = posterUrl.trim()
    var targetColor by remember(cleanUrl) {
        mutableStateOf(PosterGlowCache.get(cleanUrl) ?: fallback)
    }

    LaunchedEffect(cleanUrl) {
        if (!cleanUrl.startsWith("http")) {
            targetColor = fallback
            return@LaunchedEffect
        }
        PosterGlowCache.get(cleanUrl)?.let { cached ->
            targetColor = cached
            return@LaunchedEffect
        }

        val extracted = withContext(Dispatchers.IO) {
            runCatching {
                val request = ImageRequest.Builder(context)
                    .data(cleanUrl)
                    .size(48)
                    .allowHardware(false)
                    .addHeader("User-Agent", OkHttpGalxFetcher.DEFAULT_USER_AGENT)
                    .build()
                val result = context.imageLoader.execute(request) as? SuccessResult
                    ?: return@runCatching null
                val bmp = (result.drawable as? BitmapDrawable)?.bitmap
                    ?: return@runCatching null
                extractRichDominantColor(bmp)
            }.getOrNull()
        }

        if (extracted != null) {
            PosterGlowCache.put(cleanUrl, extracted)
            targetColor = extracted
        }
    }

    return animateColorAsState(
        targetValue = targetColor,
        animationSpec = tween(durationMillis = 650),
        label = "adaptivePosterGlow"
    )
}

private fun extractRichDominantColor(bitmap: Bitmap): Color? {
    val w = bitmap.width
    val h = bitmap.height
    if (w <= 0 || h <= 0) return null

    // 12 hue buckets (30 degrees each) to find the most vibrant theme color
    val bucketWeight = FloatArray(12)
    val bucketR = FloatArray(12)
    val bucketG = FloatArray(12)
    val bucketB = FloatArray(12)
    val hsv = FloatArray(3)

    val stepX = (w / 24).coerceAtLeast(1)
    val stepY = (h / 24).coerceAtLeast(1)

    var y = 0
    while (y < h) {
        var x = 0
        while (x < w) {
            val px = bitmap.getPixel(x, y)
            if (AndroidColor.alpha(px) >= 180) {
                AndroidColor.colorToHSV(px, hsv)
                val sat = hsv[1]
                val valB = hsv[2]
                // Skip dark shadows, grey fog, and blown-out white text
                if (sat >= 0.24f && valB in 0.18f..0.94f) {
                    val bucket = ((hsv[0] / 30f).toInt()).coerceIn(0, 11)
                    val weight = sat * (0.35f + 0.65f * valB)
                    bucketWeight[bucket] += weight
                    bucketR[bucket] += AndroidColor.red(px) * weight
                    bucketG[bucket] += AndroidColor.green(px) * weight
                    bucketB[bucket] += AndroidColor.blue(px) * weight
                }
            }
            x += stepX
        }
        y += stepY
    }

    var bestIdx = -1
    var bestWeight = 0f
    for (i in 0 until 12) {
        if (bucketWeight[i] > bestWeight) {
            bestWeight = bucketWeight[i]
            bestIdx = i
        }
    }
    if (bestIdx < 0 || bestWeight <= 0.01f) return null

    val avgR = (bucketR[bestIdx] / bestWeight).toInt().coerceIn(0, 255)
    val avgG = (bucketG[bestIdx] / bestWeight).toInt().coerceIn(0, 255)
    val avgB = (bucketB[bestIdx] / bestWeight).toInt().coerceIn(0, 255)

    AndroidColor.colorToHSV(AndroidColor.rgb(avgR, avgG, avgB), hsv)
    // Keep accent lush and vivid against dark cosmic backgrounds
    hsv[1] = hsv[1].coerceIn(0.48f, 0.84f)
    hsv[2] = hsv[2].coerceIn(0.56f, 0.88f)
    return Color(AndroidColor.HSVToColor(hsv))
}
