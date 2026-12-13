package com.samir.galxplay.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.samir.galxplay.domain.model.MediaItem
import com.samir.galxplay.domain.model.MediaType
import com.samir.galxplay.ui.theme.BodyFontFamily
import com.samir.galxplay.ui.theme.GalxColors
import com.samir.galxplay.ui.theme.PixelFontFamily
import kotlinx.coroutines.launch
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.sin

enum class GalxTab(val label: String, val icon: ImageVector) {
    HOME("HOME", Icons.Rounded.Home),
    SEARCH("SEARCH", Icons.Rounded.Search),
    OFFLINE("OFFLINE", Icons.Rounded.Download),
    SAVED("SAVED", Icons.Rounded.Bookmark),
    ME("ME", Icons.Rounded.Person)
}

private val stardustPoints = listOf(
    Triple(0.08f, 0.06f, 1.4f),
    Triple(0.24f, 0.14f, 1.1f),
    Triple(0.79f, 0.09f, 1.6f),
    Triple(0.91f, 0.21f, 1.0f),
    Triple(0.55f, 0.18f, 1.2f),
    Triple(0.14f, 0.36f, 1.0f),
    Triple(0.86f, 0.44f, 1.5f),
    Triple(0.42f, 0.52f, 1.1f),
    Triple(0.68f, 0.63f, 1.3f),
    Triple(0.19f, 0.74f, 1.5f),
    Triple(0.83f, 0.81f, 1.2f),
    Triple(0.48f, 0.89f, 1.0f),
    Triple(0.93f, 0.68f, 1.1f),
    Triple(0.06f, 0.58f, 1.2f)
)

/**
 * Water-surface liquid press physics + concentric caustic wave ripple.
 * Works natively on Android 10+ (API 29+) without scroll conflicts.
 */
fun Modifier.liquidTouch(
    shape: Shape = RoundedCornerShape(18.dp),
    accent: Color = GalxColors.NebulaCyan,
    pressScale: Float = 0.955f,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scope = rememberCoroutineScope()

    var touchOrigin by remember { mutableStateOf(Offset.Unspecified) }
    val waveProgress = remember { Animatable(0f) }

    val animatedScale by animateFloatAsState(
        targetValue = if (isPressed) pressScale else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "liquidScale"
    )

    LaunchedEffect(interactionSource) {
        interactionSource.interactions.collect { interaction ->
            if (interaction is PressInteraction.Press) {
                touchOrigin = interaction.pressPosition
                scope.launch {
                    waveProgress.snapTo(0.02f)
                    waveProgress.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = 680, easing = FastOutSlowInEasing)
                    )
                    waveProgress.snapTo(0f)
                }
            }
        }
    }

    this
        .graphicsLayer {
            scaleX = animatedScale
            scaleY = animatedScale
        }
        .clip(shape)
        .clickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = onClick
        )
        .drawWithContent {
            drawContent()

            val origin = if (touchOrigin == Offset.Unspecified) {
                Offset(size.width * 0.5f, size.height * 0.5f)
            } else {
                touchOrigin
            }
            val maxRadius = hypot(size.width, size.height) * 0.95f

            if (isPressed) {
                val holdRadius = max(36f, size.minDimension * 0.72f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.24f),
                            accent.copy(alpha = 0.22f),
                            Color.Transparent
                        ),
                        center = origin,
                        radius = holdRadius
                    ),
                    radius = holdRadius,
                    center = origin
                )
            }

            val p = waveProgress.value
            if (p > 0f && p < 1f) {
                val fade = (1f - p) * (1f - p)
                val primaryRadius = max(14f, maxRadius * p)
                val secondaryRadius = max(8f, maxRadius * (p * 0.65f))

                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            accent.copy(alpha = 0.30f * fade),
                            GalxColors.CosmicViolet.copy(alpha = 0.18f * fade),
                            Color.Transparent
                        ),
                        center = origin,
                        radius = primaryRadius
                    ),
                    radius = primaryRadius,
                    center = origin
                )

                drawCircle(
                    color = Color.White.copy(alpha = 0.48f * fade),
                    radius = primaryRadius,
                    center = origin,
                    style = Stroke(width = (3.5.dp.toPx() * (1f - p * 0.55f)).coerceAtLeast(1f))
                )

                if (p > 0.10f) {
                    drawCircle(
                        color = accent.copy(alpha = 0.38f * fade),
                        radius = secondaryRadius,
                        center = origin,
                        style = Stroke(width = (2.2.dp.toPx() * (1f - p * 0.45f)).coerceAtLeast(1f))
                    )
                }
            }
        }
}

