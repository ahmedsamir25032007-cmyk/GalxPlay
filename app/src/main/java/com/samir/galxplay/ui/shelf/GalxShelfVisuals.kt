package com.samir.galxplay.ui.shelf

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.ui.res.painterResource
import com.samir.galxplay.R
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocalMovies
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.samir.galxplay.engine.OkHttpGalxFetcher
import com.samir.galxplay.shelf.BookLeatherTheme
import com.samir.galxplay.shelf.CachedShelfMeta
import com.samir.galxplay.shelf.ShelfBook
import com.samir.galxplay.shelf.ShelfMediaKind
import com.samir.galxplay.ui.theme.BodyFontFamily
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

object AntiquePalette {
    val WoodObsidian = Color(0xFF120B07)
    val WoodWalnut = Color(0xFF23150D)
    val WoodMahogany = Color(0xFF352014)
    val WoodPlankTop = Color(0xFF4F321E)
    val WoodPlankEdge = Color(0xFF2C190E)
    val BrassBright = Color(0xFFE7C478)
    val BrassMid = Color(0xFFC59B49)
    val BrassDark = Color(0xFF6B4E1E)
    val ParchmentLight = Color(0xFFF3E7CE)
    val ParchmentWarm = Color(0xFFE6D4B1)
    val InkBrown = Color(0xFF26170E)
    val CreamText = Color(0xFFF6EBD4)
    val MutedBrassText = Color(0xFFBBA582)
    val WaxCrimson = Color(0xFF9F1D2B)
    val WaxHighlight = Color(0xFFD63B48)
    val LanternGlow = Color(0xFFFFCA6C)
    val EnvelopeDark = Color(0xFF1C120C)
    val EnvelopeBorder = Color(0xFF7D5D2B)
}

private data class DustMote(
    val x: Float,
    val y: Float,
    val radius: Float,
    val speed: Float,
    val phase: Float
)

@Composable
fun AntiqueWoodWallBackground(
    modifier: Modifier = Modifier,
    showLanternMotes: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    val motes = remember {
        val rng = Random(7781)
        List(26) {
            DustMote(
                x = rng.nextFloat(),
                y = rng.nextFloat(),
                radius = 1.2f + rng.nextFloat() * 2.1f,
                speed = 0.25f + rng.nextFloat() * 0.55f,
                phase = rng.nextFloat() * (2f * PI.toFloat())
            )
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "antiqueDust")
    val driftProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "dustDrift"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF1F120A),
                        Color(0xFF160D08),
                        Color(0xFF0E0805)
                    )
                )
            )
    ) {
        // Procedural wood-grain planks + overhead warm golden lantern beam + floating dust motes
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            if (w <= 0f || h <= 0f) return@Canvas

            // Vertical carved wood wall planks
            val plankCount = 7
            val plankW = w / plankCount
            for (i in 0 until plankCount) {
                val x = i * plankW
                val shade = if (i % 2 == 0) Color(0x143D2515) else Color(0x0E24140B)
                drawRect(
                    color = shade,
                    topLeft = Offset(x, 0f),
                    size = Size(plankW, h)
                )
                // Plank seam groove
                drawLine(
                    color = Color(0x52050302),
                    start = Offset(x, 0f),
                    end = Offset(x, h),
                    strokeWidth = 1.4.dp.toPx()
                )
                drawLine(
                    color = Color(0x18D8AF68),
                    start = Offset(x + 1.5.dp.toPx(), 0f),
                    end = Offset(x + 1.5.dp.toPx(), h),
                    strokeWidth = 0.7.dp.toPx()
                )
                // Subtle organic grain arcs
                for (g in 1..3) {
                    val gx = x + plankW * (0.22f * g)
                    drawLine(
                        color = Color(0x0D000000),
                        start = Offset(gx, 0f),
                        end = Offset(gx + 6f, h),
                        strokeWidth = 1.dp.toPx()
                    )
                }
            }

            // Warm overhead antique brass lantern glow
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        AntiquePalette.LanternGlow.copy(alpha = 0.22f),
                        AntiquePalette.BrassMid.copy(alpha = 0.08f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.5f, h * 0.08f),
                    radius = w * 0.98f
                )
            )

            // Soft vignette on edges for dramatic museum depth
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0x55060302),
                        Color.Transparent,
                        Color.Transparent,
                        Color(0xA6060302)
                    )
                )
            )

            if (showLanternMotes) {
                val t = driftProgress * (2f * PI.toFloat())
                motes.forEach { m ->
                    val px = ((m.x + sin(t + m.phase) * 0.025f) * w).coerceIn(0f, w)
                    val py = (((m.y - driftProgress * m.speed) % 1f + 1f) % 1f) * h
                    val alpha = (0.14f + 0.22f * (0.5f + 0.5f * sin(t * 2f + m.phase))) *
                        (1f - (py / h) * 0.45f)
                    drawCircle(
                        color = AntiquePalette.LanternGlow.copy(alpha = alpha.coerceIn(0.03f, 0.42f)),
                        radius = m.radius.dp.toPx(),
                        center = Offset(px, py)
                    )
                }
            }
        }

        content()
    }
}

