package com.samir.galxplay.ui.screens
import androidx.compose.material.icons.rounded.Public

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
import com.samir.galxplay.ui.components.isLandscapePosterItem
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.LazyListState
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
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.History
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
import com.samir.galxplay.domain.model.CastMember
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
import com.samir.galxplay.ui.components.rememberAdaptivePosterGlow
import com.samir.galxplay.ui.components.PosterCard
import com.samir.galxplay.ui.components.TrendingParallaxCarousel
import com.samir.galxplay.ui.components.liquidTouch
import com.samir.galxplay.ui.theme.BodyFontFamily
import com.samir.galxplay.ui.theme.BrandLogoFontFamily
import com.samir.galxplay.ui.theme.GalxColors
import com.samir.galxplay.ui.theme.PixelFontFamily
import kotlin.math.roundToInt
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.draw.alpha
import com.samir.galxplay.download.DownloadMetadataStore
import com.samir.galxplay.download.DownloadUiItem
import java.util.Locale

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
    onOpenGalxShelf: () -> Unit = {},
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

        // Featured Antique Wood & Brass Entry Card for Galx Shelf
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFF24140B),
            border = BorderStroke(
                width = 1.15.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFFE7C478),
                        Color(0xFF7B5A24),
                        Color(0xFFD6AE60)
                    )
                )
            ),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .clickable(onClick = onOpenGalxShelf)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xFF3A2214),
                                Color(0xFF23130A),
                                Color(0xFF2E1A0F)
                            )
                        )
                    )
                    .padding(horizontal = 12.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0x38C59B49))
                            .border(0.9.dp, Color(0xFFE7C478).copy(alpha = 0.65f), RoundedCornerShape(10.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MenuBook,
                            contentDescription = "Galx Shelf",
                            tint = Color(0xFFE7C478),
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = "GALX SHELF",
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp,
                            letterSpacing = 1.sp,
                            color = Color(0xFFE7C478)
                        )
                        Text(
                            text = "100 Movies · 40 Series · Yours",
                            fontFamily = BodyFontFamily,
                            fontSize = 10.5.sp,
                            color = Color(0xFFCBB692),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = Color(0xFFE7C478),
                    modifier = Modifier.size(18.dp)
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
    onOpenSection: (HomeSection) -> Unit = {},
    onOpenGalxShelf: () -> Unit = {},
    onOpenMoodPicker: () -> Unit = {},
    remoteNotice: com.samir.galxplay.data.RemoteAnnouncement? = null,
    onDismissRemoteNotice: () -> Unit = {},
    onRemoteNoticeAction: (com.samir.galxplay.data.RemoteAnnouncement) -> Unit = {},
    listState: LazyListState = rememberLazyListState()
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
        state = listState,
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

        if (remoteNotice != null) {
            item(key = "remote_notice_${remoteNotice.id}") {
                RemoteNoticeBannerCard(
                    notice = remoteNotice,
                    onAction = { onRemoteNoticeAction(remoteNotice) },
                    onDismiss = onDismissRemoteNotice
                )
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
                item(key = "home_shimmer_skeleton") {
                    com.samir.galxplay.ui.components.HomeShimmerSkeleton(
                        providerName = activeProvider.name
                    )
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
                        item(key = "galx_shelf_home_chip") {
                            LiquidChip(
                                text = "✦ SHELF",
                                selected = true,
                                accent = Color(0xFFE7C478),
                                onClick = onOpenGalxShelf
                            )
                        }
                        item(key = "mood_time_picker_home_chip") {
                            LiquidChip(
                                text = "✦ MOOD",
                                selected = true,
                                accent = Color(0xFF38BDF8),
                                onClick = onOpenMoodPicker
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
                                PosterCard(
                                    item = item,
                                    isLandscape = isLandscapePosterItem(item, activeProvider.posterStyle),
                                    onClick = { onOpenDetails(item) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    query: String,
    providers: List<StoredProviderMeta> = emptyList(),
    selectedSearchProviderId: String? = null,
    hasInstalledProvider: Boolean,
    isSearching: Boolean,
    errorMessage: String?,
    results: List<MediaItem>,
    searchHistory: List<String> = emptyList(),
    providerNamesById: Map<String, String> = emptyMap(),
    onQueryChange: (String) -> Unit,
    onSelectSearchProvider: (String?) -> Unit = {},
    onSubmitSearch: () -> Unit,
    onSelectHistory: (String) -> Unit = {},
    onRemoveHistory: (String) -> Unit = {},
    onClearHistory: () -> Unit = {},
    onOpenPluginsHub: () -> Unit,
    onOpenDetails: (MediaItem) -> Unit
) {
    var showProviderPicker by remember { mutableStateOf(false) }
    var activeResultFilterId by remember(query, selectedSearchProviderId, results) {
        mutableStateOf<String?>(null)
    }

    val selectedProviderMeta = remember(selectedSearchProviderId, providers) {
        selectedSearchProviderId?.let { id -> providers.firstOrNull { it.id == id } }
    }
    val selectedScopeLabel = selectedProviderMeta?.name ?: "All Providers"

    val providerResultCounts = remember(results) {
        results.groupingBy { it.providerId }.eachCount()
    }
    val displayedResults = remember(results, activeResultFilterId, selectedSearchProviderId) {
        if (selectedSearchProviderId == null && activeResultFilterId != null) {
            results.filter { it.providerId == activeResultFilterId }
        } else {
            results
        }
    }
    val rows = remember(displayedResults) { displayedResults.chunked(2) }
    val quickTopics = remember {
        listOf("Action", "Sci-Fi", "Thriller", "Anime", "Comedy", "Horror", "Hindi", "Marvel")
    }

    if (showProviderPicker) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showProviderPicker = false },
            sheetState = sheetState,
            containerColor = Color(0xFF0E121C),
            contentColor = GalxColors.StarlightText,
            dragHandle = {
                Box(
                    modifier = Modifier
                        .padding(vertical = 10.dp)
                        .width(38.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.22f))
                )
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Search Source",
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = GalxColors.StarlightText
                        )
                        Text(
                            text = "Pick All Providers or search a specific source",
                            fontFamily = BodyFontFamily,
                            fontSize = 12.sp,
                            color = GalxColors.MutedStarText
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.08f))
                            .clickable { showProviderPicker = false },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close",
                            tint = GalxColors.StarlightText,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // Top default option: All Providers
                val isAllSelected = selectedSearchProviderId == null
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (isAllSelected) GalxColors.NebulaCyan.copy(alpha = 0.14f) else GalxColors.GlassFill,
                    border = BorderStroke(
                        1.dp,
                        if (isAllSelected) GalxColors.NebulaCyan.copy(alpha = 0.55f) else GalxColors.GlassBorderMid
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable {
                            showProviderPicker = false
                            onSelectSearchProvider(null)
                        }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(GalxColors.NebulaCyan, GalxColors.CosmicViolet)
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Public,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "All Providers",
                                fontFamily = BodyFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.5.sp,
                                color = if (isAllSelected) GalxColors.NebulaCyan else GalxColors.StarlightText
                            )
                            Text(
                                text = "Search all ${providers.size} installed sources · best matches first",
                                fontFamily = BodyFontFamily,
                                fontSize = 11.5.sp,
                                color = GalxColors.MutedStarText
                            )
                        }
                        if (isAllSelected) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Selected",
                                tint = GalxColors.NebulaCyan,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                if (providers.isNotEmpty()) {
                    HorizontalDivider(color = GalxColors.GlassBorderMid)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 320.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        providers.forEach { meta ->
                            val isSelected = selectedSearchProviderId == meta.id
                            val isAdult = meta.effectiveNsfw
                            val roseAccent = Color(0xFFFB7185)
                            val dotColor = when (meta.lastTestPassed) {
                                true -> GalxColors.SuccessMint
                                false -> Color(0xFFF87171)
                                null -> GalxColors.MutedStarText
                            }
                            val resolvedIconUrl = remember(meta.iconUrl, meta.effectiveBaseUrl) {
                                com.samir.galxplay.domain.model.UrlNormalizer.resolveProviderIconUrl(
                                    meta.iconUrl,
                                    meta.effectiveBaseUrl
                                )
                            }
                            var iconLoaded by remember(resolvedIconUrl) { mutableStateOf(false) }
                            Surface(
                                shape = RoundedCornerShape(15.dp),
                                color = when {
                                    isSelected && isAdult -> roseAccent.copy(alpha = 0.18f)
                                    isSelected -> GalxColors.CosmicViolet.copy(alpha = 0.16f)
                                    isAdult -> roseAccent.copy(alpha = 0.08f)
                                    else -> Color(0xFF141824)
                                },
                                border = BorderStroke(
                                    1.dp,
                                    when {
                                        isSelected && isAdult -> roseAccent.copy(alpha = 0.65f)
                                        isSelected -> GalxColors.CosmicViolet.copy(alpha = 0.55f)
                                        isAdult -> roseAccent.copy(alpha = 0.34f)
                                        else -> GalxColors.GlassBorderMid
                                    }
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(15.dp))
                                    .clickable {
                                        showProviderPicker = false
                                        onSelectSearchProvider(meta.id)
                                    }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 13.dp, vertical = 11.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(11.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(
                                                when {
                                                    iconLoaded -> Color(0xFF0E1426)
                                                    isAdult -> roseAccent.copy(alpha = 0.16f)
                                                    else -> Color.White.copy(alpha = 0.07f)
                                                }
                                            )
                                            .border(
                                                1.dp,
                                                if (isAdult) roseAccent.copy(alpha = 0.42f) else Color.White.copy(alpha = 0.14f),
                                                RoundedCornerShape(10.dp)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (!iconLoaded) {
                                            Text(
                                                text = meta.name.trim().take(2).uppercase(),
                                                fontFamily = BodyFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                color = when {
                                                    isAdult -> roseAccent
                                                    isSelected -> GalxColors.CosmicViolet
                                                    else -> GalxColors.StarlightText
                                                }
                                            )
                                        }
                                        if (!resolvedIconUrl.isNullOrBlank()) {
                                            AsyncImage(
                                                model = resolvedIconUrl,
                                                contentDescription = meta.name,
                                                contentScale = ContentScale.Crop,
                                                onSuccess = { s ->
                                                    val d = s.result.drawable
                                                    iconLoaded = d.intrinsicWidth >= 24 && d.intrinsicHeight >= 24
                                                },
                                                onError = { iconLoaded = false },
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .alpha(if (iconLoaded) 1f else 0f)
                                            )
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = meta.name,
                                                fontFamily = BodyFontFamily,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 14.sp,
                                                color = if (isAdult) Color(0xFFFDA4AF) else GalxColors.StarlightText,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            if (isAdult) {
                                                Surface(
                                                    shape = RoundedCornerShape(6.dp),
                                                    color = roseAccent.copy(alpha = 0.18f),
                                                    border = BorderStroke(0.8.dp, roseAccent.copy(alpha = 0.55f))
                                                ) {
                                                    Text(
                                                        text = "18+",
                                                        fontFamily = BodyFontFamily,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 9.5.sp,
                                                        color = roseAccent,
                                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                                    )
                                                }
                                            }
                                            Text(
                                                text = "v${meta.version}",
                                                fontFamily = BodyFontFamily,
                                                fontSize = 11.sp,
                                                color = GalxColors.MutedStarText
                                            )
                                        }
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(6.dp)
                                                    .clip(CircleShape)
                                                    .background(dotColor)
                                            )
                                            Text(
                                                text = when (meta.lastTestPassed) {
                                                    true -> "Healthy"
                                                    false -> "Last test failed"
                                                    null -> meta.effectiveBaseUrl.removePrefix("https://").removePrefix("http://").substringBefore("/")
                                                },
                                                fontFamily = BodyFontFamily,
                                                fontSize = 11.sp,
                                                color = GalxColors.MutedStarText,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = "Selected",
                                            tint = GalxColors.CosmicViolet,
                                            modifier = Modifier.size(20.dp)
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

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 108.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Search",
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
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val accentColor = if (selectedSearchProviderId == null) GalxColors.CosmicViolet else GalxColors.NebulaCyan
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = accentColor.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(enabled = hasInstalledProvider) { showProviderPicker = true }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = if (selectedSearchProviderId == null) Icons.Rounded.Public else Icons.Rounded.Extension,
                                contentDescription = null,
                                tint = accentColor,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = selectedScopeLabel.uppercase(),
                                fontFamily = BodyFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.5.sp,
                                letterSpacing = 0.6.sp,
                                color = GalxColors.StarlightText
                            )
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowDown,
                                contentDescription = "Pick provider",
                                tint = accentColor,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    if (query.isNotBlank()) {
                        val countLabel = if (displayedResults.size == 1) "1 RESULT" else "${displayedResults.size} RESULTS"
                        LiquidChip(
                            text = countLabel,
                            selected = false,
                            accent = GalxColors.NebulaCyan,
                            onClick = { onSubmitSearch() }
                        )
                    }
                }

                // Live zero-reload per-provider filter chips when searching All Providers
                if (selectedSearchProviderId == null && query.isNotBlank() && providerResultCounts.size > 1) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        item(key = "filter_all") {
                            LiquidChip(
                                text = "All (${results.size})",
                                selected = activeResultFilterId == null,
                                accent = GalxColors.NebulaCyan,
                                onClick = { activeResultFilterId = null }
                            )
                        }
                        items(
                            items = providerResultCounts.entries.sortedByDescending { it.value },
                            key = { "filter_${it.key}" }
                        ) { (pid, count) ->
                            val label = providerNamesById[pid] ?: pid
                            LiquidChip(
                                text = "$label ($count)",
                                selected = activeResultFilterId == pid,
                                accent = GalxColors.CosmicViolet,
                                onClick = {
                                    activeResultFilterId = if (activeResultFilterId == pid) null else pid
                                }
                            )
                        }
                    }
                }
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
            if (searchHistory.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Recent Searches",
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = GalxColors.StarlightText
                        )
                        Text(
                            text = "Clear All",
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.5.sp,
                            color = GalxColors.NebulaCyan,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onClearHistory)
                                .padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }
                }
                item {
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 18.dp
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(0.dp)
                        ) {
                            searchHistory.forEachIndexed { idx, term ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onSelectHistory(term) }
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.History,
                                        contentDescription = null,
                                        tint = GalxColors.MutedStarText,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = term,
                                        fontFamily = BodyFontFamily,
                                        fontSize = 14.sp,
                                        color = GalxColors.StarlightText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .clickable { onRemoveHistory(term) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Remove from history",
                                            tint = GalxColors.MutedStarText,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }
                                if (idx < searchHistory.lastIndex) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp)
                                            .height(0.8.dp)
                                            .background(Color.White.copy(alpha = 0.06f))
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Quick Explore",
                        fontFamily = BodyFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = GalxColors.StarlightText
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(quickTopics, key = { "qt_$it" }) { topic ->
                            LiquidChip(
                                text = topic,
                                selected = false,
                                accent = GalxColors.NebulaCyan,
                                usePixelFont = false,
                                onClick = { onSelectHistory(topic) }
                            )
                        }
                    }
                }
            }

            if (searchHistory.isEmpty()) {
                item {
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 18.dp
                    ) {
                        Text(
                            text = "Type a movie or series name above, or pick a quick topic to explore.",
                            fontFamily = BodyFontFamily,
                            fontSize = 13.sp,
                            color = GalxColors.MutedStarText,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }
        } else if (!isSearching && displayedResults.isEmpty()) {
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
                            text = if (selectedSearchProviderId != null) {
                                "No results found on $selectedScopeLabel for \"$query\"."
                            } else {
                                "No results found for \"$query\"."
                            },
                            fontFamily = BodyFontFamily,
                            fontSize = 13.sp,
                            color = GalxColors.MutedStarText
                        )
                        if (selectedSearchProviderId != null && providers.size > 1) {
                            LiquidButton(
                                text = "Search All Providers",
                                icon = Icons.Rounded.Public,
                                primary = false,
                                onClick = { onSelectSearchProvider(null) }
                            )
                        }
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
                        val providerTag = if (selectedSearchProviderId == null) {
                            providerNamesById[item.providerId]
                                ?: item.providerId.takeIf { it.isNotBlank() && it != "preview" }
                        } else {
                            null
                        }
                        val isWide = isLandscapePosterItem(item)
                        PosterCard(
                            item = item,
                            providerLabel = providerTag,
                            isLandscape = isWide,
                            cardWidth = if (isWide) 164.dp else 138.dp,
                            onClick = { onOpenDetails(item) }
                        )
                    }
                    if (rowItems.size == 1) {
                        val singleWide = isLandscapePosterItem(rowItems.first())
                        Spacer(modifier = Modifier.width(if (singleWide) 164.dp else 138.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun OfflineScreen(
    downloads: List<com.samir.galxplay.download.DownloadUiItem> = emptyList(),
    maxParallelDownloads: Int = 1,
    onChangeMaxParallelDownloads: (Int) -> Unit = {},
    onPlayDownload: (com.samir.galxplay.download.DownloadUiItem) -> Unit = {},
    onPauseDownload: (String) -> Unit = {},
    onResumeDownload: (String) -> Unit = {},
    onRemoveDownload: (String) -> Unit = {},
    onPickLocalVideo: () -> Unit = {}
) {
    var showMultiSlotWarning by remember { mutableStateOf(false) }
    val completedCount = downloads.count { it.isCompleted }
    val activeCount = downloads.count { it.isActive }
    val totalBytes = downloads.sumOf {
        if (it.bytesDownloaded > 0L) it.bytesDownloaded else it.contentLength.coerceAtLeast(0L)
    }
    val totalSizeText = formatBytesCompact(totalBytes)
    val itemCountLabel = if (downloads.size == 1) "1 ITEM" else "${downloads.size} ITEMS"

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
                    PixelBadge(text = itemCountLabel, accent = Color(0xFFC4B5FD))
                    if (totalBytes > 0L) {
                        PixelBadge(text = totalSizeText, accent = GalxColors.NebulaCyan)
                    }
                }
            }
        }

        // Local Phone Storage Video Player Launcher Card
        item(key = "play_local_storage_video_card") {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 20.dp,
                onClick = onPickLocalVideo
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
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
                                .background(GalxColors.NebulaCyan.copy(alpha = 0.16f))
                                .border(1.dp, GalxColors.NebulaCyan.copy(alpha = 0.48f), RoundedCornerShape(13.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FolderOpen,
                                contentDescription = "Open local video",
                                tint = GalxColors.NebulaCyan,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Play Local Video",
                                fontFamily = BodyFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = GalxColors.StarlightText
                            )
                            Text(
                                text = "Open MP4, MKV or movies from phone storage",
                                fontFamily = BodyFontFamily,
                                fontSize = 12.sp,
                                color = GalxColors.MutedStarText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    PixelBadge(text = "BROWSE", accent = GalxColors.NebulaCyan)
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
            item(key = "offline_queue_controls_row") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (activeCount > 0) {
                            PixelBadge(text = "$activeCount ACTIVE", accent = GalxColors.NebulaCyan)
                        }
                        if (completedCount > 0) {
                            PixelBadge(text = "$completedCount READY", accent = GalxColors.SuccessMint)
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            text = "Slots",
                            fontFamily = BodyFontFamily,
                            fontSize = 11.5.sp,
                            color = GalxColors.MutedStarText
                        )
                        listOf(1, 2, 3).forEach { slot ->
                            val isSelected = maxParallelDownloads == slot
                            val chipAccent = if (slot == 1) GalxColors.NebulaCyan else Color(0xFFF87171)
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isSelected) chipAccent.copy(alpha = 0.18f) else Color(0xFF141822),
                                border = BorderStroke(
                                    0.85.dp,
                                    if (isSelected) chipAccent.copy(alpha = 0.60f) else Color.White.copy(alpha = 0.12f)
                                ),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        onChangeMaxParallelDownloads(slot)
                                        showMultiSlotWarning = slot > 1
                                    }
                            ) {
                                Text(
                                    text = "${slot}×",
                                    fontFamily = BodyFontFamily,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 11.5.sp,
                                    color = if (isSelected) chipAccent else GalxColors.MutedStarText,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (showMultiSlotWarning && maxParallelDownloads > 1) {
                item(key = "offline_multi_slot_warning_box") {
                    val alertRed = Color(0xFFF87171)
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0x22EF4444),
                        border = BorderStroke(1.dp, alertRed.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ErrorOutline,
                                    contentDescription = "Speed tip",
                                    tint = alertRed,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "1× download gives the fastest speed",
                                    fontFamily = BodyFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = Color(0xFFFECACA)
                                )
                            }
                            Text(
                                text = "Running $maxParallelDownloads downloads at once splits your bandwidth and can slow down each file. Keep 1× for max speed.",
                                fontFamily = BodyFontFamily,
                                fontSize = 12.sp,
                                lineHeight = 16.5.sp,
                                color = GalxColors.StarlightText.copy(alpha = 0.86f)
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = GalxColors.NebulaCyan.copy(alpha = 0.18f),
                                    border = BorderStroke(0.9.dp, GalxColors.NebulaCyan.copy(alpha = 0.55f)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable {
                                            onChangeMaxParallelDownloads(1)
                                            showMultiSlotWarning = false
                                        }
                                ) {
                                    Box(
                                        modifier = Modifier.padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "Use 1× (Fastest)",
                                            fontFamily = BodyFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 12.sp,
                                            color = GalxColors.NebulaCyan
                                        )
                                    }
                                }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color.White.copy(alpha = 0.08f),
                                    border = BorderStroke(0.85.dp, alertRed.copy(alpha = 0.45f)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { showMultiSlotWarning = false }
                                ) {
                                    Box(
                                        modifier = Modifier.padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "I Understand",
                                            fontFamily = BodyFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 12.sp,
                                            color = Color(0xFFFECACA)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            items(
                items = downloads,
                key = { it.record.downloadId }
            ) { dl ->
                val pct = dl.percentDownloaded.coerceIn(0f, 100f)
                val cleanQuality = cleanOfflineQualityLabel(dl.record.stream)
                val fileSizeText = formatBytesCompact(
                    if (dl.bytesDownloaded > 0L) dl.bytesDownloaded else dl.contentLength.coerceAtLeast(0L)
                )
                val statusLabel = when {
                    dl.isCompleted -> "READY · $cleanQuality"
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

                val ep = dl.record.episode
                val cardTitle = cleanDisplayTitle(dl.record.mediaItem.title)
                val cardSubtitle = if (ep != null) {
                    val cleanEpTitle = ep.title.trim()
                    val isGeneric = cleanEpTitle.isBlank() ||
                        cleanEpTitle.equals("Episode ${ep.number}", ignoreCase = true)
                    if (isGeneric) "Season ${ep.season} · Episode ${ep.number}"
                    else "S${ep.season} E${ep.number} · $cleanEpTitle"
                } else {
                    val langs = dl.record.stream.audioLanguages.take(2).joinToString(" / ")
                    listOf(cleanQuality, langs).filter { it.isNotBlank() }.joinToString(" · ")
                }

                val progressBytesText = when {
                    dl.isFailed -> ""
                    dl.estimatedTotalBytes > 0L -> {
                        val approx = if (dl.contentLength <= 0L) "~" else ""
                        "${formatBytesCompact(dl.bytesDownloaded)} / $approx${formatBytesCompact(dl.estimatedTotalBytes)}"
                    }
                    dl.bytesDownloaded > 0L -> formatBytesCompact(dl.bytesDownloaded)
                    else -> "Connecting..."
                }
                val speedEtaText = when {
                    dl.state == androidx.media3.exoplayer.offline.Download.STATE_QUEUED -> "Waiting in queue"
                    dl.isPaused -> "Paused"
                    dl.isFailed -> dl.failureMessage?.takeIf { it.isNotBlank() }?.let { "$it · Tap Retry" } ?: "Tap Retry to restart"
                    dl.bytesPerSecond > 0L -> {
                        val sp = formatTransferSpeed(dl.bytesPerSecond)
                        val eta = formatEtaShort(dl.etaSeconds)
                        if (eta.isNotBlank()) "$sp · $eta" else sp
                    }
                    else -> "Calculating speed..."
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
                                contentDescription = cardTitle,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(width = 58.dp, height = 84.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFF141826))
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    PixelBadge(text = statusLabel, accent = statusAccent)
                                    if (dl.isCompleted && dl.bytesDownloaded > 0L) {
                                        PixelBadge(text = fileSizeText, accent = Color(0xFF94A3B8))
                                    }
                                }
                                Text(
                                    text = cardTitle,
                                    fontFamily = BodyFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.sp,
                                    color = GalxColors.StarlightText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (cardSubtitle.isNotBlank()) {
                                    Text(
                                        text = cardSubtitle,
                                        fontFamily = BodyFontFamily,
                                        fontSize = 12.sp,
                                        color = GalxColors.MutedStarText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (dl.isCompleted) {
                                    val audioLine = dl.record.stream.audioLanguages.take(3).joinToString(" · ")
                                    if (audioLine.isNotBlank()) {
                                        Text(
                                            text = audioLine,
                                            fontFamily = BodyFontFamily,
                                            fontSize = 11.sp,
                                            color = GalxColors.MutedStarText.copy(alpha = 0.85f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }

                        if (!dl.isCompleted) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                androidx.compose.material3.LinearProgressIndicator(
                                    progress = { pct / 100f },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = statusAccent,
                                    trackColor = Color.White.copy(alpha = 0.12f)
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = progressBytesText,
                                        fontFamily = BodyFontFamily,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 11.5.sp,
                                        color = GalxColors.StarlightText.copy(alpha = 0.90f),
                                        maxLines = 1
                                    )
                                    Text(
                                        text = speedEtaText,
                                        fontFamily = BodyFontFamily,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 11.5.sp,
                                        color = statusAccent,
                                        maxLines = 1
                                    )
                                }
                            }
                        }

                        val leftMetaTag = buildString {
                            append(cleanQuality)
                            val firstLang = dl.record.stream.audioLanguages.firstOrNull()?.takeIf { it.isNotBlank() }
                            if (firstLang != null) {
                                append(" · ")
                                append(firstLang)
                                if (dl.record.stream.audioLanguages.size > 1) {
                                    append(" +${dl.record.stream.audioLanguages.size - 1}")
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(9.dp),
                                color = Color(0xFF151926),
                                border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.10f))
                            ) {
                                Text(
                                    text = leftMetaTag,
                                    fontFamily = BodyFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 11.sp,
                                    color = GalxColors.MutedStarText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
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
                                Spacer(modifier = Modifier.width(6.dp))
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
}

private fun formatBytesCompact(bytes: Long): String {
    val safe = bytes.coerceAtLeast(0L)
    return when {
        safe >= 1024L * 1024L * 1024L ->
            String.format(java.util.Locale.US, "%.2f GB", safe / (1024.0 * 1024.0 * 1024.0))
        safe >= 1024L * 1024L ->
            String.format(java.util.Locale.US, "%.1f MB", safe / (1024.0 * 1024.0))
        safe >= 1024L ->
            String.format(java.util.Locale.US, "%.0f KB", safe / 1024.0)
        else -> "$safe B"
    }
}

private fun formatTransferSpeed(bytesPerSecond: Long): String {
    val safe = bytesPerSecond.coerceAtLeast(0L)
    return when {
        safe >= 1024L * 1024L ->
            String.format(java.util.Locale.US, "%.1f MB/s", safe / (1024.0 * 1024.0))
        safe >= 1024L ->
            String.format(java.util.Locale.US, "%.0f KB/s", safe / 1024.0)
        else -> "$safe B/s"
    }
}

private fun formatEtaShort(etaSeconds: Long): String {
    if (etaSeconds <= 0L) return ""
    val mins = etaSeconds / 60L
    val secs = etaSeconds % 60L
    return when {
        mins >= 60L -> "~${mins / 60L}h ${mins % 60L}m left"
        mins >= 1L -> "~${mins}m ${secs}s left"
        else -> "~${secs}s left"
    }
}

private fun cleanOfflineQualityLabel(stream: StreamSource): String {
    val q = stream.quality.trim()
    val low = q.lowercase()
    return when {
        low.contains("2160") || low.contains("4k") -> "4K"
        low.contains("1440") -> "1440p"
        low.contains("1080") -> "1080p"
        low.contains("720") -> "720p"
        low.contains("480") -> "480p"
        low.contains("360") -> "360p"
        low.contains("backup mirror") || low.contains("server ") -> "HD"
        stream.isHls -> "HD"
        else -> q.substringBefore("·").trim().take(10).ifBlank { "HD" }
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
                        val isWide = isLandscapePosterItem(item)
                        PosterCard(
                            item = item,
                            isLandscape = isWide,
                            cardWidth = if (isWide) 164.dp else 138.dp,
                            onClick = { onOpenDetails(item) }
                        )
                    }
                    if (rowItems.size == 1) {
                        val singleWide = isLandscapePosterItem(rowItems.first())
                        Spacer(modifier = Modifier.width(if (singleWide) 164.dp else 138.dp))
                    }
                }
            }
        }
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

private enum class SeriesDetailTab(val label: String) {
    EPISODES("Episodes"),
    DETAILS("Details & Cast"),
    MORE("More Like This")
}

private data class ParsedStreamRow(
    val stream: StreamSource,
    val resolution: String,
    val resolutionRank: Int,
    val sizeLabel: String?,
    val sizeMb: Double?,
    val isLikelySample: Boolean,
    val primaryLine: String,
    val metaLine: String,
    val downloadSpeedTier: Int = 0,
    val isFastestDownload: Boolean = false
)

private val RELEASE_TAG_TAIL_REGEX = Regex(
    """\s+(?:HDTC|HDCAM|CAMRip|PreDVD|DVDRip|BluRay|BDRip|HDRip|WEB-?DL|WEBRip|HDTV|1080p|720p|480p|2160p|4K|ESub|HC-ESub|Dual\s*Audio|Multi\s*Audio)\b.*$""",
    RegexOption.IGNORE_CASE
)
private val RESOLUTION_REGEX = Regex("""\b(2160p|4K|1440p|1080p|720p|480p|360p|SD|HD)\b""", RegexOption.IGNORE_CASE)
private val FILE_SIZE_REGEX = Regex("""(\d+(?:\.\d+)?)\s*(GB|MB)\b""", RegexOption.IGNORE_CASE)
private val GARBAGE_SYNOPSIS_REGEX = Regex(
    """\b(?:bhai|krdo|upload\s*kr|nivedan|please\s+upload|season\s+\d+\s*:\s*starts|why\s+\d+\s*days\s+gap|what\s+stayed\s+with\s+me|i['’]?m\s+glad\s+i\s+got\s+to\s+experience|unforgettable\s+cinematic\s+experience)\b|🙏""",
    RegexOption.IGNORE_CASE
)

private fun cleanDisplayTitle(raw: String): String {
    val trimmed = raw.trim()
    val stripped = trimmed.replace(RELEASE_TAG_TAIL_REGEX, "").trim()
    return if (stripped.length >= 3) stripped else trimmed
}

private fun cleanSynopsisForDisplay(raw: String): String? {
    val trimmed = raw.trim()
    if (trimmed.isBlank()) return null
    if (GARBAGE_SYNOPSIS_REGEX.containsMatchIn(trimmed)) return null
    return trimmed
}

private fun parseStreamRow(
    stream: StreamSource,
    isMovie: Boolean,
    index: Int = 0
): ParsedStreamRow {
    val rawQuality = stream.quality.trim()
    val lowQ = rawQuality.lowercase(Locale.US)
    val isAdaptiveHls = stream.isHls && (
        lowQ.contains("auto") ||
            lowQ.contains("backup mirror") ||
            lowQ.contains("server ") ||
            (lowQ.contains("1080") && lowQ.contains("720"))
        )

    val resMatch = if (isAdaptiveHls) null else RESOLUTION_REGEX.find(rawQuality)
    val resolution = when {
        isAdaptiveHls -> "HD"
        resMatch?.value?.lowercase(Locale.US) in setOf("2160p", "4k") -> "4K"
        resMatch?.value?.lowercase(Locale.US) == "1440p" -> "1440p"
        resMatch?.value?.lowercase(Locale.US) == "1080p" -> "1080p"
        resMatch?.value?.lowercase(Locale.US) == "720p" -> "720p"
        resMatch?.value?.lowercase(Locale.US) == "480p" -> "480p"
        resMatch?.value?.lowercase(Locale.US) == "360p" -> "360p"
        resMatch?.value?.lowercase(Locale.US) == "sd" -> "SD"
        rawQuality.contains("hd", ignoreCase = true) -> "HD"
        else -> "Auto"
    }
    val resRank = when (resolution) {
        "4K" -> 5
        "1440p" -> 4
        "1080p" -> 3
        "720p" -> 2
        "HD" -> 2
        "480p" -> 1
        "360p", "SD" -> 0
        else -> 1
    }

    val sizeMatch = FILE_SIZE_REGEX.find(rawQuality)
    val sizeNum = sizeMatch?.groupValues?.getOrNull(1)?.toDoubleOrNull()
    val sizeUnit = sizeMatch?.groupValues?.getOrNull(2)?.uppercase(Locale.US)
    val sizeMb = when {
        sizeNum == null || sizeUnit == null -> null
        sizeUnit == "GB" -> sizeNum * 1024.0
        else -> sizeNum
    }
    val sizeLabel = when {
        sizeNum == null || sizeUnit == null -> null
        sizeUnit == "GB" -> String.format(Locale.US, "%.2f GB", sizeNum).replace(".00 GB", " GB")
        sizeNum >= 100.0 -> String.format(Locale.US, "%.0f MB", sizeNum)
        else -> String.format(Locale.US, "%.1f MB", sizeNum)
    }

    val isLikelySample = isMovie && sizeMb != null && sizeMb in 1.0..160.0 && resRank >= 2

    val codec = when {
        Regex("""10\s*-?\s*bit""", RegexOption.IGNORE_CASE).containsMatchIn(rawQuality) &&
            Regex("""HEVC|x265|H\.?265""", RegexOption.IGNORE_CASE).containsMatchIn(rawQuality) -> "10-bit HEVC"
        Regex("""HEVC|x265|H\.?265""", RegexOption.IGNORE_CASE).containsMatchIn(rawQuality) -> "HEVC"
        Regex("""AV1""", RegexOption.IGNORE_CASE).containsMatchIn(rawQuality) -> "AV1"
        Regex("""x264|H\.?264|AVC""", RegexOption.IGNORE_CASE).containsMatchIn(rawQuality) -> "x264"
        else -> null
    }
    val hdrTag = if (Regex("""HDR10\+|HDR|Dolby\s*Vision|\bDV\b""", RegexOption.IGNORE_CASE).containsMatchIn(rawQuality)) {
        "HDR"
    } else {
        null
    }

    val rawHost = formatStreamServerLabel(stream.url)
    val serverLabel = when {
        isAdaptiveHls -> if (index == 0) "Primary Server" else "Backup Server ${index + 1}"
        Regex("""fslv2""", RegexOption.IGNORE_CASE).containsMatchIn(rawQuality) -> "Fast Server 2"
        Regex("""\bfsl\b""", RegexOption.IGNORE_CASE).containsMatchIn(rawQuality) -> "Fast Server 1"
        rawHost.contains("cloudflare", ignoreCase = true) || rawHost.contains("r2", ignoreCase = true) -> "Direct CDN"
        rawHost.contains("pixeldrain", ignoreCase = true) -> "Pixeldrain"
        rawHost.contains("hubcloud", ignoreCase = true) -> "HubCloud"
        rawHost.contains("gofile", ignoreCase = true) -> "Gofile"
        else -> "Server ${index + 1}"
    }

    val langLabel = stream.audioLanguages
        .map { it.trim() }
        .filter { it.isNotBlank() }
        .take(3)
        .joinToString(" / ")
        .ifBlank { null }

    val primaryLine = when {
        isAdaptiveHls -> if (index == 0) "Server 1 · Recommended" else "Server ${index + 1} · Backup"
        sizeLabel != null && langLabel != null -> "$sizeLabel · $langLabel"
        sizeLabel != null -> sizeLabel
        langLabel != null -> "$langLabel · ${if (stream.isHls) "Adaptive HD" else "Direct Video"}"
        else -> if (stream.isHls) "Adaptive HD" else "Direct Video"
    }

    val metaParts = buildList {
        if (isAdaptiveHls) {
            add("Adaptive (Up to 1080p)")
            if (langLabel != null) add(langLabel)
        } else {
            if (hdrTag != null) add(hdrTag)
            if (codec != null) add(codec)
            add(if (stream.isHls) "HLS" else "MP4")
            add(serverLabel)
        }
        if (stream.subtitles.isNotEmpty()) add("CC")
    }

    val lowUrl = stream.url.lowercase(Locale.US)
    val isDirectFile = !stream.isHls && !lowUrl.contains(".m3u8")
    val isHighSpeedCdn = isDirectFile && (
        "r2.cloudflarestorage.com" in lowUrl ||
            ".r2.dev" in lowUrl ||
            "workers.dev" in lowUrl ||
            "pixeldrain." in lowUrl ||
            "googleusercontent.com" in lowUrl ||
            "hubcdn." in lowUrl ||
            "fastdl" in lowUrl ||
            "fsl" in lowQ ||
            "cf worker" in lowQ ||
            "cf storage" in lowQ ||
            "gdrive" in lowQ ||
            "pixeldrain" in lowQ
        )
    val speedTier = when {
        isLikelySample -> 0
        isHighSpeedCdn -> 2
        isDirectFile -> 1
        else -> 0
    }

    return ParsedStreamRow(
        stream = stream,
        resolution = resolution,
        resolutionRank = resRank,
        sizeLabel = sizeLabel,
        sizeMb = sizeMb,
        isLikelySample = isLikelySample,
        primaryLine = primaryLine,
        metaLine = metaParts.joinToString(" · "),
        downloadSpeedTier = speedTier,
        isFastestDownload = speedTier >= 2
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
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
    downloads: List<DownloadUiItem> = emptyList(),
    relatedItems: List<MediaItem> = emptyList(),
    onOpenRelated: (MediaItem) -> Unit = {},
    isSaved: Boolean,
    onToggleSave: () -> Unit,
    onResolveStreams: (targetUrl: String, label: String, episode: Episode?) -> Unit,
    onDismissStreamDialog: () -> Unit,
    onSelectStream: (StreamSource, String) -> Unit,
    onStartDownload: (StreamSource, List<androidx.media3.common.StreamKey>, Long) -> Unit = { s, _, _ ->
        onSelectStream(s, streamDialogTitle ?: item.title)
    },
    onDownloadEpisode: (targetUrl: String, label: String, episode: Episode?) -> Unit = { _, _, _ -> },
    onBatchDownloadEpisodes: (episodes: List<Episode>, preferredQuality: String) -> Unit = { _, _ -> },
    onBack: () -> Unit,
    onNotify: (String) -> Unit
) {
    val orderedEpisodes = remember(episodes) {
        episodes.sortedWith(compareBy<Episode>({ it.season }, { it.number }))
    }
    val isSeries = orderedEpisodes.isNotEmpty() || item.type == MediaType.SERIES
    val adaptiveGlow by rememberAdaptivePosterGlow(posterUrl = item.posterUrl.ifBlank { item.backdropUrl })
    val displayTitle = remember(item.title) { cleanDisplayTitle(item.title) }
    val displaySynopsis = remember(item.synopsis) { cleanSynopsisForDisplay(item.synopsis) }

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

    var selectedTab by remember(item.id) { mutableStateOf(SeriesDetailTab.EPISODES) }
    var synopsisExpanded by remember(item.id) { mutableStateOf(false) }
    var showDownloadEpisodesSheet by remember(item.id) { mutableStateOf(false) }
    var showTrailerDialog by remember(item.id) { mutableStateOf(false) }
    var localResolvingTag by remember { mutableStateOf<String?>(null) }

    if (showTrailerDialog) {
        com.samir.galxplay.ui.components.TrailerPlayerDialog(
            title = displayTitle,
            year = item.year,
            isSeries = isSeries,
            imdbId = item.imdbId,
            preloadedTrailerIds = item.trailerIds.orEmpty(),
            onDismiss = { showTrailerDialog = false },
            onNotify = onNotify
        )
    }

    LaunchedEffect(isResolvingStreams) {
        if (!isResolvingStreams) {
            localResolvingTag = null
        }
    }

    val downloadsById = remember(downloads) {
        downloads.associateBy { it.record.downloadId }
    }
    val seriesCompletedCount = remember(orderedEpisodes, downloadsById, item.providerId, item.id) {
        orderedEpisodes.count { ep ->
            val id = DownloadMetadataStore.buildId(item.providerId, item.id, ep.id)
            downloadsById[id]?.isCompleted == true
        }
    }

    val hasDifferentBackdrop = item.backdropUrl.isNotBlank() && item.backdropUrl != item.posterUrl

    val showBottomSheet = showDownloadEpisodesSheet || resolvedStreams != null
    if (showBottomSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = {
                if (resolvedStreams != null) {
                    onDismissStreamDialog()
                } else {
                    showDownloadEpisodesSheet = false
                }
            },
            sheetState = sheetState,
            containerColor = Color(0xFF0B0D12),
            scrimColor = Color.Black.copy(alpha = 0.74f),
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            dragHandle = {
                Box(
                    modifier = Modifier
                        .padding(top = 12.dp, bottom = 6.dp)
                        .size(width = 38.dp, height = 4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Color.White.copy(alpha = 0.22f))
                )
            }
        ) {
            if (resolvedStreams != null) {
                StreamPickerSheetContent(
                    title = streamDialogTitle ?: displayTitle,
                    streams = resolvedStreams,
                    isMovie = !isSeries,
                    isDownloadMode = isDownloadMode,
                    runtimeHint = item.runtime,
                    showBackArrow = showDownloadEpisodesSheet && isDownloadMode,
                    onBackOrClose = onDismissStreamDialog,
                    onSelectStream = { chosen ->
                        onSelectStream(chosen, streamDialogTitle ?: displayTitle)
                    },
                    onStartDownload = onStartDownload
                )
            } else {
                DownloadEpisodesSheetContent(
                    title = displayTitle,
                    item = item,
                    seasons = seasons,
                    selectedSeason = selectedSeason,
                    onSelectSeason = { selectedSeason = it },
                    episodes = seasonEpisodes,
                    totalEpisodes = orderedEpisodes.size,
                    completedCount = seriesCompletedCount,
                    downloadsById = downloadsById,
                    isResolvingStreams = isResolvingStreams,
                    localResolvingTag = localResolvingTag,
                    onClose = { showDownloadEpisodesSheet = false },
                    onDownloadClick = { ep ->
                        if (!isResolvingStreams) {
                            localResolvingTag = "EP_DL:${ep.id}"
                            onDownloadEpisode(
                                ep.url,
                                "$displayTitle · S${ep.season}E${ep.number} ${ep.title}",
                                ep
                            )
                        }
                    },
                    onBatchDownloadClick = { batchEps, qualityPref ->
                        showDownloadEpisodesSheet = false
                        onBatchDownloadEpisodes(batchEps, qualityPref)
                    }
                )
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
        contentPadding = PaddingValues(bottom = 40.dp)
    ) {
        // Atmospheric AMOLED Hero (uncropped mini poster + dimmed backdrop)
        item {
            Box(modifier = Modifier.fillMaxWidth()) {
                GalxPosterImage(
                    url = item.backdropUrl.ifBlank { item.posterUrl },
                    title = displayTitle,
                    contentScale = ContentScale.Crop,
                    alignment = Alignment.Center,
                    modifier = Modifier
                        .matchParentSize()
                        .alpha(if (hasDifferentBackdrop) 0.50f else 0.24f)
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color(0x99000000),
                                    Color(0x73000000),
                                    Color(0xE8000000),
                                    Color.Black
                                )
                            )
                        )
                )
                // Adaptive Poster Glow: dynamic cinema aura extracted from the poster
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    adaptiveGlow.copy(alpha = 0.28f),
                                    adaptiveGlow.copy(alpha = 0.13f),
                                    Color.Transparent
                                )
                            )
                        )
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xCC111319),
                            border = BorderStroke(0.9.dp, Color.White.copy(alpha = 0.16f)),
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onBack)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Back",
                                    tint = GalxColors.StarlightText,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Surface(
                            shape = CircleShape,
                            color = if (isSaved) GalxColors.NebulaCyan.copy(alpha = 0.18f) else Color(0xCC111319),
                            border = BorderStroke(
                                0.9.dp,
                                if (isSaved) GalxColors.NebulaCyan.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.16f)
                            ),
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onToggleSave)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                    contentDescription = if (isSaved) "Remove from Saved" else "Save",
                                    tint = if (isSaved) GalxColors.NebulaCyan else GalxColors.StarlightText,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFF101218),
                            border = BorderStroke(1.25.dp, adaptiveGlow.copy(alpha = 0.72f)),
                            modifier = Modifier.size(width = 96.dp, height = 140.dp)
                        ) {
                            GalxPosterImage(
                                url = item.posterUrl,
                                title = displayTitle,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                PixelBadge(
                                    text = item.quality.ifBlank { "HD" },
                                    accent = GalxColors.NebulaCyan
                                )
                                if (item.year.isNotBlank()) {
                                    PixelBadge(
                                        text = item.year,
                                        accent = GalxColors.StarlightText
                                    )
                                }
                                PixelBadge(
                                    text = if (isSeries) {
                                        if (seasons.size > 1) "${seasons.size} Seasons" else "Series"
                                    } else {
                                        "Movie"
                                    },
                                    accent = Color(0xFFC4B5FD)
                                )
                                if (item.runtime.isNotBlank()) {
                                    PixelBadge(
                                        text = item.runtime,
                                        accent = Color(0xFF94A3B8)
                                    )
                                }
                                if (item.rating.isNotBlank()) {
                                    val imdbGold = Color(0xFFF5C518)
                                    Surface(
                                        color = Color(0xFF1F1906),
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, imdbGold.copy(alpha = 0.78f))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Surface(
                                                color = imdbGold,
                                                shape = RoundedCornerShape(4.dp)
                                            ) {
                                                Text(
                                                    text = "IMDb",
                                                    fontFamily = BodyFontFamily,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 9.sp,
                                                    color = Color(0xFF0A0A0A),
                                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                                )
                                            }
                                            Icon(
                                                imageVector = Icons.Rounded.Star,
                                                contentDescription = null,
                                                tint = imdbGold,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Text(
                                                text = item.rating,
                                                fontFamily = BodyFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.5.sp,
                                                color = imdbGold
                                            )
                                        }
                                    }
                                }
                                if (isLoadingDetails) {
                                    CircularProgressIndicator(
                                        color = GalxColors.NebulaCyan,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }

                            Text(
                                text = displayTitle,
                                fontFamily = BodyFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 21.sp,
                                lineHeight = 26.sp,
                                color = GalxColors.StarlightText,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )

                            if (item.genres.isNotEmpty()) {
                                Text(
                                    text = item.genres.take(3).joinToString(" · "),
                                    fontFamily = BodyFontFamily,
                                    fontSize = 12.5.sp,
                                    color = GalxColors.MutedStarText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            } else if (item.languages.isNotEmpty()) {
                                Text(
                                    text = item.languages.take(3).joinToString(" · "),
                                    fontFamily = BodyFontFamily,
                                    fontSize = 12.5.sp,
                                    color = GalxColors.MutedStarText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    // Primary Actions Row with strictly scoped loading states
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val primaryEpisode = resumeEpisode ?: seasonEpisodes.firstOrNull() ?: orderedEpisodes.firstOrNull()
                        val primaryTargetUrl = primaryEpisode?.url ?: item.url
                        val primaryLabel = primaryEpisode?.let {
                            "$displayTitle · S${it.season}E${it.number} ${it.title}"
                        } ?: displayTitle

                        val canResumeMovie = !isSeries &&
                            latestHistory != null &&
                            latestHistory.positionMs >= WatchHistoryStore.MIN_RESUME_MS &&
                            !latestHistory.isCompleted

                        val isPlayBusy = isResolvingStreams && localResolvingTag == "PLAY"
                        val isDownloadBusy = isResolvingStreams && localResolvingTag == "DOWNLOAD"

                        val playButtonLabel = when {
                            isPlayBusy -> "Loading..."
                            resumeEpisode != null -> "Resume S${resumeEpisode.season} E${resumeEpisode.number}"
                            canResumeMovie -> "Resume"
                            primaryEpisode != null -> "Play S${primaryEpisode.season} E${primaryEpisode.number}"
                            else -> "Play"
                        }
                        val downloadButtonLabel = when {
                            isDownloadBusy -> "Loading..."
                            isSeries && seriesCompletedCount > 0 -> "Downloads ($seriesCompletedCount)"
                            else -> "Download"
                        }

                        ActionPillButton(
                            text = playButtonLabel,
                            icon = Icons.Rounded.PlayArrow,
                            isPrimary = true,
                            isLoading = isPlayBusy,
                            onClick = {
                                if (!isResolvingStreams) {
                                    localResolvingTag = "PLAY"
                                    onResolveStreams(primaryTargetUrl, primaryLabel, primaryEpisode)
                                }
                            },
                            modifier = Modifier.weight(1.1f)
                        )

                        ActionPillButton(
                            text = downloadButtonLabel,
                            icon = Icons.Rounded.Download,
                            isPrimary = false,
                            isLoading = isDownloadBusy,
                            onClick = {
                                if (isSeries) {
                                    if (orderedEpisodes.isNotEmpty()) {
                                        showDownloadEpisodesSheet = true
                                    } else {
                                        onNotify("Episodes are still loading")
                                    }
                                } else if (!isResolvingStreams) {
                                    localResolvingTag = "DOWNLOAD"
                                    onDownloadEpisode(primaryTargetUrl, primaryLabel, null)
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Universal Trailer Action Pill (Movies, Web Series & Anime)
                    val preloadedTrailers = item.trailerIds.orEmpty()
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFF131724),
                        border = BorderStroke(
                            0.95.dp,
                            Brush.horizontalGradient(
                                listOf(
                                    Color(0xFFEF4444).copy(alpha = 0.55f),
                                    GalxColors.NebulaCyan.copy(alpha = 0.45f)
                                )
                            )
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(42.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { showTrailerDialog = true }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 14.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFFEF4444).copy(alpha = 0.22f),
                                modifier = Modifier.size(22.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.PlayArrow,
                                        contentDescription = null,
                                        tint = Color(0xFFF87171),
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Watch Official Trailer",
                                fontFamily = BodyFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                color = GalxColors.StarlightText
                            )
                            if (preloadedTrailers.isNotEmpty()) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = GalxColors.NebulaCyan.copy(alpha = 0.16f)
                                ) {
                                    Text(
                                        text = if (preloadedTrailers.size > 1) "${preloadedTrailers.size} HD" else "HD",
                                        fontFamily = PixelFontFamily,
                                        fontSize = 9.sp,
                                        color = GalxColors.NebulaCyan,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }

                    if (!detailsError.isNullOrBlank()) {
                        Text(
                            text = detailsError,
                            fontFamily = BodyFontFamily,
                            fontSize = 12.sp,
                            color = GalxColors.WarningAmber
                        )
                    }
                }
            }
        }

        // Hybrid B+A Content Area
        if (isSeries) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF0E1016))
                        .border(0.9.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(14.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    SeriesDetailTab.entries.forEach { tab ->
                        val active = tab == selectedTab
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (active) Color(0xFF1C202B) else Color.Transparent
                                )
                                .border(
                                    width = if (active) 0.85.dp else 0.dp,
                                    color = if (active) Color.White.copy(alpha = 0.14f) else Color.Transparent,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { selectedTab = tab }
                                .padding(vertical = 9.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = tab.label,
                                fontFamily = BodyFontFamily,
                                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                                fontSize = 12.sp,
                                color = if (active) GalxColors.StarlightText else GalxColors.MutedStarText,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            when (selectedTab) {
                SeriesDetailTab.EPISODES -> {
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Episodes",
                                    fontFamily = BodyFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 16.sp,
                                    color = GalxColors.StarlightText
                                )
                                Text(
                                    text = "${seasonEpisodes.size} ${if (seasonEpisodes.size == 1) "episode" else "episodes"}",
                                    fontFamily = BodyFontFamily,
                                    fontSize = 12.sp,
                                    color = GalxColors.MutedStarText
                                )
                            }

                            if (seasons.size > 1) {
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(seasons, key = { "season_$it" }) { seasonNum ->
                                        LiquidChip(
                                            text = "Season $seasonNum",
                                            selected = seasonNum == selectedSeason,
                                            accent = GalxColors.NebulaCyan,
                                            usePixelFont = false,
                                            onClick = { selectedSeason = seasonNum }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (seasonEpisodes.isEmpty()) {
                        item {
                            GlassCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 6.dp),
                                cornerRadius = 16.dp
                            ) {
                                Text(
                                    text = if (isLoadingDetails) "Loading episodes..." else "No episodes available yet.",
                                    fontFamily = BodyFontFamily,
                                    fontSize = 13.sp,
                                    color = GalxColors.MutedStarText,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    } else {
                        items(
                            items = seasonEpisodes,
                            key = { "ep_${it.id}_${it.season}_${it.number}" }
                        ) { ep ->
                            val isLastWatched = resumeEpisode != null && ep.id == resumeEpisode.id
                            val dlRecord = downloadsById[DownloadMetadataStore.buildId(item.providerId, item.id, ep.id)]
                            val isEpPlayBusy = isResolvingStreams && localResolvingTag == "EP_PLAY:${ep.id}"
                            val isEpDlBusy = isResolvingStreams && localResolvingTag == "EP_DL:${ep.id}"

                            GlassCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 4.dp),
                                cornerRadius = 15.dp,
                                strong = isLastWatched,
                                accent = if (isLastWatched) GalxColors.SuccessMint else GalxColors.NebulaCyan,
                                onClick = {
                                    if (!isResolvingStreams) {
                                        localResolvingTag = "EP_PLAY:${ep.id}"
                                        onResolveStreams(
                                            ep.url,
                                            "$displayTitle · S${ep.season}E${ep.number} ${ep.title}",
                                            ep
                                        )
                                    }
                                }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 13.dp, vertical = 11.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (ep.thumbnailUrl.isNotBlank()) {
                                        Box(
                                            modifier = Modifier
                                                .size(width = 104.dp, height = 60.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(Color(0xFF141826))
                                                .border(
                                                    0.85.dp,
                                                    if (isLastWatched) GalxColors.SuccessMint.copy(alpha = 0.55f)
                                                    else Color.White.copy(alpha = 0.14f),
                                                    RoundedCornerShape(10.dp)
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            AsyncImage(
                                                model = ep.thumbnailUrl,
                                                contentDescription = ep.title,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .background(Color.Black.copy(alpha = 0.28f))
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .size(30.dp)
                                                    .clip(CircleShape)
                                                    .background(Color.Black.copy(alpha = 0.58f))
                                                    .border(0.8.dp, Color.White.copy(alpha = 0.35f), CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (isEpPlayBusy) {
                                                    CircularProgressIndicator(
                                                        color = GalxColors.NebulaCyan,
                                                        strokeWidth = 2.dp,
                                                        modifier = Modifier.size(15.dp)
                                                    )
                                                } else {
                                                    Icon(
                                                        imageVector = Icons.Rounded.PlayArrow,
                                                        contentDescription = "Play episode",
                                                        tint = if (isLastWatched) GalxColors.SuccessMint else Color.White,
                                                        modifier = Modifier.size(17.dp)
                                                    )
                                                }
                                            }
                                            Surface(
                                                color = Color(0xCC090B12),
                                                shape = RoundedCornerShape(5.dp),
                                                modifier = Modifier
                                                    .align(Alignment.BottomStart)
                                                    .padding(4.dp)
                                            ) {
                                                Text(
                                                    text = "E${ep.number}",
                                                    fontFamily = BodyFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 9.5.sp,
                                                    color = GalxColors.StarlightText,
                                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                                )
                                            }
                                        }
                                    } else {
                                        Surface(
                                            shape = CircleShape,
                                            color = if (isLastWatched) {
                                                GalxColors.SuccessMint.copy(alpha = 0.16f)
                                            } else {
                                                Color.White.copy(alpha = 0.08f)
                                            },
                                            border = BorderStroke(
                                                0.9.dp,
                                                if (isLastWatched) GalxColors.SuccessMint.copy(alpha = 0.45f)
                                                else Color.White.copy(alpha = 0.14f)
                                            )
                                        ) {
                                            Box(
                                                modifier = Modifier.size(38.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (isEpPlayBusy) {
                                                    CircularProgressIndicator(
                                                        color = GalxColors.NebulaCyan,
                                                        strokeWidth = 2.dp,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                } else {
                                                    Icon(
                                                        imageVector = Icons.Rounded.PlayArrow,
                                                        contentDescription = "Play episode",
                                                        tint = if (isLastWatched) GalxColors.SuccessMint else Color.White,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                            }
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
                                        val subText = when {
                                            dlRecord?.isCompleted == true -> "Downloaded · ${cleanOfflineQualityLabel(dlRecord.record.stream)}"
                                            dlRecord?.isActive == true -> "Downloading · ${dlRecord.percentDownloaded.toInt()}%"
                                            isLastWatched -> "Season ${ep.season} · Episode ${ep.number} · Continue"
                                            else -> "Season ${ep.season} · Episode ${ep.number}"
                                        }
                                        val subColor = when {
                                            dlRecord?.isCompleted == true -> GalxColors.SuccessMint
                                            dlRecord?.isActive == true -> GalxColors.NebulaCyan
                                            isLastWatched -> GalxColors.SuccessMint
                                            else -> GalxColors.MutedStarText
                                        }
                                        Text(
                                            text = subText,
                                            fontFamily = BodyFontFamily,
                                            fontSize = 11.5.sp,
                                            color = subColor,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (ep.overview.isNotBlank()) {
                                            Text(
                                                text = ep.overview,
                                                fontFamily = BodyFontFamily,
                                                fontSize = 11.sp,
                                                lineHeight = 14.5.sp,
                                                color = GalxColors.MutedStarText.copy(alpha = 0.85f),
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }

                                    EpisodeDownloadActionButton(
                                        downloadItem = dlRecord,
                                        isResolving = isEpDlBusy,
                                        onClick = {
                                            if (!isResolvingStreams) {
                                                localResolvingTag = "EP_DL:${ep.id}"
                                                onDownloadEpisode(
                                                    ep.url,
                                                    "$displayTitle · S${ep.season}E${ep.number} ${ep.title}",
                                                    ep
                                                )
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                SeriesDetailTab.DETAILS -> {
                    item {
                        DetailsAndInfoSection(
                            item = item,
                            synopsis = displaySynopsis,
                            synopsisExpanded = synopsisExpanded,
                            onToggleExpand = { synopsisExpanded = !synopsisExpanded },
                            isSeries = true,
                            seasonCount = seasons.size,
                            episodeCount = orderedEpisodes.size
                        )
                    }
                }

                SeriesDetailTab.MORE -> {
                    item {
                        MoreLikeThisGridSection(
                            items = relatedItems,
                            onOpenRelated = onOpenRelated
                        )
                    }
                }
            }
        } else {
            // Movie: Complete cinematic details view
            item {
                DetailsAndInfoSection(
                    item = item,
                    synopsis = displaySynopsis,
                    synopsisExpanded = synopsisExpanded,
                    onToggleExpand = { synopsisExpanded = !synopsisExpanded },
                    isSeries = false,
                    seasonCount = 0,
                    episodeCount = 0
                )
            }

            if (relatedItems.isNotEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "More Like This",
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 16.sp,
                            color = GalxColors.StarlightText,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(relatedItems, key = { "rel_m_${it.id}" }) { rel ->
                                Column(
                                    modifier = Modifier
                                        .width(114.dp)
                                        .clickable { onOpenRelated(rel) },
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color(0xFF0E1016),
                                        border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.12f)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(2f / 3f)
                                    ) {
                                        GalxPosterImage(
                                            url = rel.posterUrl,
                                            title = cleanDisplayTitle(rel.title),
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                    Text(
                                        text = cleanDisplayTitle(rel.title),
                                        fontFamily = BodyFontFamily,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 12.sp,
                                        color = GalxColors.StarlightText,
                                        maxLines = 1,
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

        // Solid status-bar mask + smooth fade guarantees zero text bleed behind clock & battery
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Black)
                    .statusBarsPadding()
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(18.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color.Black, Color.Transparent)
                        )
                    )
            )
        }
    }
}

@Composable
private fun ActionPillButton(
    text: String,
    icon: ImageVector,
    isPrimary: Boolean,
    isLoading: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier = modifier
            .height(46.dp)
            .clip(shape)
            .background(
                if (isPrimary) {
                    Brush.horizontalGradient(
                        listOf(GalxColors.NebulaCyan, Color(0xFF0EA5E9))
                    )
                } else {
                    Brush.verticalGradient(
                        listOf(Color(0xFF191C24), Color(0xFF101218))
                    )
                }
            )
            .border(
                width = 0.9.dp,
                color = if (isPrimary) Color.White.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.16f),
                shape = shape
            )
            .clickable(enabled = !isLoading, onClick = onClick)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    color = if (isPrimary) Color.Black else GalxColors.StarlightText,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(16.dp)
                )
            } else {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isPrimary) Color.Black else GalxColors.StarlightText,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = text,
                fontFamily = BodyFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                color = if (isPrimary) Color.Black else GalxColors.StarlightText,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun EpisodeDownloadActionButton(
    downloadItem: DownloadUiItem?,
    isResolving: Boolean,
    onClick: () -> Unit
) {
    val isCompleted = downloadItem?.isCompleted == true
    val isActive = downloadItem?.isActive == true
    val pct = (downloadItem?.percentDownloaded ?: 0f).coerceIn(0f, 100f)

    Surface(
        shape = CircleShape,
        color = when {
            isCompleted -> GalxColors.SuccessMint.copy(alpha = 0.14f)
            isActive -> GalxColors.NebulaCyan.copy(alpha = 0.14f)
            else -> Color(0xFF151821)
        },
        border = BorderStroke(
            0.9.dp,
            when {
                isCompleted -> GalxColors.SuccessMint.copy(alpha = 0.45f)
                isActive -> GalxColors.NebulaCyan.copy(alpha = 0.40f)
                else -> Color.White.copy(alpha = 0.14f)
            }
        ),
        modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .clickable(enabled = !isResolving && !isCompleted, onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            when {
                isResolving -> CircularProgressIndicator(
                    color = Color(0xFFC4B5FD),
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(17.dp)
                )
                isCompleted -> Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Downloaded",
                    tint = GalxColors.SuccessMint,
                    modifier = Modifier.size(19.dp)
                )
                isActive -> CircularProgressIndicator(
                    progress = { (pct / 100f).coerceAtLeast(0.08f) },
                    color = GalxColors.NebulaCyan,
                    trackColor = Color.White.copy(alpha = 0.12f),
                    strokeWidth = 2.5.dp,
                    modifier = Modifier.size(20.dp)
                )
                else -> Icon(
                    imageVector = Icons.Rounded.Download,
                    contentDescription = "Download episode",
                    tint = GalxColors.StarlightText,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DetailsAndInfoSection(
    item: MediaItem,
    synopsis: String?,
    synopsisExpanded: Boolean,
    onToggleExpand: () -> Unit,
    isSeries: Boolean,
    seasonCount: Int,
    episodeCount: Int
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Synopsis Card
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 18.dp
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Synopsis",
                    fontFamily = BodyFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = GalxColors.StarlightText
                )
                Text(
                    text = synopsis ?: "No synopsis available for this title yet.",
                    fontFamily = BodyFontFamily,
                    fontSize = 13.sp,
                    lineHeight = 20.sp,
                    color = if (synopsis != null) Color(0xFFC5CBD8) else GalxColors.MutedStarText,
                    maxLines = if (synopsisExpanded) Int.MAX_VALUE else 4,
                    overflow = TextOverflow.Ellipsis
                )
                if (synopsis != null && synopsis.length > 180) {
                    Text(
                        text = if (synopsisExpanded) "Show less" else "Read more",
                        fontFamily = BodyFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = GalxColors.NebulaCyan,
                        modifier = Modifier.clickable(onClick = onToggleExpand)
                    )
                }
            }
        }

        // Structured Metadata Card
        GlassCard(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 18.dp
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Details",
                    fontFamily = BodyFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = GalxColors.StarlightText
                )

                InfoKeyValueRow("Format", if (isSeries) "Web Series" else "Movie")
                if (isSeries && episodeCount > 0) {
                    InfoKeyValueRow(
                        "Episodes",
                        if (seasonCount > 1) "$seasonCount Seasons · $episodeCount Episodes" else "$episodeCount Episodes"
                    )
                }
                if (item.year.isNotBlank()) {
                    InfoKeyValueRow("Released", item.year)
                }
                if (item.runtime.isNotBlank()) {
                    InfoKeyValueRow("Runtime", item.runtime)
                }
                if (item.directors.isNotEmpty()) {
                    InfoKeyValueRow("Director", item.directors.joinToString(", "))
                }
                if (item.quality.isNotBlank()) {
                    InfoKeyValueRow("Quality", item.quality)
                }
                if (item.rating.isNotBlank()) {
                    val imdbGold = Color(0xFFF5C518)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "IMDb Rating",
                            fontFamily = BodyFontFamily,
                            fontSize = 12.sp,
                            color = GalxColors.MutedStarText,
                            modifier = Modifier.width(88.dp)
                        )
                        Surface(
                            color = Color(0xFF1F1906),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(0.9.dp, imdbGold.copy(alpha = 0.65f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = imdbGold,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = item.rating,
                                    fontFamily = BodyFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = imdbGold
                                )
                                Text(
                                    text = "/ 10",
                                    fontFamily = BodyFontFamily,
                                    fontSize = 11.5.sp,
                                    color = Color(0xFFD6C278)
                                )
                            }
                        }
                    }
                }

                if (item.languages.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = "Audio",
                            fontFamily = BodyFontFamily,
                            fontSize = 12.sp,
                            color = GalxColors.MutedStarText,
                            modifier = Modifier.width(88.dp)
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            item.languages.distinct().forEach { lang ->
                                Surface(
                                    color = Color(0xFF171A23),
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.12f))
                                ) {
                                    Text(
                                        text = lang,
                                        fontFamily = BodyFontFamily,
                                        fontSize = 11.5.sp,
                                        color = GalxColors.StarlightText,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                if (item.genres.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                            text = "Genres",
                            fontFamily = BodyFontFamily,
                            fontSize = 12.sp,
                            color = GalxColors.MutedStarText,
                            modifier = Modifier.width(88.dp)
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            item.genres.distinct().forEach { genre ->
                                Surface(
                                    color = Color(0xFF171A23),
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.12f))
                                ) {
                                    Text(
                                        text = genre,
                                        fontFamily = BodyFontFamily,
                                        fontSize = 11.5.sp,
                                        color = GalxColors.StarlightText,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        val displayCast = remember(item.castMembers, item.cast) {
            if (item.castMembers.isNotEmpty()) {
                item.castMembers.distinctBy { it.name.lowercase(Locale.US) }
            } else {
                item.cast.distinct().map { CastMember(name = it) }
            }
        }
        if (displayCast.isNotEmpty()) {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 18.dp
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Top Cast",
                        fontFamily = BodyFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = GalxColors.StarlightText
                    )
                    val castContext = androidx.compose.ui.platform.LocalContext.current
                    val hasAnyRole = remember(displayCast) { displayCast.any { it.role.isNotBlank() } }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(displayCast, key = { "cast_${it.name}" }) { member ->
                            val actor = member.name
                            val initials = actor
                                .split(Regex("\\s+"))
                                .filter { it.isNotBlank() }
                                .take(2)
                                .mapNotNull { it.firstOrNull()?.uppercaseChar() }
                                .joinToString("")
                                .ifBlank { "?" }
                            val accentPalette = listOf(
                                GalxColors.NebulaCyan,
                                Color(0xFFA78BFA),
                                GalxColors.SuccessMint,
                                Color(0xFFF5C518),
                                Color(0xFFF472B6)
                            )
                            val accentColor = accentPalette[kotlin.math.abs(actor.hashCode()) % accentPalette.size]
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0xFF131620),
                                border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.10f)),
                                modifier = Modifier.width(104.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(62.dp)
                                            .clip(CircleShape)
                                            .background(
                                                Brush.linearGradient(
                                                    colors = listOf(
                                                        accentColor.copy(alpha = 0.32f),
                                                        accentColor.copy(alpha = 0.12f)
                                                    )
                                                )
                                            )
                                            .border(1.1.dp, accentColor.copy(alpha = 0.50f), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = initials,
                                            fontFamily = BodyFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp,
                                            color = GalxColors.StarlightText
                                        )
                                        if (member.photoUrl.isNotBlank()) {
                                            val photoRequest = remember(member.photoUrl) {
                                                coil.request.ImageRequest.Builder(castContext)
                                                    .data(member.photoUrl)
                                                    .addHeader(
                                                        "User-Agent",
                                                        "GalxPlay/1.0 (Android; https://github.com/galxplay)"
                                                    )
                                                    .crossfade(true)
                                                    .build()
                                            }
                                            AsyncImage(
                                                model = photoRequest,
                                                contentDescription = actor,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .clip(CircleShape)
                                            )
                                        }
                                    }
                                    Text(
                                        text = actor,
                                        fontFamily = BodyFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 11.5.sp,
                                        lineHeight = 14.sp,
                                        color = GalxColors.StarlightText,
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                        minLines = 2,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (hasAnyRole) {
                                        Text(
                                            text = member.role.ifBlank { " " },
                                            fontFamily = BodyFontFamily,
                                            fontSize = 10.sp,
                                            lineHeight = 12.5.sp,
                                            color = GalxColors.MutedStarText,
                                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                            minLines = 2,
                                            maxLines = 2,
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
    }
}

@Composable
private fun InfoKeyValueRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontFamily = BodyFontFamily,
            fontSize = 12.sp,
            color = GalxColors.MutedStarText,
            modifier = Modifier.width(88.dp)
        )
        Text(
            text = value,
            fontFamily = BodyFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 12.5.sp,
            color = GalxColors.StarlightText,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun MoreLikeThisGridSection(
    items: List<MediaItem>,
    onOpenRelated: (MediaItem) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (items.isEmpty()) {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 16.dp
            ) {
                Text(
                    text = "More recommendations will appear as you browse the Home feed.",
                    fontFamily = BodyFontFamily,
                    fontSize = 13.sp,
                    color = GalxColors.MutedStarText,
                    modifier = Modifier.padding(16.dp)
                )
            }
        } else {
            val rows = remember(items) { items.chunked(3) }
            rows.forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowItems.forEach { rel ->
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onOpenRelated(rel) },
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFF0E1016),
                                border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.12f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(2f / 3f)
                            ) {
                                GalxPosterImage(
                                    url = rel.posterUrl,
                                    title = cleanDisplayTitle(rel.title),
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Text(
                                text = cleanDisplayTitle(rel.title),
                                fontFamily = BodyFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 11.5.sp,
                                color = GalxColors.StarlightText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    repeat(3 - rowItems.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun StreamPickerSheetContent(
    title: String,
    streams: List<StreamSource>,
    isMovie: Boolean,
    isDownloadMode: Boolean,
    runtimeHint: String = "",
    showBackArrow: Boolean,
    onBackOrClose: () -> Unit,
    onSelectStream: (StreamSource) -> Unit,
    onStartDownload: (StreamSource, List<androidx.media3.common.StreamKey>, Long) -> Unit = { s, _, _ ->
        onSelectStream(s)
    }
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val accent = if (isDownloadMode) Color(0xFFA78BFA) else GalxColors.NebulaCyan

    val hlsStreams = remember(streams) {
        streams.filter { it.isHls || it.url.contains(".m3u8", ignoreCase = true) }
    }
    val hasDirectStreams = remember(streams) {
        streams.any { !it.isHls && !it.url.contains(".m3u8", ignoreCase = true) }
    }
    val useSmartHlsDownloader = isDownloadMode && hlsStreams.isNotEmpty() && !hasDirectStreams

    var selectedServerIdx by remember(streams) { mutableIntStateOf(0) }
    val activeHlsStream = hlsStreams.getOrNull(selectedServerIdx) ?: hlsStreams.firstOrNull()

    var isInspectingHls by remember(activeHlsStream?.url, useSmartHlsDownloader) {
        mutableStateOf(useSmartHlsDownloader)
    }
    var inspection by remember(activeHlsStream?.url, useSmartHlsDownloader) {
        mutableStateOf<com.samir.galxplay.download.HlsDownloadInspection?>(null)
    }
    var selectedAudioIds by remember(activeHlsStream?.url, useSmartHlsDownloader) {
        mutableStateOf<Set<String>>(emptySet())
    }

    LaunchedEffect(activeHlsStream?.url, useSmartHlsDownloader) {
        if (!useSmartHlsDownloader || activeHlsStream == null) {
            isInspectingHls = false
            inspection = null
            return@LaunchedEffect
        }
        isInspectingHls = true
        val res = try {
            com.samir.galxplay.download.HlsDownloadInspector.inspect(
                context = context,
                stream = activeHlsStream,
                runtimeHint = runtimeHint
            )
        } catch (_: Exception) {
            null
        }
        inspection = res
        if (res != null && res.audioOptions.isNotEmpty()) {
            val preferred = res.audioOptions.firstOrNull {
                it.label.contains("hindi", ignoreCase = true) ||
                    it.language.contains("hindi", ignoreCase = true)
            } ?: res.audioOptions.firstOrNull { it.isDefault } ?: res.audioOptions.first()
            selectedAudioIds = setOf(preferred.id)
        } else {
            selectedAudioIds = emptySet()
        }
        isInspectingHls = false
    }

    val parsedRows = remember(streams, isMovie, isDownloadMode) {
        val mapped = streams.mapIndexed { idx, s -> parseStreamRow(s, isMovie, idx) }
        if (isDownloadMode) {
            mapped.sortedWith(
                compareBy<ParsedStreamRow> { it.isLikelySample }
                    .thenByDescending { it.downloadSpeedTier }
                    .thenByDescending { it.resolutionRank }
                    .thenBy { it.sizeMb ?: 99_999.0 }
            )
        } else {
            mapped.sortedWith(
                compareBy<ParsedStreamRow> { it.isLikelySample }
                    .thenByDescending { it.resolutionRank }
                    .thenBy { it.sizeMb ?: 99_999.0 }
            )
        }
    }

    val filterOptions = remember(parsedRows) {
        val present = parsedRows.map { it.resolution }.distinct()
            .sortedByDescending {
                when (it) {
                    "4K" -> 5
                    "1440p" -> 4
                    "1080p" -> 3
                    "720p" -> 2
                    "480p" -> 1
                    else -> 0
                }
            }
        if (present.size > 1) listOf("All") + present else emptyList()
    }
    var activeFilter by remember(streams) { mutableStateOf("All") }
    val visibleRows = remember(parsedRows, activeFilter) {
        if (activeFilter == "All") parsedRows else parsedRows.filter { it.resolution == activeFilter }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(bottom = 26.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (showBackArrow) {
                Surface(
                    shape = CircleShape,
                    color = Color(0xFF161922),
                    border = BorderStroke(0.85.dp, Color.White.copy(alpha = 0.14f)),
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onBackOrClose)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back to episodes",
                            tint = GalxColors.StarlightText,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = if (isDownloadMode) "Download Options" else "Play Source",
                    fontFamily = BodyFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = GalxColors.StarlightText
                )
                Text(
                    text = title,
                    fontFamily = BodyFontFamily,
                    fontSize = 12.sp,
                    color = GalxColors.MutedStarText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (!showBackArrow) {
                Surface(
                    shape = CircleShape,
                    color = Color(0xFF161922),
                    border = BorderStroke(0.85.dp, Color.White.copy(alpha = 0.12f)),
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onBackOrClose)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close",
                            tint = GalxColors.MutedStarText,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
            }
        }

        if (useSmartHlsDownloader && activeHlsStream != null) {
            if (hlsStreams.size > 1) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(hlsStreams.size, key = { "dl_srv_$it" }) { idx ->
                        LiquidChip(
                            text = if (idx == 0) "Server 1" else "Server ${idx + 1}",
                            selected = selectedServerIdx == idx,
                            accent = GalxColors.NebulaCyan,
                            usePixelFont = false,
                            onClick = { selectedServerIdx = idx }
                        )
                    }
                }
            }

            if (isInspectingHls) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF11141B),
                    border = BorderStroke(0.85.dp, Color.White.copy(alpha = 0.10f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        CircularProgressIndicator(
                            color = accent,
                            strokeWidth = 2.4.dp,
                            modifier = Modifier.size(22.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Checking video qualities & audio...",
                                fontFamily = BodyFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.5.sp,
                                color = GalxColors.StarlightText
                            )
                            Text(
                                text = "Estimating exact download size for each resolution",
                                fontFamily = BodyFontFamily,
                                fontSize = 11.5.sp,
                                color = GalxColors.MutedStarText
                            )
                        }
                    }
                }
            } else if (inspection != null && inspection!!.videoOptions.isNotEmpty()) {
                val info = inspection!!
                val activeAudios = info.audioOptions.filter { it.id in selectedAudioIds }
                    .ifEmpty { listOfNotNull(info.audioOptions.firstOrNull()) }
                val allAudioSelected = info.audioOptions.size > 1 &&
                    selectedAudioIds.size == info.audioOptions.size

                if (info.audioOptions.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Audio Language",
                                fontFamily = BodyFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                color = GalxColors.StarlightText
                            )
                            Text(
                                text = if (activeAudios.size == 1) "1 track · Saves space" else "${activeAudios.size} tracks selected",
                                fontFamily = BodyFontFamily,
                                fontSize = 11.sp,
                                color = GalxColors.MutedStarText
                            )
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(info.audioOptions, key = { it.id }) { audio ->
                                val isSel = audio.id in selectedAudioIds
                                LiquidChip(
                                    text = audio.label,
                                    selected = isSel,
                                    accent = accent,
                                    usePixelFont = false,
                                    onClick = {
                                        selectedAudioIds = if (isSel) {
                                            if (selectedAudioIds.size > 1) selectedAudioIds - audio.id else selectedAudioIds
                                        } else {
                                            selectedAudioIds + audio.id
                                        }
                                    }
                                )
                            }
                            if (info.audioOptions.size > 1) {
                                item(key = "audio_all_toggle") {
                                    LiquidChip(
                                        text = "All Audio",
                                        selected = allAudioSelected,
                                        accent = GalxColors.NebulaCyan,
                                        usePixelFont = false,
                                        onClick = {
                                            selectedAudioIds = if (allAudioSelected) {
                                                setOf(info.audioOptions.first().id)
                                            } else {
                                                info.audioOptions.map { it.id }.toSet()
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Select Quality",
                        fontFamily = BodyFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = GalxColors.StarlightText
                    )
                    if (info.durationSeconds > 0L) {
                        val mins = info.durationSeconds / 60L
                        val durLabel = if (mins >= 60L) "${mins / 60L}h ${mins % 60L}m" else "${mins} min"
                        Text(
                            text = durLabel,
                            fontFamily = BodyFontFamily,
                            fontSize = 11.sp,
                            color = GalxColors.MutedStarText
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 320.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    info.videoOptions.forEach { videoOpt ->
                        val estBytes = info.estimateBytes(videoOpt, activeAudios)
                        val sizeText = if (estBytes > 0L) "~${formatBytesCompact(estBytes)}" else null
                        val chosenAudioNames = activeAudios.map { it.language }.distinct()
                        val audioTag = chosenAudioNames.take(2).joinToString(" / ")
                            .let { base ->
                                if (chosenAudioNames.size > 2) "$base +${chosenAudioNames.size - 2}" else base
                            }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFF11141B),
                            border = BorderStroke(0.85.dp, Color.White.copy(alpha = 0.11f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    val combinedKeys = (
                                        videoOpt.streamKeys +
                                            activeAudios.flatMap { it.streamKeys } +
                                            info.subtitleStreamKeys
                                        ).distinct()
                                    val tailoredStream = activeHlsStream.copy(
                                        quality = videoOpt.label,
                                        audioLanguages = activeAudios.map { it.label }
                                            .ifEmpty { activeHlsStream.audioLanguages }
                                    )
                                    onStartDownload(tailoredStream, combinedKeys, estBytes)
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(62.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(accent.copy(alpha = 0.14f))
                                        .border(0.85.dp, accent.copy(alpha = 0.38f), RoundedCornerShape(10.dp))
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = videoOpt.label,
                                        fontFamily = BodyFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = accent,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = if (sizeText != null) "${videoOpt.qualityName} · $sizeText" else videoOpt.qualityName,
                                        fontFamily = BodyFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 14.sp,
                                        color = GalxColors.StarlightText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = listOf(videoOpt.detail, audioTag)
                                            .filter { it.isNotBlank() }
                                            .joinToString(" · "),
                                        fontFamily = BodyFontFamily,
                                        fontSize = 11.5.sp,
                                        color = GalxColors.MutedStarText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Surface(
                                    shape = CircleShape,
                                    color = accent.copy(alpha = 0.14f),
                                    border = BorderStroke(0.85.dp, accent.copy(alpha = 0.36f)),
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Download,
                                            contentDescription = "Download ${videoOpt.label}",
                                            tint = accent,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                return
            }
        }

        if (filterOptions.isNotEmpty()) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(filterOptions, key = { "qf_$it" }) { opt ->
                    LiquidChip(
                        text = opt,
                        selected = activeFilter == opt,
                        accent = accent,
                        usePixelFont = false,
                        onClick = { activeFilter = opt }
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 420.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            visibleRows.forEach { row ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF11141B),
                    border = BorderStroke(0.85.dp, Color.White.copy(alpha = if (row.isLikelySample) 0.06f else 0.11f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            if (isDownloadMode) {
                                val hintedBytes = row.sizeMb?.let { (it * 1024.0 * 1024.0).toLong() } ?: -1L
                                onStartDownload(row.stream, emptyList(), hintedBytes)
                            } else {
                                onSelectStream(row.stream)
                            }
                        }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(60.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(accent.copy(alpha = 0.13f))
                                .border(0.85.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = row.resolution,
                                fontFamily = BodyFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = accent,
                                maxLines = 1,
                                softWrap = false
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = row.primaryLine,
                                    fontFamily = BodyFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.5.sp,
                                    color = GalxColors.StarlightText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                val showFastestTag = isDownloadMode && !row.isLikelySample && (
                                    row.isFastestDownload ||
                                        (row.downloadSpeedTier == 1 && visibleRows.none { it.isFastestDownload })
                                    )
                                if (showFastestTag) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = GalxColors.SuccessMint.copy(alpha = 0.13f),
                                        border = BorderStroke(0.7.dp, GalxColors.SuccessMint.copy(alpha = 0.34f))
                                    ) {
                                        Text(
                                            text = "Fastest",
                                            fontFamily = BodyFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 10.sp,
                                            color = GalxColors.SuccessMint,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                if (row.isLikelySample) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = GalxColors.WarningAmber.copy(alpha = 0.14f)
                                    ) {
                                        Text(
                                            text = "Small file",
                                            fontFamily = BodyFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 10.sp,
                                            color = GalxColors.WarningAmber,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                            Text(
                                text = row.metaLine,
                                fontFamily = BodyFontFamily,
                                fontSize = 11.5.sp,
                                color = GalxColors.MutedStarText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Surface(
                            shape = CircleShape,
                            color = accent.copy(alpha = 0.14f),
                            border = BorderStroke(0.85.dp, accent.copy(alpha = 0.36f)),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (isDownloadMode) Icons.Rounded.Download else Icons.Rounded.PlayArrow,
                                    contentDescription = if (isDownloadMode) "Download" else "Play",
                                    tint = accent,
                                    modifier = Modifier.size(19.dp)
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
private fun DownloadEpisodesSheetContent(
    title: String,
    item: MediaItem,
    seasons: List<Int>,
    selectedSeason: Int,
    onSelectSeason: (Int) -> Unit,
    episodes: List<Episode>,
    totalEpisodes: Int,
    completedCount: Int,
    downloadsById: Map<String, DownloadUiItem>,
    isResolvingStreams: Boolean,
    localResolvingTag: String?,
    onClose: () -> Unit,
    onDownloadClick: (Episode) -> Unit,
    onBatchDownloadClick: (episodes: List<Episode>, preferredQuality: String) -> Unit = { _, _ -> }
) {
    var multiSelectMode by remember { mutableStateOf(false) }
    var selectedIds by remember(selectedSeason) { mutableStateOf(setOf<String>()) }
    val qualityChoices = remember { listOf("Best", "1080p", "720p", "480p") }
    var qualityIndex by remember { mutableStateOf(0) }
    val preferredQuality = qualityChoices[qualityIndex]

    val selectableEpisodes = remember(episodes, downloadsById, item.providerId, item.id) {
        episodes.filter { ep ->
            val dl = downloadsById[DownloadMetadataStore.buildId(item.providerId, item.id, ep.id)]
            dl?.isCompleted != true && dl?.isActive != true
        }
    }
    val allSelectablePicked = selectableEpisodes.isNotEmpty() &&
        selectableEpisodes.all { it.id in selectedIds }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(bottom = 26.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = if (multiSelectMode) "Select Episodes" else "Download Episodes",
                    fontFamily = BodyFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = GalxColors.StarlightText
                )
                Text(
                    text = if (multiSelectMode) {
                        "${selectedIds.size} selected · Turbo parallel queue"
                    } else {
                        "$title · $completedCount / $totalEpisodes saved"
                    },
                    fontFamily = BodyFontFamily,
                    fontSize = 12.sp,
                    color = if (multiSelectMode) GalxColors.NebulaCyan else GalxColors.MutedStarText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (episodes.size > 1) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (multiSelectMode) GalxColors.NebulaCyan.copy(alpha = 0.16f) else Color(0xFF161922),
                    border = BorderStroke(
                        0.85.dp,
                        if (multiSelectMode) GalxColors.NebulaCyan.copy(alpha = 0.50f) else Color.White.copy(alpha = 0.14f)
                    ),
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable {
                            multiSelectMode = !multiSelectMode
                            if (!multiSelectMode) selectedIds = emptySet()
                        }
                ) {
                    Text(
                        text = if (multiSelectMode) "Cancel" else "Select",
                        fontFamily = BodyFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = if (multiSelectMode) GalxColors.NebulaCyan else GalxColors.StarlightText,
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)
                    )
                }
            }

            Surface(
                shape = CircleShape,
                color = Color(0xFF161922),
                border = BorderStroke(0.85.dp, Color.White.copy(alpha = 0.12f)),
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onClose)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close",
                        tint = GalxColors.MutedStarText,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
        }

        if (seasons.size > 1) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(seasons, key = { "dl_season_$it" }) { seasonNum ->
                    LiquidChip(
                        text = "Season $seasonNum",
                        selected = seasonNum == selectedSeason,
                        accent = Color(0xFFA78BFA),
                        usePixelFont = false,
                        onClick = { onSelectSeason(seasonNum) }
                    )
                }
            }
        }

        if (multiSelectMode) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                LiquidChip(
                    text = if (allSelectablePicked) "Clear All" else "Select All (${selectableEpisodes.size})",
                    selected = allSelectablePicked,
                    accent = GalxColors.NebulaCyan,
                    usePixelFont = false,
                    onClick = {
                        selectedIds = if (allSelectablePicked) {
                            emptySet()
                        } else {
                            selectableEpisodes.map { it.id }.toSet()
                        }
                    }
                )
                LiquidChip(
                    text = "Quality: $preferredQuality",
                    selected = true,
                    accent = Color(0xFFA78BFA),
                    usePixelFont = false,
                    onClick = {
                        qualityIndex = (qualityIndex + 1) % qualityChoices.size
                    }
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = if (multiSelectMode) 390.dp else 460.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            episodes.forEach { ep ->
                val dlRecord = downloadsById[DownloadMetadataStore.buildId(item.providerId, item.id, ep.id)]
                val isEpDlBusy = isResolvingStreams && localResolvingTag == "EP_DL:${ep.id}"
                val isSelectable = dlRecord?.isCompleted != true && dlRecord?.isActive != true
                val isPicked = multiSelectMode && ep.id in selectedIds

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isPicked) GalxColors.NebulaCyan.copy(alpha = 0.08f) else Color(0xFF11141B),
                    border = BorderStroke(
                        0.85.dp,
                        when {
                            isPicked -> GalxColors.NebulaCyan.copy(alpha = 0.55f)
                            dlRecord?.isCompleted == true -> GalxColors.SuccessMint.copy(alpha = 0.30f)
                            else -> Color.White.copy(alpha = 0.10f)
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(
                            enabled = if (multiSelectMode) isSelectable else (!isResolvingStreams && dlRecord?.isCompleted != true)
                        ) {
                            if (multiSelectMode) {
                                selectedIds = if (ep.id in selectedIds) selectedIds - ep.id else selectedIds + ep.id
                            } else {
                                onDownloadClick(ep)
                            }
                        }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (isPicked) GalxColors.NebulaCyan.copy(alpha = 0.18f)
                                    else Color.White.copy(alpha = 0.06f)
                                )
                                .border(
                                    0.8.dp,
                                    if (isPicked) GalxColors.NebulaCyan.copy(alpha = 0.55f)
                                    else Color.White.copy(alpha = 0.12f),
                                    RoundedCornerShape(10.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "E${ep.number}",
                                fontFamily = BodyFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = if (isPicked) GalxColors.NebulaCyan else GalxColors.StarlightText
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = ep.title.ifBlank { "Episode ${ep.number}" },
                                fontFamily = BodyFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.5.sp,
                                color = GalxColors.StarlightText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val stText = when {
                                dlRecord?.isCompleted == true -> "Downloaded · ${dlRecord.record.stream.quality}"
                                dlRecord?.isActive == true -> "Downloading · ${dlRecord.percentDownloaded.toInt()}%"
                                dlRecord?.isPaused == true -> "Paused · ${dlRecord.percentDownloaded.toInt()}%"
                                dlRecord?.isFailed == true -> "Failed · Tap to retry"
                                multiSelectMode -> if (isPicked) "Selected ($preferredQuality)" else "Tap to select"
                                else -> "Season ${ep.season} · Tap to pick quality"
                            }
                            val stColor = when {
                                isPicked -> GalxColors.NebulaCyan
                                dlRecord?.isCompleted == true -> GalxColors.SuccessMint
                                dlRecord?.isActive == true -> GalxColors.NebulaCyan
                                dlRecord?.isFailed == true -> GalxColors.WarningAmber
                                else -> GalxColors.MutedStarText
                            }
                            Text(
                                text = stText,
                                fontFamily = BodyFontFamily,
                                fontSize = 11.5.sp,
                                color = stColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        if (multiSelectMode && isSelectable) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(RoundedCornerShape(7.dp))
                                    .background(if (isPicked) GalxColors.NebulaCyan else Color.White.copy(alpha = 0.05f))
                                    .border(
                                        1.2.dp,
                                        if (isPicked) GalxColors.NebulaCyan else Color.White.copy(alpha = 0.28f),
                                        RoundedCornerShape(7.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isPicked) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "Selected",
                                        tint = Color(0xFF041019),
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                        } else {
                            EpisodeDownloadActionButton(
                                downloadItem = dlRecord,
                                isResolving = isEpDlBusy,
                                onClick = { if (!multiSelectMode) onDownloadClick(ep) }
                            )
                        }
                    }
                }
            }
        }

        if (multiSelectMode) {
            val chosenEpisodes = episodes.filter { it.id in selectedIds }
            val count = chosenEpisodes.size
            LiquidButton(
                text = if (count > 0) {
                    "Download $count Episode${if (count == 1) "" else "s"} ($preferredQuality)"
                } else {
                    "Select episodes to download"
                },
                icon = Icons.Rounded.Download,
                primary = count > 0,
                onClick = {
                    if (count > 0) {
                        multiSelectMode = false
                        selectedIds = emptySet()
                        onBatchDownloadClick(chosenEpisodes, preferredQuality)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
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
    onOpenDetails: (MediaItem) -> Unit,
    gridState: LazyGridState = rememberLazyGridState(),
    posterStyle: String? = null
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
                val isLandscapeCatalog = remember(items, posterStyle) {
                    posterStyle.equals("landscape", ignoreCase = true) ||
                        items.firstOrNull()?.let { isLandscapePosterItem(it, posterStyle) } == true
                }
                LazyVerticalGrid(
                    state = gridState,
                    columns = GridCells.Fixed(if (isLandscapeCatalog) 2 else 3),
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
                            isLandscape = isLandscapeCatalog || isLandscapePosterItem(media, posterStyle),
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
