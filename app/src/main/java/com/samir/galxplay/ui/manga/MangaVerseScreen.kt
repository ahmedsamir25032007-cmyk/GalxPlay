package com.samir.galxplay.ui.manga

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LibraryBooks
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.samir.galxplay.data.MangaHistoryEntry
import com.samir.galxplay.data.MangaLibraryState
import com.samir.galxplay.data.MangaLibraryStore
import com.samir.galxplay.data.SavedMangaEntry
import com.samir.galxplay.domain.model.Episode
import com.samir.galxplay.domain.model.HomeSection
import com.samir.galxplay.domain.model.MediaItem
import com.samir.galxplay.engine.MediaDetails
import com.samir.galxplay.engine.ProviderRepository
import com.samir.galxplay.engine.RepoCatalogProvider
import com.samir.galxplay.engine.SavedRepoSource
import com.samir.galxplay.engine.StoredProviderMeta
import com.samir.galxplay.ui.components.GlassCard
import com.samir.galxplay.ui.components.LiquidChip
import com.samir.galxplay.ui.components.PixelBadge
import com.samir.galxplay.ui.components.liquidTouch
import com.samir.galxplay.ui.theme.BodyFontFamily
import com.samir.galxplay.ui.theme.GalxColors
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

private enum class MangaTab(val label: String, val icon: ImageVector) {
    BROWSE("Browse", Icons.Rounded.Explore),
    SEARCH("Search", Icons.Rounded.Search),
    LIBRARY("Library", Icons.Rounded.LibraryBooks),
    SOURCES("Sources", Icons.Rounded.Extension)
}

private enum class LibraryFilter { SAVED, HISTORY }

private val MangaAccent = Color(0xFFC4B5FD)
private val MangaViolet = Color(0xFFA78BFA)
private val MangaVioletDeep = Color(0xFF7C3AED)
private val MangaRoseAccent = Color(0xFFFF6B9D)
private val FloatingDockClearance = 112.dp

private data class ActiveReaderSession(
    val providerId: String,
    val mangaTitle: String,
    val mangaUrl: String,
    val posterUrl: String,
    val isNsfw: Boolean,
    val chapters: List<Episode>,
    val chapterIndex: Int,
    val initialPageIndex: Int
)

private fun buildMangaImageRequest(context: android.content.Context, url: String): ImageRequest {
    val lower = url.lowercase()
    val referer = when {
        "readdetectiveconan" in lower || "mangapill" in lower -> "https://mangapill.com/"
        "hentaifox" in lower -> "https://hentaifox.com/"
        "manhwa18" in lower -> "https://manhwa18.cc/"
        "weebcentral" in lower || "compsci88" in lower -> "https://weebcentral.com/"
        else -> null
    }
    return ImageRequest.Builder(context)
        .data(url)
        .crossfade(true)
        .addHeader("User-Agent", "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36")
        .apply { if (referer != null) addHeader("Referer", referer) }
        .build()
}