@Composable
fun AntiqueDoorPanel(
    title: String,
    subtitle: String,
    badge: String,
    icon: ImageVector,
    hingeOnLeft: Boolean,
    openProgress: Float,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val swingAngle = if (hingeOnLeft) -76f * openProgress else 76f * openProgress
    val pivotX = if (hingeOnLeft) 0.03f else 0.97f

    Box(
        modifier = modifier
            .aspectRatio(0.56f)
            .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp, bottomStart = 8.dp, bottomEnd = 8.dp))
            .background(Color(0xFF070403)) // Warm illuminated library void behind the swinging door
            .border(
                width = 2.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        AntiquePalette.BrassBright.copy(alpha = 0.72f),
                        AntiquePalette.BrassDark.copy(alpha = 0.55f),
                        Color(0xFF2B190E)
                    )
                ),
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp, bottomStart = 8.dp, bottomEnd = 8.dp)
            )
    ) {
        // Warm golden hall light peeking from inside when the door swings open
        if (openProgress > 0.02f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                AntiquePalette.LanternGlow.copy(alpha = 0.55f * openProgress),
                                AntiquePalette.BrassMid.copy(alpha = 0.22f * openProgress),
                                Color(0xFF0D0704)
                            )
                        )
                    )
            )
        }

        // The 3D Swinging Carved Wooden Door Leaf
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(5.dp)
                .graphicsLayer {
                    transformOrigin = TransformOrigin(pivotX, 0.5f)
                    rotationY = swingAngle
                    cameraDistance = 16f * density
                }
                .clip(RoundedCornerShape(topStart = 23.dp, topEnd = 23.dp, bottomStart = 5.dp, bottomEnd = 5.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF472A18),
                            Color(0xFF331D10),
                            Color(0xFF24140B)
                        )
                    )
                )
                .border(
                    width = 1.2.dp,
                    color = AntiquePalette.BrassMid.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(topStart = 23.dp, topEnd = 23.dp, bottomStart = 5.dp, bottomEnd = 5.dp)
                )
                .clickable(onClick = onClick)
        ) {
            // Carved inner molding rectangles & brass hinges
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val pad = 11.dp.toPx()

                // Upper recessed carved panel
                drawRoundRect(
                    color = Color(0x360C0603),
                    topLeft = Offset(pad, pad + 6.dp.toPx()),
                    size = Size(w - pad * 2, h * 0.46f),
                    cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx())
                )
                drawRoundRect(
                    color = AntiquePalette.BrassMid.copy(alpha = 0.30f),
                    topLeft = Offset(pad, pad + 6.dp.toPx()),
                    size = Size(w - pad * 2, h * 0.46f),
                    cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
                    style = Stroke(width = 1.dp.toPx())
                )

                // Lower recessed carved panel
                val lowerTop = h * 0.58f
                drawRoundRect(
                    color = Color(0x360C0603),
                    topLeft = Offset(pad, lowerTop),
                    size = Size(w - pad * 2, h - lowerTop - pad),
                    cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                )
                drawRoundRect(
                    color = AntiquePalette.BrassMid.copy(alpha = 0.24f),
                    topLeft = Offset(pad, lowerTop),
                    size = Size(w - pad * 2, h - lowerTop - pad),
                    cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
                    style = Stroke(width = 0.9.dp.toPx())
                )

                // Brass door knob & keyhole plate on inner edge
                val handleX = if (hingeOnLeft) w - 18.dp.toPx() else 18.dp.toPx()
                val handleY = h * 0.53f
                drawRoundRect(
                    color = AntiquePalette.BrassDark,
                    topLeft = Offset(handleX - 4.dp.toPx(), handleY - 14.dp.toPx()),
                    size = Size(8.dp.toPx(), 28.dp.toPx()),
                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFFFE7A8), AntiquePalette.BrassMid, AntiquePalette.BrassDark),
                        center = Offset(handleX - 1.dp.toPx(), handleY - 4.dp.toPx()),
                        radius = 7.dp.toPx()
                    ),
                    radius = 5.5.dp.toPx(),
                    center = Offset(handleX, handleY - 3.dp.toPx())
                )
            }

            // Engraved Brass Nameplate centered on upper panel
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp, vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(top = 10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        accent.copy(alpha = 0.28f),
                                        Color(0xFF1A0F08)
                                    )
                                )
                            )
                            .border(1.dp, AntiquePalette.BrassBright.copy(alpha = 0.6f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = AntiquePalette.BrassBright,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    // Engraved brass plaque
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFF1A100A),
                        border = BorderStroke(
                            1.dp,
                            Brush.linearGradient(
                                colors = listOf(
                                    AntiquePalette.BrassBright.copy(alpha = 0.85f),
                                    AntiquePalette.BrassDark.copy(alpha = 0.55f)
                                )
                            )
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = title,
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.5.sp,
                                letterSpacing = 1.2.sp,
                                color = AntiquePalette.BrassBright,
                                textAlign = TextAlign.Center,
                                maxLines = 1
                            )
                            Text(
                                text = subtitle,
                                fontFamily = BodyFontFamily,
                                fontSize = 10.5.sp,
                                color = AntiquePalette.MutedBrassText,
                                textAlign = TextAlign.Center,
                                maxLines = 1
                            )
                        }
                    }
                }

                // Bottom brass archive count pill
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color(0x66120B07),
                    border = BorderStroke(0.8.dp, AntiquePalette.BrassMid.copy(alpha = 0.48f)),
                    modifier = Modifier.padding(bottom = 8.dp)
                ) {
                    Text(
                        text = badge,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 10.5.sp,
                        color = AntiquePalette.CreamText,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun MakeYourShelfDoorPlaque(
    customShelfCount: Int,
    totalCustomBooks: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFF28170E),
        border = BorderStroke(
            1.25.dp,
            Brush.linearGradient(
                colors = listOf(
                    AntiquePalette.BrassBright.copy(alpha = 0.85f),
                    AntiquePalette.BrassDark.copy(alpha = 0.45f),
                    AntiquePalette.BrassBright.copy(alpha = 0.72f)
                )
            )
        ),
        modifier = modifier
            .fillMaxWidth()
            .shadow(10.dp, RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFF392114),
                            Color(0xFF26150C),
                            Color(0xFF361F12)
                        )
                    )
                )
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    AntiquePalette.BrassMid.copy(alpha = 0.34f),
                                    Color(0xFF1A0E08)
                                )
                            )
                        )
                        .border(1.dp, AntiquePalette.BrassBright.copy(alpha = 0.65f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = AntiquePalette.BrassBright,
                        modifier = Modifier.size(21.dp)
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "MAKE YOUR SHELF",
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.5.sp,
                        letterSpacing = 1.1.sp,
                        color = AntiquePalette.BrassBright
                    )
                    Text(
                        text = if (customShelfCount == 0) {
                            "Craft personal shelves & bind your own picks"
                        } else {
                            "$customShelfCount Personal ${if (customShelfCount == 1) "Shelf" else "Shelves"} · $totalCustomBooks Bound Books"
                        },
                        fontFamily = BodyFontFamily,
                        fontSize = 11.5.sp,
                        color = AntiquePalette.MutedBrassText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = AntiquePalette.BrassMid.copy(alpha = 0.22f),
                border = BorderStroke(0.9.dp, AntiquePalette.BrassBright.copy(alpha = 0.65f))
            ) {
                Text(
                    text = if (customShelfCount == 0) "CREATE" else "OPEN",
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.5.sp,
                    color = AntiquePalette.BrassBright,
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
                )
            }
        }
    }
}

/**
 * Exact rotated vertical text layout so book titles have full spine height (135-150dp)
 * without clipping or awkward line wraps.
 */
private fun Modifier.verticalSpineText(): Modifier = this.layout { measurable, constraints ->
    val placeable = measurable.measure(
        constraints.copy(
            minWidth = constraints.minHeight,
            maxWidth = constraints.maxHeight,
            minHeight = constraints.minWidth,
            maxHeight = constraints.maxWidth
        )
    )
    layout(placeable.height, placeable.width) {
        placeable.placeWithLayer(
            x = (placeable.height - placeable.width) / 2,
            y = (placeable.width - placeable.height) / 2
        ) {
            rotationZ = -90f
        }
    }
}

