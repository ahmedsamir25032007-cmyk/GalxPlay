package com.samir.galxplay.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.ui.draw.alpha
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.layout.Arrangement
import coil.compose.AsyncImage
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.samir.galxplay.domain.model.MediaItem
import com.samir.galxplay.domain.model.ProviderInfo
import com.samir.galxplay.ui.theme.BodyFontFamily
import com.samir.galxplay.ui.theme.GalxColors
import com.samir.galxplay.ui.theme.PixelFontFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.drop
import kotlin.math.abs

private fun lerpFloat(start: Float, stop: Float, fraction: Float): Float {
    return start + (stop - start) * fraction
}

/**
 * 360-degree infinite curved parallax trending carousel with smart auto-slide
 * and subtle mechanical dial click + haptics on user scroll.
 */
@Composable
fun TrendingParallaxCarousel(
    items: List<MediaItem>,
    dialFeedbackEnabled: Boolean = true,
    onOpenDetails: (MediaItem) -> Unit,
    modifier: Modifier = Modifier
) {
    if (items.isEmpty()) return

    val context = LocalContext.current
    val view = LocalView.current
    val density = LocalDensity.current
    val currentDialEnabled by rememberUpdatedState(dialFeedbackEnabled)

    val itemCount = items.size
    val virtualCount = if (itemCount > 1) itemCount * 1000 else itemCount
    val startPage = remember(itemCount) {
        if (itemCount > 1) {
            val mid = virtualCount / 2
            mid - (mid % itemCount)
        } else {
            0
        }
    }

    val pagerState = rememberPagerState(
        initialPage = startPage,
        pageCount = { virtualCount }
    )

    val isUserDragging by pagerState.interactionSource.collectIsDraggedAsState()
    var isAutoAdvancing by remember { mutableStateOf(false) }

    // Preload the tiny synthesized dial tick so the very first swipe has zero lag
    LaunchedEffect(Unit) {
        DialFeedback.init(context)
    }

    // Play tactile dial click only when the user manually turns the carousel
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage }
            .drop(1)
            .collect {
                if (!isAutoAdvancing && currentDialEnabled) {
                    DialFeedback.playDetent(
                        context = context,
                        view = view,
                        enabled = true,
                        pitch = 1.0f,
                        volume = 0.44f
                    )
                }
            }
    }

    // Auto-advance seamlessly forward every 4.5s, pausing during user drag
    LaunchedEffect(pagerState, itemCount, isUserDragging) {
        if (itemCount <= 1 || isUserDragging) return@LaunchedEffect
        while (true) {
            delay(4500L)
            if (!pagerState.isScrollInProgress && !isUserDragging) {
                val nextPage = if (pagerState.currentPage + 1 < virtualCount) {
                    pagerState.currentPage + 1
                } else {
                    startPage
                }
                isAutoAdvancing = true
                try {
                    pagerState.animateScrollToPage(
                        page = nextPage,
                        animationSpec = tween(durationMillis = 680, easing = FastOutSlowInEasing)
                    )
                } finally {
                    isAutoAdvancing = false
                }
            }
        }
    }

    val activeRealIndex = ((pagerState.currentPage % itemCount) + itemCount) % itemCount

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = 44.dp),
            pageSpacing = 10.dp,
            beyondViewportPageCount = 1,
            modifier = Modifier.fillMaxWidth()
        ) { page ->
            val realIndex = ((page % itemCount) + itemCount) % itemCount
            val item = items[realIndex]
            val rawOffset = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
            val clamped = rawOffset.coerceIn(-1.5f, 1.5f)
            val absOffset = abs(clamped).coerceIn(0f, 1f)
            val detailsAlpha = (1f - absOffset * 1.45f).coerceIn(0f, 1f)

            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(292.dp)
                    .graphicsLayer {
                        val scale = lerpFloat(1f, 0.88f, absOffset)
                        scaleX = scale
                        scaleY = scale
                        rotationY = clamped * -22f
                        alpha = lerpFloat(1f, 0.68f, absOffset)
                        cameraDistance = 14f * density.density
                    },
                cornerRadius = 22.dp,
                strong = absOffset < 0.35f,
                accent = if (absOffset < 0.35f) GalxColors.NebulaCyan else GalxColors.CosmicViolet,
                onClick = { onOpenDetails(item) }
            ) {
                // Inner image shifts horizontally for depth-window parallax
                GalxPosterImage(
                    url = item.backdropUrl.ifBlank { item.posterUrl },
                    title = item.title,
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                    imageModifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = 1.24f
                            scaleY = 1.06f
                            translationX = clamped * -46f
                        }
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.0f to Color(0x2E05060C),
                                0.46f to Color.Transparent,
                                0.72f to Color(0xC205060C),
                                1.0f to Color(0xF505060C)
                            )
                        )
                )

                if (detailsAlpha > 0.04f) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(14.dp)
                            .graphicsLayer { alpha = detailsAlpha },
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        PixelBadge(text = "TRENDING #${realIndex + 1}", accent = Color(0xFFC4B5FD))
                        PixelBadge(text = item.quality, accent = GalxColors.NebulaCyan)
                    }

                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 14.dp)
                            .graphicsLayer {
                                alpha = detailsAlpha
                                translationY = (1f - detailsAlpha) * 14f
                            },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 10.dp)
                        ) {
                            Text(
                                text = item.title,
                                fontFamily = BodyFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = GalxColors.StarlightText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = buildString {
                                    if (item.year.isNotBlank()) append(item.year)
                                    if (item.genres.isNotEmpty()) {
                                        if (isNotEmpty()) append(" · ")
                                        append(item.genres.take(2).joinToString(", "))
                                    }
                                },
                                fontFamily = BodyFontFamily,
                                fontSize = 12.sp,
                                color = GalxColors.MutedStarText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        LiquidButton(
                            text = "WATCH",
                            icon = Icons.Rounded.PlayArrow,
                            primary = true,
                            onClick = { onOpenDetails(item) }
                        )
                    }
                }
            }
        }

        // Glowing pill indicator dots
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(itemCount) { idx ->
                val isSelected = idx == activeRealIndex
                val dotWidth by animateDpAsState(
                    targetValue = if (isSelected) 22.dp else 6.dp,
                    animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f),
                    label = "carouselDotWidth"
                )
                Box(
                    modifier = Modifier
                        .height(6.dp)
                        .width(dotWidth)
                        .clip(CircleShape)
                        .background(
                            if (isSelected) {
                                Brush.horizontalGradient(
                                    colors = listOf(GalxColors.NebulaCyan, GalxColors.CosmicViolet)
                                )
                            } else {
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = 0.24f),
                                        Color.White.copy(alpha = 0.24f)
                                    )
                                )
                            }
                        )
                )
            }
        }
    }
}

