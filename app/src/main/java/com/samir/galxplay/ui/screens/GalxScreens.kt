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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import java.net.URI
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.Icon
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material3.IconButton
import coil.compose.AsyncImage
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.samir.galxplay.data.WatchHistoryEntry
import com.samir.galxplay.data.WatchHistoryStore
import com.samir.galxplay.domain.model.Episode
import com.samir.galxplay.domain.model.HomeSection
import com.samir.galxplay.domain.model.MediaItem
import com.samir.galxplay.domain.model.MediaType
import com.samir.galxplay.domain.model.ProviderInfo
import com.samir.galxplay.domain.model.StreamSource
import com.samir.galxplay.engine.ProviderHealthReport
import com.samir.galxplay.engine.StoredProviderMeta
import com.samir.galxplay.ui.components.CrystalSwitch
import com.samir.galxplay.ui.components.GalxPosterImage
import com.samir.galxplay.ui.components.GlassCard
import com.samir.galxplay.ui.components.LiquidButton
import com.samir.galxplay.ui.components.LiquidChip
import com.samir.galxplay.ui.components.PixelBadge
import com.samir.galxplay.ui.components.PosterCard
import com.samir.galxplay.ui.components.TrendingParallaxCarousel
import com.samir.galxplay.ui.components.liquidTouch
import com.samir.galxplay.ui.theme.BodyFontFamily
import com.samir.galxplay.ui.theme.BrandLogoFontFamily
import com.samir.galxplay.ui.theme.GalxColors
import com.samir.galxplay.ui.theme.PixelFontFamily
import kotlin.math.roundToInt