@Composable
fun AntiqueBookSpine(
    book: ShelfBook,
    isWatched: Boolean,
    isHighlighted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val theme = book.leatherTheme
    val spineWidth = (54f * book.widthFactor).dp
    val spineHeight = (204f * book.heightFactor).dp
    val liftDp by animateFloatAsState(
        targetValue = if (isHighlighted) -14f else 0f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = 360f),
        label = "bookLift"
    )

    Box(
        modifier = modifier
            .width(spineWidth)
            .height(216.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Box(
            modifier = Modifier
                .width(spineWidth)
                .height(spineHeight)
                .offset { IntOffset(0, liftDp.roundToInt()) }
                .shadow(
                    elevation = if (isHighlighted) 14.dp else 6.dp,
                    shape = RoundedCornerShape(topStart = 5.dp, topEnd = 5.dp, bottomStart = 2.dp, bottomEnd = 2.dp)
                )
                .clip(RoundedCornerShape(topStart = 5.dp, topEnd = 5.dp, bottomStart = 2.dp, bottomEnd = 2.dp))
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            theme.spineDark,
                            theme.spineHighlight,
                            theme.spineMid,
                            theme.spineDark
                        )
                    )
                )
                .border(
                    width = if (isHighlighted) 1.6.dp else 0.75.dp,
                    color = if (isHighlighted) AntiquePalette.LanternGlow else theme.foilGold.copy(alpha = 0.34f),
                    shape = RoundedCornerShape(topStart = 5.dp, topEnd = 5.dp, bottomStart = 2.dp, bottomEnd = 2.dp)
                )
                .clickable(onClick = onClick)
        ) {
            // Embossed leather ridges, gold foil horizontal bands & top page edge highlight
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Top & bottom double gold foil ridges
                val bandYs = listOf(22.dp.toPx(), 26.dp.toPx(), h - 25.dp.toPx(), h - 21.dp.toPx())
                bandYs.forEach { y ->
                    drawLine(
                        color = theme.foilGold.copy(alpha = 0.55f),
                        start = Offset(4.dp.toPx(), y),
                        end = Offset(w - 4.dp.toPx(), y),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                // Subtle 3D cylindrical spine sheen on left & shadow on right
                drawRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.34f),
                            Color.White.copy(alpha = 0.14f),
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.42f)
                        )
                    )
                )

                // Golden highlight aura if selected by Compass or Index
                if (isHighlighted) {
                    drawRect(
                        color = AntiquePalette.LanternGlow.copy(alpha = 0.16f)
                    )
                }
            }

            // Golden silk ribbon bookmark peeking at top-right if Watched
            if (isWatched) {
                Canvas(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(end = 5.dp)
                        .size(width = 9.dp, height = 20.dp)
                ) {
                    val path = Path().apply {
                        moveTo(0f, 0f)
                        lineTo(size.width, 0f)
                        lineTo(size.width, size.height)
                        lineTo(size.width * 0.5f, size.height * 0.72f)
                        lineTo(0f, size.height)
                        close()
                    }
                    drawPath(path = path, color = AntiquePalette.WaxHighlight)
                    drawPath(
                        path = path,
                        color = AntiquePalette.BrassBright.copy(alpha = 0.85f),
                        style = Stroke(width = 0.7.dp.toPx())
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vertical = 5.dp, horizontal = 3.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Embossed catalog number
                Text(
                    text = book.number.toString().padStart(2, '0'),
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    color = theme.foilGold.copy(alpha = 0.92f),
                    maxLines = 1
                )

                // Crisp Vertical Gold-Foil Book Title (smart auto-fit so long titles don't cut off)
                val titleLen = book.title.length
                val titleSp = when {
                    titleLen <= 14 -> 11.5.sp
                    titleLen <= 20 -> 10.0.sp
                    titleLen <= 26 -> 8.8.sp
                    else -> 8.0.sp
                }
                val titleTracking = when {
                    titleLen <= 14 -> 0.7.sp
                    titleLen <= 20 -> 0.35.sp
                    else -> 0.1.sp
                }
                val titleMaxLines = if (titleLen > 24) 2 else 1
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = book.title.uppercase(),
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        fontSize = titleSp,
                        lineHeight = (titleSp.value + 1.5f).sp,
                        letterSpacing = titleTracking,
                        color = AntiquePalette.CreamText,
                        textAlign = TextAlign.Center,
                        maxLines = titleMaxLines,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.verticalSpineText()
                    )
                }

                // Short release year at spine foot
                Text(
                    text = book.year.take(4).ifBlank { "★" },
                    fontFamily = BodyFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 8.5.sp,
                    color = theme.foilGold.copy(alpha = 0.78f),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun WoodenShelfPlank(modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth()) {
        // Upper beveled walnut surface
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF634028),
                            AntiquePalette.WoodPlankTop
                        )
                    )
                )
        )
        // Thick carved front shelf fascia with warm highlight line
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(14.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF422717),
                            AntiquePalette.WoodPlankEdge,
                            Color(0xFF1A0E07)
                        )
                    )
                )
                .drawBehind {
                    drawLine(
                        color = AntiquePalette.BrassMid.copy(alpha = 0.25f),
                        start = Offset(0f, 1.dp.toPx()),
                        end = Offset(size.width, 1.dp.toPx()),
                        strokeWidth = 0.8.dp.toPx()
                    )
                }
        )
        // Soft drop shadow cast beneath the shelf onto the wood wall
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xA8040201),
                            Color.Transparent
                        )
                    )
                )
        )
    }
}

@Composable
fun BrassShelfHeaderPlaque(
    rangeLabel: String,
    title: String,
    watchedCount: Int,
    totalCount: Int,
    trailingAction: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = Color(0xFF28180E),
                border = BorderStroke(0.9.dp, AntiquePalette.BrassMid.copy(alpha = 0.65f))
            ) {
                Text(
                    text = rangeLabel,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    color = AntiquePalette.BrassBright,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                )
            }
            Text(
                text = title,
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = AntiquePalette.CreamText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (totalCount > 0) {
                Text(
                    text = "$watchedCount/$totalCount",
                    fontFamily = BodyFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                    color = AntiquePalette.MutedBrassText
                )
            }
            trailingAction?.invoke()
        }
    }
}