@Composable
fun MangaVerseScreen(
    repository: ProviderRepository,
    mangaProviders: List<StoredProviderMeta>,
    savedRepos: List<SavedRepoSource>,
    libraryState: MangaLibraryState,
    onUpdateLibrary: (MangaLibraryState) -> Unit,
    libraryStore: MangaLibraryStore,
    onRefreshProviders: () -> Unit,
    onNotify: (String) -> Unit,
    onClose: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var activeTab by remember { mutableStateOf(MangaTab.BROWSE) }
    var isAdultUnlocked by remember { mutableStateOf(false) }
    var showAdultGateDialog by remember { mutableStateOf(false) }
    var showInstallUrlDialog by remember { mutableStateOf(false) }
    var installUrlInput by remember { mutableStateOf("") }
    var isSourcesBusy by remember { mutableStateOf(false) }

    val visibleProviders = remember(mangaProviders, isAdultUnlocked) {
        if (isAdultUnlocked) mangaProviders else mangaProviders.filter { !it.effectiveNsfw }
    }

    val activeProvider = remember(visibleProviders, libraryState.activeProviderId) {
        visibleProviders.firstOrNull { it.id == libraryState.activeProviderId }
            ?: visibleProviders.firstOrNull()
    }

    // Browse state
    var homeSections by remember { mutableStateOf<List<HomeSection>>(emptyList()) }
    var isHomeLoading by remember { mutableStateOf(false) }
    var homeError by remember { mutableStateOf<String?>(null) }
    var homeReloadTick by remember { mutableStateOf(0) }

    // Search state
    var searchQuery by remember { mutableStateOf("") }
    var searchResults by remember { mutableStateOf<List<MediaItem>>(emptyList()) }
    var isSearching by remember { mutableStateOf(false) }
    var searchError by remember { mutableStateOf<String?>(null) }

    // Library state
    var libraryFilter by remember { mutableStateOf(LibraryFilter.SAVED) }

    // Details state
    var selectedManga by remember { mutableStateOf<MediaItem?>(null) }
    var selectedDetails by remember { mutableStateOf<MediaDetails?>(null) }
    var isDetailsLoading by remember { mutableStateOf(false) }
    var detailsError by remember { mutableStateOf<String?>(null) }
    var sortChaptersDesc by remember { mutableStateOf(true) }
    var activeReaderSession by remember { mutableStateOf<ActiveReaderSession?>(null) }

    // Inner back navigation: Reader -> Details -> Browse/Tab -> Exit Manga Verse
    BackHandler(enabled = true) {
        when {
            activeReaderSession != null -> activeReaderSession = null
            selectedManga != null -> {
                selectedManga = null
                selectedDetails = null
                detailsError = null
            }
            activeTab != MangaTab.BROWSE -> activeTab = MangaTab.BROWSE
            else -> onClose()
        }
    }

    // Load Browse home for active manga provider
    LaunchedEffect(activeProvider?.id, homeReloadTick) {
        val provider = activeProvider
        if (provider == null) {
            homeSections = emptyList()
            homeError = null
            isHomeLoading = false
            return@LaunchedEffect
        }
        isHomeLoading = true
        homeError = null
        try {
            val sections = repository.loadHome(provider.id, page = 1)
            homeSections = sections.map { sec ->
                sec.copy(items = sec.items.map { item -> item.copy(providerId = provider.id) })
            }
        } catch (e: Exception) {
            homeSections = emptyList()
            homeError = e.message ?: "Failed to load manga catalog"
        } finally {
            isHomeLoading = false
        }
    }

    // Debounced Search (400ms) across visible manga providers
    LaunchedEffect(searchQuery, visibleProviders) {
        val q = searchQuery.trim()
        if (q.isEmpty() || visibleProviders.isEmpty()) {
            searchResults = emptyList()
            searchError = null
            isSearching = false
            return@LaunchedEffect
        }
        delay(400L)
        isSearching = true
        searchError = null
        try {
            val found = coroutineScope {
                visibleProviders.map { provider ->
                    async {
                        try {
                            repository.search(provider.id, q, page = 1)
                                .map { it.copy(providerId = provider.id) }
                        } catch (_: Exception) {
                            emptyList()
                        }
                    }
                }.awaitAll().flatten()
            }
            searchResults = found.distinctBy { "${it.providerId}|${it.url}" }
        } catch (e: Exception) {
            searchError = e.message ?: "Search failed"
        } finally {
            isSearching = false
        }
    }

    // Load manga details when selected
    LaunchedEffect(selectedManga) {
        val target = selectedManga ?: return@LaunchedEffect
        val pid = target.providerId.takeIf { id -> mangaProviders.any { it.id == id } }
            ?: activeProvider?.id
            ?: return@LaunchedEffect
        isDetailsLoading = true
        detailsError = null
        selectedDetails = null
        try {
            val details = repository.loadDetails(pid, target.url)
            selectedDetails = details.copy(item = details.item.copy(providerId = pid))
        } catch (e: Exception) {
            detailsError = e.message ?: "Failed to load chapters"
        } finally {
            isDetailsLoading = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(GalxColors.DeepSpace)
    ) {
        // Subtle cosmic ambient aura behind pure AMOLED glass cards
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            MangaVioletDeep.copy(alpha = 0.16f),
                            GalxColors.NebulaCyan.copy(alpha = 0.05f),
                            Color.Transparent
                        ),
                        center = Offset(220f, 120f),
                        radius = 860f
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // Open Liquid Glass Top Header (no flat grey strip)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    GlassCard(
                        cornerRadius = 50.dp,
                        strong = true,
                        accent = MangaViolet,
                        onClick = {
                            if (selectedManga != null) {
                                selectedManga = null
                                selectedDetails = null
                                detailsError = null
                            } else {
                                onClose()
                            }
                        },
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = GalxColors.StarlightText,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = if (selectedManga != null) "MANGA DETAILS" else "MANGA VERSE",
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                letterSpacing = 1.3.sp,
                                color = MangaAccent
                            )
                            if (selectedManga == null && isAdultUnlocked) {
                                PixelBadge(text = "18+", accent = MangaRoseAccent)
                            }
                        }
                        Text(
                            text = if (selectedManga != null) {
                                selectedManga?.title.orEmpty()
                            } else {
                                activeProvider?.name ?: "Dedicated Manga & Manhwa Hub"
                            },
                            fontFamily = BodyFontFamily,
                            fontSize = 11.5.sp,
                            color = GalxColors.MutedStarText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (selectedManga == null && activeTab == MangaTab.BROWSE && activeProvider != null) {
                    GlassCard(
                        cornerRadius = 50.dp,
                        strong = true,
                        accent = MangaViolet,
                        onClick = { homeReloadTick++ },
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Refresh",
                                tint = MangaAccent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // Main content area (scrolls behind floating Liquid Glass bottom dock)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                val openItem = selectedManga
                if (openItem != null) {
                    MangaDetailsContent(
                        item = openItem,
                        details = selectedDetails,
                        isLoading = isDetailsLoading,
                        error = detailsError,
                        libraryState = libraryState,
                        sortDesc = sortChaptersDesc,
                        onToggleSort = { sortChaptersDesc = !sortChaptersDesc },
                        onToggleSave = {
                            val pid = openItem.providerId
                            val isNsfw = mangaProviders.firstOrNull { it.id == pid }?.effectiveNsfw == true
                            val key = MangaLibraryStore.mangaKey(pid, openItem.url)
                            val updated = libraryStore.toggleSave(
                                SavedMangaEntry(
                                    key = key,
                                    providerId = pid,
                                    title = selectedDetails?.item?.title?.ifBlank { openItem.title } ?: openItem.title,
                                    url = openItem.url,
                                    posterUrl = selectedDetails?.item?.posterUrl?.ifBlank { openItem.posterUrl } ?: openItem.posterUrl,
                                    isNsfw = isNsfw
                                )
                            )
                            onUpdateLibrary(updated)
                            val nowSaved = updated.saved.any { it.key == key }
                            onNotify(if (nowSaved) "Saved to Manga Library" else "Removed from Manga Library")
                        },
                        onChapterClick = { chapter ->
                            val pid = openItem.providerId
                            val isNsfw = mangaProviders.firstOrNull { it.id == pid }?.effectiveNsfw == true
                            val allChapters = selectedDetails?.episodes.orEmpty()
                            val chIdx = allChapters.indexOfFirst { it.url == chapter.url }.coerceAtLeast(0)
                            val mKey = MangaLibraryStore.mangaKey(pid, openItem.url)
                            val prevHistory = libraryState.history.firstOrNull { it.key == mKey && it.chapterUrl == chapter.url }
                            val startPage = prevHistory?.pageIndex ?: 0
                            activeReaderSession = ActiveReaderSession(
                                providerId = pid,
                                mangaTitle = selectedDetails?.item?.title?.ifBlank { openItem.title } ?: openItem.title,
                                mangaUrl = openItem.url,
                                posterUrl = selectedDetails?.item?.posterUrl?.ifBlank { openItem.posterUrl } ?: openItem.posterUrl,
                                isNsfw = isNsfw,
                                chapters = if (allChapters.isNotEmpty()) allChapters else listOf(chapter),
                                chapterIndex = chIdx,
                                initialPageIndex = startPage
                            )
                        }
                    )
                } else {
                    when (activeTab) {
                        MangaTab.BROWSE -> MangaBrowseTab(
                            providers = visibleProviders,
                            activeProvider = activeProvider,
                            sections = homeSections,
                            isLoading = isHomeLoading,
                            error = homeError,
                            onSelectProvider = { p ->
                                onUpdateLibrary(libraryStore.setActiveProviderId(p.id))
                            },
                            onRetry = { homeReloadTick++ },
                            onGoToSources = { activeTab = MangaTab.SOURCES },
                            onOpenManga = { selectedManga = it }
                        )

                        MangaTab.SEARCH -> MangaSearchTab(
                            query = searchQuery,
                            onQueryChange = { searchQuery = it },
                            results = searchResults,
                            isSearching = isSearching,
                            error = searchError,
                            hasProviders = visibleProviders.isNotEmpty(),
                            onGoToSources = { activeTab = MangaTab.SOURCES },
                            onOpenManga = { selectedManga = it }
                        )

                        MangaTab.LIBRARY -> MangaLibraryTab(
                            libraryState = libraryState,
                            isAdultUnlocked = isAdultUnlocked,
                            filter = libraryFilter,
                            onFilterChange = { libraryFilter = it },
                            onOpenSaved = { entry ->
                                selectedManga = MediaItem(
                                    id = entry.key,
                                    title = entry.title,
                                    url = entry.url,
                                    posterUrl = entry.posterUrl,
                                    providerId = entry.providerId
                                )
                            },
                            onOpenHistory = { entry ->
                                selectedManga = MediaItem(
                                    id = entry.key,
                                    title = entry.mangaTitle,
                                    url = entry.mangaUrl,
                                    posterUrl = entry.posterUrl,
                                    providerId = entry.providerId
                                )
                            },
                            onRemoveHistory = { key ->
                                onUpdateLibrary(libraryStore.removeHistory(key))
                            }
                        )

                        MangaTab.SOURCES -> MangaSourcesTab(
                            installedManga = mangaProviders,
                            savedRepos = savedRepos,
                            activeProviderId = activeProvider?.id,
                            isAdultUnlocked = isAdultUnlocked,
                            isBusy = isSourcesBusy,
                            onToggleAdultLock = {
                                if (isAdultUnlocked) {
                                    isAdultUnlocked = false
                                    onNotify("18+ Manga Vault locked")
                                } else {
                                    showAdultGateDialog = true
                                }
                            },
                            onOpenInstallUrl = { showInstallUrlDialog = true },
                            onSyncRepos = {
                                scope.launch {
                                    isSourcesBusy = true
                                    try {
                                        val summary = repository.syncSavedRepos()
                                        onRefreshProviders()
                                        onNotify("Synced ${summary.reposChecked} repo(s)")
                                    } catch (e: Exception) {
                                        onNotify(e.message ?: "Sync failed")
                                    } finally {
                                        isSourcesBusy = false
                                    }
                                }
                            },
                            onSelectActive = { p ->
                                onUpdateLibrary(libraryStore.setActiveProviderId(p.id))
                                activeTab = MangaTab.BROWSE
                            },
                            onTestProvider = { p ->
                                scope.launch {
                                    isSourcesBusy = true
                                    try {
                                        val report = repository.testProvider(p.id)
                                        onRefreshProviders()
                                        onNotify(
                                            if (report.runtimeOk) "${p.name}: OK (${report.itemCount} items)"
                                            else "${p.name}: ${report.error ?: "Failed"}"
                                        )
                                    } catch (e: Exception) {
                                        onNotify(e.message ?: "Test failed")
                                    } finally {
                                        isSourcesBusy = false
                                    }
                                }
                            },
                            onRemoveProvider = { p ->
                                repository.removeProvider(p.id)
                                onRefreshProviders()
                                onNotify("Removed ${p.name}")
                            },
                            onInstallCatalogEntry = { repoUrl, entry ->
                                scope.launch {
                                    isSourcesBusy = true
                                    try {
                                        val meta = repository.installFromCatalog(repoUrl, entry)
                                        onRefreshProviders()
                                        onUpdateLibrary(libraryStore.setActiveProviderId(meta.id))
                                        onNotify("Installed ${meta.name}")
                                    } catch (e: Exception) {
                                        onNotify(e.message ?: "Install failed")
                                    } finally {
                                        isSourcesBusy = false
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }

        // Full-screen Webtoon / Paged Reader overlay
        val readerSession = activeReaderSession
        if (readerSession != null) {
            MangaReaderScreen(
                repository = repository,
                providerId = readerSession.providerId,
                mangaTitle = readerSession.mangaTitle,
                chapters = readerSession.chapters,
                initialChapterIndex = readerSession.chapterIndex,
                initialPageIndex = readerSession.initialPageIndex,
                initialReaderMode = libraryState.readerMode,
                onSaveProgress = { ch, pageIdx, total ->
                    val updated = libraryStore.recordProgress(
                        entry = MangaHistoryEntry(
                            key = MangaLibraryStore.mangaKey(readerSession.providerId, readerSession.mangaUrl),
                            providerId = readerSession.providerId,
                            mangaTitle = readerSession.mangaTitle,
                            mangaUrl = readerSession.mangaUrl,
                            posterUrl = readerSession.posterUrl,
                            chapterId = ch.id,
                            chapterTitle = ch.title,
                            chapterUrl = ch.url,
                            pageIndex = pageIdx,
                            totalPages = total,
                            isNsfw = readerSession.isNsfw
                        ),
                        chapterKey = MangaLibraryStore.chapterKey(readerSession.providerId, ch.url)
                    )
                    onUpdateLibrary(updated)
                },
                onChangeReaderMode = { mode ->
                    onUpdateLibrary(libraryStore.setReaderMode(mode))
                },
                onClose = { activeReaderSession = null }
            )
        }

        // Floating Liquid Glass Bottom Dock (matches main GalxPlay GlassBottomBar)
        if (selectedManga == null && activeReaderSession == null) {
            MangaGlassBottomBar(
                selectedTab = activeTab,
                onSelect = { activeTab = it },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }

        if (showAdultGateDialog) {
            AlertDialog(
                onDismissRequest = { showAdultGateDialog = false },
                containerColor = GalxColors.SpaceSurface,
                title = {
                    Text(
                        text = "18+ Manga Vault",
                        fontFamily = BodyFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = MangaRoseAccent
                    )
                },
                text = {
                    Text(
                        text = "18+ Manga & Manhwa sources contain sexually explicit content. They stay completely isolated from regular manga and video sections.\n\nAre you 18 years or older?",
                        fontFamily = BodyFontFamily,
                        fontSize = 13.sp,
                        color = GalxColors.StarlightText
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            isAdultUnlocked = true
                            showAdultGateDialog = false
                            onNotify("18+ Manga Vault unlocked")
                        }
                    ) {
                        Text("I am 18+", color = MangaRoseAccent, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAdultGateDialog = false }) {
                        Text("Cancel", color = GalxColors.MutedStarText)
                    }
                }
            )
        }

        if (showInstallUrlDialog) {
            AlertDialog(
                onDismissRequest = { showInstallUrlDialog = false },
                containerColor = GalxColors.SpaceSurface,
                title = {
                    Text(
                        text = "Install Manga Source URL",
                        fontFamily = BodyFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = GalxColors.StarlightText
                    )
                },
                text = {
                    OutlinedTextField(
                        value = installUrlInput,
                        onValueChange = { installUrlInput = it },
                        placeholder = { Text("https://.../manga-provider.js", fontSize = 12.sp) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MangaViolet,
                            unfocusedBorderColor = GalxColors.GlassBorderTop,
                            focusedTextColor = GalxColors.StarlightText,
                            unfocusedTextColor = GalxColors.StarlightText
                        )
                    )
                },
                confirmButton = {
                    TextButton(
                        enabled = installUrlInput.trim().isNotEmpty() && !isSourcesBusy,
                        onClick = {
                            val target = installUrlInput.trim()
                            showInstallUrlDialog = false
                            installUrlInput = ""
                            scope.launch {
                                isSourcesBusy = true
                                try {
                                    val res = repository.installFromUrl(target)
                                    onRefreshProviders()
                                    onNotify("Installed ${res.installed.size} source(s)")
                                } catch (e: Exception) {
                                    onNotify(e.message ?: "Install failed")
                                } finally {
                                    isSourcesBusy = false
                                }
                            }
                        }
                    ) {
                        Text("Install", color = MangaAccent, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showInstallUrlDialog = false }) {
                        Text("Cancel", color = GalxColors.MutedStarText)
                    }
                }
            )
        }
    }
}

@Composable
private fun MangaGlassBottomBar(
    selectedTab: MangaTab,
    onSelect: (MangaTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val tabs = MangaTab.entries
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val currentSelected by rememberUpdatedState(selectedTab)
    val currentOnSelect by rememberUpdatedState(onSelect)

    val dockShape = RoundedCornerShape(32.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(dockShape)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xF7161921),
                            Color(0xFA0C0E13),
                            Color(0xFC08090D)
                        )
                    )
                )
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.24f),
                            MangaViolet.copy(alpha = 0.14f),
                            Color.White.copy(alpha = 0.04f)
                        )
                    ),
                    shape = dockShape
                )
                .drawWithContent {
                    drawContent()
                    val cr = 32.dp.toPx()
                    val sheenH = 16.dp.toPx()
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.09f),
                                Color.Transparent
                            ),
                            startY = 0f,
                            endY = sheenH
                        ),
                        size = Size(size.width, sheenH),
                        cornerRadius = CornerRadius(cr, cr)
                    )
                }
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp)
                    .padding(horizontal = 6.dp, vertical = 6.dp)
            ) {
                val totalWidthPx = with(density) { maxWidth.toPx() }
                val tabWidth = maxWidth / tabs.size
                val tabWidthPx = totalWidthPx / tabs.size
                val maxOffsetPx = (totalWidthPx - tabWidthPx).coerceAtLeast(0f)

                val lensOffsetPx = remember { Animatable(0f) }
                val lensStretch = remember { Animatable(0f) }
                val lensLift = remember { Animatable(1f) }
                var initialized by remember { mutableStateOf(false) }
                var isDragging by remember { mutableStateOf(false) }
                var lastHoveredIdx by remember { mutableIntStateOf(selectedTab.ordinal) }

                LaunchedEffect(selectedTab, tabWidthPx) {
                    if (tabWidthPx <= 0f) return@LaunchedEffect
                    val target = (selectedTab.ordinal * tabWidthPx).coerceIn(0f, maxOffsetPx)
                    if (!initialized) {
                        lensOffsetPx.snapTo(target)
                        initialized = true
                    } else if (!isDragging) {
                        val distTabs = abs(target - lensOffsetPx.value) / tabWidthPx
                        launch {
                            lensStretch.animateTo(
                                targetValue = (distTabs * 0.045f).coerceIn(0.02f, 0.11f),
                                animationSpec = tween(durationMillis = 80, easing = FastOutSlowInEasing)
                            )
                            lensStretch.animateTo(
                                targetValue = 0f,
                                animationSpec = spring(dampingRatio = 0.72f, stiffness = 380f)
                            )
                        }
                        lensOffsetPx.animateTo(
                            targetValue = target,
                            animationSpec = spring(dampingRatio = 0.78f, stiffness = 400f)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(tabWidthPx) {
                            if (tabWidthPx <= 0f) return@pointerInput
                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false)
                                val startX = down.position.x
                                var moved = false
                                lastHoveredIdx = currentSelected.ordinal

                                scope.launch {
                                    lensLift.animateTo(
                                        targetValue = 1.04f,
                                        animationSpec = spring(dampingRatio = 0.72f, stiffness = 480f)
                                    )
                                }

                                try {
                                    while (true) {
                                        val event = awaitPointerEvent()
                                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                        if (!change.pressed) {
                                            val finalCenterX = if (moved) {
                                                lensOffsetPx.value + tabWidthPx / 2f
                                            } else {
                                                startX
                                            }
                                            val targetIdx = (finalCenterX / tabWidthPx)
                                                .toInt()
                                                .coerceIn(0, tabs.lastIndex)
                                            val targetTab = tabs[targetIdx]
                                            isDragging = false

                                            if (targetTab != currentSelected) {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                currentOnSelect(targetTab)
                                            } else {
                                                val snapTarget = (targetIdx * tabWidthPx).coerceIn(0f, maxOffsetPx)
                                                scope.launch {
                                                    lensOffsetPx.animateTo(
                                                        targetValue = snapTarget,
                                                        animationSpec = spring(dampingRatio = 0.78f, stiffness = 420f)
                                                    )
                                                }
                                            }
                                            break
                                        }

                                        if (!moved && abs(change.position.x - startX) > 10f) {
                                            moved = true
                                            isDragging = true
                                        }
                                        if (moved) {
                                            val nextOffset = (change.position.x - tabWidthPx / 2f)
                                                .coerceIn(0f, maxOffsetPx)
                                            scope.launch { lensOffsetPx.snapTo(nextOffset) }
                                            val hovered = ((nextOffset + tabWidthPx / 2f) / tabWidthPx)
                                                .toInt()
                                                .coerceIn(0, tabs.lastIndex)
                                            if (hovered != lastHoveredIdx) {
                                                lastHoveredIdx = hovered
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            }
                                        }
                                    }
                                } finally {
                                    isDragging = false
                                    scope.launch {
                                        lensLift.animateTo(
                                            targetValue = 1f,
                                            animationSpec = spring(dampingRatio = 0.72f, stiffness = 420f)
                                        )
                                    }
                                }
                            }
                        }
                ) {
                    // Sliding Liquid Glass Lens Bubble
                    val lensShape = RoundedCornerShape(26.dp)
                    Box(
                        modifier = Modifier
                            .offset { IntOffset(lensOffsetPx.value.roundToInt(), 0) }
                            .width(tabWidth)
                            .fillMaxHeight()
                            .graphicsLayer {
                                scaleX = lensLift.value + lensStretch.value
                                scaleY = lensLift.value - lensStretch.value * 0.4f
                            }
                            .clip(lensShape)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        MangaViolet.copy(alpha = 0.30f),
                                        MangaVioletDeep.copy(alpha = 0.20f),
                                        Color(0xFF141122).copy(alpha = 0.65f)
                                    )
                                )
                            )
                            .border(
                                width = 1.dp,
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = 0.44f),
                                        MangaAccent.copy(alpha = 0.34f),
                                        Color.White.copy(alpha = 0.08f)
                                    )
                                ),
                                shape = lensShape
                            )
                            .drawWithContent {
                                drawContent()
                                val cr = 26.dp.toPx()
                                val sheenH = 14.dp.toPx()
                                drawRoundRect(
                                    brush = Brush.verticalGradient(
                                        colors = listOf(
                                            Color.White.copy(alpha = 0.18f),
                                            Color.Transparent
                                        ),
                                        startY = 0f,
                                        endY = sheenH
                                    ),
                                    size = Size(size.width, sheenH),
                                    cornerRadius = CornerRadius(cr, cr)
                                )
                            }
                    )

                    // Tab icons & labels
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        tabs.forEach { tab ->
                            val selected = selectedTab == tab
                            val tint by animateColorAsState(
                                targetValue = if (selected) MangaAccent else GalxColors.MutedStarText,
                                animationSpec = tween(durationMillis = 180),
                                label = "mangaTabTint"
                            )
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = tab.label,
                                    tint = tint,
                                    modifier = Modifier.size(21.dp)
                                )
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    text = tab.label,
                                    fontFamily = BodyFontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                    color = tint,
                                    maxLines = 1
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
private fun MangaBrowseTab(
    providers: List<StoredProviderMeta>,
    activeProvider: StoredProviderMeta?,
    sections: List<HomeSection>,
    isLoading: Boolean,
    error: String?,
    onSelectProvider: (StoredProviderMeta) -> Unit,
    onRetry: () -> Unit,
    onGoToSources: () -> Unit,
    onOpenManga: (MediaItem) -> Unit
) {
    if (providers.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = FloatingDockClearance),
            contentAlignment = Alignment.Center
        ) {
            MangaEmptyCard(
                title = "No Manga Sources Yet",
                subtitle = "Install a Manga or Manhwa provider from the Sources tab to start reading inside Manga Verse.",
                actionLabel = "Open Sources",
                onAction = onGoToSources
            )
        }
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = FloatingDockClearance),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Active manga provider LiquidChips bar
        item(key = "manga_provider_chips") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                providers.forEach { provider ->
                    val selected = provider.id == activeProvider?.id
                    val accent = if (provider.effectiveNsfw) MangaRoseAccent else MangaViolet
                    LiquidChip(
                        text = if (provider.effectiveNsfw) "${provider.name} · 18+" else provider.name,
                        selected = selected,
                        accent = accent,
                        onClick = { onSelectProvider(provider) }
                    )
                }
            }
        }

        if (isLoading) {
            item(key = "manga_loading") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 56.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = MangaAccent, strokeWidth = 2.5.dp)
                }
            }
        } else if (error != null) {
            item(key = "manga_error") {
                MangaEmptyCard(
                    title = "Couldn't Load Catalog",
                    subtitle = error,
                    actionLabel = "Retry",
                    onAction = onRetry
                )
            }
        } else if (sections.isEmpty()) {
            item(key = "manga_empty") {
                MangaEmptyCard(
                    title = "No Titles Found",
                    subtitle = "Tap refresh or try another manga source.",
                    actionLabel = "Retry",
                    onAction = onRetry
                )
            }
        } else {
            items(sections, key = { it.title + "_" + it.categoryId }) { section ->
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = section.title,
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.5.sp,
                            color = GalxColors.StarlightText
                        )
                        PixelBadge(text = "${section.items.size}", accent = MangaAccent)
                    }
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(11.dp)
                    ) {
                        items(section.items, key = { it.url + "_" + it.id }) { item ->
                            MangaPosterCard(
                                item = item,
                                modifier = Modifier.width(116.dp),
                                onClick = { onOpenManga(item) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MangaSearchTab(
    query: String,
    onQueryChange: (String) -> Unit,
    results: List<MediaItem>,
    isSearching: Boolean,
    error: String?,
    hasProviders: Boolean,
    onGoToSources: () -> Unit,
    onOpenManga: (MediaItem) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Liquid Glass Search Bar
        GlassCard(
            cornerRadius = 18.dp,
            strong = true,
            accent = MangaViolet,
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text(
                        "Search manga, manhwa, webtoons...",
                        fontFamily = BodyFontFamily,
                        fontSize = 13.5.sp,
                        color = GalxColors.MutedStarText
                    )
                },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = MangaAccent) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear", tint = GalxColors.MutedStarText)
                        }
                    }
                },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent,
                    focusedTextColor = GalxColors.StarlightText,
                    unfocusedTextColor = GalxColors.StarlightText
                )
            )
        }

        when {
            !hasProviders -> Box(
                modifier = Modifier.weight(1f).fillMaxWidth().padding(bottom = FloatingDockClearance),
                contentAlignment = Alignment.Center
            ) {
                MangaEmptyCard(
                    title = "No Manga Sources Installed",
                    subtitle = "Add a manga provider in Sources before searching.",
                    actionLabel = "Open Sources",
                    onAction = onGoToSources
                )
            }
            query.trim().isEmpty() -> Box(
                modifier = Modifier.weight(1f).fillMaxWidth().padding(bottom = FloatingDockClearance),
                contentAlignment = Alignment.Center
            ) {
                MangaEmptyCard(
                    title = "Search Manga Verse",
                    subtitle = "Type any title — results load automatically across your active manga sources."
                )
            }
            isSearching -> Box(
                modifier = Modifier.fillMaxWidth().padding(vertical = 48.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = MangaAccent, strokeWidth = 2.5.dp)
            }
            error != null -> MangaEmptyCard(title = "Search Error", subtitle = error)
            results.isEmpty() -> MangaEmptyCard(title = "No Matches", subtitle = "Try a shorter keyword or check another source.")
            else -> LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = FloatingDockClearance)
            ) {
                items(results, key = { "${it.providerId}|${it.url}" }) { item ->
                    MangaPosterCard(
                        item = item,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = { onOpenManga(item) }
                    )
                }
            }
        }
    }
}

