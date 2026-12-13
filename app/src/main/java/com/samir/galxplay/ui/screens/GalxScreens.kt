package com.samir.galxplay.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.samir.galxplay.domain.model.MediaItem
import com.samir.galxplay.domain.model.MediaType
import com.samir.galxplay.domain.model.ProviderInfo
import com.samir.galxplay.domain.model.ProviderStatus
import com.samir.galxplay.engine.ProviderHealthReport
import com.samir.galxplay.engine.StoredProviderMeta
import com.samir.galxplay.ui.components.CrystalSwitch
import com.samir.galxplay.ui.components.GlassCard
import com.samir.galxplay.ui.components.LiquidButton
import com.samir.galxplay.ui.components.LiquidChip
import com.samir.galxplay.ui.components.PixelBadge
import com.samir.galxplay.ui.components.PosterCard
import com.samir.galxplay.ui.components.TrendingParallaxCarousel
import com.samir.galxplay.ui.components.liquidTouch
import com.samir.galxplay.ui.theme.BodyFontFamily
import com.samir.galxplay.ui.theme.GalxColors
import com.samir.galxplay.ui.theme.PixelFontFamily

object SampleCatalog {
    val providers = listOf(
        ProviderInfo(
            id = "hdplay4u",
            name = "HDPlay4u",
            version = "v1.0",
            baseUrl = "https://hdplay4u.tv",
            status = ProviderStatus.READY,
            isBuiltIn = true
        )
    )

    val genres = listOf(
        "Action", "Thriller", "Crime", "Drama", "Comedy",
        "Sci-Fi", "Adventure", "Mystery", "Horror", "Fantasy"
    )
    val industries = listOf("Hollywood", "Bollywood", "South", "Korean", "Bengali")
    val languages = listOf("Hindi", "English", "Bengali", "Tamil", "Telugu")