/**
 * Showstopper "Chitir kham theke chiti" (Collectible Cinema Card sliding upward out of
 * an antique square collector's slipcase / envelope) with Wax Seal & 1-tap GalxPlay launch.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AntiqueEnvelopeRevealOverlay(
    book: ShelfBook,
    meta: CachedShelfMeta?,
    isLoadingMeta: Boolean,
    isWatched: Boolean,
    customShelfId: String?,
    onToggleWatched: () -> Unit,
    onWatchInGalxPlay: () -> Unit,
    onPinToMyShelf: () -> Unit,
    onEditCustomNote: (() -> Unit)? = null,
    onRemoveFromCustomShelf: (() -> Unit)? = null,
    onClaimTicket: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current

    // 2-stage smooth tactile choreography: envelope enters -> collectible card glides out upward
    val envelopeEntrance = remember(book.id) { Animatable(0f) }
    val cardSlideOut = remember(book.id) { Animatable(0f) }

    LaunchedEffect(book.id) {
        envelopeEntrance.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing)
        )
        cardSlideOut.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = 0.74f,
                stiffness = Spring.StiffnessLow
            )
        )
    }

    val waxScale by animateFloatAsState(
        targetValue = if (isWatched) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.52f, stiffness = 420f),
        label = "waxSealPop"
    )

    val posterUrl = meta?.posterUrl?.takeIf { it.isNotBlank() }
        ?: book.posterUrlOverride.takeIf { it.isNotBlank() }
        ?: if (book.imdbId.startsWith("tt")) "https://images.metahub.space/poster/medium/${book.imdbId}/img" else ""
    val displayRating = meta?.imdbRating?.takeIf { it.isNotBlank() } ?: book.ratingHint
    val displayHook = book.hook.ifBlank { meta?.overview.orEmpty() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.78f * envelopeEntrance.value))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Envelope + Sliding Collectible Cinema Card Stack
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        val s = 0.88f + 0.12f * envelopeEntrance.value
                        scaleX = s
                        scaleY = s
                        alpha = envelopeEntrance.value
                    },
                contentAlignment = Alignment.BottomCenter
            ) {
                // Back inside flap of the square collector's slipcase
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xFF281910),
                                    Color(0xFF170E09)
                                )
                            )
                        )
                        .border(1.dp, AntiquePalette.EnvelopeBorder.copy(alpha = 0.7f), RoundedCornerShape(22.dp))
                )

                // THE COLLECTIBLE CINEMA CARD (Glides upward out of the envelope!)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp)
                        .padding(bottom = 52.dp)
                        .graphicsLayer {
                            translationY = (1f - cardSlideOut.value) * 145.dp.toPx()
                            rotationZ = (1f - cardSlideOut.value) * -2.2f
                            alpha = (0.2f + 0.8f * cardSlideOut.value).coerceIn(0f, 1f)
                        }
                ) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color(0xFF1E140E),
                        border = BorderStroke(
                            1.4.dp,
                            Brush.linearGradient(
                                colors = listOf(
                                    AntiquePalette.BrassBright,
                                    AntiquePalette.BrassDark,
                                    AntiquePalette.BrassBright.copy(alpha = 0.7f)
                                )
                            )
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(18.dp, RoundedCornerShape(20.dp))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            book.leatherTheme.spineMid.copy(alpha = 0.42f),
                                            Color(0xFF1A110C),
                                            Color(0xFF140C08)
                                        )
                                    )
                                )
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Top meta strip: Catalog # + Type + Close
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(7.dp),
                                        color = AntiquePalette.BrassMid.copy(alpha = 0.22f),
                                        border = BorderStroke(0.8.dp, AntiquePalette.BrassBright.copy(alpha = 0.6f))
                                    ) {
                                        Text(
                                            text = "#${book.number.toString().padStart(2, '0')} · ${book.kind.label.uppercase()}",
                                            fontFamily = FontFamily.Serif,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 10.sp,
                                            color = AntiquePalette.BrassBright,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                    if (book.country.isNotBlank() && !book.country.equals("Hollywood", true) && !book.country.equals("International", true)) {
                                        Text(
                                            text = book.country,
                                            fontFamily = BodyFontFamily,
                                            fontSize = 11.sp,
                                            color = AntiquePalette.MutedBrassText
                                        )
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.08f))
                                        .clickable(onClick = onDismiss),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Close card",
                                        tint = AntiquePalette.CreamText,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }

                            // Poster + Rating + Title Row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                // Framed Collectible Poster
                                Box(
                                    modifier = Modifier
                                        .width(106.dp)
                                        .aspectRatio(2f / 3f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(book.leatherTheme.spineDark)
                                        .border(1.2.dp, AntiquePalette.BrassMid.copy(alpha = 0.6f), RoundedCornerShape(12.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (posterUrl.isNotBlank()) {
                                        val req = remember(posterUrl) {
                                            ImageRequest.Builder(context)
                                                .data(posterUrl)
                                                .crossfade(true)
                                                .addHeader("User-Agent", OkHttpGalxFetcher.DEFAULT_USER_AGENT)
                                                .build()
                                        }
                                        AsyncImage(
                                            model = req,
                                            contentDescription = book.title,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    } else {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier.padding(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (book.kind == ShelfMediaKind.MOVIE) Icons.Rounded.LocalMovies else Icons.Rounded.Tv,
                                                contentDescription = null,
                                                tint = AntiquePalette.BrassBright,
                                                modifier = Modifier.size(28.dp)
                                            )
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = book.title,
                                                fontFamily = FontFamily.Serif,
                                                fontSize = 10.sp,
                                                color = AntiquePalette.CreamText,
                                                textAlign = TextAlign.Center,
                                                maxLines = 3,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }

                                    if (isLoadingMeta && posterUrl.isBlank()) {
                                        CircularProgressIndicator(
                                            color = AntiquePalette.BrassBright,
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }

                                // Details column
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(7.dp)
                                ) {
                                    Text(
                                        text = book.title,
                                        fontFamily = FontFamily.Serif,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp,
                                        lineHeight = 22.sp,
                                        color = AntiquePalette.CreamText
                                    )

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        if (displayRating.isNotBlank()) {
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = Color(0xFF3A280A),
                                                border = BorderStroke(0.8.dp, AntiquePalette.LanternGlow.copy(alpha = 0.7f))
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Star,
                                                        contentDescription = null,
                                                        tint = AntiquePalette.LanternGlow,
                                                        modifier = Modifier.size(13.dp)
                                                    )
                                                    Text(
                                                        text = displayRating,
                                                        fontFamily = BodyFontFamily,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 12.sp,
                                                        color = AntiquePalette.LanternGlow
                                                    )
                                                }
                                            }
                                        }
                                        if (book.year.isNotBlank()) {
                                            Text(
                                                text = book.year,
                                                fontFamily = BodyFontFamily,
                                                fontWeight = FontWeight.Medium,
                                                fontSize = 12.5.sp,
                                                color = AntiquePalette.MutedBrassText
                                            )
                                        }
                                    }

                                    // Genre chips
                                    if (book.genres.isNotEmpty()) {
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            book.genres.take(3).forEach { genre ->
                                                Surface(
                                                    shape = RoundedCornerShape(999.dp),
                                                    color = Color.White.copy(alpha = 0.06f),
                                                    border = BorderStroke(0.7.dp, AntiquePalette.BrassMid.copy(alpha = 0.35f))
                                                ) {
                                                    Text(
                                                        text = genre,
                                                        fontFamily = BodyFontFamily,
                                                        fontSize = 10.5.sp,
                                                        color = AntiquePalette.CreamText,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    if (displayHook.isNotBlank()) {
                                        Text(
                                            text = displayHook,
                                            fontFamily = BodyFontFamily,
                                            fontSize = 12.sp,
                                            lineHeight = 17.sp,
                                            color = AntiquePalette.MutedBrassText,
                                            maxLines = 4,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }

                            // Personal handwritten note (if custom book has a note)
                            if (book.customNote.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = AntiquePalette.ParchmentWarm.copy(alpha = 0.12f),
                                    border = BorderStroke(0.75.dp, AntiquePalette.BrassMid.copy(alpha = 0.35f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "“${book.customNote}”",
                                        fontFamily = FontFamily.Serif,
                                        fontStyle = FontStyle.Italic,
                                        fontSize = 12.sp,
                                        color = AntiquePalette.ParchmentLight,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                            }

                            // Primary Action: Watch directly in GalxPlay
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color.Transparent,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(
                                                Color(0xFFD9A648),
                                                Color(0xFFEBC87A),
                                                Color(0xFFC58F32)
                                            )
                                        )
                                    )
                                    .clickable(onClick = onWatchInGalxPlay)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 12.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PlayArrow,
                                        contentDescription = null,
                                        tint = AntiquePalette.InkBrown,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Watch in GalxPlay",
                                        fontFamily = BodyFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = AntiquePalette.InkBrown
                                    )
                                }
                            }

                            // Secondary actions: Mark Watched (Wax Seal) + Pin to My Shelf / Custom Controls
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isWatched) AntiquePalette.WaxCrimson.copy(alpha = 0.32f) else Color.White.copy(alpha = 0.06f),
                                    border = BorderStroke(
                                        1.dp,
                                        if (isWatched) AntiquePalette.WaxHighlight else AntiquePalette.BrassMid.copy(alpha = 0.42f)
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable(onClick = onToggleWatched)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = if (isWatched) Icons.Rounded.Verified else Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = if (isWatched) AntiquePalette.BrassBright else AntiquePalette.CreamText,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = if (isWatched) "Watched" else "Mark Watched",
                                            fontFamily = BodyFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 12.sp,
                                            color = AntiquePalette.CreamText,
                                            maxLines = 1
                                        )
                                    }
                                }

                                if (customShelfId == null) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color.White.copy(alpha = 0.06f),
                                        border = BorderStroke(1.dp, AntiquePalette.BrassMid.copy(alpha = 0.42f)),
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable(onClick = onPinToMyShelf)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                                            horizontalArrangement = Arrangement.Center,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.BookmarkAdd,
                                                contentDescription = null,
                                                tint = AntiquePalette.BrassBright,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(5.dp))
                                            Text(
                                                text = "+ My Shelf",
                                                fontFamily = BodyFontFamily,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 12.sp,
                                                color = AntiquePalette.CreamText,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                } else {
                                    if (onEditCustomNote != null) {
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = Color.White.copy(alpha = 0.06f),
                                            border = BorderStroke(1.dp, AntiquePalette.BrassMid.copy(alpha = 0.42f)),
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(12.dp))
                                                .clickable(onClick = onEditCustomNote)
                                        ) {
                                            Box(
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Edit,
                                                    contentDescription = "Edit note",
                                                    tint = AntiquePalette.BrassBright,
                                                    modifier = Modifier.size(17.dp)
                                                )
                                            }
                                        }
                                    }
                                    if (onRemoveFromCustomShelf != null) {
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = Color(0x28F87171),
                                            border = BorderStroke(1.dp, Color(0x88F87171)),
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(12.dp))
                                                .clickable(onClick = onRemoveFromCustomShelf)
                                        ) {
                                            Box(
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.DeleteOutline,
                                                    contentDescription = "Remove book",
                                                    tint = Color(0xFFFCA5A5),
                                                    modifier = Modifier.size(17.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            if (isWatched && onClaimTicket != null) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = AntiquePalette.BrassMid.copy(alpha = 0.22f),
                                    border = BorderStroke(1.dp, AntiquePalette.BrassBright.copy(alpha = 0.72f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable(onClick = onClaimTicket)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(vertical = 9.dp, horizontal = 10.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.ConfirmationNumber,
                                            contentDescription = null,
                                            tint = AntiquePalette.BrassBright,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Claim Collectible Cinema Ticket",
                                            fontFamily = FontFamily.Serif,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = AntiquePalette.BrassBright
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Animated Crimson-Gold Antique Wax Seal Stamp on top-right corner when Watched
                    if (waxScale > 0.02f) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 42.dp, end = 10.dp)
                                .graphicsLayer {
                                    scaleX = waxScale
                                    scaleY = waxScale
                                    rotationZ = -14f
                                }
                        ) {
                            AntiqueWaxSealBadge()
                        }
                    }
                }

                // Front Pocket of the Square Antique Collector's Envelope (V-notch lip + golden seal)
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(82.dp)
                ) {
                    val w = size.width
                    val h = size.height
                    val corner = 20.dp.toPx()

                    // Front pocket silhouette with elegant vintage V-cut opening
                    val pocketPath = Path().apply {
                        moveTo(0f, 10.dp.toPx())
                        lineTo(w * 0.34f, 10.dp.toPx())
                        quadraticTo(w * 0.50f, 34.dp.toPx(), w * 0.66f, 10.dp.toPx())
                        lineTo(w, 10.dp.toPx())
                        lineTo(w, h - corner)
                        quadraticTo(w, h, w - corner, h)
                        lineTo(corner, h)
                        quadraticTo(0f, h, 0f, h - corner)
                        close()
                    }
                    drawPath(
                        path = pocketPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF3A2315),
                                Color(0xFF23140B),
                                Color(0xFF180D07)
                            )
                        )
                    )
                    drawPath(
                        path = pocketPath,
                        color = AntiquePalette.BrassBright.copy(alpha = 0.68f),
                        style = Stroke(width = 1.4.dp.toPx())
                    )

                    // Small embossed golden rivet clasp at bottom-center of envelope
                    val cx = w * 0.5f
                    val cy = h * 0.60f
                    drawCircle(
                        color = AntiquePalette.BrassDark,
                        radius = 12.dp.toPx(),
                        center = Offset(cx, cy)
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(AntiquePalette.BrassBright, AntiquePalette.BrassMid, AntiquePalette.BrassDark),
                            center = Offset(cx - 2.dp.toPx(), cy - 2.dp.toPx()),
                            radius = 10.dp.toPx()
                        ),
                        radius = 9.5.dp.toPx(),
                        center = Offset(cx, cy)
                    )
                }

                // Subtle embossed envelope watermark label
                Text(
                    text = "GALX ARCHIVE FOLIO",
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 9.sp,
                    letterSpacing = 2.sp,
                    color = AntiquePalette.BrassMid.copy(alpha = 0.72f),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun AntiqueWaxSealBadge() {
    Box(
        modifier = Modifier.size(60.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width * 0.5f
            val cy = size.height * 0.5f
            val baseR = size.minDimension * 0.44f
            // Organic scalloped wax perimeter
            val path = Path()
            val lobes = 14
            for (i in 0 until lobes * 3) {
                val angle = (i.toFloat() / (lobes * 3)) * 2f * PI.toFloat()
                val wobble = baseR + sin(angle * lobes) * 2.2.dp.toPx()
                val px = cx + cos(angle) * wobble
                val py = cy + sin(angle) * wobble
                if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
            }
            path.close()
            drawPath(
                path = path,
                brush = Brush.radialGradient(
                    colors = listOf(
                        AntiquePalette.WaxHighlight,
                        AntiquePalette.WaxCrimson,
                        Color(0xFF5C0E17)
                    ),
                    center = Offset(cx - 4.dp.toPx(), cy - 4.dp.toPx()),
                    radius = baseR * 1.25f
                )
            )
            drawCircle(
                color = AntiquePalette.BrassBright.copy(alpha = 0.78f),
                radius = baseR * 0.72f,
                center = Offset(cx, cy),
                style = Stroke(width = 1.2.dp.toPx())
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                tint = AntiquePalette.BrassBright,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "SEEN",
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 8.sp,
                letterSpacing = 0.8.sp,
                color = AntiquePalette.BrassBright
            )
        }
    }
}

@Composable
fun RealisticAntiqueDoorsStage(
    watchedMovies: Int,
    watchedSeries: Int,
    customShelfCount: Int,
    totalCustomBooks: Int,
    leftDoorProgress: Float,
    rightDoorProgress: Float,
    doorZoom: Float,
    soundEnabled: Boolean,
    onOpenMovies: () -> Unit,
    onOpenSeries: () -> Unit,
    onOpenMakeYourShelf: () -> Unit,
    onToggleSound: () -> Unit,
    onClose: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "antiqueDoorAtmosphere")
    val lanternPulse by infiniteTransition.animateFloat(
        initialValue = 0.86f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "lanternPulse"
    )
    val dustDrift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 15000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "doorDustDrift"
    )
    val motes = remember {
        val rng = Random(5109)
        List(22) {
            DustMote(
                x = rng.nextFloat(),
                y = rng.nextFloat(),
                radius = 1.1f + rng.nextFloat() * 1.9f,
                speed = 0.22f + rng.nextFloat() * 0.48f,
                phase = rng.nextFloat() * (2f * PI.toFloat())
            )
        }
    }

    val anyOpen = maxOf(leftDoorProgress, rightDoorProgress)
    val doorwayOuterShape = RoundedCornerShape(topStart = 42.dp, topEnd = 42.dp, bottomStart = 6.dp, bottomEnd = 6.dp)
    val doorwayInnerShape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp, bottomStart = 3.dp, bottomEnd = 3.dp)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF120A06))
    ) {
        // LAYER 1: Real Smoked Walnut Wooden Wall Texture
        Image(
            painter = painterResource(id = R.drawable.galx_wood_dark),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = doorZoom
                    scaleY = doorZoom
                }
        )

        // LAYER 2: Architectural Wall Paneling, Twin Glowing Lanterns & Floating Dust
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = doorZoom
                    scaleY = doorZoom
                }
        ) {
            val w = size.width
            val h = size.height

            // Carved vertical timber wainscoting grooves on the wall
            val plankCount = 8
            val plankW = w / plankCount
            for (i in 1 until plankCount) {
                val x = i * plankW
                drawLine(
                    color = Color(0x66060302),
                    start = Offset(x, 0f),
                    end = Offset(x, h),
                    strokeWidth = 1.6.dp.toPx()
                )
                drawLine(
                    color = Color(0x1AE7C478),
                    start = Offset(x + 1.5.dp.toPx(), 0f),
                    end = Offset(x + 1.5.dp.toPx(), h),
                    strokeWidth = 0.7.dp.toPx()
                )
            }

            // Rich ambient museum vignette
            drawRect(
                brush = Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.00f to Color(0xAA070402),
                        0.18f to Color(0x28070402),
                        0.76f to Color(0x36070402),
                        1.00f to Color(0xCC060302)
                    )
                )
            )

            // Warm overhead golden lantern beam illuminating the archway
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFFCF75).copy(alpha = 0.24f * lanternPulse),
                        Color(0xFFC8832E).copy(alpha = 0.08f * lanternPulse),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.5f, h * 0.16f),
                    radius = w * 0.92f
                )
            )

            // Left & Right wall-mounted glowing vintage lanterns
            val lanternY = h * 0.34f
            drawAntiqueWallLantern(cx = w * 0.048f, cy = lanternY, pulse = lanternPulse)
            drawAntiqueWallLantern(cx = w * 0.952f, cy = lanternY, pulse = lanternPulse)

            // Gently rising golden dust motes in the warm lantern light
            val t = dustDrift * (2f * PI.toFloat())
            motes.forEach { m ->
                val px = ((m.x + sin(t + m.phase) * 0.022f) * w).coerceIn(0f, w)
                val py = (((m.y - dustDrift * m.speed) % 1f + 1f) % 1f) * h
                val a = (0.12f + 0.22f * (0.5f + 0.5f * sin(t * 2f + m.phase))).coerceIn(0.04f, 0.36f)
                drawCircle(
                    color = AntiquePalette.LanternGlow.copy(alpha = a),
                    radius = m.radius.dp.toPx(),
                    center = Offset(px, py)
                )
            }
        }

        // LAYER 3: Structured Architectural Doorway Layout (100% aligned on every phone)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .graphicsLayer {
                    scaleX = doorZoom
                    scaleY = doorZoom
                },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Minimal Floating Antique Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color(0xB8180E08),
                    border = BorderStroke(0.9.dp, AntiquePalette.BrassMid.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onClose)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Exit Galx Shelf",
                            tint = AntiquePalette.CreamText,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "GALX SHELF",
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        letterSpacing = 3.sp,
                        color = AntiquePalette.BrassBright
                    )
                    Text(
                        text = "TAP A DOOR TO ENTER",
                        fontFamily = BodyFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 9.5.sp,
                        letterSpacing = 1.6.sp,
                        color = AntiquePalette.MutedBrassText
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = Color(0xB8180E08),
                    border = BorderStroke(0.9.dp, AntiquePalette.BrassMid.copy(alpha = 0.65f)),
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onToggleSound)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (soundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                            contentDescription = "Toggle library sounds",
                            tint = if (soundEnabled) AntiquePalette.BrassBright else AntiquePalette.MutedBrassText,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // GRAND ARCHED HARDWOOD DOORWAY + KEYSTONE CROWN
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                // Carved Outer Wooden Arch Jamb Frame
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 10.dp)
                        .shadow(22.dp, doorwayOuterShape)
                        .clip(doorwayOuterShape)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0xFF3E2414),
                                    Color(0xFF28160C),
                                    Color(0xFF1A0E07)
                                )
                            )
                        )
                        .border(
                            width = 2.dp,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    AntiquePalette.BrassBright.copy(alpha = 0.78f),
                                    AntiquePalette.BrassDark.copy(alpha = 0.58f),
                                    Color(0xFF26140A)
                                )
                            ),
                            shape = doorwayOuterShape
                        )
                        .padding(start = 11.dp, end = 11.dp, top = 12.dp, bottom = 6.dp)
                ) {
                    // Inner Recessed Door Opening (contains Warm Illuminated Hall + Twin 3D Swinging Doors)
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(doorwayInnerShape)
                            .background(Color(0xFF0A0503))
                            .border(1.dp, Color(0x88050201), doorwayInnerShape)
                    ) {
                        // A) Warm Glowing Antique Library Hall visible behind the swinging doors
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height
                            val boost = 0.25f + 0.75f * anyOpen

                            // Golden interior chandelier radiance
                            drawRect(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        Color(0xFFFFE199).copy(alpha = (0.78f * boost).coerceIn(0f, 1f)),
                                        Color(0xFFD9872F).copy(alpha = (0.42f * boost).coerceIn(0f, 1f)),
                                        Color(0xFF1B0E07)
                                    ),
                                    center = Offset(w * 0.5f, h * 0.42f),
                                    radius = w * 1.05f
                                )
                            )

                            // Silhouette wooden bookshelves & book spines inside the library room
                            val shelfAlpha = 0.34f * boost
                            for (row in 0..4) {
                                val sy = h * (0.18f + row * 0.165f)
                                // Book row silhouettes sitting on interior shelf
                                for (b in 0..9) {
                                    val bx = w * (0.08f + b * 0.084f)
                                    val bh = (28f + ((row * 7 + b * 5) % 16)).dp.toPx()
                                    drawRect(
                                        color = Color(0xFF26130A).copy(alpha = shelfAlpha * 0.78f),
                                        topLeft = Offset(bx, sy - bh),
                                        size = Size(w * 0.068f, bh)
                                    )
                                }
                                // Interior shelf plank
                                drawRect(
                                    color = Color(0xFF1C0D06).copy(alpha = shelfAlpha),
                                    topLeft = Offset(w * 0.05f, sy),
                                    size = Size(w * 0.90f, 6.dp.toPx())
                                )
                            }
                        }

                        // B) Twin 3D Swinging Carved Hardwood Doors (Zero seam mismatch!)
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            CarvedWoodDoorLeaf(
                                title = "MOVIES",
                                subtitle = "100 CLASSICS",
                                seenBadge = "$watchedMovies / 100 Seen",
                                hingeOnLeft = true,
                                openProgress = leftDoorProgress,
                                onClick = onOpenMovies,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )

                            CarvedWoodDoorLeaf(
                                title = "WEB SERIES",
                                subtitle = "40 ESSENTIALS",
                                seenBadge = "$watchedSeries / 40 Seen",
                                hingeOnLeft = false,
                                openProgress = rightDoorProgress,
                                onClick = onOpenSeries,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                        }
                    }
                }

                // Carved Keystone Architectural Crest at Top-Center of Archway
                Surface(
                    shape = RoundedCornerShape(bottomStart = 10.dp, bottomEnd = 10.dp, topStart = 4.dp, topEnd = 4.dp),
                    color = Color(0xFF2D190D),
                    border = BorderStroke(1.2.dp, AntiquePalette.BrassBright.copy(alpha = 0.72f)),
                    modifier = Modifier.shadow(8.dp, RoundedCornerShape(6.dp))
                ) {
                    Text(
                        text = "✦ ARCHIVE ✦",
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp,
                        letterSpacing = 1.6.sp,
                        color = AntiquePalette.BrassBright,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }

            // SOLID CARVED WOODEN THRESHOLD STEP + ENGRAVED "MAKE YOUR SHELF" BRASS PLAQUE
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp)
                    .padding(top = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Brushed brass sill strip right under the twin doors
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.92f)
                        .height(5.dp)
                        .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    AntiquePalette.BrassDark,
                                    AntiquePalette.BrassBright,
                                    AntiquePalette.BrassMid,
                                    AntiquePalette.BrassBright,
                                    AntiquePalette.BrassDark
                                )
                            )
                        )
                )

                // Carved Hardwood Step Housing the "MAKE YOUR SHELF" Brass Plate
                val shelfWord = if (customShelfCount == 1) "Shelf" else "Shelves"
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF26150B),
                    border = BorderStroke(
                        width = 1.3.dp,
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                AntiquePalette.BrassDark,
                                AntiquePalette.BrassBright,
                                AntiquePalette.BrassDark
                            )
                        )
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(14.dp, RoundedCornerShape(14.dp))
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onOpenMakeYourShelf)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0xFF3E2414),
                                        Color(0xFF27150B),
                                        Color(0xFF1A0E07)
                                    )
                                )
                            )
                            .padding(horizontal = 14.dp, vertical = 11.dp)
                    ) {
                        // Inner engraved brushed-brass plate
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(9.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            Color(0xFF8A672C),
                                            Color(0xFFCFA757),
                                            Color(0xFFE7C57A),
                                            Color(0xFFC59B49),
                                            Color(0xFF836026)
                                        )
                                    )
                                )
                                .border(0.9.dp, Color(0xFF473010), RoundedCornerShape(9.dp))
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = AntiquePalette.InkBrown,
                                    modifier = Modifier.size(19.dp)
                                )
                                Column {
                                    Text(
                                        text = "MAKE YOUR SHELF",
                                        fontFamily = FontFamily.Serif,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.5.sp,
                                        letterSpacing = 1.3.sp,
                                        color = AntiquePalette.InkBrown,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = if (customShelfCount == 0) {
                                            "Craft personal shelves & bind your favourites"
                                        } else {
                                            "$customShelfCount Personal $shelfWord · $totalCustomBooks Bound Books"
                                        },
                                        fontFamily = BodyFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 10.5.sp,
                                        color = Color(0xFF3D2411),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = Color(0xFF24140A)
                            ) {
                                Text(
                                    text = if (customShelfCount == 0) "CREATE" else "OPEN",
                                    fontFamily = FontFamily.Serif,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    letterSpacing = 0.8.sp,
                                    color = AntiquePalette.BrassBright,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CarvedWoodDoorLeaf(
    title: String,
    subtitle: String,
    seenBadge: String,
    hingeOnLeft: Boolean,
    openProgress: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val leafShape = if (hingeOnLeft) {
        RoundedCornerShape(topStart = 28.dp, topEnd = 2.dp, bottomStart = 2.dp, bottomEnd = 0.dp)
    } else {
        RoundedCornerShape(topStart = 2.dp, topEnd = 28.dp, bottomStart = 0.dp, bottomEnd = 2.dp)
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                transformOrigin = TransformOrigin(if (hingeOnLeft) 0.01f else 0.99f, 0.5f)
                rotationY = (if (hingeOnLeft) -80f else 80f) * openProgress
                cameraDistance = 18f * density
            }
            .clip(leafShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
    ) {
        // Real Procedural Hardwood Grain Texture
        Image(
            painter = painterResource(id = R.drawable.galx_wood_door),
            contentDescription = "$title Door",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // 3D Carved Beveled Carpentry Panels, Brass Barrel Hinges & Ornate Handle
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Outer stile & rail bevel depth
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = if (hingeOnLeft) {
                        listOf(
                            Color(0x52000000),
                            Color(0x16FFD9A0),
                            Color.Transparent,
                            Color(0x46000000)
                        )
                    } else {
                        listOf(
                            Color(0x46000000),
                            Color.Transparent,
                            Color(0x16FFD9A0),
                            Color(0x52000000)
                        )
                    }
                )
            )

            val padX = w * 0.135f
            val panelW = w - padX * 2f

            // --- UPPER RECESSED 3D CARVED PANEL ---
            val topY = h * 0.065f
            val topH = h * 0.485f
            drawBeveledCarvedPanel(
                left = padX,
                top = topY,
                width = panelW,
                height = topH,
                cornerPx = 8.dp.toPx()
            )

            // --- LOWER RECESSED 3D CARVED PANEL ---
            val botY = h * 0.615f
            val botH = h * 0.315f
            drawBeveledCarvedPanel(
                left = padX,
                top = botY,
                width = panelW,
                height = botH,
                cornerPx = 6.dp.toPx()
            )

            // Horizontal middle lock-rail carved trim line
            val midRailY = h * 0.582f
            drawLine(
                color = Color(0x66060302),
                start = Offset(padX * 0.6f, midRailY),
                end = Offset(w - padX * 0.6f, midRailY),
                strokeWidth = 2.dp.toPx()
            )
            drawLine(
                color = Color(0x28F2CFA0),
                start = Offset(padX * 0.6f, midRailY + 1.8.dp.toPx()),
                end = Offset(w - padX * 0.6f, midRailY + 1.8.dp.toPx()),
                strokeWidth = 1.dp.toPx()
            )

            // --- 3 ANTIQUE BRASS BARREL HINGES ON OUTER EDGE ---
            val hingeX = if (hingeOnLeft) 1.5.dp.toPx() else w - 6.5.dp.toPx()
            val hingeYs = listOf(h * 0.14f, h * 0.50f, h * 0.85f)
            hingeYs.forEach { hy ->
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            AntiquePalette.BrassDark,
                            AntiquePalette.BrassBright,
                            AntiquePalette.BrassMid,
                            AntiquePalette.BrassDark
                        ),
                        startY = hy - 13.dp.toPx(),
                        endY = hy + 13.dp.toPx()
                    ),
                    topLeft = Offset(hingeX, hy - 13.dp.toPx()),
                    size = Size(5.dp.toPx(), 26.dp.toPx()),
                    cornerRadius = CornerRadius(2.5.dp.toPx(), 2.5.dp.toPx())
                )
            }

            // --- ORNATE BRASS ESCUTCHEON PLATE + RING HANDLE + KEYHOLE NEAR CENTER SEAM ---
            val handleCenterX = if (hingeOnLeft) w - 16.dp.toPx() else 16.dp.toPx()
            val handleCenterY = h * 0.58f

            // Backplate shadow + forged brass escutcheon
            drawRoundRect(
                color = Color(0x88040201),
                topLeft = Offset(handleCenterX - 6.5.dp.toPx(), handleCenterY - 22.dp.toPx()),
                size = Size(13.dp.toPx(), 48.dp.toPx()),
                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
            )
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        AntiquePalette.BrassBright,
                        AntiquePalette.BrassMid,
                        AntiquePalette.BrassDark
                    ),
                    start = Offset(handleCenterX - 6.dp.toPx(), handleCenterY - 20.dp.toPx()),
                    end = Offset(handleCenterX + 6.dp.toPx(), handleCenterY + 24.dp.toPx())
                ),
                topLeft = Offset(handleCenterX - 5.5.dp.toPx(), handleCenterY - 21.dp.toPx()),
                size = Size(11.dp.toPx(), 45.dp.toPx()),
                cornerRadius = CornerRadius(5.5.dp.toPx(), 5.5.dp.toPx())
            )

            // Keyhole cutout below handle
            val keyY = handleCenterY + 12.dp.toPx()
            drawCircle(
                color = Color(0xFF120905),
                radius = 2.dp.toPx(),
                center = Offset(handleCenterX, keyY)
            )
            drawLine(
                color = Color(0xFF120905),
                start = Offset(handleCenterX, keyY),
                end = Offset(handleCenterX, keyY + 5.5.dp.toPx()),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )

            // 3D Brass Ring Pull / Knob
            drawCircle(
                color = Color(0x99040201),
                radius = 7.5.dp.toPx(),
                center = Offset(handleCenterX + 1.dp.toPx(), handleCenterY - 4.dp.toPx()),
                style = Stroke(width = 3.dp.toPx())
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFFFFEEB8), AntiquePalette.BrassMid, AntiquePalette.BrassDark),
                    center = Offset(handleCenterX - 2.dp.toPx(), handleCenterY - 7.dp.toPx()),
                    radius = 10.dp.toPx()
                ),
                radius = 7.dp.toPx(),
                center = Offset(handleCenterX, handleCenterY - 5.dp.toPx()),
                style = Stroke(width = 2.6.dp.toPx())
            )
            drawCircle(
                color = AntiquePalette.BrassBright,
                radius = 3.2.dp.toPx(),
                center = Offset(handleCenterX, handleCenterY - 12.dp.toPx())
            )

            // Center door seam line shadow
            val seamX = if (hingeOnLeft) w - 1.dp.toPx() else 1.dp.toPx()
            drawLine(
                color = Color(0xAA050201),
                start = Offset(seamX, 0f),
                end = Offset(seamX, h),
                strokeWidth = 2.dp.toPx()
            )
        }

        // Dynamic 3D rotational lighting shadow as the wooden leaf swings inward
        if (openProgress > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.42f * openProgress))
            )
        }

        // Engraved Brushed-Brass Nameplate screwed onto upper carved panel + Seen Counter below
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Upper Engraved Solid Brass Nameplate
            Box(
                modifier = Modifier
                    .padding(top = 84.dp)
                    .fillMaxWidth()
                    .shadow(8.dp, RoundedCornerShape(7.dp))
                    .clip(RoundedCornerShape(7.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFFA07C3A),
                                Color(0xFFE3BF71),
                                Color(0xFFF0D594),
                                Color(0xFFB58C40),
                                Color(0xFF7A5922)
                            )
                        )
                    )
                    .border(1.dp, Color(0xFF3E270C), RoundedCornerShape(7.dp))
                    .padding(3.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(0.7.dp, Color(0x883D260C), RoundedCornerShape(4.dp))
                        .padding(horizontal = 6.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = title,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.5.sp,
                            letterSpacing = 1.sp,
                            color = Color(0xFF211207),
                            textAlign = TextAlign.Center,
                            maxLines = 1
                        )
                        Text(
                            text = subtitle,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 8.5.sp,
                            letterSpacing = 0.8.sp,
                            color = Color(0xFF3F2610),
                            textAlign = TextAlign.Center,
                            maxLines = 1
                        )
                    }
                }
            }

            // Lower Panel Seen Progress Pill
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = Color(0xB8180D07),
                border = BorderStroke(0.85.dp, AntiquePalette.BrassMid.copy(alpha = 0.68f)),
                modifier = Modifier.padding(bottom = 44.dp)
            ) {
                Text(
                    text = seenBadge,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 10.sp,
                    color = AntiquePalette.BrassBright,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}

private fun DrawScope.drawBeveledCarvedPanel(
    left: Float,
    top: Float,
    width: Float,
    height: Float,
    cornerPx: Float
) {
    // Deep recessed outer groove
    drawRoundRect(
        color = Color(0x52080402),
        topLeft = Offset(left, top),
        size = Size(width, height),
        cornerRadius = CornerRadius(cornerPx, cornerPx)
    )
    // Outer dark molding bevel
    drawRoundRect(
        color = Color(0xAA0A0503),
        topLeft = Offset(left, top),
        size = Size(width, height),
        cornerRadius = CornerRadius(cornerPx, cornerPx),
        style = Stroke(width = 3.2.dp.toPx())
    )
    // Inner raised wood molding light-catch edge
    val inset = 5.5.dp.toPx()
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(
                Color(0x4DF3C98D),
                Color(0x18B5844C),
                Color(0x78060301)
            ),
            start = Offset(left + inset, top + inset),
            end = Offset(left + width - inset, top + height - inset)
        ),
        topLeft = Offset(left + inset, top + inset),
        size = Size(width - inset * 2f, height - inset * 2f),
        cornerRadius = CornerRadius((cornerPx * 0.7f), (cornerPx * 0.7f)),
        style = Stroke(width = 1.6.dp.toPx())
    )
    // Subtle dark cast shadow at top of recessed panel
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0x58050201),
                Color.Transparent,
                Color(0x28F6CFA0)
            ),
            startY = top + inset,
            endY = top + height - inset
        ),
        topLeft = Offset(left + inset, top + inset),
        size = Size(width - inset * 2f, height - inset * 2f),
        cornerRadius = CornerRadius((cornerPx * 0.7f), (cornerPx * 0.7f))
    )
}

private fun DrawScope.drawAntiqueWallLantern(cx: Float, cy: Float, pulse: Float) {
    val glowR = 76.dp.toPx() * pulse
    // Warm radial lantern light washing over nearby wood wall
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFFFFDC88).copy(alpha = 0.40f * pulse),
                Color(0xFFFF9E2C).copy(alpha = 0.14f * pulse),
                Color.Transparent
            ),
            center = Offset(cx, cy),
            radius = glowR
        ),
        radius = glowR,
        center = Offset(cx, cy)
    )
    // Forged dark brass lantern hood & base
    drawRoundRect(
        color = Color(0xFF281A0E),
        topLeft = Offset(cx - 10.dp.toPx(), cy - 17.dp.toPx()),
        size = Size(20.dp.toPx(), 6.dp.toPx()),
        cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
    )
    // Warm glowing glass lantern chamber
    drawRoundRect(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFFFFF7D6),
                Color(0xFFFFC95C),
                Color(0xFFC46A1A)
            ),
            center = Offset(cx, cy),
            radius = 12.dp.toPx()
        ),
        topLeft = Offset(cx - 7.5.dp.toPx(), cy - 11.dp.toPx()),
        size = Size(15.dp.toPx(), 22.dp.toPx()),
        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
    )
    drawRoundRect(
        color = Color(0xFF2B1C0E),
        topLeft = Offset(cx - 7.5.dp.toPx(), cy - 11.dp.toPx()),
        size = Size(15.dp.toPx(), 22.dp.toPx()),
        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
        style = Stroke(width = 1.6.dp.toPx())
    )
    // Lantern bottom finial
    drawRoundRect(
        color = Color(0xFF281A0E),
        topLeft = Offset(cx - 8.dp.toPx(), cy + 11.dp.toPx()),
        size = Size(16.dp.toPx(), 5.dp.toPx()),
        cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
    )
}