object SampleCatalog {
    val genres = listOf(
        "Action", "Thriller", "Crime", "Drama", "Comedy",
        "Sci-Fi", "Adventure", "Mystery", "Horror", "Fantasy",
        "Romance", "Animation"
    )
    val industries = listOf("Hollywood", "Bollywood", "South", "Korean", "Bengali")
    val languages = listOf("Hindi", "English", "Bengali", "Tamil", "Telugu")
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
private fun ContinueWatchingCard(
    entry: WatchHistoryEntry,
    onResume: () -> Unit,
    onRemove: () -> Unit
) {
    val pct = (entry.progressFraction * 100f).roundToInt().coerceIn(1, 99)
    GlassCard(
        modifier = Modifier.width(214.dp),
        cornerRadius = 18.dp,
        accent = GalxColors.NebulaCyan,
        onClick = onResume
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(114.dp)
            ) {
                GalxPosterImage(
                    url = entry.mediaItem.backdropUrl.ifBlank { entry.mediaItem.posterUrl },
                    title = entry.mediaItem.title,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0x5506070D),
                                    Color(0x2606070D),
                                    Color(0xE006070D)
                                )
                            )
                        )
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PixelBadge(
                        text = entry.badgeLabel,
                        accent = GalxColors.NebulaCyan
                    )
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(Color(0xA8050712))
                            .liquidTouch(shape = CircleShape, onClick = onRemove),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Remove from Continue Watching",
                            tint = GalxColors.StarlightText,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color(0xB8080D1F)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = "Resume",
                        tint = GalxColors.NebulaCyan,
                        modifier = Modifier.size(22.dp)
                    )
                }

                // Bottom progress track
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(4.dp)
                        .background(Color.White.copy(alpha = 0.2f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(entry.progressFraction.coerceIn(0.04f, 1f))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(GalxColors.CosmicViolet, GalxColors.NebulaCyan)
                                )
                            )
                    )
                }
            }

            Column(
                modifier = Modifier.padding(horizontal = 11.dp, vertical = 9.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = entry.mediaItem.title,
                    fontFamily = BodyFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = GalxColors.StarlightText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (!entry.episodeTitle.isNullOrBlank()) {
                        "${entry.episodeTitle} · $pct%"
                    } else {
                        "Resume · $pct% watched"
                    },
                    fontFamily = BodyFontFamily,
                    fontSize = 11.sp,
                    color = GalxColors.MutedStarText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun HomeScreen(
    activeProvider: ProviderInfo,
    hasInstalledProvider: Boolean,
    sections: List<HomeSection>,
    continueWatching: List<WatchHistoryEntry>,
    isLoading: Boolean,
    errorMessage: String?,
    isProviderDropdownOpen: Boolean,
    dialFeedbackEnabled: Boolean,
    drawerFilter: String?,
    onClearDrawerFilter: () -> Unit,
    onOpenDrawer: () -> Unit,
    onOpenProviderSwitcher: () -> Unit,
    onRefresh: () -> Unit,
    onOpenPluginsHub: () -> Unit,
    onResumeWatching: (WatchHistoryEntry) -> Unit,
    onRemoveContinueWatching: (WatchHistoryEntry) -> Unit,
    onOpenDetails: (MediaItem) -> Unit,
    onOpenSection: (HomeSection) -> Unit = {}
) {
    var selectedCategory by remember { mutableStateOf("ALL") }
    val categories = listOf("ALL", "MOVIES", "SERIES", "LATEST")

    val chevronRotation by animateFloatAsState(
        targetValue = if (isProviderDropdownOpen) 180f else 0f,
        animationSpec = tween(durationMillis = 200),
        label = "providerChevron"
    )

    val filteredSections = remember(sections, selectedCategory, drawerFilter) {
        sections.mapNotNull { section ->
            val byType = when (selectedCategory) {
                "MOVIES" -> section.items.filter { it.type == MediaType.MOVIE }
                "SERIES" -> section.items.filter { it.type == MediaType.SERIES }
                else -> section.items
            }
            val finalItems = if (drawerFilter.isNullOrBlank()) {
                byType
            } else {
                byType.filter { item ->
                    item.genres.any { it.equals(drawerFilter, ignoreCase = true) } ||
                        item.languages.any { drawerFilter.startsWith(it, ignoreCase = true) } ||
                        item.title.contains(drawerFilter, ignoreCase = true)
                }
            }
            if (finalItems.isEmpty()) null else section.copy(items = finalItems)
        }
    }

    val carouselItems = remember(sections) {
        sections
            .flatMap { it.items }
            .distinctBy { "${it.providerId}:${it.id}:${it.url}" }
            .take(6)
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
                        fontFamily = BrandLogoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        letterSpacing = 1.4.sp,
                        color = GalxColors.StarlightText
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (hasInstalledProvider) {
                        GlassCard(
                            modifier = Modifier.size(34.dp),
                            cornerRadius = 17.dp,
                            onClick = { if (!isLoading) onRefresh() }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Refresh home",
                                tint = if (isLoading) GalxColors.NebulaCyan else GalxColors.StarlightText,
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .size(17.dp)
                            )
                        }
                    }

                    GlassCard(
                        modifier = Modifier
                            .wrapContentWidth()
                            .widthIn(max = 138.dp),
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
                                    .background(
                                        if (hasInstalledProvider) GalxColors.NebulaCyan
                                        else GalxColors.WarningAmber
                                    )
                            )
                            Text(
                                text = activeProvider.name.uppercase(),
                                fontFamily = PixelFontFamily,
                                fontSize = 10.sp,
                                color = GalxColors.StarlightText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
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
        }

        if (!hasInstalledProvider) {
            item {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    cornerRadius = 22.dp,
                    strong = true,
                    accent = GalxColors.NebulaCyan
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PixelBadge(text = "QUICKJS ENGINE READY", accent = GalxColors.NebulaCyan)
                        Text(
                            text = "No .js provider installed yet",
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = GalxColors.StarlightText
                        )
                        Text(
                            text = "Import a local .js plugin or install one from a GitHub repo URL to load live movies, series and streams.",
                            fontFamily = BodyFontFamily,
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                            color = GalxColors.MutedStarText
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        LiquidButton(
                            text = "OPEN PROVIDERS HUB",
                            icon = Icons.Rounded.Extension,
                            primary = true,
                            onClick = onOpenPluginsHub,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        } else {
            if (isLoading && sections.isEmpty()) {
                item {
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        cornerRadius = 22.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(
                                color = GalxColors.NebulaCyan,
                                strokeWidth = 2.5.dp,
                                modifier = Modifier.size(24.dp)
                            )
                            Column {
                                Text(
                                    text = "Loading ${activeProvider.name}...",
                                    fontFamily = BodyFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.sp,
                                    color = GalxColors.StarlightText
                                )
                                Text(
                                    text = "Running getHome() in QuickJS sandbox",
                                    fontFamily = BodyFontFamily,
                                    fontSize = 12.sp,
                                    color = GalxColors.MutedStarText
                                )
                            }
                        }
                    }
                }
            }

            if (!errorMessage.isNullOrBlank()) {
                item {
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        cornerRadius = 20.dp,
                        accent = Color(0xFFF87171)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ErrorOutline,
                                    contentDescription = null,
                                    tint = Color(0xFFF87171),
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "Failed to load ${activeProvider.name}",
                                    fontFamily = BodyFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp,
                                    color = GalxColors.StarlightText
                                )
                            }
                            Text(
                                text = errorMessage,
                                fontFamily = BodyFontFamily,
                                fontSize = 12.sp,
                                color = Color(0xFFFCA5A5)
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                LiquidButton(
                                    text = "RETRY",
                                    icon = Icons.Rounded.Refresh,
                                    primary = true,
                                    onClick = onRefresh
                                )
                                LiquidButton(
                                    text = "PLUGINS",
                                    icon = Icons.Rounded.Extension,
                                    primary = false,
                                    accent = GalxColors.CosmicViolet,
                                    onClick = onOpenPluginsHub
                                )
                            }
                        }
                    }
                }
            }

            if (carouselItems.isNotEmpty()) {
                item {
                    key(activeProvider.id, carouselItems.size) {
                        TrendingParallaxCarousel(
                            items = carouselItems,
                            dialFeedbackEnabled = dialFeedbackEnabled,
                            onOpenDetails = onOpenDetails
                        )
                    }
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
            }

            if (continueWatching.isNotEmpty() && selectedCategory == "ALL" && drawerFilter == null) {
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
                                text = "CONTINUE WATCHING",
                                fontFamily = PixelFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                letterSpacing = 1.sp,
                                color = GalxColors.NebulaCyan
                            )
                            Text(
                                text = "${continueWatching.size} RECENT",
                                fontFamily = PixelFontFamily,
                                fontSize = 10.sp,
                                color = GalxColors.MutedStarText
                            )
                        }

                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(
                                items = continueWatching,
                                key = { "${it.mediaItem.providerId}_${it.mediaItem.id}_${it.episodeId ?: "movie"}" }
                            ) { entry ->
                                ContinueWatchingCard(
                                    entry = entry,
                                    onResume = { onResumeWatching(entry) },
                                    onRemove = { onRemoveContinueWatching(entry) }
                                )
                            }
                        }
                    }
                }
            }

            if (!isLoading && errorMessage == null && sections.isEmpty()) {
                item {
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        cornerRadius = 20.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "${activeProvider.name} returned 0 titles",
                                fontFamily = BodyFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp,
                                color = GalxColors.StarlightText
                            )
                            Text(
                                text = "Try refreshing or test the script inside Providers Hub.",
                                fontFamily = BodyFontFamily,
                                fontSize = 12.sp,
                                color = GalxColors.MutedStarText
                            )
                            LiquidButton(
                                text = "RETRY",
                                icon = Icons.Rounded.Refresh,
                                primary = false,
                                onClick = onRefresh
                            )
                        }
                    }
                }
            } else if (sections.isNotEmpty() && filteredSections.isEmpty()) {
                item {
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        cornerRadius = 18.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "No titles match the current filter",
                                fontFamily = BodyFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                color = GalxColors.StarlightText
                            )
                            LiquidButton(
                                text = "SHOW ALL",
                                primary = false,
                                onClick = {
                                    selectedCategory = "ALL"
                                    onClearDrawerFilter()
                                }
                            )
                        }
                    }
                }
            } else {
                items(
                    items = filteredSections,
                    key = { "${activeProvider.id}_${it.title}_${it.items.size}" }
                ) { section ->
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = section.title.uppercase(),
                                fontFamily = PixelFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                letterSpacing = 1.sp,
                                color = GalxColors.StarlightText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                onClick = { onOpenSection(section) },
                                color = GalxColors.NebulaCyan.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(999.dp),
                                border = BorderStroke(1.dp, GalxColors.NebulaCyan.copy(alpha = 0.42f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = "SEE ALL",
                                        fontFamily = PixelFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 10.sp,
                                        letterSpacing = 0.7.sp,
                                        color = GalxColors.NebulaCyan,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.ChevronRight,
                                        contentDescription = "See all ${section.title}",
                                        tint = GalxColors.NebulaCyan,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }

                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(
                                items = section.items,
                                key = { "${it.providerId}_${it.id}_${it.url}" }
                            ) { item ->
                                PosterCard(item = item, onClick = { onOpenDetails(item) })
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SearchScreen(
    query: String,
    searchAllProviders: Boolean,
    hasInstalledProvider: Boolean,
    isSearching: Boolean,
    errorMessage: String?,
    results: List<MediaItem>,
    onQueryChange: (String) -> Unit,
    onToggleSearchAll: () -> Unit,
    onSubmitSearch: () -> Unit,
    onOpenPluginsHub: () -> Unit,
    onOpenDetails: (MediaItem) -> Unit
) {
    val rows = remember(results) { results.chunked(2) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "SEARCH GALAXY",
                fontFamily = PixelFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                letterSpacing = 1.2.sp,
                color = GalxColors.StarlightText
            )
        }

        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 18.dp,
                strong = true
            ) {
                TextField(
                    value = query,
                    onValueChange = onQueryChange,
                    placeholder = {
                        Text(
                            text = "Search movies, series...",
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
                        if (isSearching) {
                            CircularProgressIndicator(
                                color = GalxColors.NebulaCyan,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                        } else if (query.isNotEmpty()) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .liquidTouch(shape = CircleShape, onClick = { onQueryChange("") }),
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
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onSubmitSearch() }),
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
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LiquidChip(
                    text = if (searchAllProviders) "ALL PROVIDERS" else "ACTIVE ONLY",
                    selected = searchAllProviders,
                    accent = GalxColors.CosmicViolet,
                    onClick = onToggleSearchAll
                )
                LiquidChip(
                    text = "${results.size} RESULTS",
                    selected = false,
                    accent = GalxColors.NebulaCyan,
                    onClick = { if (query.isNotBlank()) onSubmitSearch() }
                )
            }
        }

        if (!hasInstalledProvider) {
            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 18.dp
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Install a .js provider to search live titles",
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp,
                            color = GalxColors.StarlightText
                        )
                        LiquidButton(
                            text = "OPEN PROVIDERS HUB",
                            icon = Icons.Rounded.Extension,
                            primary = false,
                            onClick = onOpenPluginsHub
                        )
                    }
                }
            }
        } else if (!errorMessage.isNullOrBlank()) {
            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 18.dp,
                    accent = Color(0xFFF87171)
                ) {
                    Text(
                        text = errorMessage,
                        fontFamily = BodyFontFamily,
                        fontSize = 13.sp,
                        color = Color(0xFFFCA5A5),
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else if (query.isBlank()) {
            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 18.dp
                ) {
                    Text(
                        text = "Type a movie or series name to search across your installed .js providers.",
                        fontFamily = BodyFontFamily,
                        fontSize = 13.sp,
                        color = GalxColors.MutedStarText,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else if (!isSearching && results.isEmpty()) {
            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 18.dp
                ) {
                    Text(
                        text = "No results found for \"$query\".",
                        fontFamily = BodyFontFamily,
                        fontSize = 13.sp,
                        color = GalxColors.MutedStarText,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(rows) { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    rowItems.forEach { item ->
                        PosterCard(item = item, onClick = { onOpenDetails(item) })
                    }
                    if (rowItems.size == 1) {
                        Spacer(modifier = Modifier.width(138.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun OfflineScreen(
    downloads: List<com.samir.galxplay.download.DownloadUiItem> = emptyList(),
    onPlayDownload: (com.samir.galxplay.download.DownloadUiItem) -> Unit = {},
    onPauseDownload: (String) -> Unit = {},
    onResumeDownload: (String) -> Unit = {},
    onRemoveDownload: (String) -> Unit = {}
) {
    val completedCount = downloads.count { it.isCompleted }
    val activeCount = downloads.count { it.isActive }
    val totalBytes = downloads.sumOf {
        if (it.bytesDownloaded > 0L) it.bytesDownloaded else it.contentLength.coerceAtLeast(0L)
    }
    val totalMbText = if (totalBytes >= 1024L * 1024L * 1024L) {
        String.format(java.util.Locale.US, "%.2f GB", totalBytes / (1024.0 * 1024.0 * 1024.0))
    } else {
        String.format(java.util.Locale.US, "%.0f MB", totalBytes / (1024.0 * 1024.0))
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Offline",
                    fontFamily = PixelFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    letterSpacing = 1.2.sp,
                    color = GalxColors.StarlightText
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PixelBadge(text = "${downloads.size} ITEMS", accent = Color(0xFFC4B5FD))
                    if (totalBytes > 0L) {
                        PixelBadge(text = totalMbText, accent = GalxColors.NebulaCyan)
                    }
                }
            }
        }

        if (downloads.isEmpty()) {
            item {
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
                            PixelBadge(text = "READY", accent = GalxColors.SuccessMint)
                        }
                        Text(
                            text = "No downloads yet",
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp,
                            color = GalxColors.StarlightText
                        )
                        Text(
                            text = "Open any movie or episode and tap DOWNLOAD to save it for offline playback.",
                            fontFamily = BodyFontFamily,
                            fontSize = 13.sp,
                            color = GalxColors.MutedStarText
                        )
                    }
                }
            }
        } else {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (activeCount > 0) {
                        PixelBadge(text = "$activeCount ACTIVE", accent = GalxColors.NebulaCyan)
                    }
                    if (completedCount > 0) {
                        PixelBadge(text = "$completedCount READY", accent = GalxColors.SuccessMint)
                    }
                }
            }

            items(
                items = downloads,
                key = { it.record.downloadId }
            ) { dl ->
                val pct = dl.percentDownloaded.coerceIn(0f, 100f)
                val statusLabel = when {
                    dl.isCompleted -> "READY · ${dl.record.stream.quality}"
                    dl.isPaused -> "PAUSED · ${pct.toInt()}%"
                    dl.isFailed -> "FAILED"
                    dl.state == androidx.media3.exoplayer.offline.Download.STATE_QUEUED -> "QUEUED"
                    else -> "DOWNLOADING · ${pct.toInt()}%"
                }
                val statusAccent = when {
                    dl.isCompleted -> GalxColors.SuccessMint
                    dl.isFailed -> GalxColors.WarningAmber
                    dl.isPaused -> Color(0xFFC4B5FD)
                    else -> GalxColors.NebulaCyan
                }

                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 18.dp,
                    strong = dl.isCompleted,
                    accent = statusAccent,
                    onClick = {
                        if (dl.isCompleted) onPlayDownload(dl)
                    }
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AsyncImage(
                                model = dl.record.mediaItem.posterUrl.ifBlank { null },
                                contentDescription = dl.record.displayTitle,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(width = 58.dp, height = 82.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFF141826))
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                PixelBadge(text = statusLabel, accent = statusAccent)
                                Text(
                                    text = dl.record.displayTitle,
                                    fontFamily = BodyFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp,
                                    color = GalxColors.StarlightText,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = dl.record.badgeLabel,
                                    fontFamily = BodyFontFamily,
                                    fontSize = 12.sp,
                                    color = GalxColors.MutedStarText
                                )
                            }
                        }

                        if (!dl.isCompleted) {
                            androidx.compose.material3.LinearProgressIndicator(
                                progress = { pct / 100f },
                                modifier = Modifier.fillMaxWidth(),
                                color = statusAccent,
                                trackColor = Color.White.copy(alpha = 0.12f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (dl.isCompleted) {
                                LiquidButton(
                                    text = "Play Offline",
                                    icon = Icons.Rounded.PlayArrow,
                                    primary = true,
                                    onClick = { onPlayDownload(dl) }
                                )
                            } else if (dl.isPaused || dl.isFailed) {
                                LiquidButton(
                                    text = "Resume",
                                    icon = Icons.Rounded.PlayArrow,
                                    primary = true,
                                    onClick = { onResumeDownload(dl.record.downloadId) }
                                )
                            } else {
                                LiquidButton(
                                    text = "Pause",
                                    icon = Icons.Rounded.Pause,
                                    primary = false,
                                    onClick = { onPauseDownload(dl.record.downloadId) }
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            IconButton(
                                onClick = { onRemoveDownload(dl.record.downloadId) }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Delete,
                                    contentDescription = "Delete download",
                                    tint = GalxColors.MutedStarText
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
fun SavedScreen(
    savedItems: List<MediaItem>,
    onOpenDetails: (MediaItem) -> Unit
) {
    val rows = remember(savedItems) { savedItems.chunked(2) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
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
        }

        if (savedItems.isEmpty()) {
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
                            text = "Your watchlist is empty",
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp,
                            color = GalxColors.StarlightText
                        )
                        Text(
                            text = "Tap the bookmark icon on any movie or series to save it here permanently.",
                            fontFamily = BodyFontFamily,
                            fontSize = 13.sp,
                            color = GalxColors.MutedStarText
                        )
                    }
                }
            }
        } else {
            items(rows) { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    rowItems.forEach { item ->
                        PosterCard(item = item, onClick = { onOpenDetails(item) })
                    }
                    if (rowItems.size == 1) {
                        Spacer(modifier = Modifier.width(138.dp))
                    }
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
    wifiOnlyDownloads: Boolean,
    onToggleWifiOnlyDownloads: (Boolean) -> Unit,
    useExternalPlayer: Boolean,
    onToggleExternalPlayer: (Boolean) -> Unit,
    onOpenPlugins: () -> Unit,
    onNotify: (String) -> Unit
) {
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
                        onCheckedChange = onToggleWifiOnlyDownloads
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
                        onCheckedChange = onToggleExternalPlayer
                    )
                    HorizontalDivider(
                        color = Color.White.copy(alpha = 0.08f),
                        modifier = Modifier.padding(vertical = 10.dp)
                    )
                    SettingsActionRow(
                        icon = Icons.Rounded.HighQuality,
                        title = "Default Stream Quality",
                        value = "1080P",
                        onClick = { onNotify("Quality preference applies during stream selection") }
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
                                text = "GalxPlay v0.3.2-alpha",
                                fontFamily = BodyFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                color = GalxColors.StarlightText
                            )
                            Text(
                                text = "Live QuickJS + Media3 Pro Player · Android 10+",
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
            containerColor = Color(0xFF0E1016),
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
            containerColor = Color(0xFF0E1016),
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
    episodes: List<Episode>,
    latestHistory: WatchHistoryEntry?,
    isLoadingDetails: Boolean,
    detailsError: String?,
    isResolvingStreams: Boolean,
    streamDialogTitle: String?,
    resolvedStreams: List<StreamSource>?,
    isDownloadMode: Boolean = false,
    isSaved: Boolean,
    onToggleSave: () -> Unit,
    onResolveStreams: (targetUrl: String, label: String, episode: Episode?) -> Unit,
    onDismissStreamDialog: () -> Unit,
    onSelectStream: (StreamSource, String) -> Unit,
    onDownloadEpisode: (targetUrl: String, label: String, episode: Episode?) -> Unit = { _, _, _ -> },
    onBack: () -> Unit,
    onNotify: (String) -> Unit
) {
    val orderedEpisodes = remember(episodes) {
        episodes.sortedWith(compareBy<Episode>({ it.season }, { it.number }))
    }
    val seasons = remember(orderedEpisodes) {
        orderedEpisodes.map { it.season }.distinct().sorted()
    }
    val resumeEpisode = remember(orderedEpisodes, latestHistory) {
        val epId = latestHistory?.episodeId
        if (epId.isNullOrBlank()) null
        else orderedEpisodes.firstOrNull { it.id == epId }
    }
    var selectedSeason by remember(seasons, resumeEpisode?.season) {
        mutableIntStateOf(resumeEpisode?.season ?: seasons.firstOrNull() ?: 1)
    }
    val seasonEpisodes = remember(orderedEpisodes, selectedSeason) {
        orderedEpisodes.filter { it.season == selectedSeason }
    }

    if (resolvedStreams != null) {
        val playbackTitle = streamDialogTitle ?: item.title
        AlertDialog(
            onDismissRequest = onDismissStreamDialog,
            containerColor = Color(0xFF0E1016),
            titleContentColor = GalxColors.StarlightText,
            textContentColor = GalxColors.MutedStarText,
            title = {
                Text(
                    text = if (isDownloadMode) {
                        "Download Quality (${resolvedStreams.size})"
                    } else {
                        "Select Stream (${resolvedStreams.size})"
                    },
                    fontFamily = PixelFontFamily,
                    fontSize = 15.sp,
                    color = if (isDownloadMode) Color(0xFFC4B5FD) else GalxColors.NebulaCyan
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = playbackTitle,
                        fontFamily = BodyFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = GalxColors.StarlightText,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    resolvedStreams.forEach { stream ->
                        StreamOptionCard(
                            stream = stream,
                            isDownloadMode = isDownloadMode,
                            onClick = { onSelectStream(stream, playbackTitle) }
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = onDismissStreamDialog) {
                    Text("Close", fontFamily = BodyFontFamily, fontWeight = FontWeight.SemiBold, color = GalxColors.MutedStarText)
                }
            }
        )
    }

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
                GalxPosterImage(
                    url = item.backdropUrl.ifBlank { item.posterUrl },
                    title = item.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0x66000000),
                                    Color(0x22000000),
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
                    if (isLoadingDetails) {
                        CircularProgressIndicator(
                            color = GalxColors.NebulaCyan,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Text(
                    text = item.title,
                    fontFamily = BodyFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    color = GalxColors.StarlightText
                )

                if (item.genres.isNotEmpty()) {
                    Text(
                        text = item.genres.joinToString(" · "),
                        fontFamily = BodyFontFamily,
                        fontSize = 13.sp,
                        color = GalxColors.NebulaCyan
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val primaryEpisode = resumeEpisode ?: seasonEpisodes.firstOrNull() ?: orderedEpisodes.firstOrNull()
                    val primaryTargetUrl = primaryEpisode?.url ?: item.url
                    val primaryLabel = primaryEpisode?.let {
                        "${item.title} · S${it.season}E${it.number} ${it.title}"
                    } ?: item.title

                    val canResumeMovie = orderedEpisodes.isEmpty() &&
                        latestHistory != null &&
                        latestHistory.positionMs >= WatchHistoryStore.MIN_RESUME_MS &&
                        !latestHistory.isCompleted

                    val playButtonLabel = when {
                        isResolvingStreams -> "LOADING..."
                        resumeEpisode != null -> "RESUME S${resumeEpisode.season}E${resumeEpisode.number}"
                        canResumeMovie -> "RESUME"
                        primaryEpisode != null -> "PLAY S${primaryEpisode.season}E${primaryEpisode.number}"
                        else -> "PLAY"
                    }

                    LiquidButton(
                        text = playButtonLabel,
                        icon = Icons.Rounded.PlayArrow,
                        primary = true,
                        onClick = {
                            if (!isResolvingStreams) {
                                onResolveStreams(primaryTargetUrl, primaryLabel, primaryEpisode)
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                    LiquidButton(
                        text = "Download",
                        icon = Icons.Rounded.Download,
                        primary = false,
                        accent = GalxColors.CosmicViolet,
                        onClick = {
                            if (!isResolvingStreams) {
                                onDownloadEpisode(primaryTargetUrl, primaryLabel, primaryEpisode)
                            }
                        },
                        modifier = Modifier.weight(1f)
                    )
                }

                if (!detailsError.isNullOrBlank()) {
                    Text(
                        text = "Details note: $detailsError",
                        fontFamily = BodyFontFamily,
                        fontSize = 12.sp,
                        color = GalxColors.WarningAmber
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
                            text = "Synopsis",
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

        if (orderedEpisodes.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Column(
                    modifier = Modifier.padding(horizontal = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Episodes",
                            fontFamily = PixelFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            letterSpacing = 1.sp,
                            color = GalxColors.StarlightText
                        )
                        PixelBadge(text = "${seasonEpisodes.size} Episodes", accent = GalxColors.NebulaCyan)
                    }

                    if (seasons.isNotEmpty()) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(seasons) { seasonNum ->
                                LiquidChip(
                                    text = "Season $seasonNum",
                                    selected = seasonNum == selectedSeason,
                                    accent = GalxColors.CosmicViolet,
                                    onClick = { selectedSeason = seasonNum }
                                )
                            }
                        }
                    }
                }
            }

            items(
                items = seasonEpisodes,
                key = { "${it.id}_${it.season}_${it.number}" }
            ) { ep ->
                val isLastWatched = resumeEpisode != null && ep.id == resumeEpisode.id
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 5.dp),
                    cornerRadius = 16.dp,
                    strong = isLastWatched,
                    accent = if (isLastWatched) GalxColors.NebulaCyan else GalxColors.CosmicViolet,
                    onClick = {
                        if (!isResolvingStreams) {
                            onResolveStreams(
                                ep.url,
                                "${item.title} · S${ep.season}E${ep.number} ${ep.title}",
                                ep
                            )
                        }
                    }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 11.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = if (isLastWatched) {
                                GalxColors.SuccessMint.copy(alpha = 0.16f)
                            } else {
                                Color.White.copy(alpha = 0.08f)
                            },
                            border = BorderStroke(
                                1.dp,
                                if (isLastWatched) {
                                    GalxColors.SuccessMint.copy(alpha = 0.50f)
                                } else {
                                    Color.White.copy(alpha = 0.16f)
                                }
                            )
                        ) {
                            Box(
                                modifier = Modifier.size(38.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = "Play episode",
                                    tint = if (isLastWatched) GalxColors.SuccessMint else Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = ep.title.ifBlank { "Episode ${ep.number}" },
                                fontFamily = BodyFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                color = GalxColors.StarlightText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (isLastWatched) {
                                    "S${ep.season} · E${ep.number} · Continue watching"
                                } else {
                                    "Season ${ep.season} · Episode ${ep.number}"
                                },
                                fontFamily = BodyFontFamily,
                                fontSize = 11.5.sp,
                                color = if (isLastWatched) GalxColors.SuccessMint else GalxColors.MutedStarText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Surface(
                            shape = CircleShape,
                            color = Color(0xFF151821),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f))
                        ) {
                            IconButton(
                                onClick = {
                                    if (!isResolvingStreams) {
                                        onDownloadEpisode(
                                            ep.url,
                                            "${item.title} · S${ep.season}E${ep.number} ${ep.title}",
                                            ep
                                        )
                                    }
                                },
                                modifier = Modifier.size(38.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Download,
                                    contentDescription = "Download episode",
                                    tint = GalxColors.StarlightText,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}


@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StreamOptionCard(
    stream: StreamSource,
    isDownloadMode: Boolean = false,
    onClick: () -> Unit
) {
    val hostLabel = remember(stream.url) { formatStreamServerLabel(stream.url) }

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 14.dp,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 11.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PixelBadge(
                        text = stream.quality.ifBlank { "HD" },
                        accent = GalxColors.NebulaCyan
                    )
                    PixelBadge(
                        text = if (stream.isHls) "HLS" else "MP4",
                        accent = Color(0xFFC4B5FD)
                    )
                    if (stream.audioLanguages.isNotEmpty()) {
                        PixelBadge(
                            text = stream.audioLanguages.take(3).joinToString(" / "),
                            accent = GalxColors.SuccessMint
                        )
                    }
                    if (stream.subtitles.isNotEmpty()) {
                        PixelBadge(
                            text = "CC",
                            accent = Color(0xFFFDE68A)
                        )
                    }
                }
                Text(
                    text = hostLabel,
                    fontFamily = BodyFontFamily,
                    fontSize = 11.sp,
                    color = GalxColors.MutedStarText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            val actionAccent = if (isDownloadMode) Color(0xFFC4B5FD) else GalxColors.NebulaCyan
            Surface(
                shape = CircleShape,
                color = actionAccent.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, actionAccent.copy(alpha = 0.45f))
            ) {
                Box(
                    modifier = Modifier.size(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isDownloadMode) Icons.Rounded.Download else Icons.Rounded.PlayArrow,
                        contentDescription = if (isDownloadMode) "Download stream" else "Play stream",
                        tint = actionAccent,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

private fun formatStreamServerLabel(rawUrl: String): String {
    val low = rawUrl.lowercase()
    return when {
        "r2.cloudflarestorage.com" in low || ".r2.dev" in low -> "Cloudflare R2 · High-Speed Direct"
        "pixeldrain." in low -> "Pixeldrain · Fast Mirror"
        "hubcdn." in low -> "HubCDN · Direct Stream"
        "hubcloud." in low -> "HubCloud · Server"
        else -> try {
            val host = URI(rawUrl).host?.removePrefix("www.").orEmpty()
            if (host.isNotBlank()) "$host · Direct Stream" else "Direct Stream"
        } catch (_: Exception) {
            "Direct Stream"
        }
    }
}

@Composable
fun CatalogGridScreen(
    title: String,
    subtitle: String,
    items: List<MediaItem>,
    isLoading: Boolean,
    isLoadingMore: Boolean,
    canLoadMore: Boolean,
    errorMessage: String?,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onLoadMore: () -> Unit,
    onOpenDetails: (MediaItem) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlassCard(
                modifier = Modifier.size(38.dp),
                cornerRadius = 12.dp,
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
                    text = title.uppercase(),
                    fontFamily = PixelFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    letterSpacing = 1.1.sp,
                    color = GalxColors.StarlightText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (subtitle.isNotBlank()) {
                    Text(
                        text = subtitle,
                        fontFamily = BodyFontFamily,
                        fontSize = 11.sp,
                        color = GalxColors.MutedStarText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            GlassCard(
                modifier = Modifier.size(38.dp),
                cornerRadius = 12.dp,
                onClick = onRetry
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = "Refresh",
                    tint = GalxColors.NebulaCyan,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(18.dp)
                )
            }
        }

        when {
            isLoading && items.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(
                            color = GalxColors.NebulaCyan,
                            strokeWidth = 2.5.dp,
                            modifier = Modifier.size(32.dp)
                        )
                        Text(
                            text = "Loading $title...",
                            fontFamily = BodyFontFamily,
                            fontSize = 13.sp,
                            color = GalxColors.MutedStarText
                        )
                    }
                }
            }

            errorMessage != null && items.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 20.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Could not load $title",
                                fontFamily = BodyFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp,
                                color = GalxColors.StarlightText
                            )
                            Text(
                                text = errorMessage,
                                fontFamily = BodyFontFamily,
                                fontSize = 12.sp,
                                color = GalxColors.MutedStarText
                            )
                            LiquidButton(
                                text = "RETRY",
                                icon = Icons.Rounded.Refresh,
                                primary = false,
                                onClick = onRetry
                            )
                        }
                    }
                }
            }

            items.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 20.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "No titles found in $title",
                                fontFamily = BodyFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp,
                                color = GalxColors.StarlightText
                            )
                            LiquidButton(
                                text = "GO BACK",
                                primary = false,
                                onClick = onBack
                            )
                        }
                    }
                }
            }

            else -> {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 14.dp,
                        end = 14.dp,
                        top = 4.dp,
                        bottom = 36.dp
                    ),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    gridItems(
                        items = items,
                        key = { "${it.providerId}_${it.id}_${it.url}" }
                    ) { media ->
                        PosterCard(
                            item = media,
                            onClick = { onOpenDetails(media) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 8.dp, bottom = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            when {
                                isLoadingMore -> {
                                    CircularProgressIndicator(
                                        color = GalxColors.NebulaCyan,
                                        strokeWidth = 2.5.dp,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }

                                canLoadMore -> {
                                    LiquidButton(
                                        text = "LOAD MORE",
                                        icon = Icons.Rounded.Refresh,
                                        primary = false,
                                        onClick = onLoadMore
                                    )
                                }

                                else -> {
                                    Text(
                                        text = "ALL LOADED · ${items.size} TITLES",
                                        fontFamily = PixelFontFamily,
                                        fontSize = 10.sp,
                                        letterSpacing = 0.8.sp,
                                        color = GalxColors.MutedStarText
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