    val items = listOf(
        MediaItem(
            id = "tt35866986",
            title = "How to Rob a Bank",
            url = "https://hdplay4u.tv/watch/tt35866986",
            posterUrl = "https://image.tmdb.org/t/p/w500/ifYDZkr2qkHFz87TNVvlxajOxl5.jpg",
            backdropUrl = "https://image.tmdb.org/t/p/w780/u8pxIGImNTfTFscsBuAxru7HMSF.jpg",
            type = MediaType.MOVIE,
            year = "2026",
            quality = "1080P",
            languages = listOf("EN", "HI", "TA"),
            genres = listOf("Action", "Crime", "Thriller"),
            rating = "6.5",
            synopsis = "A crew of social media-savvy bank robbers broadcasts their daring heists while a veteran FBI agent closes in.",
            providerId = "hdplay4u"
        ),
        MediaItem(
            id = "tt12004706",
            title = "Panchayat",
            url = "https://hdplay4u.tv/series/tt12004706",
            posterUrl = "https://image.tmdb.org/t/p/w500/8ivTX5q2otqXvH815BcOhxVkTPW.jpg",
            backdropUrl = "https://image.tmdb.org/t/p/w780/iZ8EtGAqKWZdRJPzWfFseNfVxjh.jpg",
            type = MediaType.SERIES,
            year = "2026",
            quality = "1080P",
            languages = listOf("HI"),
            genres = listOf("Comedy", "Drama"),
            rating = "8.9",
            synopsis = "An engineering graduate joins as secretary of a remote panchayat office in Uttar Pradesh while preparing for CAT.",
            providerId = "hdplay4u"
        ),
        MediaItem(
            id = "tt5753856",
            title = "Dark",
            url = "https://hdplay4u.tv/series/tt5753856",
            posterUrl = "https://image.tmdb.org/t/p/w500/wG2KOxljS6wG5J1s6PGkIPhRLSV.jpg",
            backdropUrl = "https://image.tmdb.org/t/p/w780/wG2KOxljS6wG5J1s6PGkIPhRLSV.jpg",
            type = MediaType.SERIES,
            year = "2017",
            quality = "1080P",
            languages = listOf("EN", "HI", "DE"),
            genres = listOf("Sci-Fi", "Mystery", "Thriller"),
            rating = "8.7",
            synopsis = "A missing child sets four families on a frantic hunt for answers as they unearth a mind-bending mystery spanning three generations.",
            providerId = "hdplay4u"
        ),
        MediaItem(
            id = "tt38192494",
            title = "Scene",
            url = "https://hdplay4u.tv/watch/tt38192494",
            posterUrl = "https://image.tmdb.org/t/p/w500/uI3kWI7kGW5E0F8WduewgQYPt34.jpg",
            backdropUrl = "https://image.tmdb.org/t/p/w780/uI3kWI7kGW5E0F8WduewgQYPt34.jpg",
            type = MediaType.MOVIE,
            year = "2026",
            quality = "1080P",
            languages = listOf("HI", "TA", "TE"),
            genres = listOf("Action", "Thriller"),
            rating = "7.4",
            synopsis = "When a high-stakes investigation goes off script, an undercover officer must navigate a web of double crosses.",
            providerId = "hdplay4u"
        ),
        MediaItem(
            id = "tt35933285",
            title = "O Saathi Re",
            url = "https://hdplay4u.tv/series/tt35933285",
            posterUrl = "https://image.tmdb.org/t/p/w500/nTkQBI8ldvPByIkxsemGxtKlr8E.jpg",
            backdropUrl = "https://image.tmdb.org/t/p/w780/nTkQBI8ldvPByIkxsemGxtKlr8E.jpg",
            type = MediaType.SERIES,
            year = "2026",
            quality = "1080P",
            languages = listOf("HI", "TA", "TE"),
            genres = listOf("Drama", "Mystery"),
            rating = "7.8",
            synopsis = "Two lives intersect unexpectedly across quiet towns and buried memories in an emotional modern drama.",
            providerId = "hdplay4u"
        ),
        MediaItem(
            id = "tt37433759",
            title = "Trinity",
            url = "https://hdplay4u.tv/series/tt37433759",
            posterUrl = "https://image.tmdb.org/t/p/w500/zNvSWIvca6aA0eq63JqzVvagqLI.jpg",
            backdropUrl = "https://image.tmdb.org/t/p/w780/zNvSWIvca6aA0eq63JqzVvagqLI.jpg",
            type = MediaType.SERIES,
            year = "2026",
            quality = "1080P",
            languages = listOf("EN", "HI", "TA"),
            genres = listOf("Crime", "Adventure"),
            rating = "8.1",
            synopsis = "Three rival factions race to recover a lost artifact before it triggers an irreversible chain reaction.",
            providerId = "hdplay4u"
        )
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GalaxyDrawerPanel(
    selectedFilter: String?,
    onSelectFilter: (String?) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .width(248.dp)
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(start = 18.dp, end = 12.dp, top = 16.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "EXPLORE",
                    fontFamily = PixelFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    letterSpacing = 1.4.sp,
                    color = GalxColors.NebulaCyan
                )
                Text(
                    text = "Browse by category",
                    fontFamily = BodyFontFamily,
                    fontSize = 11.sp,
                    color = GalxColors.MutedStarText
                )
            }
            GlassCard(
                modifier = Modifier.size(34.dp),
                cornerRadius = 17.dp,
                onClick = onClose
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Close",
                    tint = GalxColors.StarlightText,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(16.dp)
                )
            }
        }

        if (selectedFilter != null) {
            LiquidButton(
                text = "CLEAR: $selectedFilter",
                icon = Icons.Rounded.Close,
                primary = false,
                onClick = {
                    onSelectFilter(null)
                    onClose()
                },
                modifier = Modifier.fillMaxWidth()
            )
        }

        DrawerFilterGroup(
            title = "GENRES",
            options = SampleCatalog.genres,
            selected = selectedFilter,
            onSelect = {
                onSelectFilter(it)
                onClose()
            }
        )

        DrawerFilterGroup(
            title = "INDUSTRIES",
            options = SampleCatalog.industries,
            selected = selectedFilter,
            onSelect = {
                onSelectFilter(it)
                onClose()
            }
        )

        DrawerFilterGroup(
            title = "LANGUAGES",
            options = SampleCatalog.languages,
            selected = selectedFilter,
            onSelect = {
                onSelectFilter(it)
                onClose()
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DrawerFilterGroup(
    title: String,
    options: List<String>,
    selected: String?,
    onSelect: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
        Text(
            text = title,
            fontFamily = PixelFontFamily,
            fontSize = 11.sp,
            letterSpacing = 1.sp,
            color = GalxColors.MutedStarText
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            options.forEach { label ->
                val isSelected = selected.equals(label, ignoreCase = true)
                LiquidChip(
                    text = label,
                    selected = isSelected,
                    accent = if (isSelected) GalxColors.CosmicViolet else GalxColors.NebulaCyan,
                    usePixelFont = false,
                    onClick = { onSelect(label) }
                )
            }
        }
    }
}

@Composable
fun HomeScreen(
    activeProvider: ProviderInfo,
    isProviderDropdownOpen: Boolean,
    dialFeedbackEnabled: Boolean,
    drawerFilter: String?,
    onClearDrawerFilter: () -> Unit,
    onOpenDrawer: () -> Unit,
    onOpenProviderSwitcher: () -> Unit,
    onOpenDetails: (MediaItem) -> Unit
) {
    var selectedCategory by remember { mutableStateOf("ALL") }
    val categories = listOf("ALL", "MOVIES", "SERIES", "LATEST")

    val chevronRotation by animateFloatAsState(
        targetValue = if (isProviderDropdownOpen) 180f else 0f,
        animationSpec = tween(durationMillis = 200),
        label = "providerChevron"
    )

    val filteredItems = remember(selectedCategory, drawerFilter) {
        val base = when (selectedCategory) {
            "MOVIES" -> SampleCatalog.items.filter { it.type == MediaType.MOVIE }
            "SERIES" -> SampleCatalog.items.filter { it.type == MediaType.SERIES }
            else -> SampleCatalog.items
        }
        if (drawerFilter.isNullOrBlank()) base
        else {
            val matched = base.filter { item ->
                item.genres.any { it.equals(drawerFilter, ignoreCase = true) } ||
                    item.languages.any {
                        drawerFilter.startsWith(it, ignoreCase = true)
                    }
            }
            matched.ifEmpty { base }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(top = 12.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GlassCard(
                        modifier = Modifier.size(38.dp),
                        cornerRadius = 12.dp,
                        onClick = onOpenDrawer
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Menu,
                            contentDescription = "Categories",
                            tint = GalxColors.StarlightText,
                            modifier = Modifier
                                .align(Alignment.Center)
                                .size(20.dp)
                        )
                    }
                    Text(
                        text = "GALXPLAY",
                        fontFamily = PixelFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 21.sp,
                        letterSpacing = 1.5.sp,
                        color = GalxColors.StarlightText
                    )
                }

                GlassCard(
                    modifier = Modifier.wrapContentWidth(),
                    cornerRadius = 18.dp,
                    strong = isProviderDropdownOpen,
                    onClick = onOpenProviderSwitcher
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(GalxColors.NebulaCyan)
                        )
                        Text(
                            text = activeProvider.name.uppercase(),
                            fontFamily = PixelFontFamily,
                            fontSize = 10.sp,
                            color = GalxColors.StarlightText,
                            maxLines = 1
                        )
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = "Switch provider",
                            tint = if (isProviderDropdownOpen) GalxColors.NebulaCyan else GalxColors.MutedStarText,
                            modifier = Modifier
                                .size(14.dp)
                                .graphicsLayer { rotationZ = chevronRotation }
                        )
                    }
                }
            }
        }

        item {
            TrendingParallaxCarousel(
                items = SampleCatalog.items,
                dialFeedbackEnabled = dialFeedbackEnabled,
                onOpenDetails = onOpenDetails
            )
        }

        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (drawerFilter != null) {
                    item {
                        LiquidChip(
                            text = drawerFilter,
                            selected = true,
                            accent = GalxColors.NebulaCyan,
                            trailingIcon = Icons.Rounded.Close,
                            onClick = onClearDrawerFilter
                        )
                    }
                }

                items(categories) { cat ->
                    LiquidChip(
                        text = cat,
                        selected = cat == selectedCategory,
                        accent = GalxColors.CosmicViolet,
                        onClick = { selectedCategory = cat }
                    )
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (drawerFilter != null) drawerFilter.uppercase() else "TRENDING NOW",
                        fontFamily = PixelFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        letterSpacing = 1.sp,
                        color = GalxColors.StarlightText
                    )
                    Text(
                        text = "${filteredItems.size} TITLES",
                        fontFamily = PixelFontFamily,
                        fontSize = 10.sp,
                        color = GalxColors.NebulaCyan
                    )
                }

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredItems) { item ->
                        PosterCard(item = item, onClick = { onOpenDetails(item) })
                    }
                }
            }
        }
    }
}