@Composable
fun GalaxyBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "nebulaDrift")
    val driftPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 18000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "driftPhase"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(GalxColors.DeepSpace)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            if (size.width <= 0f || size.height <= 0f) return@Canvas

            val dx = cos(driftPhase) * size.width * 0.05f
            val dy = sin(driftPhase) * size.height * 0.03f

            val c1 = Offset(size.width * 0.14f + dx, size.height * 0.11f + dy)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        GalxColors.CosmicViolet.copy(alpha = 0.24f),
                        Color.Transparent
                    ),
                    center = c1,
                    radius = size.width * 0.88f
                ),
                radius = size.width * 0.88f,
                center = c1
            )

            val c2 = Offset(size.width * 0.90f - dx, size.height * 0.38f - dy)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        GalxColors.NebulaCyan.copy(alpha = 0.17f),
                        Color.Transparent
                    ),
                    center = c2,
                    radius = size.width * 0.78f
                ),
                radius = size.width * 0.78f,
                center = c2
            )

            val c3 = Offset(size.width * 0.35f + dy, size.height * 0.90f - dx)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF4F46E5).copy(alpha = 0.18f),
                        Color.Transparent
                    ),
                    center = c3,
                    radius = size.width * 0.82f
                ),
                radius = size.width * 0.82f,
                center = c3
            )

            stardustPoints.forEachIndexed { idx, (xFrac, yFrac, rad) ->
                val alpha = if (idx % 3 == 0) 0.48f else 0.24f
                drawCircle(
                    color = GalxColors.StarlightText.copy(alpha = alpha),
                    radius = rad.dp.toPx(),
                    center = Offset(size.width * xFrac, size.height * yFrac)
                )
            }
        }
        content()
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 18.dp,
    strong: Boolean = false,
    accent: Color = GalxColors.NebulaCyan,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val interactiveModifier = if (onClick != null) {
        modifier.liquidTouch(shape = shape, accent = accent, onClick = onClick)
    } else {
        modifier.clip(shape)
    }

    Box(
        modifier = interactiveModifier
            .background(
                Brush.linearGradient(
                    colors = if (strong) {
                        listOf(
                            Color(0xE01B2344),
                            Color(0xD411162C),
                            Color(0xDC0B0F1F)
                        )
                    } else {
                        listOf(
                            Color(0xB8171E3A),
                            Color(0x9C101428),
                            Color(0xA80B0E1D)
                        )
                    }
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        GalxColors.GlassBorderTop,
                        GalxColors.GlassBorderMid,
                        GalxColors.GlassBorderBottom
                    )
                ),
                shape = shape
            )
    ) {
        // Curved liquid specular sheen along top glass edge
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(26.dp)
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (strong) 0.14f else 0.10f),
                            Color.Transparent
                        )
                    )
                )
        )
        content()
    }
}

