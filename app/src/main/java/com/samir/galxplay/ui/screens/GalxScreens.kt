package com.samir.galxplay.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.samir.galxplay.ui.components.CrystalSwitch
import com.samir.galxplay.ui.components.GlassCard
import com.samir.galxplay.ui.components.LiquidButton
import com.samir.galxplay.ui.components.PixelBadge
import com.samir.galxplay.ui.components.PosterCard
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
                val shape = RoundedCornerShape(11.dp)
                Box(
                    modifier = Modifier
                        .liquidTouch(
                            shape = shape,
                            accent = if (isSelected) GalxColors.CosmicViolet else GalxColors.NebulaCyan,
                            onClick = { onSelect(label) }
                        )
                        .background(
                            if (isSelected) GalxColors.CosmicViolet.copy(alpha = 0.34f)
                            else GalxColors.GlassFill
                        )
                        .border(
                            width = 1.dp,
                            color = if (isSelected) GalxColors.CosmicViolet else GalxColors.GlassBorderTop,
                            shape = shape
                        )
                        .padding(horizontal = 11.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = label,
                        fontFamily = BodyFontFamily,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                        fontSize = 12.sp,
                        color = if (isSelected) GalxColors.StarlightText else GalxColors.MutedStarText
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProviderSwitcherSheet(
    providers: List<ProviderInfo>,
    activeProvider: ProviderInfo,
    onSelectProvider: (ProviderInfo) -> Unit,
    onManagePlugins: () -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color(0xF50B0F1F),
        scrimColor = Color(0x99020308)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "SWITCH PROVIDER",
                fontFamily = PixelFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                letterSpacing = 1.2.sp,
                color = GalxColors.StarlightText
            )

            providers.forEach { provider ->
                val isActive = provider.id == activeProvider.id
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 16.dp,
                    strong = isActive,
                    onClick = {
                        onSelectProvider(provider)
                        onDismiss()
                    }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = provider.name,
                                    fontFamily = BodyFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = GalxColors.StarlightText
                                )
                                PixelBadge(text = provider.version, accent = GalxColors.NebulaCyan)
                            }
                            Text(
                                text = provider.baseUrl,
                                fontFamily = BodyFontFamily,
                                fontSize = 12.sp,
                                color = GalxColors.MutedStarText
                            )
                        }
                        if (isActive) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Active",
                                tint = GalxColors.SuccessMint
                            )
                        }
                    }
                }
            }

            LiquidButton(
                text = "MANAGE PLUGINS",
                icon = Icons.Rounded.Extension,
                primary = false,
                onClick = {
                    onDismiss()
                    onManagePlugins()
                },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(18.dp))
        }
    }
}

