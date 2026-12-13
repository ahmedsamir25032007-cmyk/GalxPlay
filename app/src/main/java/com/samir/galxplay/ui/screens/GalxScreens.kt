package com.samir.galxplay.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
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
import com.samir.galxplay.ui.components.GlassCard
import com.samir.galxplay.ui.components.PixelBadge
import com.samir.galxplay.ui.components.PosterCard
import com.samir.galxplay.ui.theme.BodyFontFamily
import com.samir.galxplay.ui.theme.GalxColors
import com.samir.galxplay.ui.theme.PixelFontFamily

object PreviewData {
    val providers = listOf(
        ProviderInfo(
            id = "hdplay4u",
            name = "HDPlay4u",
            version = "v0.1",
            baseUrl = "https://hdplay4u.tv",
            status = ProviderStatus.PREVIEW,
            isBuiltIn = true
        )
    )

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

@Composable
fun HomeScreen(
    activeProvider: ProviderInfo,
    onOpenDetails: (MediaItem) -> Unit,
    onOpenExtensions: () -> Unit
) {
    var selectedCategory by remember { mutableStateOf("ALL") }
    val categories = listOf("ALL", "MOVIES", "SERIES", "HINDI", "HOLLYWOOD")
    val filteredItems = remember(selectedCategory) {
        when (selectedCategory) {
            "MOVIES" -> PreviewData.items.filter { it.type == MediaType.MOVIE }
            "SERIES" -> PreviewData.items.filter { it.type == MediaType.SERIES }
            "HINDI" -> PreviewData.items.filter { "HI" in it.languages }
            else -> PreviewData.items
        }
    }
    val hero = PreviewData.items.first()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = GalxColors.NebulaCyan,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "GALXPLAY",
                        fontFamily = PixelFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 23.sp,
                        letterSpacing = 1.6.sp,
                        color = GalxColors.StarlightText
                    )
                }

                GlassCard(
                    cornerRadius = 20.dp,
                    onClick = onOpenExtensions
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(GalxColors.NebulaCyan)
                        )
                        Text(
                            text = activeProvider.name.uppercase(),
                            fontFamily = PixelFontFamily,
                            fontSize = 11.sp,
                            color = GalxColors.StarlightText
                        )
                    }
                }
            }
        }

        item {
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .height(225.dp),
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
                                colors = listOf(
                                    Color(0x2606070D),
                                    Color(0x8C06070D),
                                    Color(0xEE06070D)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        PixelBadge(text = "PREVIEW UI", accent = GalxColors.CosmicViolet)
                        PixelBadge(text = hero.quality, accent = GalxColors.NebulaCyan)
                        PixelBadge(text = hero.year, accent = GalxColors.StarlightText)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = hero.title,
                        fontFamily = BodyFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = GalxColors.StarlightText
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = hero.genres.joinToString(" · "),
                        fontFamily = BodyFontFamily,
                        fontSize = 12.sp,
                        color = GalxColors.MutedStarText
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { onOpenDetails(hero) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GalxColors.NebulaCyan,
                                contentColor = GalxColors.DeepSpace
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "OPEN",
                                fontFamily = PixelFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }

        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories) { cat ->
                    val active = cat == selectedCategory
                    Surface(
                        color = if (active) GalxColors.CosmicViolet.copy(alpha = 0.28f) else GalxColors.GlassFill,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(
                            1.dp,
                            if (active) GalxColors.CosmicViolet else GalxColors.GlassBorderTop
                        ),
                        modifier = Modifier.clickable { selectedCategory = cat }
                    ) {
                        Text(
                            text = cat,
                            fontFamily = PixelFontFamily,
                            fontSize = 11.sp,
                            letterSpacing = 0.8.sp,
                            color = if (active) GalxColors.StarlightText else GalxColors.MutedStarText,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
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
                        .padding(horizontal = 18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "LATEST ARRIVALS",
                        fontFamily = PixelFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        letterSpacing = 1.sp,
                        color = GalxColors.StarlightText
                    )
                    Text(
                        text = "PHASE 1 PREVIEW",
                        fontFamily = PixelFontFamily,
                        fontSize = 10.sp,
                        color = GalxColors.NebulaCyan
                    )
                }

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 18.dp),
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
        if (query.isBlank()) PreviewData.items
        else PreviewData.items.filter {
            it.title.contains(query, ignoreCase = true) ||
                it.genres.any { g -> g.contains(query, ignoreCase = true) }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 18.dp, vertical = 14.dp)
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
                    text = "Search movies, web series...",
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
            PixelBadge(
                text = if (searchAllProviders) "MODE: ALL PROVIDERS" else "MODE: ACTIVE ONLY",
                accent = GalxColors.CosmicViolet,
                modifier = Modifier.clickable { searchAllProviders = !searchAllProviders }
            )
            PixelBadge(text = "${results.size} MATCHES", accent = GalxColors.NebulaCyan)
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
fun DownloadsScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "OFFLINE VAULT",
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
                    PixelBadge(text = "MP4 + M3U8 ENGINE", accent = GalxColors.NebulaCyan)
                    PixelBadge(text = "PHASE 4", accent = GalxColors.CosmicViolet)
                }
                Text(
                    text = "No offline downloads yet",
                    fontFamily = BodyFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    color = GalxColors.StarlightText
                )
                Text(
                    text = "Phase 4-এ Media3 HLS এবং OkHttp MP4 ডাউনলোডার যুক্ত হলে যেকোনো মুভি বা এপিসোড এক ক্লিকে এখানে সেভ হয়ে অফলাইনে চলবে।",
                    fontFamily = BodyFontFamily,
                    fontSize = 13.sp,
                    color = GalxColors.MutedStarText
                )
            }
        }
    }
}