@Composable
fun SearchScreen(
    onOpenDetails: (MediaItem) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var searchAllProviders by remember { mutableStateOf(true) }

    val results = remember(query) {
        if (query.isBlank()) SampleCatalog.items
        else SampleCatalog.items.filter {
            it.title.contains(query, ignoreCase = true) ||
                it.genres.any { g -> g.contains(query, ignoreCase = true) }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Text(
            text = "SEARCH GALAXY",
            fontFamily = PixelFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            letterSpacing = 1.2.sp,
            color = GalxColors.StarlightText
        )
        Spacer(modifier = Modifier.height(12.dp))

        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 18.dp,
            strong = true
        ) {
            TextField(
                value = query,
                onValueChange = { query = it },
                placeholder = {
                    Text(
                        text = "Search movies, series, genres...",
                        fontFamily = BodyFontFamily,
                        color = GalxColors.MutedStarText
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = GalxColors.NebulaCyan
                    )
                },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .liquidTouch(shape = CircleShape, onClick = { query = "" }),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear",
                                tint = GalxColors.MutedStarText,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                },
                singleLine = true,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    cursorColor = GalxColors.NebulaCyan,
                    focusedTextColor = GalxColors.StarlightText,
                    unfocusedTextColor = GalxColors.StarlightText
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            LiquidChip(
                text = if (searchAllProviders) "ALL PROVIDERS" else "ACTIVE ONLY",
                selected = searchAllProviders,
                accent = GalxColors.CosmicViolet,
                onClick = { searchAllProviders = !searchAllProviders }
            )
            LiquidChip(
                text = "${results.size} RESULTS",
                selected = false,
                accent = GalxColors.NebulaCyan,
                onClick = {}
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            items(results) { item ->
                PosterCard(item = item, onClick = { onOpenDetails(item) })
            }
        }
    }
}

@Composable
fun OfflineScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "OFFLINE",
            fontFamily = PixelFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            letterSpacing = 1.2.sp,
            color = GalxColors.StarlightText
        )

        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 20.dp
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PixelBadge(text = "MP4 + HLS", accent = GalxColors.NebulaCyan)
                    PixelBadge(text = "0 ITEMS", accent = Color(0xFFC4B5FD))
                }
                Text(
                    text = "No downloads yet",
                    fontFamily = BodyFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    color = GalxColors.StarlightText
                )
                Text(
                    text = "Movies and episodes you download will appear here for offline viewing.",
                    fontFamily = BodyFontFamily,
                    fontSize = 13.sp,
                    color = GalxColors.MutedStarText
                )
            }
        }
    }
}

