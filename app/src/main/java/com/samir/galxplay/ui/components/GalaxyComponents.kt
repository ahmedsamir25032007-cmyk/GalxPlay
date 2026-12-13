package com.samir.galxplay.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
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
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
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
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.samir.galxplay.domain.model.MediaItem
import com.samir.galxplay.domain.model.MediaType
import com.samir.galxplay.ui.theme.BodyFontFamily
import com.samir.galxplay.ui.theme.GalxColors
import com.samir.galxplay.ui.theme.PixelFontFamily
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.roundToInt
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
 * Silky blown-crystal liquid touch physics:
 * soft spring compression + specular caustic pool under the finger.
 */
fun Modifier.liquidTouch(
    shape: Shape = RoundedCornerShape(18.dp),
    accent: Color = GalxColors.NebulaCyan,
    pressScale: Float = 0.962f,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scope = rememberCoroutineScope()

    var touchOrigin by remember { mutableStateOf(Offset.Unspecified) }
    val causticWave = remember { Animatable(0f) }

    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressScale else 1f,
        animationSpec = spring(
            dampingRatio = 0.64f,
            stiffness = 460f
        ),
        label = "crystalScale"
    )

    val holdGlow by animateFloatAsState(
        targetValue = if (isPressed) 1f else 0f,
        animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing),
        label = "crystalHoldGlow"
    )

    LaunchedEffect(interactionSource) {
        interactionSource.interactions.collect { interaction ->
            if (interaction is PressInteraction.Press) {
                touchOrigin = interaction.pressPosition
                scope.launch {
                    causticWave.snapTo(0.01f)
                    causticWave.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing)
                    )
                    causticWave.snapTo(0f)
                }
            }
        }
    }

    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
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
            val maxRadius = hypot(size.width, size.height) * 0.85f

            if (holdGlow > 0.01f) {
                val glowRadius = max(32f, size.minDimension * 0.85f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.22f * holdGlow),
                            accent.copy(alpha = 0.16f * holdGlow),
                            Color.Transparent
                        ),
                        center = origin,
                        radius = glowRadius
                    ),
                    radius = glowRadius,
                    center = origin
                )
            }

            val p = causticWave.value
            if (p > 0f && p < 1f) {
                val easeFade = (1f - p) * (1f - p)
                val radius = max(16f, maxRadius * p)

                drawCircle(
                    brush = Brush.radialGradient(
                        0.0f to Color.Transparent,
                        0.68f to accent.copy(alpha = 0.18f * easeFade),
                        0.90f to Color.White.copy(alpha = 0.28f * easeFade),
                        1.0f to Color.Transparent,
                        center = origin,
                        radius = radius
                    ),
                    radius = radius,
                    center = origin
                )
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
                val alpha = if (idx % 3 == 0) 0.46f else 0.22f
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

/**
 * Blown-Crystal GlassCard: clear interior with curved optical top crescent
 * drawn directly in drawWithContent so it wraps content width naturally.
 */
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
                            Color(0xD4141B35),
                            Color(0xC20B0F20),
                            Color(0xCC090C1A)
                        )
                    } else {
                        listOf(
                            Color(0x99121830),
                            Color(0x820B0F1F),
                            Color(0x8F080B17)
                        )
                    }
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = if (strong) 0.36f else 0.26f),
                        GalxColors.NebulaCyan.copy(alpha = 0.18f),
                        GalxColors.CosmicViolet.copy(alpha = 0.20f)
                    )
                ),
                shape = shape
            )
            .drawWithContent {
                drawContent()
                val cr = cornerRadius.toPx()
                val sheenH = (size.height * 0.34f).coerceAtMost(22.dp.toPx())
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (strong) 0.14f else 0.09f),
                            Color.Transparent
                        ),
                        startY = 0f,
                        endY = sheenH
                    ),
                    size = Size(size.width, sheenH),
                    cornerRadius = CornerRadius(cr, cr)
                )
            },
        content = content
    )
}

