package com.samir.galxplay.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.samir.galxplay.domain.model.MediaItem
import com.samir.galxplay.domain.model.MediaType
import com.samir.galxplay.engine.OkHttpGalxFetcher
import com.samir.galxplay.ui.theme.BodyFontFamily
import com.samir.galxplay.ui.theme.GalxColors
import com.samir.galxplay.ui.theme.PixelFontFamily
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.roundToInt

enum class GalxTab(val label: String, val icon: ImageVector) {
    HOME("HOME", Icons.Rounded.Home),
    SEARCH("SEARCH", Icons.Rounded.Search),
    OFFLINE("OFFLINE", Icons.Rounded.Download),
    SAVED("SAVED", Icons.Rounded.Bookmark),
    ME("ME", Icons.Rounded.Person)
}

/**
 * Reliable poster/backdrop image loader with browser User-Agent headers
 * and a cosmic artwork fallback when an image URL is blank or fails.
 */
@Composable
fun GalxPosterImage(
    url: String,
    title: String,
    modifier: Modifier = Modifier,
    imageModifier: Modifier = Modifier.fillMaxSize(),
    contentScale: ContentScale = ContentScale.Crop
) {
    val context = LocalContext.current
    val cleanUrl = url.trim()
    var loadFailed by remember(cleanUrl) { mutableStateOf(false) }

    val request = remember(cleanUrl) {
        if (cleanUrl.isBlank()) {
            null
        } else {
            ImageRequest.Builder(context)
                .data(cleanUrl)
                .crossfade(true)
                .addHeader("User-Agent", OkHttpGalxFetcher.DEFAULT_USER_AGENT)
                .addHeader("Accept", "image/avif,image/webp,image/apng,image/*,*/*;q=0.8")
                .build()
        }
    }

    Box(
        modifier = modifier.background(
            Brush.linearGradient(
                colors = listOf(
                    Color(0xFF151C38),
                    Color(0xFF0E1126),
                    Color(0xFF1B1336)
                )
            )
        )
    ) {
        if (request == null || loadFailed) {
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Movie,
                    contentDescription = null,
                    tint = GalxColors.NebulaCyan.copy(alpha = 0.55f),
                    modifier = Modifier.size(30.dp)
                )
                Text(
                    text = title.take(28),
                    fontFamily = PixelFontFamily,
                    fontSize = 10.sp,
                    color = GalxColors.MutedStarText.copy(alpha = 0.85f),
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        } else {
            AsyncImage(
                model = request,
                contentDescription = title,
                contentScale = contentScale,
                onError = { loadFailed = true },
                onSuccess = { loadFailed = false },
                modifier = imageModifier
            )
        }
    }
}