@Composable
private fun MangaLibraryTab(
    libraryState: MangaLibraryState,
    isAdultUnlocked: Boolean,
    filter: LibraryFilter,
    onFilterChange: (LibraryFilter) -> Unit,
    onOpenSaved: (SavedMangaEntry) -> Unit,
    onOpenHistory: (MangaHistoryEntry) -> Unit,
    onRemoveHistory: (String) -> Unit
) {
    val visibleSaved = remember(libraryState.saved, isAdultUnlocked) {
        if (isAdultUnlocked) libraryState.saved else libraryState.saved.filter { !it.isNsfw }
    }
    val visibleHistory = remember(libraryState.history, isAdultUnlocked) {
        if (isAdultUnlocked) libraryState.history else libraryState.history.filter { !it.isNsfw }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf(
                Triple(LibraryFilter.SAVED, "Saved (${visibleSaved.size})", Icons.Rounded.Bookmark),
                Triple(LibraryFilter.HISTORY, "History (${visibleHistory.size})", Icons.Rounded.History)
            ).forEach { (tab, label, icon) ->
                val selected = filter == tab
                GlassCard(
                    cornerRadius = 16.dp,
                    strong = selected,
                    accent = MangaViolet,
                    onClick = { onFilterChange(tab) },
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                if (selected) MangaVioletDeep.copy(alpha = 0.24f) else Color.Transparent
                            )
                            .padding(vertical = 11.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            icon,
                            contentDescription = null,
                            tint = if (selected) MangaAccent else GalxColors.MutedStarText,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = label,
                            fontFamily = BodyFontFamily,
                            fontSize = 12.5.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                            color = if (selected) MangaAccent else GalxColors.StarlightText
                        )
                    }
                }
            }
        }

        if (filter == LibraryFilter.SAVED) {
            if (visibleSaved.isEmpty()) {
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth().padding(bottom = FloatingDockClearance),
                    contentAlignment = Alignment.Center
                ) {
                    MangaEmptyCard(
                        title = "Your Manga Shelf is Empty",
                        subtitle = "Tap Save on any manga or manhwa to bookmark it here."
                    )
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = FloatingDockClearance)
                ) {
                    items(visibleSaved, key = { it.key }) { entry ->
                        MangaPosterCard(
                            item = MediaItem(
                                id = entry.key,
                                title = entry.title,
                                url = entry.url,
                                posterUrl = entry.posterUrl,
                                providerId = entry.providerId
                            ),
                            modifier = Modifier.fillMaxWidth(),
                            onClick = { onOpenSaved(entry) }
                        )
                    }
                }
            }
        } else {
            if (visibleHistory.isEmpty()) {
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth().padding(bottom = FloatingDockClearance),
                    contentAlignment = Alignment.Center
                ) {
                    MangaEmptyCard(
                        title = "No Reading History",
                        subtitle = "Chapters you read will appear here for 1-tap resume."
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = FloatingDockClearance)
                ) {
                    items(visibleHistory, key = { it.key }) { entry ->
                        GlassCard(
                            cornerRadius = 18.dp,
                            strong = false,
                            accent = MangaViolet,
                            onClick = { onOpenHistory(entry) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(11.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                AsyncImage(
                                    model = buildMangaImageRequest(LocalContext.current, entry.posterUrl),
                                    contentDescription = entry.mangaTitle,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .width(48.dp)
                                        .height(68.dp)
                                        .clip(RoundedCornerShape(11.dp))
                                        .background(Color.White.copy(alpha = 0.06f))
                                )
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(
                                        text = entry.mangaTitle,
                                        fontFamily = BodyFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.5.sp,
                                        color = GalxColors.StarlightText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = entry.chapterTitle,
                                        fontFamily = BodyFontFamily,
                                        fontSize = 12.sp,
                                        color = MangaAccent,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (entry.totalPages > 0) {
                                        Text(
                                            text = "Page ${entry.pageIndex + 1} / ${entry.totalPages}",
                                            fontFamily = BodyFontFamily,
                                            fontSize = 11.sp,
                                            color = GalxColors.MutedStarText
                                        )
                                    }
                                }
                                IconButton(onClick = { onRemoveHistory(entry.key) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Remove",
                                        tint = GalxColors.MutedStarText,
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
}

@Composable
private fun MangaSourcesTab(
    installedManga: List<StoredProviderMeta>,
    savedRepos: List<SavedRepoSource>,
    activeProviderId: String?,
    isAdultUnlocked: Boolean,
    isBusy: Boolean,
    onToggleAdultLock: () -> Unit,
    onOpenInstallUrl: () -> Unit,
    onSyncRepos: () -> Unit,
    onSelectActive: (StoredProviderMeta) -> Unit,
    onTestProvider: (StoredProviderMeta) -> Unit,
    onRemoveProvider: (StoredProviderMeta) -> Unit,
    onInstallCatalogEntry: (String, RepoCatalogProvider) -> Unit
) {
    val installedIds = remember(installedManga) { installedManga.map { it.id }.toSet() }
    val visibleInstalled = remember(installedManga, isAdultUnlocked) {
        if (isAdultUnlocked) installedManga else installedManga.filter { !it.effectiveNsfw }
    }
    val availableManga = remember(savedRepos, installedIds, isAdultUnlocked) {
        buildList {
            for (repo in savedRepos) {
                for (entry in repo.providers) {
                    if (!entry.isManga) continue
                    if (entry.id in installedIds) continue
                    if (entry.effectiveNsfw && !isAdultUnlocked) continue
                    add(repo.url to entry)
                }
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = FloatingDockClearance),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Liquid Glass Action Toolbar
        item(key = "manga_sources_toolbar") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MangaGlassActionTile(
                    label = "Sync",
                    icon = Icons.Rounded.Refresh,
                    accent = MangaAccent,
                    enabled = !isBusy,
                    onClick = onSyncRepos,
                    modifier = Modifier.weight(1f)
                )
                MangaGlassActionTile(
                    label = "Add URL",
                    icon = Icons.Rounded.Add,
                    accent = GalxColors.NebulaCyan,
                    enabled = !isBusy,
                    onClick = onOpenInstallUrl,
                    modifier = Modifier.weight(1f)
                )
                MangaGlassActionTile(
                    label = if (isAdultUnlocked) "18+ Open" else "18+ Vault",
                    icon = if (isAdultUnlocked) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                    accent = MangaRoseAccent,
                    enabled = true,
                    onClick = onToggleAdultLock,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (isAdultUnlocked) {
            item(key = "manga_adult_banner") {
                GlassCard(
                    cornerRadius = 16.dp,
                    strong = true,
                    accent = MangaRoseAccent,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MangaRoseAccent.copy(alpha = 0.10f))
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.LockOpen, contentDescription = null, tint = MangaRoseAccent, modifier = Modifier.size(16.dp))
                            Text(
                                text = "18+ Manga Vault Unlocked",
                                fontFamily = BodyFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.5.sp,
                                color = MangaRoseAccent
                            )
                        }
                        PixelBadge(text = "ISOLATED", accent = MangaRoseAccent)
                    }
                }
            }
        }

        if (isBusy) {
            item(key = "manga_sources_busy") {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(color = MangaAccent, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Working...", fontFamily = BodyFontFamily, fontSize = 12.sp, color = GalxColors.MutedStarText)
                }
            }
        }

        item(key = "hdr_installed") {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Installed Manga Sources",
                    fontFamily = BodyFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.5.sp,
                    color = GalxColors.MutedStarText
                )
                PixelBadge(text = "${visibleInstalled.size}", accent = MangaAccent)
            }
        }

        if (visibleInstalled.isEmpty()) {
            item(key = "empty_installed") {
                MangaEmptyCard(
                    title = "No Manga Sources Installed",
                    subtitle = "Install from Available Sources below or tap Add URL to import a manga .js provider."
                )
            }
        } else {
            items(visibleInstalled, key = { it.id }) { p ->
                val isActive = p.id == activeProviderId
                val accent = if (p.effectiveNsfw) MangaRoseAccent else MangaViolet
                GlassCard(
                    cornerRadius = 18.dp,
                    strong = isActive,
                    accent = accent,
                    onClick = { onSelectActive(p) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = p.name,
                                    fontFamily = BodyFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp,
                                    color = if (p.effectiveNsfw) MangaRoseAccent else GalxColors.StarlightText
                                )
                                if (isActive) {
                                    PixelBadge(text = "ACTIVE", accent = GalxColors.SuccessMint)
                                }
                                if (p.effectiveNsfw) {
                                    PixelBadge(text = "18+", accent = MangaRoseAccent)
                                }
                            }
                            Text(
                                text = "v${p.version} · ${p.effectiveBaseUrl}",
                                fontFamily = BodyFontFamily,
                                fontSize = 11.sp,
                                color = GalxColors.MutedStarText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                            TextButton(enabled = !isBusy, onClick = { onTestProvider(p) }) {
                                Text("Test", color = MangaAccent, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                            }
                            IconButton(enabled = !isBusy, onClick = { onRemoveProvider(p) }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove", tint = GalxColors.MutedStarText, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }

        if (availableManga.isNotEmpty()) {
            item(key = "hdr_available") {
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Available in Repos",
                        fontFamily = BodyFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.5.sp,
                        color = GalxColors.MutedStarText
                    )
                    PixelBadge(text = "${availableManga.size}", accent = GalxColors.NebulaCyan)
                }
            }
            items(availableManga, key = { "${it.first}|${it.second.id}" }) { (repoUrl, entry) ->
                val accent = if (entry.effectiveNsfw) MangaRoseAccent else MangaViolet
                GlassCard(
                    cornerRadius = 18.dp,
                    strong = false,
                    accent = accent,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = if (entry.effectiveNsfw) "${entry.name} · 18+" else entry.name,
                                fontFamily = BodyFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                color = if (entry.effectiveNsfw) MangaRoseAccent else GalxColors.StarlightText
                            )
                            Text(
                                text = entry.region.ifBlank { "Global" },
                                fontFamily = BodyFontFamily,
                                fontSize = 11.sp,
                                color = GalxColors.MutedStarText
                            )
                        }
                        MangaLiquidPillButton(
                            label = "Install",
                            icon = Icons.Rounded.Download,
                            accent = accent,
                            enabled = !isBusy,
                            onClick = { onInstallCatalogEntry(repoUrl, entry) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MangaDetailsContent(
    item: MediaItem,
    details: MediaDetails?,
    isLoading: Boolean,
    error: String?,
    libraryState: MangaLibraryState,
    sortDesc: Boolean,
    onToggleSort: () -> Unit,
    onToggleSave: () -> Unit,
    onChapterClick: (Episode) -> Unit
) {
    val manga = details?.item ?: item
    val mangaKey = MangaLibraryStore.mangaKey(item.providerId, item.url)
    val isSaved = libraryState.saved.any { it.key == mangaKey }
    val chapters = remember(details?.episodes, sortDesc) {
        val list = details?.episodes.orEmpty()
        if (sortDesc) list else list.reversed()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "manga_header") {
            GlassCard(
                cornerRadius = 22.dp,
                strong = true,
                accent = MangaViolet,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    AsyncImage(
                        model = buildMangaImageRequest(LocalContext.current, manga.posterUrl),
                        contentDescription = manga.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .width(104.dp)
                            .aspectRatio(2f / 3f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(alpha = 0.06f))
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = manga.title,
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = GalxColors.StarlightText,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (manga.genres.isNotEmpty()) {
                            Text(
                                text = manga.genres.take(4).joinToString(" · "),
                                fontFamily = BodyFontFamily,
                                fontSize = 11.5.sp,
                                color = MangaAccent
                            )
                        }
                        MangaLiquidPillButton(
                            label = if (isSaved) "Saved" else "Save to Library",
                            icon = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            accent = MangaAccent,
                            enabled = true,
                            onClick = onToggleSave
                        )
                    }
                }
            }
        }

        if (manga.synopsis.isNotBlank()) {
            item(key = "manga_synopsis") {
                GlassCard(
                    cornerRadius = 18.dp,
                    strong = false,
                    accent = MangaViolet,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = manga.synopsis,
                        fontFamily = BodyFontFamily,
                        fontSize = 12.5.sp,
                        lineHeight = 18.5.sp,
                        color = GalxColors.MutedStarText,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        }

        item(key = "chapters_hdr") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Chapters (${chapters.size})",
                    fontFamily = BodyFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = GalxColors.StarlightText
                )
                LiquidChip(
                    text = if (sortDesc) "Newest" else "Oldest",
                    selected = true,
                    accent = MangaViolet,
                    trailingIcon = Icons.Rounded.SwapVert,
                    onClick = onToggleSort
                )
            }
        }

        when {
            isLoading -> item(key = "ch_loading") {
                Box(modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MangaAccent, strokeWidth = 2.5.dp)
                }
            }
            error != null -> item(key = "ch_error") {
                MangaEmptyCard(title = "Couldn't Load Chapters", subtitle = error)
            }
            chapters.isEmpty() -> item(key = "ch_empty") {
                MangaEmptyCard(title = "No Chapters Available", subtitle = "This title has no readable chapters yet.")
            }
            else -> items(chapters, key = { it.url + "_" + it.id }) { chapter ->
                val isRead = MangaLibraryStore.chapterKey(item.providerId, chapter.url) in libraryState.readChapterKeys
                GlassCard(
                    cornerRadius = 16.dp,
                    strong = !isRead,
                    accent = if (isRead) GalxColors.SuccessMint else MangaViolet,
                    onClick = { onChapterClick(chapter) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = chapter.title.ifBlank { "Chapter ${chapter.number}" },
                                fontFamily = BodyFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 13.5.sp,
                                color = if (isRead) GalxColors.MutedStarText else GalxColors.StarlightText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (chapter.airDate.isNotBlank()) {
                                Text(
                                    text = chapter.airDate,
                                    fontFamily = BodyFontFamily,
                                    fontSize = 11.sp,
                                    color = GalxColors.MutedStarText
                                )
                            }
                        }
                        if (isRead) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = "Read",
                                tint = GalxColors.SuccessMint,
                                modifier = Modifier.size(18.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.AutoStories,
                                contentDescription = "Read chapter",
                                tint = MangaAccent,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MangaPosterCard(
    item: MediaItem,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .liquidTouch(shape = RoundedCornerShape(16.dp), accent = MangaViolet, pressScale = 0.96f, onClick = onClick),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        GlassCard(
            cornerRadius = 16.dp,
            strong = false,
            accent = MangaViolet,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(2f / 3f)
        ) {
            AsyncImage(
                model = buildMangaImageRequest(LocalContext.current, item.posterUrl),
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            if (item.quality.isNotBlank() && item.quality != "HD") {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                ) {
                    PixelBadge(text = item.quality, accent = MangaAccent)
                }
            }
        }
        Text(
            text = item.title,
            fontFamily = BodyFontFamily,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = GalxColors.StarlightText,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            lineHeight = 15.sp,
            modifier = Modifier.padding(horizontal = 2.dp)
        )
    }
}

@Composable
private fun MangaGlassActionTile(
    label: String,
    icon: ImageVector,
    accent: Color,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassCard(
        cornerRadius = 16.dp,
        strong = true,
        accent = accent,
        onClick = if (enabled) onClick else null,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            accent.copy(alpha = if (enabled) 0.16f else 0.06f),
                            Color.Transparent
                        )
                    )
                )
                .padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = if (enabled) accent else GalxColors.MutedStarText,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                fontFamily = BodyFontFamily,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (enabled) accent else GalxColors.MutedStarText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun MangaLiquidPillButton(
    label: String,
    icon: ImageVector,
    accent: Color,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier = modifier
            .then(
                if (enabled) {
                    Modifier.liquidTouch(shape = shape, accent = accent, pressScale = 0.95f, onClick = onClick)
                } else {
                    Modifier.clip(shape)
                }
            )
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        accent.copy(alpha = if (enabled) 0.28f else 0.10f),
                        MangaVioletDeep.copy(alpha = if (enabled) 0.20f else 0.08f)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = if (enabled) 0.42f else 0.14f),
                        accent.copy(alpha = if (enabled) 0.48f else 0.18f),
                        Color.White.copy(alpha = 0.08f)
                    )
                ),
                shape = shape
            )
            .drawWithContent {
                drawContent()
                val cr = 14.dp.toPx()
                val sheenH = (size.height * 0.42f).coerceAtMost(14.dp.toPx())
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.White.copy(alpha = 0.16f), Color.Transparent),
                        startY = 0f,
                        endY = sheenH
                    ),
                    size = Size(size.width, sheenH),
                    cornerRadius = CornerRadius(cr, cr)
                )
            }
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = GalxColors.StarlightText, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(7.dp))
            Text(
                text = label,
                fontFamily = BodyFontFamily,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = GalxColors.StarlightText,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun MangaEmptyCard(
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    GlassCard(
        cornerRadius = 24.dp,
        strong = true,
        accent = MangaViolet,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 12.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MangaVioletDeep.copy(alpha = 0.12f),
                            Color.Transparent
                        )
                    )
                )
                .padding(horizontal = 24.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                MangaViolet.copy(alpha = 0.28f),
                                MangaVioletDeep.copy(alpha = 0.08f)
                            )
                        )
                    )
                    .border(
                        1.dp,
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.35f),
                                MangaAccent.copy(alpha = 0.25f)
                            )
                        ),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoStories,
                    contentDescription = null,
                    tint = MangaAccent,
                    modifier = Modifier.size(28.dp)
                )
            }
            Text(
                text = title,
                fontFamily = BodyFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = GalxColors.StarlightText,
                textAlign = TextAlign.Center
            )
            Text(
                text = subtitle,
                fontFamily = BodyFontFamily,
                fontSize = 12.5.sp,
                lineHeight = 18.sp,
                color = GalxColors.MutedStarText,
                textAlign = TextAlign.Center
            )
            if (actionLabel != null && onAction != null) {
                Spacer(Modifier.height(4.dp))
                MangaLiquidPillButton(
                    label = actionLabel,
                    icon = Icons.Rounded.Extension,
                    accent = MangaAccent,
                    enabled = true,
                    onClick = onAction
                )
            }
        }
    }
}