@Composable
fun SavedScreen(
    savedItems: List<MediaItem>,
    onOpenDetails: (MediaItem) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "SAVED",
                fontFamily = PixelFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                letterSpacing = 1.2.sp,
                color = GalxColors.StarlightText
            )
            PixelBadge(text = "${savedItems.size} SAVED", accent = GalxColors.NebulaCyan)
        }

        if (savedItems.isEmpty()) {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 20.dp
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Your watchlist is empty",
                        fontFamily = BodyFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp,
                        color = GalxColors.StarlightText
                    )
                    Text(
                        text = "Tap the bookmark icon on any movie or series to save it here for later.",
                        fontFamily = BodyFontFamily,
                        fontSize = 13.sp,
                        color = GalxColors.MutedStarText
                    )
                }
            }
        } else {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(savedItems) { item ->
                    PosterCard(item = item, onClick = { onOpenDetails(item) })
                }
            }
        }
    }
}

@Composable
fun MeScreen(
    savedCount: Int,
    offlineCount: Int,
    providerCount: Int,
    liveSpaceEffects: Boolean,
    onToggleLiveSpaceEffects: (Boolean) -> Unit,
    dialFeedbackEnabled: Boolean,
    onToggleDialFeedback: (Boolean) -> Unit,
    onOpenPlugins: () -> Unit,
    onNotify: (String) -> Unit
) {
    var wifiOnlyDownloads by remember { mutableStateOf(true) }
    var useExternalPlayer by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "ME",
                fontFamily = PixelFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                letterSpacing = 1.2.sp,
                color = GalxColors.StarlightText
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatGlassTile("SAVED", savedCount.toString(), GalxColors.NebulaCyan, Modifier.weight(1f))
                StatGlassTile("OFFLINE", offlineCount.toString(), Color(0xFFC4B5FD), Modifier.weight(1f))
                StatGlassTile("PLUGINS", providerCount.toString(), GalxColors.SuccessMint, Modifier.weight(1f))
            }
        }

        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 20.dp,
                strong = true,
                onClick = onOpenPlugins
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(GalxColors.CosmicViolet.copy(alpha = 0.24f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Extension,
                                contentDescription = null,
                                tint = GalxColors.NebulaCyan
                            )
                        }
                        Column {
                            Text(
                                text = "Providers & Plugins",
                                fontFamily = BodyFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = GalxColors.StarlightText
                            )
                            Text(
                                text = "Import .js sources, repos & health tests",
                                fontFamily = BodyFontFamily,
                                fontSize = 12.sp,
                                color = GalxColors.MutedStarText
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = GalxColors.MutedStarText
                    )
                }
            }
        }

        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 20.dp
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "PREFERENCES",
                        fontFamily = PixelFontFamily,
                        fontSize = 11.sp,
                        letterSpacing = 1.sp,
                        color = GalxColors.NebulaCyan
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    SettingsToggleRow(
                        icon = Icons.Rounded.AutoAwesome,
                        title = "Live Space Effects",
                        subtitle = "Moving starfield & rotating black hole",
                        checked = liveSpaceEffects,
                        onCheckedChange = onToggleLiveSpaceEffects
                    )
                    HorizontalDivider(
                        color = Color.White.copy(alpha = 0.08f),
                        modifier = Modifier.padding(vertical = 10.dp)
                    )
                    SettingsToggleRow(
                        icon = Icons.AutoMirrored.Rounded.VolumeUp,
                        title = "Dial Sound & Haptics",
                        subtitle = "Mechanical click on carousel & dock",
                        checked = dialFeedbackEnabled,
                        onCheckedChange = onToggleDialFeedback
                    )
                    HorizontalDivider(
                        color = Color.White.copy(alpha = 0.08f),
                        modifier = Modifier.padding(vertical = 10.dp)
                    )
                    SettingsToggleRow(
                        icon = Icons.Rounded.Wifi,
                        title = "Wi-Fi Only Downloads",
                        subtitle = "Pause downloads on mobile data",
                        checked = wifiOnlyDownloads,
                        onCheckedChange = { wifiOnlyDownloads = it }
                    )
                    HorizontalDivider(
                        color = Color.White.copy(alpha = 0.08f),
                        modifier = Modifier.padding(vertical = 10.dp)
                    )
                    SettingsToggleRow(
                        icon = Icons.AutoMirrored.Rounded.OpenInNew,
                        title = "External Player",
                        subtitle = "Open streams in VLC or MX Player",
                        checked = useExternalPlayer,
                        onCheckedChange = { useExternalPlayer = it }
                    )
                    HorizontalDivider(
                        color = Color.White.copy(alpha = 0.08f),
                        modifier = Modifier.padding(vertical = 10.dp)
                    )
                    SettingsActionRow(
                        icon = Icons.Rounded.HighQuality,
                        title = "Default Stream Quality",
                        value = "1080P",
                        onClick = { onNotify("Quality selector ready for live streams") }
                    )
                }
            }
        }

        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 20.dp
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    SettingsActionRow(
                        icon = Icons.Rounded.CleaningServices,
                        title = "Clear Image Cache",
                        value = "CLEAR",
                        onClick = { onNotify("Image cache cleared") }
                    )
                    HorizontalDivider(
                        color = Color.White.copy(alpha = 0.08f),
                        modifier = Modifier.padding(vertical = 10.dp)
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = GalxColors.MutedStarText,
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Text(
                                text = "GalxPlay v0.2.0-alpha",
                                fontFamily = BodyFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                color = GalxColors.StarlightText
                            )
                            Text(
                                text = "QuickJS Plugin Engine · Android 10+",
                                fontFamily = BodyFontFamily,
                                fontSize = 12.sp,
                                color = GalxColors.MutedStarText
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatGlassTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    GlassCard(modifier = modifier, cornerRadius = 16.dp, accent = accent) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                fontFamily = PixelFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = accent
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                fontFamily = PixelFontFamily,
                fontSize = 10.sp,
                color = GalxColors.MutedStarText
            )
        }
    }
}

