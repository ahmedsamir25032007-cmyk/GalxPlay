package com.samir.galxplay.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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

enum class GalxTab(val label: String, val icon: ImageVector) {
    HOME("HOME", Icons.Rounded.Home),
    SEARCH("SEARCH", Icons.Rounded.Search),
    DOWNLOADS("SAVED", Icons.Rounded.Download),
    EXTENSIONS("PLUGINS", Icons.Rounded.Extension)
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

@Composable
fun GalaxyBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(GalxColors.DeepSpace)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            if (size.width <= 0f || size.height <= 0f) return@Canvas

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        GalxColors.CosmicViolet.copy(alpha = 0.20f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.12f, size.height * 0.10f),
                    radius = size.width * 0.85f
                ),
                radius = size.width * 0.85f,
                center = Offset(size.width * 0.12f, size.height * 0.10f)
            )

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        GalxColors.NebulaCyan.copy(alpha = 0.14f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.92f, size.height * 0.38f),
                    radius = size.width * 0.75f
                ),
                radius = size.width * 0.75f,
                center = Offset(size.width * 0.92f, size.height * 0.38f)
            )

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF4F46E5).copy(alpha = 0.15f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.35f, size.height * 0.92f),
                    radius = size.width * 0.80f
                ),
                radius = size.width * 0.80f,
                center = Offset(size.width * 0.35f, size.height * 0.92f)
            )

            stardustPoints.forEachIndexed { idx, (xFrac, yFrac, rad) ->
                val alpha = if (idx % 3 == 0) 0.45f else 0.24f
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
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val baseModifier = modifier
        .clip(shape)
        .background(
            Brush.linearGradient(
                colors = if (strong) {
                    listOf(Color(0xD9171D38), Color(0xCC0D1021))
                } else {
                    listOf(GalxColors.GlassFill, Color(0x880B0E1D))
                }
            )
        )
        .border(
            width = 1.dp,
            brush = Brush.verticalGradient(
                colors = listOf(GalxColors.GlassBorderTop, GalxColors.GlassBorderBottom)
            ),
            shape = shape
        )
        .let { if (onClick != null) it.clickable(onClick = onClick) else it }

    Box(modifier = baseModifier, content = content)
}

@Composable
fun PixelBadge(
    text: String,
    accent: Color = GalxColors.NebulaCyan,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = accent.copy(alpha = 0.16f),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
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
    Column(
        modifier = modifier
            .width(136.dp)
            .clickable(onClick = onClick)
    ) {
        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(2f / 3f),
            cornerRadius = 16.dp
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
                                Color(0x3306070D),
                                Color.Transparent,
                                Color(0xCC06070D)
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
                    accent = GalxColors.CosmicViolet,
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
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 24.dp,
            strong = true
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                GalxTab.entries.forEach { tab ->
                    val selected = tab == selectedTab
                    val tint = if (selected) GalxColors.NebulaCyan else GalxColors.MutedStarText
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                if (selected) GalxColors.CosmicViolet.copy(alpha = 0.22f)
                                else Color.Transparent
                            )
                            .clickable { onSelect(tab) }
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = tab.label,
                            tint = tint,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = tab.label,
                            fontFamily = PixelFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.sp,
                            letterSpacing = 0.6.sp,
                            color = tint
                        )
                        if (selected) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Box(
                                modifier = Modifier
                                    .size(width = 14.dp, height = 2.dp)
                                    .clip(CircleShape)
                                    .background(GalxColors.NebulaCyan)
                            )
                        }
                    }
                }
            }
        }
    }
}
