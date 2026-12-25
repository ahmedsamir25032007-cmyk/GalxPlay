package com.samir.galxplay.ui.manga

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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
import com.samir.galxplay.ui.theme.BodyFontFamily
import com.samir.galxplay.ui.theme.GalxColors
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class MangaTab(val label: String, val icon: ImageVector) {
    BROWSE("Browse", Icons.Rounded.Explore),
    SEARCH("Search", Icons.Rounded.Search),
    LIBRARY("Library", Icons.Rounded.LibraryBooks),
    SOURCES("Sources", Icons.Rounded.Extension)
}

private enum class LibraryFilter { SAVED, HISTORY }

private val MangaAccent = Color(0xFFB388FF)
private val MangaAccentDeep = Color(0xFF7C3AED)
private val MangaRoseAccent = Color(0xFFFF6B9D)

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

    // Inner back navigation: Details -> Browse/Tab -> Exit Manga Verse
    BackHandler(enabled = true) {
        when {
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
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(GalxColors.SpaceSurface.copy(alpha = 0.92f))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = {
                            if (selectedManga != null) {
                                selectedManga = null
                                selectedDetails = null
                                detailsError = null
                            } else {
                                onClose()
                            }
                        },
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.08f))
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = GalxColors.StarlightText,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    Column {
                        Text(
                            text = if (selectedManga != null) "MANGA DETAILS" else "MANGA VERSE",
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            letterSpacing = 1.2.sp,
                            color = MangaAccent
                        )
                        Text(
                            text = if (selectedManga != null) {
                                selectedManga?.title.orEmpty()
                            } else {
                                activeProvider?.name ?: "Isolated Manga & Manhwa Hub"
                            },
                            fontFamily = BodyFontFamily,
                            fontSize = 11.sp,
                            color = GalxColors.MutedStarText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (selectedManga == null && activeTab == MangaTab.BROWSE && activeProvider != null) {
                    IconButton(
                        onClick = { homeReloadTick++ },
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.06f))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = "Refresh",
                            tint = MangaAccent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // Main content area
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
                            val updated = libraryStore.recordProgress(
                                entry = MangaHistoryEntry(
                                    key = MangaLibraryStore.mangaKey(pid, openItem.url),
                                    providerId = pid,
                                    mangaTitle = selectedDetails?.item?.title?.ifBlank { openItem.title } ?: openItem.title,
                                    mangaUrl = openItem.url,
                                    posterUrl = selectedDetails?.item?.posterUrl?.ifBlank { openItem.posterUrl } ?: openItem.posterUrl,
                                    chapterId = chapter.id,
                                    chapterTitle = chapter.title,
                                    chapterUrl = chapter.url,
                                    isNsfw = isNsfw
                                ),
                                chapterKey = MangaLibraryStore.chapterKey(pid, chapter.url)
                            )
                            onUpdateLibrary(updated)
                            onNotify("Reader (Phase M2) ready to connect: ${chapter.title}")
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

            // Dedicated 4-tab Manga Bottom Bar (hidden while viewing details)
            if (selectedManga == null) {
                Surface(
                    color = GalxColors.GlassFillStrong,
                    border = BorderStroke(1.dp, GalxColors.GlassBorderTop),
                    shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MangaTab.entries.forEach { tab ->
                            val selected = activeTab == tab
                            val tint = if (selected) MangaAccent else GalxColors.MutedStarText
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        if (selected) MangaAccentDeep.copy(alpha = 0.22f) else Color.Transparent
                                    )
                                    .clickable { activeTab = tab }
                                    .padding(vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = tab.label,
                                    tint = tint,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = tab.label,
                                    fontFamily = BodyFontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                    color = tint
                                )
                            }
                        }
                    }
                }
            }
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
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MangaAccent,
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
        MangaEmptyCard(
            title = "No Manga Sources Yet",
            subtitle = "Install a Manga or Manhwa provider from the Sources tab to start reading inside Manga Verse.",
            actionLabel = "Open Sources",
            onAction = onGoToSources
        )
        return
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Active manga provider switcher bar
        item(key = "manga_provider_chips") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                providers.forEach { provider ->
                    val selected = provider.id == activeProvider?.id
                    val accent = if (provider.effectiveNsfw) MangaRoseAccent else MangaAccent
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(if (selected) accent.copy(alpha = 0.22f) else GalxColors.GlassFill)
                            .border(
                                1.dp,
                                if (selected) accent else GalxColors.GlassBorderMid,
                                RoundedCornerShape(50)
                            )
                            .clickable { onSelectProvider(provider) }
                            .padding(horizontal = 14.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = if (provider.effectiveNsfw) "${provider.name} · 18+" else provider.name,
                            fontFamily = BodyFontFamily,
                            fontSize = 12.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (selected) accent else GalxColors.StarlightText
                        )
                    }
                }
            }
        }

        if (isLoading) {
            item(key = "manga_loading") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 48.dp),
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
                    subtitle = "Pull refresh or try another manga source.",
                    actionLabel = "Retry",
                    onAction = onRetry
                )
            }
        } else {
            items(sections, key = { it.title + "_" + it.categoryId }) { section ->
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = section.title,
                        fontFamily = BodyFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = GalxColors.StarlightText,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(section.items, key = { it.url + "_" + it.id }) { item ->
                            MangaPosterCard(
                                item = item,
                                modifier = Modifier.width(114.dp),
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
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Search manga, manhwa, webtoons...", fontSize = 13.sp, color = GalxColors.MutedStarText) },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = MangaAccent) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Clear", tint = GalxColors.MutedStarText)
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = GalxColors.GlassFill,
                unfocusedContainerColor = GalxColors.GlassFill,
                focusedBorderColor = MangaAccent,
                unfocusedBorderColor = GalxColors.GlassBorderTop,
                focusedTextColor = GalxColors.StarlightText,
                unfocusedTextColor = GalxColors.StarlightText
            )
        )

        when {
            !hasProviders -> MangaEmptyCard(
                title = "No Manga Sources Installed",
                subtitle = "Add a manga provider in Sources before searching.",
                actionLabel = "Open Sources",
                onAction = onGoToSources
            )
            query.trim().isEmpty() -> MangaEmptyCard(
                title = "Search Manga Verse",
                subtitle = "Type any title — results load automatically across your active manga sources."
            )
            isSearching -> Box(
                modifier = Modifier.fillMaxWidth().padding(vertical = 40.dp),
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
                contentPadding = PaddingValues(bottom = 20.dp)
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
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf(
                Triple(LibraryFilter.SAVED, "Saved (${visibleSaved.size})", Icons.Rounded.Bookmark),
                Triple(LibraryFilter.HISTORY, "History (${visibleHistory.size})", Icons.Rounded.History)
            ).forEach { (tab, label, icon) ->
                val selected = filter == tab
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (selected) MangaAccentDeep.copy(alpha = 0.25f) else GalxColors.GlassFill)
                        .border(1.dp, if (selected) MangaAccent else GalxColors.GlassBorderMid, RoundedCornerShape(14.dp))
                        .clickable { onFilterChange(tab) }
                        .padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(icon, contentDescription = null, tint = if (selected) MangaAccent else GalxColors.MutedStarText, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = label,
                        fontFamily = BodyFontFamily,
                        fontSize = 12.5.sp,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (selected) MangaAccent else GalxColors.StarlightText
                    )
                }
            }
        }

        if (filter == LibraryFilter.SAVED) {
            if (visibleSaved.isEmpty()) {
                MangaEmptyCard(
                    title = "Your Manga Shelf is Empty",
                    subtitle = "Tap Save on any manga or manhwa to bookmark it here."
                )
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 20.dp)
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
                MangaEmptyCard(
                    title = "No Reading History",
                    subtitle = "Chapters you read will appear here for 1-tap resume."
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 20.dp)
                ) {
                    items(visibleHistory, key = { it.key }) { entry ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(GalxColors.GlassFill)
                                .border(1.dp, GalxColors.GlassBorderMid, RoundedCornerShape(16.dp))
                                .clickable { onOpenHistory(entry) }
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            AsyncImage(
                                model = ImageRequest.Builder(LocalContext.current)
                                    .data(entry.posterUrl)
                                    .crossfade(true)
                                    .build(),
                                contentDescription = entry.mangaTitle,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .width(48.dp)
                                    .height(68.dp)
                                    .clip(RoundedCornerShape(10.dp))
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
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Action toolbar
        item(key = "manga_sources_toolbar") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SmallActionPill(
                    label = "Sync",
                    icon = Icons.Rounded.Refresh,
                    accent = MangaAccent,
                    enabled = !isBusy,
                    onClick = onSyncRepos,
                    modifier = Modifier.weight(1f)
                )
                SmallActionPill(
                    label = "Add URL",
                    icon = Icons.Rounded.Add,
                    accent = GalxColors.NebulaCyan,
                    enabled = !isBusy,
                    onClick = onOpenInstallUrl,
                    modifier = Modifier.weight(1f)
                )
                SmallActionPill(
                    label = if (isAdultUnlocked) "18+ Open" else "18+ Vault",
                    icon = if (isAdultUnlocked) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                    accent = MangaRoseAccent,
                    enabled = true,
                    onClick = onToggleAdultLock,
                    modifier = Modifier.weight(1f)
                )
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
            Text(
                text = "Installed Manga Sources (${visibleInstalled.size})",
                fontFamily = BodyFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                color = GalxColors.MutedStarText
            )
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
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(GalxColors.GlassFill)
                        .border(
                            1.dp,
                            if (isActive) MangaAccent else GalxColors.GlassBorderMid,
                            RoundedCornerShape(16.dp)
                        )
                        .clickable { onSelectActive(p) }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = if (p.effectiveNsfw) "${p.name} · 18+" else p.name,
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = if (p.effectiveNsfw) MangaRoseAccent else GalxColors.StarlightText
                        )
                        Text(
                            text = "v${p.version} · ${p.effectiveBaseUrl}",
                            fontFamily = BodyFontFamily,
                            fontSize = 11.sp,
                            color = GalxColors.MutedStarText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        TextButton(enabled = !isBusy, onClick = { onTestProvider(p) }) {
                            Text("Test", color = MangaAccent, fontSize = 12.sp)
                        }
                        IconButton(enabled = !isBusy, onClick = { onRemoveProvider(p) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove", tint = GalxColors.MutedStarText, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }

        if (availableManga.isNotEmpty()) {
            item(key = "hdr_available") {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Available in Repos (${availableManga.size})",
                    fontFamily = BodyFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = GalxColors.MutedStarText
                )
            }
            items(availableManga, key = { "${it.first}|${it.second.id}" }) { (repoUrl, entry) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(GalxColors.GlassFill)
                        .border(1.dp, GalxColors.GlassBorderMid, RoundedCornerShape(16.dp))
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
                    SmallActionPill(
                        label = "Install",
                        icon = Icons.Rounded.Download,
                        accent = MangaAccent,
                        enabled = !isBusy,
                        onClick = { onInstallCatalogEntry(repoUrl, entry) }
                    )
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
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "manga_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(manga.posterUrl)
                        .crossfade(true)
                        .build(),
                    contentDescription = manga.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .width(106.dp)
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
                    SmallActionPill(
                        label = if (isSaved) "Saved" else "Save to Library",
                        icon = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        accent = MangaAccent,
                        enabled = true,
                        onClick = onToggleSave
                    )
                }
            }
        }

        if (manga.synopsis.isNotBlank()) {
            item(key = "manga_synopsis") {
                Text(
                    text = manga.synopsis,
                    fontFamily = BodyFontFamily,
                    fontSize = 12.5.sp,
                    lineHeight = 18.sp,
                    color = GalxColors.MutedStarText
                )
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
                    fontSize = 14.5.sp,
                    color = GalxColors.StarlightText
                )
                TextButton(onClick = onToggleSort) {
                    Icon(Icons.Rounded.SwapVert, contentDescription = null, tint = MangaAccent, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (sortDesc) "Newest" else "Oldest", color = MangaAccent, fontSize = 12.sp)
                }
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
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(GalxColors.GlassFill.copy(alpha = if (isRead) 0.55f else 0.92f))
                        .border(1.dp, GalxColors.GlassBorderMid, RoundedCornerShape(14.dp))
                        .clickable { onChapterClick(chapter) }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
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

@Composable
private fun MangaPosterCard(
    item: MediaItem,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(2f / 3f)
                .clip(RoundedCornerShape(14.dp))
                .background(GalxColors.SpaceSurface)
                .border(1.dp, GalxColors.GlassBorderMid, RoundedCornerShape(14.dp))
        ) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(item.posterUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            if (item.quality.isNotBlank() && item.quality != "HD") {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(GalxColors.BadgeBacking)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = item.quality,
                        fontFamily = BodyFontFamily,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MangaAccent
                    )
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
            lineHeight = 15.sp
        )
    }
}

@Composable
private fun SmallActionPill(
    label: String,
    icon: ImageVector,
    accent: Color,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(accent.copy(alpha = if (enabled) 0.16f else 0.08f))
            .border(1.dp, accent.copy(alpha = if (enabled) 0.55f else 0.25f), RoundedCornerShape(12.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(15.dp))
        Spacer(Modifier.width(5.dp))
        Text(
            text = label,
            fontFamily = BodyFontFamily,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = accent,
            maxLines = 1
        )
    }
}

@Composable
private fun MangaEmptyCard(
    title: String,
    subtitle: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(GalxColors.GlassFill)
            .border(1.dp, GalxColors.GlassBorderTop, RoundedCornerShape(20.dp))
            .padding(22.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.AutoStories,
                contentDescription = null,
                tint = MangaAccent,
                modifier = Modifier.size(30.dp)
            )
            Text(
                text = title,
                fontFamily = BodyFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = GalxColors.StarlightText
            )
            Text(
                text = subtitle,
                fontFamily = BodyFontFamily,
                fontSize = 12.5.sp,
                color = GalxColors.MutedStarText
            )
            if (actionLabel != null && onAction != null) {
                Spacer(Modifier.height(4.dp))
                SmallActionPill(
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
