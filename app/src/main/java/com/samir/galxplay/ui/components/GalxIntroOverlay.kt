package com.samir.galxplay.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.samir.galxplay.ui.theme.BodyFontFamily
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class IntroStar(
    val x: Float,
    val y: Float,
    val radius: Float,
    val phase: Float,
    val speed: Float,
    val tintCyan: Boolean
)

/**
 * 2.3-second zero-overhead Compose Canvas cinematic opening experience modeled directly on
 * GalxPlay's exact launcher icon geometry (deep space nebula, two-tone Play prism, electric
 * cyan light sweep, 4-point star flare, and modern GALXPLAY brand reveal).
 */
@Composable
fun GalxIntroOverlay(
    hapticsEnabled: Boolean,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val progress = remember { Animatable(0f) }
    var skipped by remember { mutableStateOf(false) }
    var hapticFired by remember { mutableStateOf(false) }

    val stars = remember {
        List(44) { i ->
            val seed1 = ((i * 73 + 19) % 100) / 100f
            val seed2 = ((i * 41 + 37) % 100) / 100f
            val radius = 0.9f + ((i * 17) % 16) / 10f
            val phase = (i * 0.61f) % (2f * PI.toFloat())
            val speed = 0.6f + ((i * 13) % 10) / 10f
            IntroStar(
                x = seed1,
                y = seed2,
                radius = radius,
                phase = phase,
                speed = speed,
                tintCyan = i % 3 == 0
            )
        }
    }

    LaunchedEffect(skipped) {
        if (skipped) {
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 220, easing = LinearEasing)
            )
            onFinished()
        } else {
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 2300, easing = LinearEasing)
            )
            onFinished()
        }
    }

    val p = progress.value

    // Subtle haptic signature right as the electric cyan sweep hits the 4-point star
    LaunchedEffect(p >= 0.62f) {
        if (p >= 0.62f && !hapticFired && !skipped && hapticsEnabled) {
            hapticFired = true
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    // Smooth sub-timelines (0f..1f)
    val nebulaAlpha = easeOutCubic(interval(p, 0.00f, 0.30f))
    val energyGather = interval(p, 0.10f, 0.48f)
    val logoAppear = easeOutCubic(interval(p, 0.22f, 0.52f))
    val cyanSweep = easeInOutCubic(interval(p, 0.45f, 0.72f))
    val starFlare = interval(p, 0.58f, 0.84f)
    val textReveal = easeOutCubic(interval(p, 0.58f, 0.80f))
    val exitProgress = easeInOutCubic(interval(p, 0.84f, 1.00f))

    val overallAlpha = (1f - exitProgress).coerceIn(0f, 1f)
    val logoScale = (0.72f + 0.28f * logoAppear) * (1f + 0.12f * exitProgress)

    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer { alpha = overallAlpha }
            .background(Color(0xFF04050B))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { skipped = true }
            ),
        contentAlignment = Alignment.Center
    ) {
        // 1. Deep Space Background, Nebula, Twinkling Stars & Cosmic Energy Wave
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width * 0.5f
            val cy = size.height * 0.46f
            val maxDim = maxOf(size.width, size.height)

            // Deep purple cosmic nebula bloom
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF4C1D95).copy(alpha = 0.38f * nebulaAlpha),
                        Color(0xFF2E1065).copy(alpha = 0.24f * nebulaAlpha),
                        Color.Transparent
                    ),
                    center = Offset(cx, cy),
                    radius = maxDim * (0.42f + 0.18f * nebulaAlpha)
                ),
                radius = maxDim * 0.65f,
                center = Offset(cx, cy)
            )

            // Secondary cyan atmospheric nebula mist
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF0891B2).copy(alpha = 0.18f * nebulaAlpha),
                        Color(0xFF083344).copy(alpha = 0.12f * nebulaAlpha),
                        Color.Transparent
                    ),
                    center = Offset(cx + size.width * 0.16f, cy + size.height * 0.12f),
                    radius = maxDim * 0.38f
                ),
                radius = maxDim * 0.42f,
                center = Offset(cx + size.width * 0.16f, cy + size.height * 0.12f)
            )

            // Drifting twinkling stars
            stars.forEach { star ->
                val drift = p * 0.03f * star.speed
                val sx = (star.x + drift * (if (star.x > 0.5f) 1f else -1f)).coerceIn(0f, 1f) * size.width
                val sy = (star.y + drift * (if (star.y > 0.5f) 1f else -1f)).coerceIn(0f, 1f) * size.height
                val twinkle = 0.35f + 0.65f * ((sin(p * 11f * star.speed + star.phase) + 1f) * 0.5f)
                val starAlpha = (twinkle * nebulaAlpha * 0.85f).coerceIn(0f, 1f)
                val col = if (star.tintCyan) Color(0xFF67E8F9) else Color(0xFFF4F6FF)
                drawCircle(
                    color = col.copy(alpha = starAlpha),
                    radius = star.radius.dp.toPx() * 0.55f,
                    center = Offset(sx, sy)
                )
            }

            // Gathering cosmic particles converging to center before logo appears
            if (energyGather in 0.01f..0.99f) {
                val gatherFade = sin(energyGather * PI.toFloat()).coerceIn(0f, 1f)
                for (i in 0 until 12) {
                    val angle = (i / 12f) * 2f * PI.toFloat() + p * 1.4f
                    val dist = (1f - easeOutCubic(energyGather)) * size.minDimension * 0.36f
                    val px = cx + cos(angle) * dist
                    val py = cy + sin(angle) * dist
                    val particleColor = if (i % 2 == 0) Color(0xFF22D3EE) else Color(0xFFA78BFA)
                    drawCircle(
                        color = particleColor.copy(alpha = 0.55f * gatherFade),
                        radius = (2.2f * (1f - energyGather * 0.4f)).dp.toPx(),
                        center = Offset(px, py)
                    )
                }
            }

            // Soft expanding shockwave ring on exit ("Enter the Universe")
            if (exitProgress > 0.01f) {
                val ringRadius = size.minDimension * (0.14f + 0.78f * exitProgress)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color(0xFF22D3EE).copy(alpha = 0.22f * (1f - exitProgress)),
                            Color(0xFF8B5CF6).copy(alpha = 0.16f * (1f - exitProgress)),
                            Color.Transparent
                        ),
                        center = Offset(cx, cy),
                        radius = ringRadius
                    ),
                    radius = ringRadius,
                    center = Offset(cx, cy)
                )
            }
        }

        // 2. Hero GalxPlay Emblem + Brand Reveal
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(136.dp)
                    .graphicsLayer {
                        scaleX = logoScale
                        scaleY = logoScale
                        alpha = logoAppear
                    },
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height
                    val u = w / 108f // Exact 108x108 icon viewport scale

                    // Ambient cosmic purple + cyan aura behind the original icon
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFF8B5CF6).copy(alpha = 0.42f * logoAppear),
                                Color(0xFF22D3EE).copy(alpha = 0.18f * (0.4f + cyanSweep * 0.6f)),
                                Color.Transparent
                            ),
                            center = Offset(w * 0.5f, h * 0.5f),
                            radius = w * 0.72f
                        ),
                        radius = w * 0.72f,
                        center = Offset(w * 0.5f, h * 0.5f)
                    )

                    // Rounded squircle container matching GalxPlay's original app icon
                    val iconInset = 10f * u
                    val iconSize = w - iconInset * 2f
                    val corner = 24f * u
                    val iconClipPath = Path().apply {
                        addRoundRect(
                            RoundRect(
                                rect = Rect(
                                    offset = Offset(iconInset, iconInset),
                                    size = Size(iconSize, iconSize)
                                ),
                                cornerRadius = CornerRadius(corner, corner)
                            )
                        )
                    }

                    clipPath(iconClipPath) {
                        // Base dark space fill (#06070D)
                        drawRect(
                            color = Color(0xFF06070D),
                            topLeft = Offset(iconInset, iconInset),
                            size = Size(iconSize, iconSize)
                        )

                        // Original top purple galaxy curve (#2E1065 @ 0.70)
                        val topNebula = Path().apply {
                            moveTo(0f, 0f)
                            lineTo(108f * u, 0f)
                            lineTo(108f * u, 64f * u)
                            quadraticTo(54f * u, 90f * u, 0f, 48f * u)
                            close()
                        }
                        drawPath(topNebula, color = Color(0xFF2E1065).copy(alpha = 0.78f))

                        // Original bottom cosmic teal horizon (#083344 @ 0.65)
                        val bottomHorizon = Path().apply {
                            moveTo(0f, 70f * u)
                            quadraticTo(60f * u, 55f * u, 108f * u, 82f * u)
                            lineTo(108f * u, 108f * u)
                            lineTo(0f, 108f * u)
                            close()
                        }
                        drawPath(bottomHorizon, color = Color(0xFF083344).copy(alpha = 0.72f))

                        // Iconic GalxPlay Play Triangle (exact 43,34 -> 73,54 -> 43,74)
                        val playTriangle = Path().apply {
                            moveTo(43f * u, 34f * u)
                            lineTo(73f * u, 54f * u)
                            lineTo(43f * u, 74f * u)
                            close()
                        }
                        drawPath(playTriangle, color = Color(0xFF22D3EE))

                        // Iconic diagonal Violet Facet (exact 43,34 -> 58,44 -> 43,74)
                        val violetFacet = Path().apply {
                            moveTo(43f * u, 34f * u)
                            lineTo(58f * u, 44f * u)
                            lineTo(43f * u, 74f * u)
                            close()
                        }
                        drawPath(violetFacet, color = Color(0xFF8B5CF6).copy(alpha = 0.58f))

                        // Signature Effect: Electric Cyan Light Sweep across the Play Triangle
                        if (cyanSweep in 0.01f..0.99f) {
                            val sweepIntensity = sin(cyanSweep * PI.toFloat()).coerceIn(0f, 1f)
                            clipPath(playTriangle) {
                                val sweepX = (22f + 68f * cyanSweep) * u
                                val sweepWidth = 22f * u
                                drawRect(
                                    brush = Brush.linearGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            Color(0xFF67E8F9).copy(alpha = 0.85f * sweepIntensity),
                                            Color.White.copy(alpha = 0.92f * sweepIntensity),
                                            Color(0xFF22D3EE).copy(alpha = 0.75f * sweepIntensity),
                                            Color.Transparent
                                        ),
                                        start = Offset(sweepX - sweepWidth, 28f * u),
                                        end = Offset(sweepX + sweepWidth, 78f * u)
                                    ),
                                    topLeft = Offset(38f * u, 30f * u),
                                    size = Size(40f * u, 48f * u)
                                )
                            }
                            // Crisp illuminated cyan triangle rim during sweep
                            drawPath(
                                path = playTriangle,
                                color = Color(0xFF67E8F9).copy(alpha = 0.85f * sweepIntensity),
                                style = Stroke(
                                    width = 2.0f * u,
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round
                                )
                            )
                        }

                        // Original 4-Point Cosmic Star at (78, 34) with signature flare
                        val flarePulse = if (starFlare in 0.01f..0.99f) {
                            sin(starFlare * PI.toFloat()).coerceIn(0f, 1f)
                        } else {
                            0f
                        }
                        val starCx = 78f * u
                        val starCy = 34f * u
                        val starScale = 1f + 0.38f * flarePulse

                        if (flarePulse > 0.02f) {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        Color(0xFF67E8F9).copy(alpha = 0.85f * flarePulse),
                                        Color(0xFF22D3EE).copy(alpha = 0.28f * flarePulse),
                                        Color.Transparent
                                    ),
                                    center = Offset(starCx, starCy),
                                    radius = 16f * u * starScale
                                ),
                                radius = 16f * u * starScale,
                                center = Offset(starCx, starCy)
                            )
                        }

                        val outerR = 6.2f * u * starScale
                        val innerR = 2.1f * u * starScale
                        val starPath = Path().apply {
                            moveTo(starCx, starCy - outerR)
                            lineTo(starCx + innerR, starCy - innerR)
                            lineTo(starCx + outerR, starCy)
                            lineTo(starCx + innerR, starCy + innerR)
                            lineTo(starCx, starCy + outerR)
                            lineTo(starCx - innerR, starCy + innerR)
                            lineTo(starCx - outerR, starCy)
                            lineTo(starCx - innerR, starCy - innerR)
                            close()
                        }
                        drawPath(starPath, color = Color(0xFFF4F6FF))
                    }

                    // Subtle liquid-glass rim border around the squircle icon
                    drawPath(
                        path = iconClipPath,
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF67E8F9).copy(alpha = 0.45f * logoAppear),
                                Color(0xFF8B5CF6).copy(alpha = 0.32f * logoAppear),
                                Color.White.copy(alpha = 0.14f * logoAppear)
                            )
                        ),
                        style = Stroke(width = 1.2.dp.toPx())
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // 3. Brand Reveal: GALXPLAY in modern spaced typography
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.graphicsLayer {
                    alpha = textReveal
                    translationY = (1f - textReveal) * 14.dp.toPx()
                }
            ) {
                Text(
                    text = "GALXPLAY",
                    fontFamily = BodyFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 26.sp,
                    letterSpacing = (9.5f - 3.0f * textReveal).sp,
                    color = Color(0xFFF4F6FF)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .width((46f + 34f * textReveal).dp)
                        .height(2.dp)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color(0xFF8B5CF6),
                                    Color(0xFF22D3EE),
                                    Color.Transparent
                                )
                            )
                        )
                )
            }
        }
    }
}

private fun interval(t: Float, start: Float, end: Float): Float {
    if (end <= start) return 1f
    return ((t - start) / (end - start)).coerceIn(0f, 1f)
}

private fun easeOutCubic(x: Float): Float {
    val inv = 1f - x.coerceIn(0f, 1f)
    return 1f - inv * inv * inv
}

private fun easeInOutCubic(x: Float): Float {
    val t = x.coerceIn(0f, 1f)
    return if (t < 0.5f) 4f * t * t * t else 1f - (-2f * t + 2f).let { it * it * it } / 2f
}
