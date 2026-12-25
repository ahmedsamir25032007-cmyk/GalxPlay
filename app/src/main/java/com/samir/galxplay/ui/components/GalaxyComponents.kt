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
    HOME("Home", Icons.Rounded.Home),
    SEARCH("Search", Icons.Rounded.Search),
    OFFLINE("Offline", Icons.Rounded.Download),
    SAVED("Saved", Icons.Rounded.Bookmark),
    ME("Me", Icons.Rounded.Person)
}

/**
 * Reliable poster/backdrop image loader with browser User-Agent headers
 * and a cosmic artwork fallback when an image URL is blank or fails.
 */
internal fun isDualCoverPosterUrl(url: String): Boolean {
    val lower = url.trim().lowercase()
    if (lower.isEmpty()) return false
    return lower.contains("surrit.com") ||
        lower.contains("fourhoi.com") ||
        lower.contains("fivetiu.com") ||
        lower.contains("missav") ||
        lower.contains("/cover-n.jpg") ||
        lower.contains("/cover-t.jpg")
}

internal fun shouldFocusRightCover(url: String, width: Int, height: Int): Boolean {
    if (!isDualCoverPosterUrl(url)) return false
    if (width <= 0 || height <= 0) {
        return !url.lowercase().contains("fc2")
    }
    return (width.toFloat() / height.toFloat()) > 1.15f
}

private val LANDSCAPE_CARD_PROVIDERS: Set<String> = setOf(
    "pornhub", "xhamster", "eporner", "missav", "rareanimes", "raretoon"
)

fun isLandscapePosterItem(item: MediaItem, providerStyle: String? = null): Boolean {
    if (providerStyle.equals("landscape", ignoreCase = true)) return true
    if (providerStyle.equals("portrait", ignoreCase = true)) return false
    val pid = item.providerId.trim().lowercase()
    if (pid in LANDSCAPE_CARD_PROVIDERS) return true
    val lowerUrl = item.posterUrl.trim().lowercase()
    return lowerUrl.contains("phncdn.com") ||
        lowerUrl.contains("xhmediacdn.com") ||
        lowerUrl.contains("eporner.com") ||
        lowerUrl.contains("surrit.com") ||
        lowerUrl.contains("fourhoi.com") ||
        lowerUrl.contains("fivetiu.com")
}