/**
 * Silky blown-crystal liquid touch physics:
 * soft spring compression + luminous caustic wave from touch origin.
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
            dampingRatio = 0.66f,
            stiffness = 480f
        ),
        label = "crystalScale"
    )

    val holdGlow by animateFloatAsState(
        targetValue = if (isPressed) 1f else 0f,
        animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing),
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
                        animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing)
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
                            Color.White.copy(alpha = 0.24f * holdGlow),
                            accent.copy(alpha = 0.18f * holdGlow),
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
                        0.66f to accent.copy(alpha = 0.22f * easeFade),
                        0.90f to Color.White.copy(alpha = 0.30f * easeFade),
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

/**
 * Blown-Crystal GlassCard with subtle GPU ambient neon glow and curved top sheen.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 18.dp,
    strong: Boolean = false,
    accent: Color = GalxColors.NebulaCyan,
    glowEnabled: Boolean = true,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val glowModifier = if (glowEnabled) {
        modifier.drawBehind {
            val cr = cornerRadius.toPx()
            val outerPad = 2.dp.toPx()
            val widePad = 4.5.dp.toPx()
            drawRoundRect(
                color = accent.copy(alpha = if (strong) 0.14f else 0.08f),
                topLeft = Offset(-outerPad, -outerPad),
                size = Size(size.width + outerPad * 2f, size.height + outerPad * 2f),
                cornerRadius = CornerRadius(cr + outerPad, cr + outerPad),
                style = Stroke(width = 2.5.dp.toPx())
            )
            drawRoundRect(
                color = GalxColors.CosmicViolet.copy(alpha = if (strong) 0.08f else 0.045f),
                topLeft = Offset(-widePad, -widePad),
                size = Size(size.width + widePad * 2f, size.height + widePad * 2f),
                cornerRadius = CornerRadius(cr + widePad, cr + widePad),
                style = Stroke(width = 4.dp.toPx())
            )
        }
    } else {
        modifier
    }

    val interactiveModifier = if (onClick != null) {
        glowModifier.liquidTouch(shape = shape, accent = accent, onClick = onClick)
    } else {
        glowModifier.clip(shape)
    }

    Box(
        modifier = interactiveModifier
            .background(
                Brush.linearGradient(
                    colors = if (strong) {
                        listOf(
                            Color(0xD4141C38),
                            Color(0xC20B0F22),
                            Color(0xCC090C1A)
                        )
                    } else {
                        listOf(
                            Color(0x99121933),
                            Color(0x820B0F20),
                            Color(0x8F080B17)
                        )
                    }
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = if (strong) 0.40f else 0.28f),
                        accent.copy(alpha = if (strong) 0.30f else 0.20f),
                        GalxColors.CosmicViolet.copy(alpha = 0.24f)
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
                            Color.White.copy(alpha = if (strong) 0.16f else 0.10f),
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

/**
 * Unified liquid crystal chip for Home categories & Explore drawer filters.
 */
