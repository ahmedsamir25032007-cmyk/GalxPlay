package com.samir.galxplay.shelf

import androidx.compose.ui.graphics.Color

enum class ShelfMediaKind(val label: String, val cinemetaType: String) {
    MOVIE("Movie", "movie"),
    SERIES("Web Series", "series")
}

enum class BookLeatherTheme(
    val displayName: String,
    val spineDark: Color,
    val spineMid: Color,
    val spineHighlight: Color,
    val foilGold: Color
) {
    BURGUNDY(
        displayName = "Royal Burgundy",
        spineDark = Color(0xFF340D16),
        spineMid = Color(0xFF5A1626),
        spineHighlight = Color(0xFF7B2237),
        foilGold = Color(0xFFE6C27A)
    ),
    MIDNIGHT_TEAL(
        displayName = "Midnight Teal",
        spineDark = Color(0xFF0A2430),
        spineMid = Color(0xFF123C4E),
        spineHighlight = Color(0xFF1C566E),
        foilGold = Color(0xFFDCE7C8)
    ),
    CRIMSON_CHARCOAL(
        displayName = "Noir Charcoal",
        spineDark = Color(0xFF18181F),
        spineMid = Color(0xFF2B2834),
        spineHighlight = Color(0xFF423647),
        foilGold = Color(0xFFE7B872)
    ),
    ROYAL_INDIGO(
        displayName = "Indigo Velvet",
        spineDark = Color(0xFF161638),
        spineMid = Color(0xFF25245E),
        spineHighlight = Color(0xFF393685),
        foilGold = Color(0xFFF0CF85)
    ),
    ANTIQUE_BRONZE(
        displayName = "Antique Bronze",
        spineDark = Color(0xFF332010),
        spineMid = Color(0xFF58381C),
        spineHighlight = Color(0xFF7A4E27),
        foilGold = Color(0xFFF6D992)
    ),
    EMERALD_FOREST(
        displayName = "Forest Leather",
        spineDark = Color(0xFF0C261D),
        spineMid = Color(0xFF164334),
        spineHighlight = Color(0xFF21604B),
        foilGold = Color(0xFFE8CA84)
    );

    companion object {
        fun fromName(raw: String): BookLeatherTheme =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: BURGUNDY
    }
}

data class ShelfBook(
    val id: String,
    val number: Int,
    val title: String,
    val year: String,
    val kind: ShelfMediaKind,
    val imdbId: String,
    val genres: List<String>,
    val ratingHint: String,
    val hook: String,
    val country: String = "",
    val leatherTheme: BookLeatherTheme = BookLeatherTheme.BURGUNDY,
    val widthFactor: Float = 1.0f,
    val heightFactor: Float = 1.0f,
    val isCustom: Boolean = false,
    val customNote: String = "",
    val posterUrlOverride: String = ""
) {
    val searchQueryTitle: String
        get() = title.replace(Regex("""\s*\([^)]*\)$"""), "").trim()
}

data class ShelfRack(
    val id: String,
    val title: String,
    val rangeLabel: String,
    val kind: ShelfMediaKind,
    val theme: BookLeatherTheme,
    val books: List<ShelfBook>,
    val isCustom: Boolean = false
)

data class CustomShelfRecord(
    val id: String,
    val name: String,
    val theme: BookLeatherTheme = BookLeatherTheme.ANTIQUE_BRONZE,
    val createdAtMs: Long = System.currentTimeMillis(),
    val books: List<ShelfBook> = emptyList()
)

data class CachedShelfMeta(
    val posterUrl: String = "",
    val imdbRating: String = "",
    val overview: String = ""
)

data class ShelfSearchCandidate(
    val title: String,
    val year: String,
    val kind: ShelfMediaKind,
    val imdbId: String,
    val posterUrl: String,
    val genres: List<String>,
    val ratingHint: String,
    val overview: String
)

data class GalxShelfState(
    val watchedIds: Set<String> = emptySet(),
    val customShelves: List<CustomShelfRecord> = emptyList(),
    val soundEnabled: Boolean = true,
    val metaCache: Map<String, CachedShelfMeta> = emptyMap()
)