@Composable
fun GalxPosterImage(
    url: String,
    title: String,
    modifier: Modifier = Modifier,
    imageModifier: Modifier = Modifier.fillMaxSize(),
    contentScale: ContentScale = ContentScale.Crop,
    alignment: Alignment? = null
) {
    val context = LocalContext.current
    val cleanUrl = url.trim()
    val hdCandidateUrl = remember(cleanUrl) {
        if (cleanUrl.contains("img.hentaihaven.xxx", ignoreCase = true) && cleanUrl.contains("/s_")) {
            cleanUrl.replace(Regex("/s_([^/]+)$"), "/$1")
        } else {
            cleanUrl
        }
    }
    var useFallbackOriginal by remember(cleanUrl) { mutableStateOf(false) }
    val activeUrl = if (useFallbackOriginal) cleanUrl else hdCandidateUrl

    val dualCoverCandidate = remember(activeUrl) { isDualCoverPosterUrl(activeUrl) }
    var loadFailed by remember(activeUrl) { mutableStateOf(false) }
    var focusRightCover by remember(activeUrl) {
        mutableStateOf(shouldFocusRightCover(activeUrl, width = 0, height = 0))
    }

    val request = remember(activeUrl) {
        if (activeUrl.isBlank()) {
            null
        } else {
            val builder = ImageRequest.Builder(context)
                .data(activeUrl)
                .crossfade(true)
                .addHeader("User-Agent", OkHttpGalxFetcher.DEFAULT_USER_AGENT)
                .addHeader("Accept", "image/avif,image/webp,image/apng,image/*,*/*;q=0.8")
            val lower = activeUrl.lowercase()
            when {
                lower.contains("phncdn.com") || lower.contains("pornhub.") ->
                    builder.addHeader("Referer", "https://www.pornhub.org/")
                lower.contains("hentaihaven.xxx") ->
                    builder.addHeader("Referer", "https://hentaihaven.xxx/")
                lower.contains("xhmediacdn.com") || lower.contains("xhamster.") ->
                    builder.addHeader("Referer", "https://xhamster.com/")
                lower.contains("eporner.com") ->
                    builder.addHeader("Referer", "https://www.eporner.com/")
            }
            builder.build()
        }
    }

    Box(
        modifier = modifier.background(
            Brush.linearGradient(
                colors = listOf(
                    Color(0xFF14161D),
                    Color(0xFF0A0B0F),
                    Color(0xFF101218)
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
                alignment = alignment ?: if (focusRightCover) Alignment.CenterEnd else Alignment.Center,
                contentScale = contentScale,
                onError = {
                    if (!useFallbackOriginal && hdCandidateUrl != cleanUrl) {
                        useFallbackOriginal = true
                    } else {
                        loadFailed = true
                    }
                },
                onSuccess = { state ->
                    loadFailed = false
                    if (dualCoverCandidate && alignment == null) {
                        val drawable = state.result.drawable
                        focusRightCover = shouldFocusRightCover(
                            url = activeUrl,
                            width = drawable.intrinsicWidth,
                            height = drawable.intrinsicHeight
                        )
                    }
                },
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
    val interactiveModifier = if (onClick != null) {
        modifier.liquidTouch(shape = shape, accent = accent, onClick = onClick)
    } else {
        modifier.clip(shape)
    }

    Box(
        modifier = interactiveModifier
            .background(
                Brush.verticalGradient(
                    colors = if (strong) {
                        listOf(
                            Color(0xF2171A22),
                            Color(0xEB0E1016),
                            Color(0xF00B0D12)
                        )
                    } else {
                        listOf(
                            Color(0xE013151C),
                            Color(0xD90C0E13),
                            Color(0xDF090B0F)
                        )
                    }
                )
            )
            .border(
                width = 0.9.dp,
                brush = Brush.verticalGradient(
                    colors = if (strong) {
                        listOf(
                            Color.White.copy(alpha = 0.24f),
                            accent.copy(alpha = 0.22f),
                            Color.White.copy(alpha = 0.06f)
                        )
                    } else {
                        listOf(
                            Color.White.copy(alpha = 0.14f),
                            Color.White.copy(alpha = 0.06f),
                            Color.White.copy(alpha = 0.04f)
                        )
                    }
                ),
                shape = shape
            )
            .drawWithContent {
                drawContent()
                val cr = cornerRadius.toPx()
                val sheenH = (size.height * 0.28f).coerceAtMost(18.dp.toPx())
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (strong) 0.09f else 0.05f),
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
    usePixelFont: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(13.dp)
    Box(
        modifier = modifier
            .liquidTouch(shape = shape, accent = accent, pressScale = 0.95f, onClick = onClick)
            .background(
                Brush.verticalGradient(
                    colors = if (selected) {
                        listOf(
                            accent.copy(alpha = 0.26f),
                            accent.copy(alpha = 0.14f)
                        )
                    } else {
                        listOf(
                            Color(0xEB151820),
                            Color(0xE00C0E13)
                        )
                    }
                )
            )
            .border(
                width = 0.9.dp,
                brush = Brush.verticalGradient(
                    colors = if (selected) {
                        listOf(
                            Color.White.copy(alpha = 0.32f),
                            accent.copy(alpha = 0.65f)
                        )
                    } else {
                        listOf(
                            Color.White.copy(alpha = 0.15f),
                            Color.White.copy(alpha = 0.05f)
                        )
                    }
                ),
                shape = shape
            )
            .drawWithContent {
                drawContent()
                val sheenH = size.height * 0.34f
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (selected) 0.10f else 0.04f),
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
                text = text,
                fontFamily = BodyFontFamily,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                fontSize = 12.sp,
                letterSpacing = 0.1.sp,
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
            .liquidTouch(shape = shape, accent = accent, pressScale = 0.95f, onClick = onClick)
            .background(
                if (primary) {
                    Brush.horizontalGradient(
                        colors = listOf(GalxColors.NebulaCyan, Color(0xFF0EA5E9))
                    )
                } else {
                    Brush.verticalGradient(
                        colors = listOf(Color(0xF0191C24), Color(0xEA0F1117))
                    )
                }
            )
            .border(
                width = 0.9.dp,
                brush = Brush.verticalGradient(
                    colors = if (primary) {
                        listOf(Color.White.copy(alpha = 0.55f), GalxColors.NebulaCyan.copy(alpha = 0.8f))
                    } else {
                        listOf(Color.White.copy(alpha = 0.22f), Color.White.copy(alpha = 0.07f))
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
                    tint = if (primary) Color.Black else GalxColors.StarlightText,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
            }
            Text(
                text = text,
                fontFamily = BodyFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                letterSpacing = 0.15.sp,
                color = if (primary) Color.Black else GalxColors.StarlightText,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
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
        color = Color(0xE6101319),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(0.85.dp, accent.copy(alpha = 0.38f))
    ) {
        Text(
            text = text,
            fontFamily = BodyFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.sp,
            letterSpacing = 0.15.sp,
            color = accent,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun PosterCard(
    item: MediaItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    providerLabel: String? = null,
    isLandscape: Boolean = isLandscapePosterItem(item),
    cardWidth: Dp = if (isLandscape) 216.dp else 138.dp
) {
    Column(modifier = modifier.width(cardWidth)) {
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(if (isLandscape) 16f / 9f else 2f / 3f),
            cornerRadius = 16.dp,
            onClick = onClick
        ) {
            GalxPosterImage(
                url = item.posterUrl,
                title = item.title,
                alignment = if (isLandscape) Alignment.Center else null,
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
            if (!providerLabel.isNullOrBlank()) {
                PixelBadge(
                    text = providerLabel.take(10),
                    accent = Color(0xFFA78BFA),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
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
    showMeBadge: Boolean = false,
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

    val dockShape = RoundedCornerShape(32.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(dockShape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xF7161921),
                            Color(0xFA0C0E13),
                            Color(0xFC08090D)
                        )
                    )
                )
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.22f),
                            Color.White.copy(alpha = 0.08f),
                            Color.White.copy(alpha = 0.04f)
                        )
                    ),
                    shape = dockShape
                )
                .drawWithContent {
                    drawContent()
                    val cr = 32.dp.toPx()
                    val sheenH = 16.dp.toPx()
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.08f),
                                Color.Transparent
                            ),
                            startY = 0f,
                            endY = sheenH
                        ),
                        size = Size(size.width, sheenH),
                        cornerRadius = CornerRadius(cr, cr)
                    )
                }
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp)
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
                                targetValue = (distTabs * 0.04f).coerceIn(0.02f, 0.10f),
                                animationSpec = tween(durationMillis = 80, easing = FastOutSlowInEasing)
                            )
                            lensStretch.animateTo(
                                targetValue = 0f,
                                animationSpec = spring(dampingRatio = 0.72f, stiffness = 380f)
                            )
                        }
                        lensOffsetPx.animateTo(
                            targetValue = target,
                            animationSpec = spring(
                                dampingRatio = 0.80f,
                                stiffness = 400f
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
                                        targetValue = 1.03f,
                                        animationSpec = spring(dampingRatio = 0.72f, stiffness = 480f)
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
                                                        volume = 0.24f
                                                    )
                                                }
                                                currentOnSelect(targetTab)
                                            } else if (moved) {
                                                val homeTarget = (targetIdx * tabWidthPx).coerceIn(0f, maxOffsetPx)
                                                scope.launch {
                                                    lensOffsetPx.animateTo(
                                                        targetValue = homeTarget,
                                                        animationSpec = spring(dampingRatio = 0.80f, stiffness = 400f)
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
                                            val stretchVal = (abs(dx) / 24f).coerceIn(0.02f, 0.14f)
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
                                                    volume = 0.26f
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
                                            animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f)
                                        )
                                    }
                                    scope.launch {
                                        lensStretch.animateTo(
                                            targetValue = 0f,
                                            animationSpec = spring(dampingRatio = 0.72f, stiffness = 380f)
                                        )
                                    }
                                }
                            }
                        }
                ) {
                    // Smoked liquid-glass active pill
                    val lensShape = RoundedCornerShape(26.dp)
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
                                scaleY = (1f - st * 0.30f) * lf
                            }
                            .clip(lensShape)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = 0.14f),
                                        GalxColors.NebulaCyan.copy(alpha = 0.14f),
                                        Color.White.copy(alpha = 0.05f)
                                    )
                                )
                            )
                            .border(
                                width = 1.dp,
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = 0.34f),
                                        GalxColors.NebulaCyan.copy(alpha = 0.28f),
                                        Color.White.copy(alpha = 0.08f)
                                    )
                                ),
                                shape = lensShape
                            )
                    )

                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        tabs.forEachIndexed { index, tab ->
                            val isSelected = tab == selectedTab
                            val iconTint by animateColorAsState(
                                targetValue = if (isSelected) GalxColors.NebulaCyan else Color(0xFF7E8698),
                                animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing),
                                label = "tabIconTint"
                            )
                            val labelTint by animateColorAsState(
                                targetValue = if (isSelected) Color.White else Color(0xFF7E8698),
                                animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing),
                                label = "tabLabelTint"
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
                                        val zoom = 1f + 0.06f * proximity
                                        scaleX = zoom
                                        scaleY = zoom
                                    },
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Box(
                                    modifier = Modifier.size(24.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = tab.icon,
                                        contentDescription = tab.label,
                                        tint = iconTint,
                                        modifier = Modifier.size(21.dp)
                                    )
                                    if (tab == GalxTab.ME && showMeBadge) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .size(8.dp)
                                                .clip(androidx.compose.foundation.shape.CircleShape)
                                                .background(Color(0xFFF59E0B))
                                                .border(
                                                    1.dp,
                                                    Color(0xFF0C0E13),
                                                    androidx.compose.foundation.shape.CircleShape
                                                )
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = tab.label,
                                    fontFamily = BodyFontFamily,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                                    fontSize = 11.sp,
                                    letterSpacing = 0.sp,
                                    color = labelTint,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