@Composable
fun LiquidChip(
    text: String,
    selected: Boolean,
    accent: Color = GalxColors.CosmicViolet,
    trailingIcon: ImageVector? = null,
    usePixelFont: Boolean = true,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(13.dp)
    val glowAlpha = if (selected) 0.18f else 0.05f

    Box(
        modifier = modifier
            .drawBehind {
                val cr = 13.dp.toPx()
                val pad = 1.5.dp.toPx()
                drawRoundRect(
                    color = accent.copy(alpha = glowAlpha),
                    topLeft = Offset(-pad, -pad),
                    size = Size(size.width + pad * 2f, size.height + pad * 2f),
                    cornerRadius = CornerRadius(cr + pad, cr + pad),
                    style = Stroke(width = 2.4.dp.toPx())
                )
            }
            .liquidTouch(shape = shape, accent = accent, pressScale = 0.94f, onClick = onClick)
            .background(
                Brush.linearGradient(
                    colors = if (selected) {
                        listOf(
                            accent.copy(alpha = 0.36f),
                            GalxColors.NebulaCyan.copy(alpha = 0.16f)
                        )
                    } else {
                        listOf(
                            Color(0x9E131932),
                            Color(0x880A0D1C)
                        )
                    }
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = if (selected) {
                        listOf(
                            Color.White.copy(alpha = 0.55f),
                            accent.copy(alpha = 0.85f)
                        )
                    } else {
                        listOf(
                            Color.White.copy(alpha = 0.24f),
                            GalxColors.CosmicViolet.copy(alpha = 0.20f)
                        )
                    }
                ),
                shape = shape
            )
            .drawWithContent {
                drawContent()
                val sheenH = size.height * 0.42f
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (selected) 0.18f else 0.08f),
                            Color.Transparent
                        ),
                        startY = 0f,
                        endY = sheenH
                    ),
                    size = Size(size.width, sheenH),
                    cornerRadius = CornerRadius(13.dp.toPx(), 13.dp.toPx())
                )
            }
            .padding(horizontal = 13.dp, vertical = 8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                text = if (usePixelFont) text.uppercase() else text,
                fontFamily = if (usePixelFont) PixelFontFamily else BodyFontFamily,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                fontSize = if (usePixelFont) 11.sp else 12.sp,
                letterSpacing = if (usePixelFont) 0.8.sp else 0.sp,
                color = if (selected) GalxColors.StarlightText else GalxColors.MutedStarText
            )
            if (trailingIcon != null) {
                Icon(
                    imageVector = trailingIcon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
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
            dampingRatio = 0.58f,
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
            .drawBehind {
                if (trackProgress > 0.05f) {
                    val cr = 17.dp.toPx()
                    val pad = 2.dp.toPx()
                    drawRoundRect(
                        color = GalxColors.SuccessMint.copy(alpha = 0.22f * trackProgress),
                        topLeft = Offset(-pad, -pad),
                        size = Size(size.width + pad * 2f, size.height + pad * 2f),
                        cornerRadius = CornerRadius(cr + pad, cr + pad),
                        style = Stroke(width = 2.5.dp.toPx())
                    )
                }
            }
            .liquidTouch(
                shape = shape,
                accent = if (checked) GalxColors.SuccessMint else GalxColors.NebulaCyan,
                pressScale = 0.94f,
                onClick = { onCheckedChange(!checked) }
            )
            .background(
                lerp(
                    Color(0x99121830),
                    GalxColors.SuccessMint.copy(alpha = 0.36f),
                    trackProgress
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.40f),
                        lerp(GalxColors.GlassBorderBottom, GalxColors.SuccessMint.copy(alpha = 0.75f), trackProgress)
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
                        colors = listOf(Color.White, Color(0xFFDCE7FF))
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
            .drawBehind {
                val cr = 14.dp.toPx()
                val pad = 2.dp.toPx()
                drawRoundRect(
                    color = accent.copy(alpha = if (primary) 0.24f else 0.14f),
                    topLeft = Offset(-pad, -pad),
                    size = Size(size.width + pad * 2f, size.height + pad * 2f),
                    cornerRadius = CornerRadius(cr + pad, cr + pad),
                    style = Stroke(width = 3.dp.toPx())
                )
            }
            .liquidTouch(shape = shape, accent = accent, pressScale = 0.94f, onClick = onClick)
            .background(
                if (primary) {
                    Brush.horizontalGradient(
                        colors = listOf(GalxColors.NebulaCyan, Color(0xFF38BDF8))
                    )
                } else {
                    Brush.linearGradient(
                        colors = listOf(Color(0xC2182040), Color(0xAD0D1226))
                    )
                }
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = if (primary) {
                        listOf(Color.White.copy(alpha = 0.75f), GalxColors.NebulaCyan)
                    } else {
                        listOf(Color.White.copy(alpha = 0.35f), accent.copy(alpha = 0.65f))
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
        border = BorderStroke(1.dp, accent.copy(alpha = 0.68f))
    ) {
        Text(
            text = text.uppercase(),
            fontFamily = PixelFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 10.sp,
            letterSpacing = 0.7.sp,
            color = accent,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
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
            GalxPosterImage(
                url = item.posterUrl,
                title = item.title,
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
 * Zero-recomposition Optical Glass Lens Bottom Bar with subtle tactile
 * dial ticks as the lens glides over tabs.
 */
@Composable
fun GlassBottomBar(
    selectedTab: GalxTab,
    dialFeedbackEnabled: Boolean = true,
    onSelect: (GalxTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val tabs = GalxTab.entries
    val context = LocalContext.current
    val view = LocalView.current
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val currentSelected by rememberUpdatedState(selectedTab)
    val currentOnSelect by rememberUpdatedState(onSelect)
    val currentDialEnabled by rememberUpdatedState(dialFeedbackEnabled)

    LaunchedEffect(Unit) {
        DialFeedback.init(context)
    }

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

                val lensOffsetPx = remember { Animatable(0f) }
                val lensStretch = remember { Animatable(0f) }
                val lensLift = remember { Animatable(1f) }
                var initialized by remember { mutableStateOf(false) }
                var isDragging by remember { mutableStateOf(false) }
                var lastHoveredIdx by remember { mutableIntStateOf(selectedTab.ordinal) }

                LaunchedEffect(selectedTab, tabWidthPx) {
                    if (tabWidthPx <= 0f) return@LaunchedEffect
                    val target = (selectedTab.ordinal * tabWidthPx).coerceIn(0f, maxOffsetPx)
                    if (!initialized) {
                        lensOffsetPx.snapTo(target)
                        initialized = true
                    } else if (!isDragging) {
                        val distTabs = abs(target - lensOffsetPx.value) / tabWidthPx
                        launch {
                            lensStretch.animateTo(
                                targetValue = (distTabs * 0.05f).coerceIn(0.025f, 0.15f),
                                animationSpec = tween(durationMillis = 85, easing = FastOutSlowInEasing)
                            )
                            lensStretch.animateTo(
                                targetValue = 0f,
                                animationSpec = spring(dampingRatio = 0.68f, stiffness = 360f)
                            )
                        }
                        lensOffsetPx.animateTo(
                            targetValue = target,
                            animationSpec = spring(
                                dampingRatio = 0.78f,
                                stiffness = 390f
                            )
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(tabWidthPx) {
                            if (tabWidthPx <= 0f) return@pointerInput
                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false)
                                val startX = down.position.x
                                var moved = false
                                lastHoveredIdx = currentSelected.ordinal

                                scope.launch {
                                    lensLift.animateTo(
                                        targetValue = 1.05f,
                                        animationSpec = spring(dampingRatio = 0.68f, stiffness = 480f)
                                    )
                                }

                                try {
                                    while (true) {
                                        val event = awaitPointerEvent()
                                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                        if (!change.pressed) {
                                            val finalCenterX = if (moved) {
                                                lensOffsetPx.value + tabWidthPx / 2f
                                            } else {
                                                startX
                                            }
                                            val targetIdx = (finalCenterX / tabWidthPx)
                                                .toInt()
                                                .coerceIn(0, tabs.lastIndex)
                                            val targetTab = tabs[targetIdx]
                                            isDragging = false

                                            if (targetTab != currentSelected) {
                                                if (!moved) {
                                                    DialFeedback.playDetent(
                                                        context = context,
                                                        view = view,
                                                        enabled = currentDialEnabled,
                                                        pitch = 1.12f,
                                                        volume = 0.26f
                                                    )
                                                }
                                                currentOnSelect(targetTab)
                                            } else if (moved) {
                                                val homeTarget = (targetIdx * tabWidthPx).coerceIn(0f, maxOffsetPx)
                                                scope.launch {
                                                    lensOffsetPx.animateTo(
                                                        targetValue = homeTarget,
                                                        animationSpec = spring(dampingRatio = 0.78f, stiffness = 390f)
                                                    )
                                                }
                                            }
                                            break
                                        }

                                        val dx = change.positionChange().x
                                        if (!moved && abs(change.position.x - startX) > 6f) {
                                            moved = true
                                            isDragging = true
                                        }
                                        if (moved) {
                                            change.consume()
                                            val nextOffset = (change.position.x - tabWidthPx / 2f)
                                                .coerceIn(0f, maxOffsetPx)
                                            val stretchVal = (abs(dx) / 22f).coerceIn(0.03f, 0.20f)
                                            val hoveredIdx = ((nextOffset + tabWidthPx / 2f) / tabWidthPx)
                                                .toInt()
                                                .coerceIn(0, tabs.lastIndex)
                                            if (hoveredIdx != lastHoveredIdx) {
                                                lastHoveredIdx = hoveredIdx
                                                DialFeedback.playDetent(
                                                    context = context,
                                                    view = view,
                                                    enabled = currentDialEnabled,
                                                    pitch = 1.16f,
                                                    volume = 0.28f
                                                )
                                            }
                                            scope.launch { lensOffsetPx.snapTo(nextOffset) }
                                            scope.launch { lensStretch.snapTo(stretchVal) }
                                        }
                                    }
                                } finally {
                                    isDragging = false
                                    scope.launch {
                                        lensLift.animateTo(
                                            targetValue = 1f,
                                            animationSpec = spring(dampingRatio = 0.70f, stiffness = 420f)
                                        )
                                    }
                                    scope.launch {
                                        lensStretch.animateTo(
                                            targetValue = 0f,
                                            animationSpec = spring(dampingRatio = 0.68f, stiffness = 360f)
                                        )
                                    }
                                }
                            }
                        }
                ) {
                    // Blown-crystal optical lens (GPU offset & graphicsLayer only)
                    val lensShape = RoundedCornerShape(19.dp)
                    Box(
                        modifier = Modifier
                            .offset { IntOffset(lensOffsetPx.value.roundToInt(), 0) }
                            .width(tabWidth)
                            .fillMaxHeight()
                            .padding(horizontal = 2.dp)
                            .graphicsLayer {
                                val st = lensStretch.value
                                val lf = lensLift.value
                                scaleX = (1f + st) * lf
                                scaleY = (1f - st * 0.36f) * lf
                            }
                            .drawBehind {
                                val cr = 19.dp.toPx()
                                val pad = 2.dp.toPx()
                                drawRoundRect(
                                    color = GalxColors.NebulaCyan.copy(alpha = 0.18f),
                                    topLeft = Offset(-pad, -pad),
                                    size = Size(size.width + pad * 2f, size.height + pad * 2f),
                                    cornerRadius = CornerRadius(cr + pad, cr + pad),
                                    style = Stroke(width = 3.dp.toPx())
                                )
                            }
                            .clip(lensShape)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = 0.10f),
                                        GalxColors.NebulaCyan.copy(alpha = 0.16f),
                                        GalxColors.CosmicViolet.copy(alpha = 0.26f)
                                    )
                                )
                            )
                            .border(
                                width = 1.25.dp,
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = 0.76f),
                                        GalxColors.NebulaCyan.copy(alpha = 0.72f),
                                        GalxColors.CosmicViolet.copy(alpha = 0.65f),
                                        Color.White.copy(alpha = 0.28f)
                                    )
                                ),
                                shape = lensShape
                            )
                            .drawWithContent {
                                drawContent()
                                drawRoundRect(
                                    brush = Brush.verticalGradient(
                                        colors = listOf(
                                            Color.White.copy(alpha = 0.36f),
                                            Color.Transparent
                                        ),
                                        startY = 0f,
                                        endY = size.height * 0.38f
                                    ),
                                    size = Size(size.width, size.height * 0.38f),
                                    cornerRadius = CornerRadius(19.dp.toPx(), 19.dp.toPx())
                                )
                            }
                    )

                    // Tabs with GPU-only live optical magnification under the lens
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        tabs.forEachIndexed { index, tab ->
                            val isSelected = tab == selectedTab
                            val tint by animateColorAsState(
                                targetValue = if (isSelected) GalxColors.NebulaCyan else GalxColors.MutedStarText,
                                animationSpec = tween(durationMillis = 180, easing = FastOutSlowInEasing),
                                label = "tabTint"
                            )
                            val tabCenterPx = (index + 0.5f) * tabWidthPx

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .graphicsLayer {
                                        val lensCenterPx = lensOffsetPx.value + tabWidthPx / 2f
                                        val proximity = if (tabWidthPx > 0f) {
                                            (1f - abs(tabCenterPx - lensCenterPx) / tabWidthPx).coerceIn(0f, 1f)
                                        } else {
                                            0f
                                        }
                                        val zoom = 1f + 0.16f * proximity
                                        scaleX = zoom
                                        scaleY = zoom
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