@Composable
fun ExtensionsScreen(
    providers: List<ProviderInfo>,
    onNotify: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "PROVIDERS HUB",
                fontFamily = PixelFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                letterSpacing = 1.2.sp,
                color = GalxColors.StarlightText
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "যত খুশি .js Provider যুক্ত করো — অ্যাপ রিবিল্ড ছাড়াই।",
                fontFamily = BodyFontFamily,
                fontSize = 13.sp,
                color = GalxColors.MutedStarText
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GlassCard(
                    modifier = Modifier.weight(1f),
                    cornerRadius = 16.dp,
                    onClick = { onNotify("Phase 2-এ Local .js Import চালু হবে") }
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
                    onClick = { onNotify("Phase 2-এ GitHub Repo URL সাপোর্ট চালু হবে") }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Link,
                            contentDescription = null,
                            tint = GalxColors.CosmicViolet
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

                    OutlinedButton(
                        onClick = { onNotify("${provider.name}: Phase 2 QuickJS Engine-এ লাইভ টেস্ট চলবে") },
                        border = BorderStroke(1.dp, GalxColors.SuccessMint.copy(alpha = 0.6f)),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "TEST",
                            fontFamily = PixelFontFamily,
                            fontSize = 11.sp,
                            color = GalxColors.SuccessMint
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MediaDetailsScreen(
    item: MediaItem,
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
                    .height(290.dp)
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
                                    Color(0x7006070D),
                                    Color(0x3306070D),
                                    GalxColors.DeepSpace
                                )
                            )
                        )
                )
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .statusBarsPadding()
                        .padding(12.dp)
                        .clip(CircleShape)
                        .background(GalxColors.GlassFillStrong)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = GalxColors.StarlightText
                    )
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
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PixelBadge(text = item.quality, accent = GalxColors.NebulaCyan)
                    if (item.year.isNotBlank()) {
                        PixelBadge(text = item.year, accent = GalxColors.StarlightText)
                    }
                    if (item.rating.isNotBlank()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = GalxColors.WarningAmber,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = item.rating,
                                fontFamily = PixelFontFamily,
                                fontSize = 12.sp,
                                color = GalxColors.WarningAmber
                            )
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
                    Button(
                        onClick = { onNotify("Phase 4-এ Media3 Player সরাসরি স্ট্রিম প্লে করবে") },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GalxColors.NebulaCyan,
                            contentColor = GalxColors.DeepSpace
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(imageVector = Icons.Rounded.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "PLAY",
                            fontFamily = PixelFontFamily,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    OutlinedButton(
                        onClick = { onNotify("Phase 4-এ কোয়ালিটি বেছে ডাউনলোড করা যাবে") },
                        modifier = Modifier.weight(1f),
                        border = BorderStroke(1.dp, GalxColors.CosmicViolet),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Download,
                            contentDescription = null,
                            tint = GalxColors.StarlightText
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "DOWNLOAD",
                            fontFamily = PixelFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = GalxColors.StarlightText
                        )
                    }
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
                            color = GalxColors.CosmicViolet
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
