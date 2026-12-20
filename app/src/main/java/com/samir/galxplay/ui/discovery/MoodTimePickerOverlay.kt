package com.samir.galxplay.ui.discovery

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocalMovies
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.samir.galxplay.domain.model.HomeSection
import com.samir.galxplay.domain.model.MediaItem
import com.samir.galxplay.domain.model.MediaType
import com.samir.galxplay.engine.OkHttpGalxFetcher
import com.samir.galxplay.shelf.GalxShelfCatalog
import com.samir.galxplay.shelf.ShelfBook
import com.samir.galxplay.shelf.ShelfMediaKind
import com.samir.galxplay.ui.components.PixelBadge
import com.samir.galxplay.ui.theme.BodyFontFamily
import com.samir.galxplay.ui.theme.GalxColors
import com.samir.galxplay.ui.theme.PixelFontFamily
import kotlin.random.Random

enum class DiscoveryMood(
    val label: String,
    val accent: Color,
    val keywords: List<String>
) {
    MIND_BENDING(
        label = "Mind-Bending",
        accent = Color(0xFF38BDF8),
        keywords = listOf("sci-fi", "mystery", "psychological", "time", "mind", "fantasy", "surreal")
    ),
    DARK_THRILLER(
        label = "Dark Thriller",
        accent = Color(0xFFF43F5E),
        keywords = listOf("thriller", "crime", "horror", "noir", "suspense", "dark", "gangster")
    ),
    CHILL_FUN(
        label = "Chill & Fun",
        accent = Color(0xFF34D399),
        keywords = listOf("comedy", "animation", "family", "adventure", "feel-good", "musical", "slice")
    ),
    EMOTIONAL(
        label = "Emotional",
        accent = Color(0xFFA78BFA),
        keywords = listOf("drama", "romance", "biography", "coming-of-age", "war", "history", "heart")
    ),
    ACTION_EPIC(
        label = "Action & Epic",
        accent = Color(0xFFFBBF24),
        keywords = listOf("action", "adventure", "epic", "superhero", "martial", "war", "western")
    )
}

enum class DiscoveryTimeWindow(
    val label: String,
    val hint: String
) {
    QUICK_EPISODE("Quick Episode", "Series · 30–55m"),
    MOVIE_NIGHT("Movie Night", "Feature Film · ~2h"),
    EPIC_JOURNEY("Epic Session", "Grand Cinema / Binge")
}

