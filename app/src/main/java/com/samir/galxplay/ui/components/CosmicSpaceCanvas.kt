package com.samir.galxplay.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.dp
import com.samir.galxplay.ui.theme.GalxColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

private data class StarSpec(
    val x: Float,
    val y: Float,
    val radiusDp: Float,
    val layer: Int,
    val baseAlpha: Float,
    val twinkleSpeed: Float,
    val phase: Float,
    val color: Color,
    val hasCrossSparkle: Boolean
)

private data class DustPatch(
    val x: Float,
    val y: Float,
    val radiusFrac: Float,
    val color: Color,
    val alpha: Float
)

private val StarColors = listOf(
    Color(0xFFF8FAFC),
    Color(0xFFE0F2FE),
    Color(0xFFBAE6FD),
    Color(0xFFFDE68A),
    Color(0xFFFED7AA),
    Color(0xFFDDD6FE)
)

private fun buildStarfield(): List<StarSpec> {
    val rng = Random(4207)
    val stars = ArrayList<StarSpec>(116)

    // Layer 0: 66 tiny deep background stars
    repeat(66) {
        stars.add(
            StarSpec(
                x = rng.nextFloat(),
                y = rng.nextFloat(),
                radiusDp = 0.55f + rng.nextFloat() * 0.55f,
                layer = 0,
                baseAlpha = 0.28f + rng.nextFloat() * 0.42f,
                twinkleSpeed = 0.7f + rng.nextFloat() * 1.1f,
                phase = rng.nextFloat() * (2f * PI.toFloat()),
                color = StarColors[rng.nextInt(3)],
                hasCrossSparkle = false
            )
        )
    }

    // Layer 1: 36 medium warm-gold & ice-blue stars
    repeat(36) {
        stars.add(
            StarSpec(
                x = rng.nextFloat(),
                y = rng.nextFloat(),
                radiusDp = 1.05f + rng.nextFloat() * 0.65f,
                layer = 1,
                baseAlpha = 0.48f + rng.nextFloat() * 0.38f,
                twinkleSpeed = 1.1f + rng.nextFloat() * 1.3f,
                phase = rng.nextFloat() * (2f * PI.toFloat()),
                color = StarColors[rng.nextInt(StarColors.size)],
                hasCrossSparkle = false
            )
        )
    }

    // Layer 2: 14 bright foreground stars with soft halo
    repeat(14) { idx ->
        stars.add(
            StarSpec(
                x = rng.nextFloat(),
                y = rng.nextFloat(),
                radiusDp = 1.65f + rng.nextFloat() * 0.75f,
                layer = 2,
                baseAlpha = 0.72f + rng.nextFloat() * 0.25f,
                twinkleSpeed = 1.4f + rng.nextFloat() * 1.4f,
                phase = rng.nextFloat() * (2f * PI.toFloat()),
                color = StarColors[rng.nextInt(StarColors.size)],
                hasCrossSparkle = idx < 5
            )
        )
    }

    return stars
}

private val MilkyWayPatches = listOf(
    DustPatch(0.14f, 0.86f, 0.46f, Color(0xFF1E3A8A), 0.14f),
    DustPatch(0.30f, 0.72f, 0.42f, Color(0xFF312E81), 0.15f),
    DustPatch(0.46f, 0.58f, 0.48f, Color(0xFF1D4ED8), 0.13f),
    DustPatch(0.58f, 0.46f, 0.40f, Color(0xFF6D28D9), 0.12f),
    DustPatch(0.72f, 0.32f, 0.44f, Color(0xFF0E7490), 0.14f),
    DustPatch(0.86f, 0.18f, 0.46f, Color(0xFF4C1D95), 0.13f),
    DustPatch(0.22f, 0.20f, 0.55f, Color(0xFF5B21B6), 0.09f),
    DustPatch(0.84f, 0.80f, 0.52f, Color(0xFF0F766E), 0.09f)
)

private val BlackHoleAnchors = listOf(
    Offset(0.76f, 0.24f),
    Offset(0.24f, 0.56f),
    Offset(0.72f, 0.72f)
)