@Composable
fun LiquidButton(
    text: String,
    icon: ImageVector? = null,
    primary: Boolean = true,
    accent: Color = GalxColors.NebulaCyan,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier = modifier
            .liquidTouch(shape = shape, accent = accent, pressScale = 0.94f, onClick = onClick)
            .background(
                if (primary) {
                    Brush.horizontalGradient(
                        colors = listOf(GalxColors.NebulaCyan, Color(0xFF38BDF8))
                    )
                } else {
                    Brush.linearGradient(
                        colors = listOf(Color(0xB8181E3B), Color(0xA60E1226))
                    )
                }
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = if (primary) {
                        listOf(Color.White.copy(alpha = 0.65f), GalxColors.NebulaCyan)
                    } else {
                        listOf(GalxColors.CosmicViolet.copy(alpha = 0.75f), GalxColors.GlassBorderBottom)
                    }
                ),
                shape = shape
            )
            .padding(horizontal = 16.dp, vertical = 11.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (primary) GalxColors.DeepSpace else GalxColors.StarlightText,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = text.uppercase(),
                fontFamily = PixelFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                letterSpacing = 0.8.sp,
                color = if (primary) GalxColors.DeepSpace else GalxColors.StarlightText
            )
        }
    }
}

@Composable
fun PixelBadge(
    text: String,
    accent: Color = GalxColors.NebulaCyan,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = GalxColors.BadgeBacking,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.65f))
    ) {
        Text(
            text = text.uppercase(),
            fontFamily = PixelFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 10.sp,
            letterSpacing = 0.7.sp,
            color = accent,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun PosterCard(
    item: MediaItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.width(138.dp)) {
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(2f / 3f),
            cornerRadius = 16.dp,
            onClick = onClick
        ) {
            AsyncImage(
                model = item.posterUrl,
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0x5206070D),
                                Color.Transparent,
                                Color(0xD906070D)
                            )
                        )
                    )
            )
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                PixelBadge(
                    text = item.quality,
                    accent = GalxColors.NebulaCyan
                )
            }
            if (item.type == MediaType.SERIES) {
                PixelBadge(
                    text = "SERIES",
                    accent = Color(0xFFC4B5FD),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(7.dp))
        Text(
            text = item.title,
            fontFamily = BodyFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 13.sp,
            color = GalxColors.StarlightText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = buildString {
                if (item.year.isNotBlank()) append(item.year)
                if (item.languages.isNotEmpty()) {
                    if (isNotEmpty()) append(" · ")
                    append(item.languages.take(2).joinToString("/"))
                }
            },
            fontFamily = PixelFontFamily,
            fontSize = 10.sp,
            color = GalxColors.MutedStarText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun GlassBottomBar(
    selectedTab: GalxTab,
    onSelect: (GalxTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 26.dp,
            strong = true
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .padding(horizontal = 6.dp, vertical = 6.dp)
            ) {
                val tabs = GalxTab.entries
                val tabWidth = maxWidth / tabs.size
                val indicatorOffset by animateDpAsState(
                    targetValue = tabWidth * selectedTab.ordinal,
                    animationSpec = spring(
                        dampingRatio = 0.62f,
                        stiffness = 380f
                    ),
                    label = "liquidDroplet"
                )

                // Sliding liquid glass droplet behind active tab
                Box(
                    modifier = Modifier
                        .offset(x = indicatorOffset)
                        .width(tabWidth)
                        .fillMaxHeight()
                        .padding(horizontal = 2.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    GalxColors.CosmicViolet.copy(alpha = 0.38f),
                                    GalxColors.NebulaCyan.copy(alpha = 0.24f)
                                )
                            )
                        )
                        .border(
                            width = 1.dp,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.42f),
                                    GalxColors.NebulaCyan.copy(alpha = 0.25f)
                                )
                            ),
                            shape = RoundedCornerShape(18.dp)
                        )
                )

                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    tabs.forEach { tab ->
                        val selected = tab == selectedTab
                        val tint = if (selected) GalxColors.NebulaCyan else GalxColors.MutedStarText

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .liquidTouch(
                                    shape = RoundedCornerShape(18.dp),
                                    accent = GalxColors.NebulaCyan,
                                    pressScale = 0.92f,
                                    onClick = { onSelect(tab) }
                                ),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.label,
                                tint = tint,
                                modifier = Modifier.size(19.dp)
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = tab.label,
                                fontFamily = PixelFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 9.sp,
                                letterSpacing = 0.4.sp,
                                color = tint,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Clip
                            )
                        }
                    }
                }
            }
        }
    }
}