/**
 * Floating top-right Liquid Glass provider dropdown anchored directly beneath
 * the top-right provider pill. Supports scrolling for many providers.
 */
@Composable
private fun ProviderDropdownRowItem(
    provider: ProviderInfo,
    isActive: Boolean,
    adultStyle: Boolean,
    onClick: () -> Unit
) {
    val rosePink = Color(0xFFFF4D8D)
    val rowShape = RoundedCornerShape(14.dp)
    val accentColor = if (adultStyle) rosePink else GalxColors.NebulaCyan
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .liquidTouch(
                shape = rowShape,
                accent = accentColor,
                pressScale = 0.96f,
                onClick = onClick
            )
            .background(
                when {
                    isActive && adultStyle -> rosePink.copy(alpha = 0.22f)
                    isActive -> GalxColors.CosmicViolet.copy(alpha = 0.24f)
                    adultStyle -> Color(0x40281020)
                    else -> Color(0x40121830)
                }
            )
            .padding(horizontal = 10.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        val regionBadge = remember(provider.id, provider.name, provider.baseUrl, adultStyle) {
            val hay = "${provider.id} ${provider.name} ${provider.baseUrl}".lowercase()
            when {
                adultStyle -> "18+"
                listOf("hindi", "desire", "moviesdrive", "bollywood", "tamil", "telugu", "vegmovies", "hdhub", "hdplay", "pvrplay", "vegamovies", "katmovie", "filmy").any { it in hay } -> "India"
                listOf("anime", "ani", "nyaa", "kiss", "zoro", "hianime", "9anime", "gogo").any { it in hay } -> "Anime"
                else -> "Global"
            }
        }
        val resolvedIconUrl = remember(provider.iconUrl, provider.baseUrl) {
            com.samir.galxplay.domain.model.UrlNormalizer.resolveProviderIconUrl(provider.iconUrl, provider.baseUrl)
        }
        var iconLoaded by remember(resolvedIconUrl) { mutableStateOf(false) }
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(if (iconLoaded) Color(0xFF0E1426) else accentColor.copy(alpha = 0.14f))
                .border(0.8.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (!iconLoaded) {
                Text(
                    text = provider.name.take(2).uppercase(),
                    fontFamily = BodyFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    color = accentColor
                )
            }
            if (!resolvedIconUrl.isNullOrBlank()) {
                AsyncImage(
                    model = resolvedIconUrl,
                    contentDescription = provider.name,
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                    onSuccess = { s ->
                        val d = s.result.drawable
                        iconLoaded = d.intrinsicWidth >= 24 && d.intrinsicHeight >= 24
                    },
                    onError = { iconLoaded = false },
                    modifier = Modifier
                        .matchParentSize()
                        .alpha(if (iconLoaded) 1f else 0f)
                )
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                isActive -> GalxColors.SuccessMint
                                adultStyle -> rosePink.copy(alpha = 0.85f)
                                else -> GalxColors.MutedStarText.copy(alpha = 0.5f)
                            }
                        )
                )
                Text(
                    text = provider.name,
                    fontFamily = BodyFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = GalxColors.StarlightText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                PixelBadge(
                    text = regionBadge,
                    accent = accentColor
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = provider.baseUrl,
                fontFamily = BodyFontFamily,
                fontSize = 11.sp,
                color = GalxColors.MutedStarText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (isActive) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = "Active",
                tint = GalxColors.SuccessMint,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
fun ProviderDropdownOverlay(
    visible: Boolean,
    providers: List<ProviderInfo>,
    activeProvider: ProviderInfo,
    onSelectProvider: (ProviderInfo) -> Unit,
    onManagePlugins: () -> Unit,
    onDismiss: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(animationSpec = tween(160)),
            exit = fadeOut(animationSpec = tween(140))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x66020308))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss
                    )
            )
        }

        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(animationSpec = tween(160)) + scaleIn(
                initialScale = 0.84f,
                transformOrigin = TransformOrigin(0.92f, 0f),
                animationSpec = spring(dampingRatio = 0.74f, stiffness = 460f)
            ),
            exit = fadeOut(animationSpec = tween(130)) + scaleOut(
                targetScale = 0.88f,
                transformOrigin = TransformOrigin(0.92f, 0f),
                animationSpec = tween(130)
            ),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(top = 58.dp, end = 16.dp)
        ) {
            GlassCard(
                modifier = Modifier.width(244.dp),
                cornerRadius = 20.dp,
                strong = true,
                accent = GalxColors.NebulaCyan
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "PROVIDERS",
                            fontFamily = PixelFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            letterSpacing = 1.sp,
                            color = GalxColors.NebulaCyan
                        )
                        Text(
                            text = "${providers.size} ACTIVE",
                            fontFamily = PixelFontFamily,
                            fontSize = 9.sp,
                            color = GalxColors.MutedStarText
                        )
                    }

                    val standardProviders = remember(providers) { providers.filter { !it.isNsfw } }
                    val adultProviders = remember(providers) { providers.filter { it.isNsfw } }
                    val rosePink = Color(0xFFFF4D8D)

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 300.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        standardProviders.forEach { provider ->
                            ProviderDropdownRowItem(
                                provider = provider,
                                isActive = provider.id == activeProvider.id,
                                adultStyle = false,
                                onClick = {
                                    onSelectProvider(provider)
                                    onDismiss()
                                }
                            )
                        }

                        if (adultProviders.isNotEmpty()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 6.dp, bottom = 2.dp, start = 4.dp, end = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "18+ ADULT",
                                    fontFamily = PixelFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.sp,
                                    letterSpacing = 1.sp,
                                    color = rosePink
                                )
                                HorizontalDivider(
                                    modifier = Modifier.weight(1f),
                                    color = rosePink.copy(alpha = 0.30f)
                                )
                            }
                            adultProviders.forEach { provider ->
                                ProviderDropdownRowItem(
                                    provider = provider,
                                    isActive = provider.id == activeProvider.id,
                                    adultStyle = true,
                                    onClick = {
                                        onSelectProvider(provider)
                                        onDismiss()
                                    }
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = Color.White.copy(alpha = 0.09f))

                    LiquidButton(
                        text = "MANAGE PLUGINS",
                        icon = Icons.Rounded.Extension,
                        primary = false,
                        accent = GalxColors.CosmicViolet,
                        onClick = {
                            onDismiss()
                            onManagePlugins()
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
