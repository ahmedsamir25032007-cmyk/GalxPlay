package com.samir.galxplay.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.samir.galxplay.data.CinemaTicket
import com.samir.galxplay.data.WatchHistoryEntry
import com.samir.galxplay.domain.model.MediaType
import com.samir.galxplay.shelf.GalxShelfCatalog
import com.samir.galxplay.shelf.ShelfMediaKind
import com.samir.galxplay.ui.components.GlassCard
import com.samir.galxplay.ui.components.PixelBadge
import com.samir.galxplay.ui.theme.BodyFontFamily
import com.samir.galxplay.ui.theme.GalxColors
import com.samir.galxplay.ui.theme.PixelFontFamily
import java.util.Locale

private data class CinemaDnaStats(
    val personaTitle: String,
    val personaTagline: String,
    val totalHoursText: String,
    val titlesExplored: Int,
    val moviePercent: Int,
    val seriesPercent: Int,
    val topGenres: List<Pair<String, Int>>,
    val avgRatingText: String
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CinemaDnaStatsCard(
    watchHistory: List<WatchHistoryEntry>,
    tickets: List<CinemaTicket>,
    watchedShelfIds: Set<String>,
    modifier: Modifier = Modifier
) {
    val dna = remember(watchHistory, tickets, watchedShelfIds) {
        computeCinemaDna(watchHistory, tickets, watchedShelfIds)
    }

    GlassCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 22.dp,
        strong = true,
        accent = Color(0xFF38BDF8)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header + Persona Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        Color(0x3338BDF8),
                                        Color(0x33A78BFA)
                                    )
                                )
                            )
                            .border(1.dp, Color(0x6638BDF8), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Insights,
                            contentDescription = "Cinema DNA",
                            tint = Color(0xFF38BDF8),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = "YOUR CINEMA DNA",
                            fontFamily = PixelFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = Color(0xFF38BDF8)
                        )
                        Text(
                            text = dna.personaTitle,
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = GalxColors.StarlightText
                        )
                    }
                }
                PixelBadge(text = "OFFLINE", accent = Color(0xFFA78BFA))
            }

            Text(
                text = dna.personaTagline,
                fontFamily = BodyFontFamily,
                fontSize = 12.sp,
                color = GalxColors.MutedStarText
            )

            // 3 Compact Stat Pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DnaMiniMetric(
                    label = "WATCH TIME",
                    value = dna.totalHoursText,
                    accent = GalxColors.NebulaCyan,
                    modifier = Modifier.weight(1f)
                )
                DnaMiniMetric(
                    label = "TITLES",
                    value = dna.titlesExplored.toString(),
                    accent = Color(0xFFA78BFA),
                    modifier = Modifier.weight(1f)
                )
                DnaMiniMetric(
                    label = "AVG RATING",
                    value = dna.avgRatingText,
                    accent = Color(0xFFFBBF24),
                    modifier = Modifier.weight(1f)
                )
            }

            // Movies vs Web Series Split Bar
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Movies ${dna.moviePercent}%",
                        fontFamily = BodyFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        color = Color(0xFF38BDF8)
                    )
                    Text(
                        text = "Web Series ${dna.seriesPercent}%",
                        fontFamily = BodyFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        color = Color(0xFFC084FC)
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(Color.White.copy(alpha = 0.08f))
                ) {
                    if (dna.moviePercent > 0) {
                        Box(
                            modifier = Modifier
                                .weight(dna.moviePercent.toFloat())
                                .fillMaxHeight()
                                .background(Color(0xFF38BDF8))
                        )
                    }
                    if (dna.seriesPercent > 0) {
                        Box(
                            modifier = Modifier
                                .weight(dna.seriesPercent.toFloat())
                                .fillMaxHeight()
                                .background(Color(0xFFC084FC))
                        )
                    }
                }
            }

            // Top Genres Chips
            if (dna.topGenres.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    dna.topGenres.forEachIndexed { idx, (genre, pct) ->
                        val tint = when (idx) {
                            0 -> Color(0xFF38BDF8)
                            1 -> Color(0xFFA78BFA)
                            else -> Color(0xFF34D399)
                        }
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = tint.copy(alpha = 0.14f),
                            border = BorderStroke(0.8.dp, tint.copy(alpha = 0.45f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = tint,
                                    modifier = Modifier.size(11.dp)
                                )
                                Text(
                                    text = "$genre $pct%",
                                    fontFamily = BodyFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.sp,
                                    color = tint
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
private fun DnaMiniMetric(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(13.dp),
        color = Color.White.copy(alpha = 0.05f),
        border = BorderStroke(0.8.dp, accent.copy(alpha = 0.30f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                fontFamily = BodyFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = accent
            )
            Text(
                text = label,
                fontFamily = PixelFontFamily,
                fontSize = 8.5.sp,
                color = GalxColors.MutedStarText
            )
        }
    }
}

private fun computeCinemaDna(
    watchHistory: List<WatchHistoryEntry>,
    tickets: List<CinemaTicket>,
    watchedShelfIds: Set<String>
): CinemaDnaStats {
    val totalMs = watchHistory.sumOf { it.positionMs.coerceAtLeast(0L) }
    val totalMinutes = (totalMs / 60_000L).toInt()
    val totalHoursText = when {
        totalMinutes >= 60 -> String.format(Locale.US, "%.1fh", totalMinutes / 60f)
        totalMinutes > 0 -> "${totalMinutes}m"
        else -> "0m"
    }

    val allShelfBooks = GalxShelfCatalog.allMovies + GalxShelfCatalog.allSeries
    val watchedShelfBooks = allShelfBooks.filter { it.id in watchedShelfIds }

    val uniqueTitles = buildSet {
        watchHistory.forEach { add(it.mediaItem.title.trim().lowercase(Locale.US)) }
        tickets.forEach { add(it.title.trim().lowercase(Locale.US)) }
        watchedShelfBooks.forEach { add(it.title.trim().lowercase(Locale.US)) }
    }

    var movieVotes = 0
    var seriesVotes = 0
    watchHistory.forEach { entry ->
        if (entry.mediaItem.type == MediaType.SERIES || entry.season != null) seriesVotes++ else movieVotes++
    }
    tickets.forEach { t ->
        if (t.mediaType.equals("SERIES", ignoreCase = true)) seriesVotes++ else movieVotes++
    }
    watchedShelfBooks.forEach { b ->
        if (b.kind == ShelfMediaKind.SERIES) seriesVotes++ else movieVotes++
    }
    val totalVotes = movieVotes + seriesVotes
    val moviePct = if (totalVotes == 0) 50 else ((movieVotes * 100f) / totalVotes).toInt().coerceIn(0, 100)
    val seriesPct = if (totalVotes == 0) 50 else (100 - moviePct)

    // Genre tally from local watch history + Galx Shelf watched classics
    val genreCounts = mutableMapOf<String, Int>()
    watchHistory.forEach { entry ->
        entry.mediaItem.genres.forEach { g ->
            val clean = g.trim()
            if (clean.isNotBlank()) genreCounts[clean] = (genreCounts[clean] ?: 0) + 1
        }
    }
    watchedShelfBooks.forEach { b ->
        b.genres.forEach { g ->
            val clean = g.trim()
            if (clean.isNotBlank()) genreCounts[clean] = (genreCounts[clean] ?: 0) + 1
        }
    }
    val totalGenreHits = genreCounts.values.sum().coerceAtLeast(1)
    val topGenres = genreCounts.entries
        .sortedByDescending { it.value }
        .take(3)
        .map { (name, count) ->
            name to ((count * 100f) / totalGenreHits).toInt().coerceAtLeast(1)
        }

    val avgRatingText = if (tickets.isNotEmpty()) {
        "★ ${String.format(Locale.US, "%.1f", tickets.map { it.rating }.average())}"
    } else {
        "—"
    }

    val topGenreLower = topGenres.firstOrNull()?.first?.lowercase(Locale.US).orEmpty()
    val (persona, tagline) = when {
        uniqueTitles.isEmpty() ->
            "Cosmic Newcomer" to "Watch movies, collect tickets or seal Galx Shelf books to reveal your Cinema DNA."
        topGenreLower.contains("sci-fi") || topGenreLower.contains("fantasy") ->
            "Sci-Fi Visionary" to "Drawn to mind-bending worlds, bold concepts and grand cosmic storytelling."
        topGenreLower.contains("crime") || topGenreLower.contains("thriller") || topGenreLower.contains("mystery") ->
            "Noir Detective" to "Loves razor-sharp twists, high tension and dark character-driven plots."
        topGenreLower.contains("action") || topGenreLower.contains("adventure") ->
            "Adrenaline Architect" to "Lives for big-screen spectacle, kinetic set pieces and epic stakes."
        seriesPct >= 65 ->
            "Series Binge Master" to "Prefers deep multi-episode arcs and unforgettable slow-burn seasons."
        watchedShelfBooks.size >= 5 ->
            "Grand Cinema Archivist" to "A true connoisseur curating timeless masterpieces across eras."
        else ->
            "Midnight Cinephile" to "Balanced taste across memorable films, stories and late-night watches."
    }

    return CinemaDnaStats(
        personaTitle = persona,
        personaTagline = tagline,
        totalHoursText = totalHoursText,
        titlesExplored = uniqueTitles.size,
        moviePercent = moviePct,
        seriesPercent = seriesPct,
        topGenres = topGenres,
        avgRatingText = avgRatingText
    )
}