@Composable
fun GalaxyBackground(
    liveEffectsEnabled: Boolean = true,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF03040A))
    ) {
        // Static diagonal Milky Way band cached once per screen size
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val w = size.width
                    val h = size.height
                    val minDim = min(w, h).coerceAtLeast(1f)
                    val brushes = MilkyWayPatches.map { patch ->
                        val center = Offset(w * patch.x, h * patch.y)
                        val rad = minDim * patch.radiusFrac
                        Triple(
                            center,
                            rad,
                            Brush.radialGradient(
                                colors = listOf(
                                    patch.color.copy(alpha = patch.alpha),
                                    Color.Transparent
                                ),
                                center = center,
                                radius = rad
                            )
                        )
                    }
                    onDrawBehind {
                        brushes.forEach { (center, rad, brush) ->
                            drawCircle(brush = brush, radius = rad, center = center)
                        }
                    }
                }
        )

        // Isolated animated starfield + occasional rotating black hole
        SpaceFieldCanvas(liveEffectsEnabled = liveEffectsEnabled)

        content()
    }
}

@Composable
private fun SpaceFieldCanvas(liveEffectsEnabled: Boolean) {
    val stars = remember { buildStarfield() }
    var elapsedSec by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(liveEffectsEnabled) {
        if (!liveEffectsEnabled) return@LaunchedEffect
        var startNanos = -1L
        val baseOffsetSec = elapsedSec
        while (true) {
            withFrameNanos { frameNanos ->
                if (startNanos < 0L) startNanos = frameNanos
                elapsedSec = baseOffsetSec + (frameNanos - startNanos) / 1_000_000_000f
            }
        }
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        val t = if (liveEffectsEnabled) elapsedSec else 0f

        // 1. Draw occasional rotating Black Hole in background space (live mode only)
        if (liveEffectsEnabled) {
            drawOccasionalBlackHole(w = w, h = h, t = t)
        }

        // 2. Draw 3-layer parallax starfield
        stars.forEach { star ->
            val driftX = when (star.layer) {
                0 -> t * 0.0022f
                1 -> t * 0.0050f
                else -> t * 0.0095f
            }
            val driftY = when (star.layer) {
                0 -> t * 0.0014f
                1 -> t * 0.0032f
                else -> t * 0.0060f
            }

            val nx = ((star.x - driftX) % 1f + 1f) % 1f
            val ny = ((star.y + driftY) % 1f + 1f) % 1f
            val px = nx * w
            val py = ny * h

            val twinkle = if (liveEffectsEnabled) {
                0.68f + 0.32f * sin(t * star.twinkleSpeed + star.phase)
            } else {
                0.88f
            }
            val alpha = (star.baseAlpha * twinkle).coerceIn(0.08f, 1f)
            val radPx = star.radiusDp.dp.toPx()

            if (star.layer >= 1) {
                // Soft concentric star halo (zero Brush allocation per frame)
                drawCircle(
                    color = star.color.copy(alpha = alpha * 0.16f),
                    radius = radPx * 3.1f,
                    center = Offset(px, py)
                )
            }

            drawCircle(
                color = star.color.copy(alpha = alpha),
                radius = radPx,
                center = Offset(px, py)
            )

            if (star.hasCrossSparkle) {
                val arm = radPx * 3.6f * twinkle
                val strokeW = 0.75.dp.toPx()
                val sparkleColor = star.color.copy(alpha = alpha * 0.45f)
                drawLine(
                    color = sparkleColor,
                    start = Offset(px - arm, py),
                    end = Offset(px + arm, py),
                    strokeWidth = strokeW,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = sparkleColor,
                    start = Offset(px, py - arm),
                    end = Offset(px, py + arm),
                    strokeWidth = strokeW,
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

private fun DrawScope.drawOccasionalBlackHole(w: Float, h: Float, t: Float) {
    val cycleDuration = 26f
    val localT = t % cycleDuration
    val appearStart = 3.5f
    val fadeInDur = 2.4f
    val holdDur = 7.2f
    val fadeOutDur = 2.4f
    val appearEnd = appearStart + fadeInDur + holdDur + fadeOutDur

    if (localT < appearStart || localT > appearEnd) return

    val phaseT = localT - appearStart
    val rawAlpha = when {
        phaseT < fadeInDur -> phaseT / fadeInDur
        phaseT < fadeInDur + holdDur -> 1f
        else -> 1f - ((phaseT - fadeInDur - holdDur) / fadeOutDur)
    }.coerceIn(0f, 1f)

    // Smoothstep easing for silky appearance & disappearance
    val visibility = rawAlpha * rawAlpha * (3f - 2f * rawAlpha)
    if (visibility <= 0.01f) return

    val cycleIndex = (t / cycleDuration).toInt()
    val anchor = BlackHoleAnchors[cycleIndex % BlackHoleAnchors.size]
    val cx = w * anchor.x
    val cy = h * anchor.y
    val coreRadius = (min(w, h) * 0.068f) * (0.85f + 0.15f * visibility)
    val spinDeg = t * 52f

    // Ambient gravitational lensing aura
    drawCircle(
        color = GalxColors.CosmicViolet.copy(alpha = 0.07f * visibility),
        radius = coreRadius * 3.8f,
        center = Offset(cx, cy)
    )
    drawCircle(
        color = GalxColors.NebulaCyan.copy(alpha = 0.09f * visibility),
        radius = coreRadius * 2.55f,
        center = Offset(cx, cy)
    )

    // Tilted swirling accretion disk
    withTransform({
        translate(left = cx, top = cy)
        rotate(degrees = -22f, pivot = Offset.Zero)
    }) {
        val outerW = coreRadius * 5.2f
        val outerH = coreRadius * 1.55f
        val midW = coreRadius * 4.0f
        val midH = coreRadius * 1.18f

        // Outer violet plasma arcs
        drawArc(
            color = GalxColors.CosmicViolet.copy(alpha = 0.42f * visibility),
            startAngle = spinDeg,
            sweepAngle = 215f,
            useCenter = false,
            topLeft = Offset(-outerW / 2f, -outerH / 2f),
            size = Size(outerW, outerH),
            style = Stroke(width = 4.2.dp.toPx(), cap = StrokeCap.Round)
        )
        drawArc(
            color = GalxColors.NebulaCyan.copy(alpha = 0.50f * visibility),
            startAngle = spinDeg + 185f,
            sweepAngle = 145f,
            useCenter = false,
            topLeft = Offset(-outerW / 2f, -outerH / 2f),
            size = Size(outerW, outerH),
            style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
        )

        // Inner high-velocity amber-cyan photon swirl
        drawArc(
            color = Color(0xFFFDE68A).copy(alpha = 0.52f * visibility),
            startAngle = -spinDeg * 1.45f,
            sweepAngle = 155f,
            useCenter = false,
            topLeft = Offset(-midW / 2f, -midH / 2f),
            size = Size(midW, midH),
            style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
        )
        drawArc(
            color = Color(0xFFE0F2FE).copy(alpha = 0.62f * visibility),
            startAngle = -spinDeg * 1.45f + 175f,
            sweepAngle = 120f,
            useCenter = false,
            topLeft = Offset(-midW / 2f, -midH / 2f),
            size = Size(midW, midH),
            style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
        )

        // Orbiting light particles pulled around the disk
        for (i in 0 until 6) {
            val angleRad = ((spinDeg * (1.1f + i * 0.14f) + i * 60f) * PI / 180.0).toFloat()
            val orbitScale = 0.44f + (i % 3) * 0.08f
            val px = cos(angleRad) * (outerW * orbitScale)
            val py = sin(angleRad) * (outerH * orbitScale)
            val pColor = if (i % 2 == 0) GalxColors.NebulaCyan else Color(0xFFFDE68A)
            drawCircle(
                color = pColor.copy(alpha = 0.72f * visibility),
                radius = (1.1f + (i % 2) * 0.6f).dp.toPx(),
                center = Offset(px, py)
            )
        }
    }

    // Event horizon black core + glowing photon ring
    drawCircle(
        color = Color(0xFF010205).copy(alpha = 0.96f * visibility),
        radius = coreRadius,
        center = Offset(cx, cy)
    )
    drawCircle(
        color = Color(0xFFE0F2FE).copy(alpha = 0.68f * visibility),
        radius = coreRadius * 1.04f,
        center = Offset(cx, cy),
        style = Stroke(width = 1.6.dp.toPx())
    )
    drawCircle(
        color = GalxColors.NebulaCyan.copy(alpha = 0.36f * visibility),
        radius = coreRadius * 1.24f,
        center = Offset(cx, cy),
        style = Stroke(width = 2.8.dp.toPx())
    )
}