@Composable
private fun SettingsToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = GalxColors.NebulaCyan,
                modifier = Modifier.size(20.dp)
            )
            Column {
                Text(
                    text = title,
                    fontFamily = BodyFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = GalxColors.StarlightText
                )
                Text(
                    text = subtitle,
                    fontFamily = BodyFontFamily,
                    fontSize = 12.sp,
                    color = GalxColors.MutedStarText
                )
            }
        }
        CrystalSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    title: String,
    value: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .liquidTouch(shape = RoundedCornerShape(12.dp), onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = GalxColors.NebulaCyan,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = title,
                fontFamily = BodyFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = GalxColors.StarlightText
            )
        }
        PixelBadge(text = value, accent = GalxColors.NebulaCyan)
    }
}

@Composable
fun PluginsHubScreen(
    providers: List<StoredProviderMeta>,
    activeProviderId: String?,
    testingProviderId: String?,
    isBusy: Boolean,
    lastReport: ProviderHealthReport?,
    onBack: () -> Unit,
    onImportJsClick: () -> Unit,
    onInstallFromUrl: (String) -> Unit,
    onSelectProvider: (String) -> Unit,
    onTestProvider: (String) -> Unit,
    onSaveDomainOverride: (String, String) -> Unit,
    onRemoveProvider: (String) -> Unit
) {
    var showRepoDialog by remember { mutableStateOf(false) }
    var repoUrlInput by remember { mutableStateOf("") }
    var editingProvider by remember { mutableStateOf<StoredProviderMeta?>(null) }
    var domainInput by remember { mutableStateOf("") }

    if (showRepoDialog) {
        AlertDialog(
            onDismissRequest = { if (!isBusy) showRepoDialog = false },
            containerColor = Color(0xFF0C1022),
            titleContentColor = GalxColors.StarlightText,
            textContentColor = GalxColors.MutedStarText,
            title = {
                Text(
                    text = "ADD REPO OR .JS URL",
                    fontFamily = PixelFontFamily,
                    fontSize = 15.sp,
                    color = GalxColors.NebulaCyan
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Paste a .js script link, GitHub blob/raw link, or a providers.json manifest URL.",
                        fontFamily = BodyFontFamily,
                        fontSize = 12.sp,
                        color = GalxColors.MutedStarText
                    )
                    OutlinedTextField(
                        value = repoUrlInput,
                        onValueChange = { repoUrlInput = it },
                        placeholder = {
                            Text(
                                text = "https://.../providers.json or plugin.js",
                                fontSize = 12.sp,
                                color = GalxColors.MutedStarText.copy(alpha = 0.65f)
                            )
                        },
                        singleLine = true,
                        enabled = !isBusy,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GalxColors.NebulaCyan,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.25f),
                            focusedTextColor = GalxColors.StarlightText,
                            unfocusedTextColor = GalxColors.StarlightText
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !isBusy && repoUrlInput.isNotBlank(),
                    onClick = {
                        val url = repoUrlInput.trim()
                        showRepoDialog = false
                        repoUrlInput = ""
                        onInstallFromUrl(url)
                    }
                ) {
                    Text("INSTALL", fontFamily = PixelFontFamily, color = GalxColors.NebulaCyan)
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !isBusy,
                    onClick = { showRepoDialog = false }
                ) {
                    Text("CANCEL", fontFamily = PixelFontFamily, color = GalxColors.MutedStarText)
                }
            }
        )
    }

    val currentEdit = editingProvider
    if (currentEdit != null) {
        AlertDialog(
            onDismissRequest = { if (!isBusy) editingProvider = null },
            containerColor = Color(0xFF0C1022),
            titleContentColor = GalxColors.StarlightText,
            textContentColor = GalxColors.MutedStarText,
            title = {
                Text(
                    text = "DOMAIN: ${currentEdit.name.uppercase()}",
                    fontFamily = PixelFontFamily,
                    fontSize = 14.sp,
                    color = GalxColors.NebulaCyan
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Default: ${currentEdit.defaultBaseUrl}",
                        fontFamily = BodyFontFamily,
                        fontSize = 11.sp,
                        color = GalxColors.MutedStarText
                    )
                    OutlinedTextField(
                        value = domainInput,
                        onValueChange = { domainInput = it },
                        placeholder = {
                            Text(
                                text = "https://new-mirror.example.com",
                                fontSize = 12.sp,
                                color = GalxColors.MutedStarText.copy(alpha = 0.65f)
                            )
                        },
                        singleLine = true,
                        enabled = !isBusy,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GalxColors.NebulaCyan,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.25f),
                            focusedTextColor = GalxColors.StarlightText,
                            unfocusedTextColor = GalxColors.StarlightText
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !isBusy,
                    onClick = {
                        val id = currentEdit.id
                        val nextUrl = domainInput.trim()
                        editingProvider = null
                        onSaveDomainOverride(id, nextUrl)
                    }
                ) {
                    Text("SAVE", fontFamily = PixelFontFamily, color = GalxColors.NebulaCyan)
                }
            },
            dismissButton = {
                Row {
                    if (!currentEdit.baseUrlOverride.isNullOrBlank()) {
                        TextButton(
                            enabled = !isBusy,
                            onClick = {
                                val id = currentEdit.id
                                editingProvider = null
                                onSaveDomainOverride(id, "")
                            }
                        ) {
                            Text("RESET", fontFamily = PixelFontFamily, color = GalxColors.WarningAmber)
                        }
                    }
                    TextButton(
                        enabled = !isBusy,
                        onClick = { editingProvider = null }
                    ) {
                        Text("CANCEL", fontFamily = PixelFontFamily, color = GalxColors.MutedStarText)
                    }
                }
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GlassCard(
                    modifier = Modifier.size(40.dp),
                    cornerRadius = 13.dp,
                    onClick = onBack
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = GalxColors.StarlightText,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(20.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "PROVIDERS HUB",
                        fontFamily = PixelFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp,
                        letterSpacing = 1.2.sp,
                        color = GalxColors.StarlightText
                    )
                    Text(
                        text = "${providers.size} installed · QuickJS sandbox active",
                        fontFamily = BodyFontFamily,
                        fontSize = 12.sp,
                        color = GalxColors.MutedStarText
                    )
                }
                if (isBusy) {
                    CircularProgressIndicator(
                        color = GalxColors.NebulaCyan,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GlassCard(
                    modifier = Modifier.weight(1f),
                    cornerRadius = 16.dp,
                    onClick = { if (!isBusy) onImportJsClick() }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FolderOpen,
                            contentDescription = null,
                            tint = GalxColors.NebulaCyan
                        )
                        Text(
                            text = "IMPORT .JS",
                            fontFamily = PixelFontFamily,
                            fontSize = 12.sp,
                            color = GalxColors.StarlightText
                        )
                    }
                }

                GlassCard(
                    modifier = Modifier.weight(1f),
                    cornerRadius = 16.dp,
                    accent = GalxColors.CosmicViolet,
                    onClick = { if (!isBusy) showRepoDialog = true }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Link,
                            contentDescription = null,
                            tint = Color(0xFFC4B5FD)
                        )
                        Text(
                            text = "ADD REPO",
                            fontFamily = PixelFontFamily,
                            fontSize = 12.sp,
                            color = GalxColors.StarlightText
                        )
                    }
                }
            }
        }

        if (lastReport != null) {
            item {
                val ok = lastReport.manifestOk && lastReport.runtimeOk
                val accent = if (ok) GalxColors.SuccessMint else Color(0xFFF87171)
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 18.dp,
                    accent = accent
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = if (ok) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(20.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = if (ok) {
                                    "${lastReport.providerName}: ${lastReport.sectionCount} sections, ${lastReport.itemCount} items (${lastReport.elapsedMs} ms)"
                                } else {
                                    "${lastReport.providerName} test failed"
                                },
                                fontFamily = BodyFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                color = GalxColors.StarlightText
                            )
                            if (!ok && !lastReport.error.isNullOrBlank()) {
                                Text(
                                    text = lastReport.error,
                                    fontFamily = BodyFontFamily,
                                    fontSize = 12.sp,
                                    color = Color(0xFFFCA5A5)
                                )
                            }
                        }
                    }
                }
            }
        }

        if (providers.isEmpty()) {
            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 20.dp
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "No .js providers installed yet",
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp,
                            color = GalxColors.StarlightText
                        )
                        Text(
                            text = "Tap IMPORT .JS to load a local script or ADD REPO to install from a URL.",
                            fontFamily = BodyFontFamily,
                            fontSize = 13.sp,
                            color = GalxColors.MutedStarText
                        )
                    }
                }
            }
        }

        items(providers, key = { it.id }) { provider ->
            val isActive = provider.id == activeProviderId
            val isTesting = provider.id == testingProviderId
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 18.dp,
                strong = isActive,
                accent = if (isActive) GalxColors.NebulaCyan else GalxColors.CosmicViolet,
                onClick = { onSelectProvider(provider.id) }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = provider.name,
                                    fontFamily = BodyFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = GalxColors.StarlightText
                                )
                                PixelBadge(text = provider.version, accent = GalxColors.NebulaCyan)
                                if (isActive) {
                                    PixelBadge(text = "ACTIVE", accent = GalxColors.SuccessMint)
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = provider.effectiveBaseUrl,
                                fontFamily = BodyFontFamily,
                                fontSize = 12.sp,
                                color = GalxColors.MutedStarText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        LiquidButton(
                            text = if (isTesting) "..." else "TEST",
                            primary = false,
                            accent = GalxColors.SuccessMint,
                            onClick = { if (!isBusy) onTestProvider(provider.id) }
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier
                                .liquidTouch(
                                    shape = RoundedCornerShape(10.dp),
                                    onClick = {
                                        if (!isBusy) {
                                            domainInput = provider.effectiveBaseUrl
                                            editingProvider = provider
                                        }
                                    }
                                )
                                .padding(horizontal = 6.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "Edit domain",
                                tint = GalxColors.NebulaCyan,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Edit Domain",
                                fontFamily = BodyFontFamily,
                                fontSize = 12.sp,
                                color = GalxColors.NebulaCyan
                            )
                        }

                        Row(
                            modifier = Modifier
                                .liquidTouch(
                                    shape = RoundedCornerShape(10.dp),
                                    accent = Color(0xFFF87171),
                                    onClick = { if (!isBusy) onRemoveProvider(provider.id) }
                                )
                                .padding(horizontal = 6.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Remove provider",
                                tint = Color(0xFFF87171),
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Remove",
                                fontFamily = BodyFontFamily,
                                fontSize = 12.sp,
                                color = Color(0xFFF87171)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MediaDetailsScreen(
    item: MediaItem,
    isSaved: Boolean,
    onToggleSave: () -> Unit,
    onBack: () -> Unit,
    onNotify: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 36.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(295.dp)
            ) {
                AsyncImage(
                    model = item.backdropUrl.ifBlank { item.posterUrl },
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
                                    Color(0x7806070D),
                                    Color(0x2E06070D),
                                    GalxColors.DeepSpace
                                )
                            )
                        )
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlassCard(
                        modifier = Modifier.size(42.dp),
                        cornerRadius = 21.dp,
                        strong = true,
                        onClick = onBack
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = GalxColors.StarlightText,
                            modifier = Modifier
                                .align(Alignment.Center)
                                .size(20.dp)
                        )
                    }

                    GlassCard(
                        modifier = Modifier.size(42.dp),
                        cornerRadius = 21.dp,
                        strong = true,
                        accent = if (isSaved) GalxColors.NebulaCyan else GalxColors.CosmicViolet,
                        onClick = onToggleSave
                    ) {
                        Icon(
                            imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = if (isSaved) "Remove from Saved" else "Save",
                            tint = if (isSaved) GalxColors.NebulaCyan else GalxColors.StarlightText,
                            modifier = Modifier
                                .align(Alignment.Center)
                                .size(20.dp)
                        )
                    }
                }
            }
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PixelBadge(text = item.quality, accent = GalxColors.NebulaCyan)
                    if (item.year.isNotBlank()) {
                        PixelBadge(text = item.year, accent = GalxColors.StarlightText)
                    }
                    if (item.rating.isNotBlank()) {
                        Surface(
                            color = GalxColors.BadgeBacking,
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, GalxColors.WarningAmber.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = GalxColors.WarningAmber,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = item.rating,
                                    fontFamily = PixelFontFamily,
                                    fontSize = 10.sp,
                                    color = GalxColors.WarningAmber
                                )
                            }
                        }
                    }
                }

                Text(
                    text = item.title,
                    fontFamily = BodyFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    color = GalxColors.StarlightText
                )

                Text(
                    text = item.genres.joinToString(" · "),
                    fontFamily = BodyFontFamily,
                    fontSize = 13.sp,
                    color = GalxColors.NebulaCyan
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LiquidButton(
                        text = "PLAY",
                        icon = Icons.Rounded.PlayArrow,
                        primary = true,
                        onClick = { onNotify("Connect a live provider stream to start playback") },
                        modifier = Modifier.weight(1f)
                    )
                    LiquidButton(
                        text = "DOWNLOAD",
                        icon = Icons.Rounded.Download,
                        primary = false,
                        accent = GalxColors.CosmicViolet,
                        onClick = { onNotify("Download queue connects with live stream resolver") },
                        modifier = Modifier.weight(1f)
                    )
                }

                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 18.dp
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "SYNOPSIS",
                            fontFamily = PixelFontFamily,
                            fontSize = 12.sp,
                            color = Color(0xFFC4B5FD)
                        )
                        Text(
                            text = item.synopsis.ifBlank { "No description available." },
                            fontFamily = BodyFontFamily,
                            fontSize = 13.sp,
                            lineHeight = 20.sp,
                            color = GalxColors.MutedStarText
                        )
                    }
                }
            }
        }
    }
}