@Composable
fun CrystalSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 26.dp else 4.dp,
        animationSpec = spring(
            dampingRatio = 0.56f,
            stiffness = 420f
        ),
        label = "crystalSwitchThumb"
    )
    val trackProgress by animateFloatAsState(
        targetValue = if (checked) 1f else 0f,
        animationSpec = tween(220),
        label = "crystalSwitchTrack"
    )

    val shape = RoundedCornerShape(17.dp)
    Box(
        modifier = modifier
            .size(width = 56.dp, height = 32.dp)
            .liquidTouch(
                shape = shape,
                accent = if (checked) GalxColors.SuccessMint else GalxColors.NebulaCyan,
                pressScale = 0.94f,
                onClick = { onCheckedChange(!checked) }
            )
            .background(
                lerp(
                    Color(0x99121830),
                    GalxColors.SuccessMint.copy(alpha = 0.34f),
                    trackProgress
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.38f),
                        lerp(GalxColors.GlassBorderBottom, GalxColors.SuccessMint.copy(alpha = 0.7f), trackProgress)
                    )
                ),
                shape = shape
            )
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .offset(x = thumbOffset)
                .size(24.dp)
                .clip(CircleShape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.White,
                            Color(0xFFDCE7FF)
                        )
                    )
                )
                .border(1.dp, Color.White.copy(alpha = 0.85f), CircleShape)
        )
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
                        listOf(Color.White.copy(alpha = 0.7f), GalxColors.NebulaCyan)
                    } else {
                        listOf(GalxColors.CosmicViolet.copy(alpha = 0.75f), GalxColors.GlassBorderBottom)
                    }
                ),
                shape = shape
            )
            .padding(horizontal = 14.dp, vertical = 10.dp),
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
                    modifier = Modifier.size(17.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
            }
            Text(
                text = text.uppercase(),
                fontFamily = PixelFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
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

/**
 * Optical Glass Lens Bottom Bar:
 * supports both tap and continuous thumb drag with velocity squash-and-stretch,
 * chromatic bevel rim, and 1.18x optical icon magnification beneath the lens.
 */
@Composable
fun GlassBottomBar(
    selectedTab: GalxTab,
    onSelect: (GalxTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val tabs = GalxTab.entries
    val density = LocalDensity.current
    val currentSelected by rememberUpdatedState(selectedTab)
    val currentOnSelect by rememberUpdatedState(onSelect)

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
                val totalWidthPx = with(density) { maxWidth.toPx() }
                val tabWidth = maxWidth / tabs.size
                val tabWidthPx = totalWidthPx / tabs.size
                val maxOffsetPx = (totalWidthPx - tabWidthPx).coerceAtLeast(0f)

                var isFingerActive by remember { mutableStateOf(false) }
                var dragOffsetPx by remember { mutableFloatStateOf(0f) }
                var velocityStretch by remember { mutableFloatStateOf(0f) }

                val targetOffsetPx = if (isFingerActive) {
                    dragOffsetPx
                } else {
                    (selectedTab.ordinal * tabWidthPx).coerceIn(0f, maxOffsetPx)
                }

                val animatedOffsetPx by animateFloatAsState(
                    targetValue = targetOffsetPx,
                    animationSpec = spring(
                        dampingRatio = if (isFingerActive) 0.86f else 0.56f,
                        stiffness = if (isFingerActive) 950f else 360f
                    ),
                    label = "opticalLensOffset"
                )

                val animatedStretch by animateFloatAsState(
                    targetValue = if (isFingerActive) velocityStretch else 0f,
                    animationSpec = spring(
                        dampingRatio = 0.60f,
                        stiffness = 450f
                    ),
                    label = "opticalLensStretch"
                )

                val lensLift by animateFloatAsState(
                    targetValue = if (isFingerActive) 1.05f else 1f,
                    animationSpec = spring(dampingRatio = 0.60f, stiffness = 420f),
                    label = "opticalLensLift"
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(tabWidthPx) {
                            if (tabWidthPx <= 0f) return@pointerInput
                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false)
                                val startX = down.position.x
                                var moved = false
                                isFingerActive = true
                                dragOffsetPx = (startX - tabWidthPx / 2f).coerceIn(0f, maxOffsetPx)
                                velocityStretch = 0.04f

                                try {
                                    while (true) {
                                        val event = awaitPointerEvent()
                                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                        if (!change.pressed) {
                                            val finalCenterX = if (moved) {
                                                dragOffsetPx + tabWidthPx / 2f
                                            } else {
                                                startX
                                            }
                                            val targetIdx = (finalCenterX / tabWidthPx)
                                                .toInt()
                                                .coerceIn(0, tabs.lastIndex)
                                            if (tabs[targetIdx] != currentSelected) {
                                                currentOnSelect(tabs[targetIdx])
                                            }
                                            break
                                        }
                                        val dx = change.positionChange().x
                                        if (abs(change.position.x - startX) > 4f) {
                                            moved = true
                                        }
                                        if (moved) {
                                            change.consume()
                                            dragOffsetPx = (change.position.x - tabWidthPx / 2f)
                                                .coerceIn(0f, maxOffsetPx)
                                            velocityStretch = (abs(dx) / 20f).coerceIn(0.03f, 0.22f)
                                        }
                                    }
                                } finally {
                                    isFingerActive = false
                                    velocityStretch = 0f
                                }
                            }
                        }
                ) {
                    // Blown-crystal optical glass lens with chromatic bevel rim
                    val lensShape = RoundedCornerShape(19.dp)
                    Box(
                        modifier = Modifier
                            .offset { IntOffset(animatedOffsetPx.roundToInt(), 0) }
                            .width(tabWidth)
                            .fillMaxHeight()
                            .padding(horizontal = 2.dp)
                            .graphicsLayer {
                                scaleX = (1f + animatedStretch) * lensLift
                                scaleY = (1f - animatedStretch * 0.40f) * lensLift
                            }
                            .clip(lensShape)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = 0.08f),
                                        GalxColors.NebulaCyan.copy(alpha = 0.14f),
                                        GalxColors.CosmicViolet.copy(alpha = 0.24f)
                                    )
                                )
                            )
                            .border(
                                width = 1.25.dp,
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = 0.72f),
                                        GalxColors.NebulaCyan.copy(alpha = 0.65f),
                                        GalxColors.CosmicViolet.copy(alpha = 0.60f),
                                        Color.White.copy(alpha = 0.25f)
                                    )
                                ),
                                shape = lensShape
                            )
                            .drawWithContent {
                                drawContent()
                                // Razor-thin specular top crescent highlight
                                drawRoundRect(
                                    brush = Brush.verticalGradient(
                                        colors = listOf(
                                            Color.White.copy(alpha = 0.34f),
                                            Color.Transparent
                                        ),
                                        startY = 0f,
                                        endY = size.height * 0.38f
                                    ),
                                    size = Size(size.width, size.height * 0.38f),
                                    cornerRadius = CornerRadius(19.dp.toPx(), 19.dp.toPx())
                                )
                                // Subtle inner bevel caustic ring
                                drawRoundRect(
                                    color = GalxColors.NebulaCyan.copy(alpha = 0.22f),
                                    cornerRadius = CornerRadius(18.dp.toPx(), 18.dp.toPx()),
                                    style = Stroke(width = 1.dp.toPx())
                                )
                            }
                    )

                    // Tab items with live optical magnification under the lens
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val lensCenterPx = animatedOffsetPx + tabWidthPx / 2f
                        tabs.forEachIndexed { index, tab ->
                            val tabCenterPx = (index + 0.5f) * tabWidthPx
                            val proximity = if (tabWidthPx > 0f) {
                                (1f - abs(tabCenterPx - lensCenterPx) / tabWidthPx).coerceIn(0f, 1f)
                            } else {
                                if (tab == selectedTab) 1f else 0f
                            }
                            val tint = lerp(GalxColors.MutedStarText, GalxColors.NebulaCyan, proximity)
                            val iconZoom = 1f + 0.18f * proximity

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .graphicsLayer {
                                        scaleX = iconZoom
                                        scaleY = iconZoom
                                    },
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
}