@Composable
fun HomeScreen(
    activeProvider: ProviderInfo,
    drawerFilter: String?,
    onClearDrawerFilter: () -> Unit,
    onOpenDrawer: () -> Unit,
    onOpenProviderSwitcher: () -> Unit,
    onOpenDetails: (MediaItem) -> Unit
) {
    var selectedCategory by remember { mutableStateOf("ALL") }
    val categories = listOf("ALL", "MOVIES", "SERIES", "LATEST")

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

    val hero = SampleCatalog.items.first()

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
                            tint = GalxColors.MutedStarText,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }

        // Clean uncluttered Hero Card — faces stay completely clear
        item {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(284.dp),
                cornerRadius = 22.dp,
                strong = true,
                onClick = { onOpenDetails(hero) }
            ) {
                AsyncImage(
                    model = hero.backdropUrl.ifBlank { hero.posterUrl },
                    contentDescription = hero.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.0f to Color(0x2805060C),
                                0.48f to Color.Transparent,
                                0.72f to Color(0xB805060C),
                                1.0f to Color(0xF505060C)
                            )
                        )
                )

                PixelBadge(
                    text = "FEATURED",
                    accent = Color(0xFFC4B5FD),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(14.dp)
                )

                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 12.dp)
                    ) {
                        Text(
                            text = hero.title,
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp,
                            color = GalxColors.StarlightText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "${hero.year} · ${hero.quality} · ${hero.genres.take(2).joinToString(", ")}",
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
                        onClick = { onOpenDetails(hero) }
                    )
                }
            }
        }

        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (drawerFilter != null) {
                    item {
                        val shape = RoundedCornerShape(14.dp)
                        Row(
                            modifier = Modifier
                                .liquidTouch(
                                    shape = shape,
                                    accent = GalxColors.NebulaCyan,
                                    onClick = onClearDrawerFilter
                                )
                                .background(GalxColors.NebulaCyan.copy(alpha = 0.22f))
                                .border(1.dp, GalxColors.NebulaCyan, shape)
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = drawerFilter.uppercase(),
                                fontFamily = PixelFontFamily,
                                fontSize = 11.sp,
                                color = GalxColors.NebulaCyan
                            )
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear filter",
                                tint = GalxColors.NebulaCyan,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }

                items(categories) { cat ->
                    val active = cat == selectedCategory
                    val shape = RoundedCornerShape(14.dp)
                    Box(
                        modifier = Modifier
                            .liquidTouch(
                                shape = shape,
                                accent = GalxColors.CosmicViolet,
                                onClick = { selectedCategory = cat }
                            )
                            .background(
                                if (active) GalxColors.CosmicViolet.copy(alpha = 0.30f)
                                else GalxColors.GlassFill
                            )
                            .border(
                                1.dp,
                                if (active) GalxColors.CosmicViolet else GalxColors.GlassBorderTop,
                                shape
                            )
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = cat,
                            fontFamily = PixelFontFamily,
                            fontSize = 11.sp,
                            letterSpacing = 0.8.sp,
                            color = if (active) GalxColors.StarlightText else GalxColors.MutedStarText
                        )
                    }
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

        OutlinedTextField(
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
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = GalxColors.GlassFillStrong,
                unfocusedContainerColor = GalxColors.GlassFill,
                focusedBorderColor = GalxColors.NebulaCyan,
                unfocusedBorderColor = GalxColors.GlassBorderTop,
                focusedTextColor = GalxColors.StarlightText,
                unfocusedTextColor = GalxColors.StarlightText
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier.liquidTouch(
                    shape = RoundedCornerShape(8.dp),
                    accent = GalxColors.CosmicViolet,
                    onClick = { searchAllProviders = !searchAllProviders }
                )
            ) {
                PixelBadge(
                    text = if (searchAllProviders) "ALL PROVIDERS" else "ACTIVE ONLY",
                    accent = Color(0xFFC4B5FD)
                )
            }
            PixelBadge(text = "${results.size} RESULTS", accent = GalxColors.NebulaCyan)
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
                        icon = Icons.Rounded.OpenInNew,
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
                                text = "GalxPlay v0.1.0",
                                fontFamily = BodyFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                color = GalxColors.StarlightText
                            )
                            Text(
                                text = "Liquid Galaxy Engine · Android 10+",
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
    GlassCard(modifier = modifier, cornerRadius = 16.dp) {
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
    providers: List<ProviderInfo>,
    onBack: () -> Unit,
    onNotify: (String) -> Unit
) {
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
                Column {
                    Text(
                        text = "PROVIDERS HUB",
                        fontFamily = PixelFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp,
                        letterSpacing = 1.2.sp,
                        color = GalxColors.StarlightText
                    )
                    Text(
                        text = "Add unlimited .js providers without rebuilding the app",
                        fontFamily = BodyFontFamily,
                        fontSize = 12.sp,
                        color = GalxColors.MutedStarText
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
                    onClick = { onNotify("Local .js file picker connects with QuickJS engine") }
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
                    onClick = { onNotify("Repository installer connects with QuickJS engine") }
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

        items(providers) { provider ->
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 18.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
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
                            PixelBadge(
                                text = provider.version,
                                accent = GalxColors.NebulaCyan
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = provider.baseUrl,
                            fontFamily = BodyFontFamily,
                            fontSize = 12.sp,
                            color = GalxColors.MutedStarText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    LiquidButton(
                        text = "TEST",
                        primary = false,
                        accent = GalxColors.SuccessMint,
                        onClick = { onNotify("${provider.name}: health check ready") }
                    )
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