private data class SmartPick(
    val key: String,
    val title: String,
    val subtitle: String,
    val reason: String,
    val posterUrl: String,
    val badge: String,
    val rating: String,
    val isSeries: Boolean,
    val providerMedia: MediaItem? = null,
    val shelfQueryTitle: String? = null
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MoodTimePickerOverlay(
    homeSections: List<HomeSection>,
    onOpenProviderMedia: (MediaItem) -> Unit,
    onSearchShelfTitle: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedMood by remember { mutableStateOf(DiscoveryMood.MIND_BENDING) }
    var selectedTime by remember { mutableStateOf(DiscoveryTimeWindow.MOVIE_NIGHT) }
    var shuffleSeed by remember { mutableIntStateOf(1) }

    BackHandler(onBack = onDismiss)

    val picks = remember(selectedMood, selectedTime, shuffleSeed, homeSections) {
        buildSmartPicks(
            mood = selectedMood,
            timeWindow = selectedTime,
            homeSections = homeSections,
            seed = shuffleSeed
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xD903050C))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            ),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = Color(0xFF0D1120),
            border = BorderStroke(
                width = 1.2.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        selectedMood.accent.copy(alpha = 0.72f),
                        Color.White.copy(alpha = 0.14f),
                        GalxColors.NebulaCyan.copy(alpha = 0.55f)
                    )
                )
            ),
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 18.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(selectedMood.accent.copy(alpha = 0.18f))
                                .border(1.dp, selectedMood.accent.copy(alpha = 0.55f), RoundedCornerShape(11.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = selectedMood.accent,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "MOOD & TIME PICKER",
                                fontFamily = PixelFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = GalxColors.StarlightText
                            )
                            Text(
                                text = "Smart picks from your provider & Galx Shelf",
                                fontFamily = BodyFontFamily,
                                fontSize = 11.5.sp,
                                color = GalxColors.MutedStarText
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.08f))
                            .clickable(onClick = onDismiss),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close",
                            tint = GalxColors.StarlightText,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }

                // Step 1: Mood Selector
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "1. What's your vibe right now?",
                        fontFamily = BodyFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.5.sp,
                        color = GalxColors.StarlightText
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DiscoveryMood.entries.forEach { mood ->
                            val selected = mood == selectedMood
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = if (selected) mood.accent.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.05f),
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) mood.accent else Color.White.copy(alpha = 0.14f)
                                ),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .clickable { selectedMood = mood }
                            ) {
                                Text(
                                    text = mood.label,
                                    fontFamily = BodyFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.sp,
                                    color = if (selected) mood.accent else GalxColors.StarlightText,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                }

                // Step 2: Time Selector
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = GalxColors.NebulaCyan,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "2. How much time do you have?",
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.5.sp,
                            color = GalxColors.StarlightText
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DiscoveryTimeWindow.entries.forEach { tw ->
                            val selected = tw == selectedTime
                            Surface(
                                shape = RoundedCornerShape(13.dp),
                                color = if (selected) GalxColors.NebulaCyan.copy(alpha = 0.20f) else Color.White.copy(alpha = 0.05f),
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) GalxColors.NebulaCyan else Color.White.copy(alpha = 0.13f)
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(13.dp))
                                    .clickable { selectedTime = tw }
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = tw.label,
                                        fontFamily = BodyFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.5.sp,
                                        color = if (selected) GalxColors.NebulaCyan else Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = tw.hint,
                                        fontFamily = BodyFontFamily,
                                        fontSize = 9.5.sp,
                                        color = GalxColors.MutedStarText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                // Results Header + Shuffle Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "TOP PICKS FOR YOU",
                        fontFamily = PixelFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.5.sp,
                        color = selectedMood.accent
                    )
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color.White.copy(alpha = 0.08f),
                        border = BorderStroke(0.9.dp, Color.White.copy(alpha = 0.16f)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .clickable { shuffleSeed += 1 }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Shuffle",
                                tint = GalxColors.StarlightText,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "Shuffle",
                                fontFamily = BodyFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp,
                                color = GalxColors.StarlightText
                            )
                        }
                    }
                }

                // Top 4 Curated Cards
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    picks.forEach { pick ->
                        SmartPickRowCard(
                            pick = pick,
                            accent = selectedMood.accent,
                            onClick = {
                                if (pick.providerMedia != null) {
                                    onOpenProviderMedia(pick.providerMedia)
                                } else if (!pick.shelfQueryTitle.isNullOrBlank()) {
                                    onSearchShelfTitle(pick.shelfQueryTitle)
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SmartPickRowCard(
    pick: SmartPick,
    accent: Color,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White.copy(alpha = 0.055f),
        border = BorderStroke(0.9.dp, accent.copy(alpha = 0.30f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .width(56.dp)
                    .aspectRatio(2f / 3f)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF191E30)),
                contentAlignment = Alignment.Center
            ) {
                if (pick.posterUrl.startsWith("http")) {
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(pick.posterUrl)
                            .crossfade(true)
                            .addHeader("User-Agent", OkHttpGalxFetcher.DEFAULT_USER_AGENT)
                            .build(),
                        contentDescription = pick.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = if (pick.isSeries) Icons.Rounded.Tv else Icons.Rounded.LocalMovies,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PixelBadge(text = pick.badge, accent = accent)
                    if (pick.rating.isNotBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = Color(0xFFFBBF24),
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = pick.rating,
                                fontFamily = BodyFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = Color(0xFFFBBF24)
                            )
                        }
                    }
                }
                Text(
                    text = pick.title,
                    fontFamily = BodyFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = GalxColors.StarlightText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = pick.subtitle,
                    fontFamily = BodyFontFamily,
                    fontSize = 11.sp,
                    color = GalxColors.MutedStarText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (pick.reason.isNotBlank()) {
                    Text(
                        text = pick.reason,
                        fontFamily = BodyFontFamily,
                        fontSize = 11.sp,
                        color = Color.White.copy(alpha = 0.78f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.20f))
                    .border(1.dp, accent.copy(alpha = 0.65f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = "Open pick",
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

private fun buildSmartPicks(
    mood: DiscoveryMood,
    timeWindow: DiscoveryTimeWindow,
    homeSections: List<HomeSection>,
    seed: Int
): List<SmartPick> {
    val rng = Random(seed * 97 + mood.ordinal * 31 + timeWindow.ordinal * 13)
    val result = mutableListOf<SmartPick>()

    // 1) Up to 2 live matches from Active Provider Home Sections
    val allProviderItems = homeSections
        .flatMap { it.items }
        .distinctBy { "${it.providerId}:${it.id}" }

    val providerMatches = allProviderItems.filter { item ->
        val timeOk = when (timeWindow) {
            DiscoveryTimeWindow.QUICK_EPISODE -> item.type == MediaType.SERIES
            DiscoveryTimeWindow.MOVIE_NIGHT -> item.type == MediaType.MOVIE
            DiscoveryTimeWindow.EPIC_JOURNEY -> true
        }
        if (!timeOk) return@filter false
        val blob = (item.title + " " + item.genres.joinToString(" ") + " " + item.synopsis).lowercase()
        mood.keywords.any { kw -> blob.contains(kw) }
    }.shuffled(rng)

    val providerFallback = if (providerMatches.isNotEmpty()) {
        providerMatches
    } else {
        allProviderItems.filter { item ->
            when (timeWindow) {
                DiscoveryTimeWindow.QUICK_EPISODE -> item.type == MediaType.SERIES
                DiscoveryTimeWindow.MOVIE_NIGHT -> item.type == MediaType.MOVIE
                DiscoveryTimeWindow.EPIC_JOURNEY -> true
            }
        }.shuffled(rng)
    }

    providerFallback.take(2).forEach { item ->
        result.add(
            SmartPick(
                key = "prov_${item.id}",
                title = item.title,
                subtitle = listOf(
                    if (item.type == MediaType.SERIES) "Series" else "Movie",
                    item.year,
                    item.quality
                ).filter { it.isNotBlank() }.joinToString(" · "),
                reason = item.genres.take(3).joinToString(" · ").ifBlank { "Ready to stream now" },
                posterUrl = item.posterUrl,
                badge = "STREAM NOW",
                rating = item.rating,
                isSeries = item.type == MediaType.SERIES,
                providerMedia = item
            )
        )
    }

    // 2) Curated classics from Galx Shelf Catalog matching Mood + Time
    val shelfPool: List<ShelfBook> = when (timeWindow) {
        DiscoveryTimeWindow.QUICK_EPISODE -> GalxShelfCatalog.allSeries
        DiscoveryTimeWindow.MOVIE_NIGHT -> GalxShelfCatalog.allMovies
        DiscoveryTimeWindow.EPIC_JOURNEY -> GalxShelfCatalog.allMovies + GalxShelfCatalog.allSeries
    }

    val shelfMatched = shelfPool.filter { book ->
        val blob = (book.genres.joinToString(" ") + " " + book.hook + " " + book.title).lowercase()
        mood.keywords.any { kw -> blob.contains(kw) }
    }.shuffled(rng)

    val chosenShelf = (if (shelfMatched.size >= 3) shelfMatched else (shelfMatched + shelfPool.shuffled(rng)).distinctBy { it.id })
        .filter { b -> result.none { it.title.equals(b.title, ignoreCase = true) } }
        .take(4 - result.size)

    chosenShelf.forEach { book ->
        val poster = book.posterUrlOverride.takeIf { it.isNotBlank() }
            ?: if (book.imdbId.startsWith("tt")) {
                "https://images.metahub.space/poster/medium/${book.imdbId}/img"
            } else {
                ""
            }
        result.add(
            SmartPick(
                key = "shelf_${book.id}",
                title = book.title,
                subtitle = listOf(
                    if (book.kind == ShelfMediaKind.SERIES) "Essential Series" else "Classic Film",
                    book.year,
                    book.genres.take(2).joinToString(" · ")
                ).filter { it.isNotBlank() }.joinToString(" · "),
                reason = book.hook,
                posterUrl = poster,
                badge = "GALX SHELF",
                rating = book.ratingHint,
                isSeries = book.kind == ShelfMediaKind.SERIES,
                shelfQueryTitle = book.searchQueryTitle
            )
        )
    }

    return result
}
