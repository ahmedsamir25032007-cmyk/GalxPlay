package com.samir.galxplay.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.samir.galxplay.data.ApkUpdateState
import com.samir.galxplay.data.InAppApkUpdater
import com.samir.galxplay.ui.theme.BodyFontFamily
import com.samir.galxplay.ui.theme.GalxColors
import com.samir.galxplay.ui.theme.PixelFontFamily
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun CosmicRocketProgressBar(
    progress: Float,
    downloadedBytes: Long,
    totalBytes: Long,
    versionLabel: String,
    modifier: Modifier = Modifier
) {
    val isIndeterminate = progress < 0f
    val clampedTarget = if (isIndeterminate) 0.5f else progress.coerceIn(0f, 1f)
    val smoothProgress by animateFloatAsState(
        targetValue = clampedTarget,
        animationSpec = tween(durationMillis = 220, easing = LinearEasing),
        label = "cosmicProgress"
    )

    val infinite = rememberInfiniteTransition(label = "cosmicRocketLoop")
    val wavePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wavePhase"
    )
    val indeterminatePos by infinite.animateFloat(
        initialValue = 0.08f,
        targetValue = 0.92f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "indeterminateRocket"
    )
    val flamePulse by infinite.animateFloat(
        initialValue = 0.72f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 220, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "flamePulse"
    )

    val displayProgress = if (isIndeterminate) indeterminatePos else smoothProgress
    val percentText = if (isIndeterminate) "..." else "${(smoothProgress * 100f).toInt().coerceIn(0, 100)}%"
    val transferText = if (totalBytes > 0L) {
        "${InAppApkUpdater.formatTransferSize(downloadedBytes)} / ${InAppApkUpdater.formatTransferSize(totalBytes)}"
    } else {
        InAppApkUpdater.formatTransferSize(downloadedBytes)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.045f))
            .border(1.dp, GalxColors.NebulaCyan.copy(alpha = 0.34f), RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Downloading $versionLabel",
                fontFamily = BodyFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.5.sp,
                color = GalxColors.StarlightText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = percentText,
                fontFamily = PixelFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = GalxColors.NebulaCyan
            )
        }

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
        ) {
            val padX = 16.dp.toPx()
            val trackStart = padX
            val trackEnd = (size.width - padX).coerceAtLeast(trackStart + 1f)
            val trackLen = trackEnd - trackStart
            val centerY = size.height / 2f
            val waveAmp = 5.dp.toPx()
            val waveFreq = 0.036f

            fun waveY(x: Float): Float {
                return centerY + sin((x * waveFreq - wavePhase).toDouble()).toFloat() * waveAmp
            }

            // 1. Subtle background star dots
            for (i in 0..7) {
                val sx = trackStart + trackLen * ((i + 0.5f) / 8f)
                val sy = if (i % 2 == 0) centerY - 12.dp.toPx() else centerY + 12.dp.toPx()
                val twinkle = 0.16f + 0.22f * ((sin((wavePhase + i * 1.1f).toDouble()).toFloat() + 1f) * 0.5f)
                drawCircle(
                    color = Color.White.copy(alpha = twinkle),
                    radius = (1.3f + (i % 2) * 0.6f).dp.toPx(),
                    center = Offset(sx, sy)
                )
            }

            // 2. Unfilled base track
            drawLine(
                color = Color.White.copy(alpha = 0.12f),
                start = Offset(trackStart, centerY),
                end = Offset(trackEnd, centerY),
                strokeWidth = 3.5.dp.toPx(),
                cap = StrokeCap.Round
            )

            // 3. Glowing cosmic wave trail up to rocket tip
            val tipX = trackStart + trackLen * displayProgress.coerceIn(0.02f, 1f)
            val trailPath = Path()
            val steps = 42
            val activeLen = (tipX - trackStart).coerceAtLeast(1f)
            for (i in 0..steps) {
                val frac = i.toFloat() / steps.toFloat()
                val x = trackStart + activeLen * frac
                val y = waveY(x)
                if (i == 0) trailPath.moveTo(x, y) else trailPath.lineTo(x, y)
            }

            val trailBrush = Brush.horizontalGradient(
                colors = listOf(
                    GalxColors.CosmicViolet,
                    GalxColors.NebulaCyan,
                    Color(0xFFE0F2FE)
                ),
                startX = trackStart,
                endX = tipX.coerceAtLeast(trackStart + 1f)
            )
            // Outer soft glow
            drawPath(
                path = trailPath,
                brush = trailBrush,
                style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                alpha = 0.24f
            )
            // Crisp neon core wave
            drawPath(
                path = trailPath,
                brush = trailBrush,
                style = Stroke(width = 3.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            // 4. Drifting stardust particles behind the rocket
            for (p in 1..6) {
                val backDist = p * 7.5.dp.toPx()
                val px = tipX - backDist
                if (px > trackStart) {
                    val scatterY = sin((wavePhase * 1.6f + p * 1.9f).toDouble()).toFloat() * 5.5.dp.toPx()
                    val py = waveY(px) + scatterY
                    val pAlpha = (1f - p / 7f).coerceIn(0.15f, 0.9f)
                    val pColor = if (p % 2 == 0) Color(0xFFFDE68A) else GalxColors.NebulaCyan
                    drawCircle(
                        color = pColor.copy(alpha = pAlpha),
                        radius = ((2.6f - p * 0.28f).coerceAtLeast(1f)).dp.toPx(),
                        center = Offset(px, py)
                    )
                }
            }

            // 5. Cosmic Rocket oriented along the wave tangent
            val tipY = waveY(tipX)
            val dy = waveY(tipX + 2f) - waveY(tipX - 2f)
            val angleDeg = (atan2(dy.toDouble(), 4.0) * 180.0 / PI).toFloat().coerceIn(-22f, 22f)

            rotate(degrees = angleDeg, pivot = Offset(tipX, tipY)) {
                val rLen = 11.dp.toPx()
                val rHalfH = 4.6.dp.toPx()

                // Plasma thruster flame
                val flameLen = (7.5f * flamePulse).dp.toPx()
                val flamePath = Path().apply {
                    moveTo(tipX - rLen * 0.55f, tipY - rHalfH * 0.58f)
                    lineTo(tipX - rLen * 0.55f - flameLen, tipY)
                    lineTo(tipX - rLen * 0.55f, tipY + rHalfH * 0.58f)
                    close()
                }
                drawPath(
                    path = flamePath,
                    brush = Brush.horizontalGradient(
                        colors = listOf(Color(0xFFF59E0B), Color(0xFF38BDF8)),
                        startX = tipX - rLen * 0.55f - flameLen,
                        endX = tipX - rLen * 0.55f
                    )
                )

                // Top & bottom violet fins
                val topFin = Path().apply {
                    moveTo(tipX - rLen * 0.25f, tipY - rHalfH * 0.65f)
                    lineTo(tipX - rLen * 0.72f, tipY - rHalfH * 1.45f)
                    lineTo(tipX - rLen * 0.58f, tipY - rHalfH * 0.45f)
                    close()
                }
                val bottomFin = Path().apply {
                    moveTo(tipX - rLen * 0.25f, tipY + rHalfH * 0.65f)
                    lineTo(tipX - rLen * 0.72f, tipY + rHalfH * 1.45f)
                    lineTo(tipX - rLen * 0.58f, tipY + rHalfH * 0.45f)
                    close()
                }
                drawPath(path = topFin, color = GalxColors.CosmicViolet)
                drawPath(path = bottomFin, color = GalxColors.CosmicViolet)

                // Sleek rocket fuselage
                val bodyPath = Path().apply {
                    moveTo(tipX + rLen * 0.75f, tipY)
                    lineTo(tipX + rLen * 0.12f, tipY - rHalfH)
                    lineTo(tipX - rLen * 0.58f, tipY - rHalfH * 0.75f)
                    lineTo(tipX - rLen * 0.58f, tipY + rHalfH * 0.75f)
                    lineTo(tipX + rLen * 0.12f, tipY + rHalfH)
                    close()
                }
                drawPath(path = bodyPath, color = Color(0xFFF8FAFC))

                // Glowing cyan cockpit window
                drawCircle(
                    color = GalxColors.NebulaCyan,
                    radius = 2.1.dp.toPx(),
                    center = Offset(tipX + rLen * 0.08f, tipY)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = transferText,
                fontFamily = PixelFontFamily,
                fontSize = 10.sp,
                color = GalxColors.MutedStarText
            )
            Text(
                text = "In-App Updater",
                fontFamily = BodyFontFamily,
                fontSize = 11.sp,
                color = GalxColors.NebulaCyan.copy(alpha = 0.85f)
            )
        }
    }
}

@Composable
fun InAppUpdateActionPanel(
    versionLabel: String,
    downloadUrl: String,
    onFallbackBrowser: () -> Unit,
    onLater: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val updaterState by InAppApkUpdater.state.collectAsState()

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        when (val st = updaterState) {
            is ApkUpdateState.Downloading -> {
                CosmicRocketProgressBar(
                    progress = st.progress,
                    downloadedBytes = st.downloadedBytes,
                    totalBytes = st.totalBytes,
                    versionLabel = st.version
                )
                OutlinedButton(
                    onClick = { InAppApkUpdater.cancelDownload(context) },
                    shape = RoundedCornerShape(13.dp),
                    border = BorderStroke(1.dp, Color(0xFFF87171).copy(alpha = 0.42f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = null,
                        tint = Color(0xFFF87171),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Cancel Download",
                        fontFamily = BodyFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.5.sp,
                        color = Color(0xFFF87171)
                    )
                }
            }

            is ApkUpdateState.PermissionRequired -> {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = GalxColors.WarningAmber.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, GalxColors.WarningAmber.copy(alpha = 0.42f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = GalxColors.WarningAmber,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "APK downloaded (${InAppApkUpdater.formatTransferSize(st.sizeBytes)}). Allow \"Install unknown apps\" for GalxPlay, then tap Install Now.",
                            fontFamily = BodyFontFamily,
                            fontSize = 12.sp,
                            lineHeight = 17.sp,
                            color = GalxColors.StarlightText
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { InAppApkUpdater.openUnknownSourcesSettings(context) },
                        shape = RoundedCornerShape(13.dp),
                        border = BorderStroke(1.dp, GalxColors.WarningAmber.copy(alpha = 0.55f)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = null,
                            tint = GalxColors.WarningAmber,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "Allow",
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.5.sp,
                            color = GalxColors.WarningAmber
                        )
                    }
                    Button(
                        onClick = { InAppApkUpdater.installCurrentApk(context) },
                        shape = RoundedCornerShape(13.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GalxColors.SuccessMint,
                            contentColor = Color(0xFF041019)
                        ),
                        modifier = Modifier.weight(1.2f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SystemUpdate,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Install Now",
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp
                        )
                    }
                }
            }

            is ApkUpdateState.ReadyToInstall -> {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = GalxColors.SuccessMint.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, GalxColors.SuccessMint.copy(alpha = 0.40f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = GalxColors.SuccessMint,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Ready to install ${st.version} (${InAppApkUpdater.formatTransferSize(st.sizeBytes)})",
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.5.sp,
                            color = GalxColors.StarlightText
                        )
                    }
                }
                Button(
                    onClick = { InAppApkUpdater.installCurrentApk(context) },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GalxColors.SuccessMint,
                        contentColor = Color(0xFF041019)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SystemUpdate,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Install ${st.version} Now",
                        fontFamily = BodyFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }

            is ApkUpdateState.Failed -> {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFF87171).copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, Color(0xFFF87171).copy(alpha = 0.42f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ErrorOutline,
                            contentDescription = null,
                            tint = Color(0xFFF87171),
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = st.message,
                            fontFamily = BodyFontFamily,
                            fontSize = 12.sp,
                            color = Color(0xFFFECACA)
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onFallbackBrowser,
                        shape = RoundedCornerShape(13.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Public,
                            contentDescription = null,
                            tint = GalxColors.StarlightText,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "Browser",
                            fontFamily = BodyFontFamily,
                            fontSize = 12.5.sp,
                            color = GalxColors.StarlightText
                        )
                    }
                    Button(
                        onClick = {
                            InAppApkUpdater.startDownloadAndInstall(context, versionLabel, downloadUrl)
                        },
                        shape = RoundedCornerShape(13.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GalxColors.NebulaCyan,
                            contentColor = Color(0xFF041019)
                        ),
                        modifier = Modifier.weight(1.2f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "Retry",
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp
                        )
                    }
                }
            }

            is ApkUpdateState.Idle -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (onLater != null) {
                        OutlinedButton(
                            onClick = onLater,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                            modifier = Modifier.weight(0.85f)
                        ) {
                            Text(
                                text = "Later",
                                fontFamily = BodyFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                color = GalxColors.MutedStarText
                            )
                        }
                    }
                    Button(
                        onClick = {
                            InAppApkUpdater.startDownloadAndInstall(context, versionLabel, downloadUrl)
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GalxColors.NebulaCyan,
                            contentColor = Color(0xFF041019)
                        ),
                        modifier = Modifier.weight(1.35f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Download,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Download & Install",
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Or download in browser",
                        fontFamily = BodyFontFamily,
                        fontSize = 11.5.sp,
                        color = GalxColors.MutedStarText.copy(alpha = 0.78f),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onFallbackBrowser)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }
    }
}
