package com.samir.galxplay.ui.manga

import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.ui.graphics.TransformOrigin

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.HorizontalDivider
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LibraryBooks
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Source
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
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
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
import androidx.compose.ui.unit.Dp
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
import java.net.URI
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.abs
import kotlin.math.roundToInt

private enum class MangaTab(val label: String, val icon: ImageVector) {
    BROWSE("Browse", Icons.Rounded.Explore),
    SEARCH("Search", Icons.Rounded.Search),
    LIBRARY("Library", Icons.Rounded.LibraryBooks),
    SOURCES("Sources", Icons.Rounded.Extension)
}

private enum class LibraryFilter { SAVED, HISTORY }
private enum class SourcesFilter { ALL, INSTALLED, AVAILABLE }

private val MangaAccent = Color(0xFFC4B5FD)
private val MangaViolet = Color(0xFFA78BFA)
private val MangaVioletDeep = Color(0xFF7C3AED)
private val MangaRoseAccent = Color(0xFFFF6B9D)
private val CoralDanger = Color(0xFFFF5E7E)
private val FloatingDockClearance = 112.dp

private val mangaPosterRatioCache = ConcurrentHashMap<String, Float>()

private data class ActiveReaderSession(
    val mangaKey: String,
    val providerId: String,
    val mangaTitle: String,
    val mangaUrl: String,
    val posterUrl: String,
    val isNsfw: Boolean,
    val chapters: List<Episode>,
    val chapterIndex: Int,
    val initialPageIndex: Int,
    val resolvedMode: String
)

private data class ActiveMangaCategory(
    val providerId: String,
    val providerName: String,
    val categoryId: String,
    val title: String,
    val initialItems: List<MediaItem> = emptyList(),
    val isMultiDirectory: Boolean = false
)

internal fun snapMangaGridAspectRatio(naturalRatio: Float): Float = when {
    naturalRatio >= 1.15f -> 1.28f
    naturalRatio >= 0.92f -> 0.96f
    else -> 0.68f
}

internal fun needsAmbientMangaFrame(naturalRatio: Float): Boolean = naturalRatio >= 0.88f

internal fun isMangaEntryNsfw(
    entryIsNsfw: Boolean,
    providerId: String,
    nsfwProviderIds: Set<String> = emptySet()
): Boolean {
    if (entryIsNsfw) return true
    val pid = providerId.trim().lowercase()
    if (pid.isEmpty()) return false
    if (pid in nsfwProviderIds) return true
    return pid.contains("hentai") || pid.contains("manhwa18") || pid.contains("nhentai") || pid.contains("ehentai")
}

internal fun filterMangaContinueReading(
    history: List<MangaHistoryEntry>,
    isAdultUnlocked: Boolean,
    activeProviderIsNsfw: Boolean,
    saveAdultHistory: Boolean = true,
    nsfwProviderIds: Set<String> = emptySet()
): List<MangaHistoryEntry> {
    val filtered = when {
        !isAdultUnlocked -> history.filter { !isMangaEntryNsfw(it.isNsfw, it.providerId, nsfwProviderIds) }
        activeProviderIsNsfw -> if (saveAdultHistory) {
            history.filter { isMangaEntryNsfw(it.isNsfw, it.providerId, nsfwProviderIds) }
        } else {
            emptyList()
        }
        else -> history.filter { !isMangaEntryNsfw(it.isNsfw, it.providerId, nsfwProviderIds) }
    }
    return filtered.take(12)
}

internal fun resolveMangaDetailTags(
    providerGenres: List<String>,
    aniListGenres: List<String>,
    qualityTag: String,
    title: String,
    synopsis: String,
    chapterCount: Int,
    isNsfw: Boolean
): List<String> {
    val seen = linkedSetOf<String>()
    val out = mutableListOf<String>()
    fun addTag(raw: String) {
        val clean = raw.trim()
        if (clean.length !in 2..28) return
        val key = clean.lowercase()
        if (seen.add(key)) out.add(clean)
    }
    providerGenres.forEach { addTag(it) }
    aniListGenres.forEach { addTag(it) }

    if (out.size < 2) {
        val qClean = qualityTag.trim()
        if (qClean.isNotBlank() && !qClean.equals("HD", ignoreCase = true)) {
            addTag(qClean.lowercase().split(" ").joinToString(" ") { w ->
                w.replaceFirstChar { it.uppercase() }
            })
        } else {
            addTag("Manga")
        }
        val combined = "$title $synopsis".lowercase()
        if (combined.contains("doujinshi")) addTag("Doujinshi")
        if (combined.contains("manhwa")) addTag("Manhwa")
        if (combined.contains("manhua")) addTag("Manhua")
        if (combined.contains("webtoon")) addTag("Webtoon")
        if (combined.contains("artist cg")) addTag("Artist CG")
        if (combined.contains("full color") || combined.contains("colored")) addTag("Full Color")
        if (combined.contains("uncensored")) addTag("Uncensored")
        if (combined.contains("japanese")) addTag("Japanese")
        if (combined.contains("english")) addTag("English")
        if (combined.contains("korean")) addTag("Korean")
        if (combined.contains("chinese")) addTag("Chinese")
        if (chapterCount == 1 && (combined.contains("page") || combined.contains("gallery"))) {
            addTag("One-Shot")
        }
        if (isNsfw) addTag("18+ Vault")
    }
    return out.take(10)
}

internal fun resolveMangaPosterReferer(url: String): String? {
    val lower = url.lowercase()
    return when {
        "readdetectiveconan" in lower || "mangapill" in lower -> "https://mangapill.com/"
        "hentaifox" in lower -> "https://hentaifox.com/"
        "manhwa18" in lower -> "https://manhwa18.cc/"
        "weebcentral" in lower || "compsci88" in lower -> "https://weebcentral.com/"
        "mangakatana" in lower -> "https://mangakatana.com/"
        else -> null
    }
}

private fun buildMangaImageRequest(context: android.content.Context, url: String): ImageRequest {
    val referer = resolveMangaPosterReferer(url)
    return ImageRequest.Builder(context)
        .data(url)
        .crossfade(true)
        .allowRgb565(false)
        .addHeader("User-Agent", "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36")
        .apply { if (referer != null) addHeader("Referer", referer) }
        .build()
}

private fun resolveInitialReaderMode(
    libraryState: MangaLibraryState,
    mangaKey: String,
    providerId: String,
    qualityTag: String
): String {
    libraryState.perMangaModes[mangaKey]?.let { saved ->
        if (saved.isNotBlank()) return saved
    }
    if (!libraryState.autoDetectMode) {
        return libraryState.readerMode.ifBlank { "webtoon" }
    }
    val q = qualityTag.trim().uppercase()
    val pid = providerId.trim().lowercase()
    return when {
        pid == "manhwa18" || q == "MANHWA" || q == "MANHUA" || q == "WEBTOON" -> "webtoon"
        q == "MANGA" || q == "ONE-SHOT" || pid == "hentaifox" -> "paged_rtl"
        else -> libraryState.readerMode.ifBlank { "webtoon" }
    }
}

private fun extractMangaHostLabel(rawUrl: String): String {
    return try {
        URI(rawUrl.trim()).host?.removePrefix("www.") ?: rawUrl.take(24)
    } catch (_: Exception) {
        rawUrl.removePrefix("https://").removePrefix("http://").substringBefore("/").take(24)
    }
}

private fun formatMangaDurationMs(ms: Long): String {
    if (ms <= 0L) return "0 ms"
    return if (ms < 1000L) "$ms ms" else String.format(Locale.US, "%.1fs", ms / 1000.0)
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

    val isAdultUnlocked = libraryState.adultVaultUnlocked

    var showAdultGateDialog by remember { mutableStateOf(false) }
    var showInstallUrlDialog by remember { mutableStateOf(false) }
    var installUrlInput by remember { mutableStateOf("") }
    var isSourcesBusy by remember { mutableStateOf(false) }
    var testingProviderId by remember { mutableStateOf<String?>(null) }
    var settingsTarget by remember { mutableStateOf<StoredProviderMeta?>(null) }
    var settingsDomainInput by remember { mutableStateOf("") }

    val visibleProviders = remember(mangaProviders, isAdultUnlocked) {
        val base = if (isAdultUnlocked) mangaProviders else mangaProviders.filter { !it.effectiveNsfw }
        base.sortedWith(compareBy<StoredProviderMeta> { it.effectiveNsfw }.thenBy { it.name.lowercase() })
    }

    val nsfwProviderIds = remember(mangaProviders) {
        mangaProviders.filter { it.effectiveNsfw }.map { it.id.trim().lowercase() }.toSet()
    }

    val activeProvider = remember(visibleProviders, libraryState.activeProviderId) {
        visibleProviders.firstOrNull { it.id == libraryState.activeProviderId }
            ?: visibleProviders.firstOrNull()
    }

    var homeSections by remember { mutableStateOf<List<HomeSection>>(emptyList()) }
    var isHomeLoading by remember { mutableStateOf(false) }
    val mangaHomeCache = remember { mutableMapOf<String, Pair<Long, List<com.samir.galxplay.domain.model.HomeSection>>>() }
    val mangaCacheTtlMs = 5L * 60L * 1000L
    var homeError by remember { mutableStateOf<String?>(null) }
    var homeReloadTick by remember { mutableIntStateOf(0) }

    var activeCategory by remember { mutableStateOf<ActiveMangaCategory?>(null) }
    var categoryItems by remember { mutableStateOf<List<MediaItem>>(emptyList()) }
    var categoryPage by remember { mutableIntStateOf(1) }
    var isCategoryLoading by remember { mutableStateOf(false) }
    var isCategoryLoadingMore by remember { mutableStateOf(false) }
    var categoryHasMore by remember { mutableStateOf(true) }
    var categoryError by remember { mutableStateOf<String?>(null) }
    var categoryReloadTick by remember { mutableIntStateOf(0) }

    var searchQuery by remember { mutableStateOf("") }
    var selectedSearchProviderId by remember { mutableStateOf<String?>(null) }
    val effectiveSearchProviderId = remember(selectedSearchProviderId, visibleProviders) {
        selectedSearchProviderId?.takeIf { id -> visibleProviders.any { it.id == id } }
    }
    var showTopProviderMenu by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val mangaSearchPrefs = remember(context) {
        context.getSharedPreferences("galxplay_manga_prefs", android.content.Context.MODE_PRIVATE)
    }
    var mangaSearchHistory by remember {
        mutableStateOf(
            mangaSearchPrefs.getString("manga_search_history", "")
                .orEmpty()
                .split("\n")
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .distinct()
                .take(10)
        )
    }
    fun saveMangaSearchTerm(term: String) {
        val clean = term.trim()
        if (clean.length < 2) return
        val updated = (listOf(clean) + mangaSearchHistory.filterNot { it.equals(clean, ignoreCase = true) }).take(10)
        mangaSearchHistory = updated
        mangaSearchPrefs.edit().putString("manga_search_history", updated.joinToString("\n")).apply()
    }
    fun removeMangaSearchTerm(term: String) {
        val updated = mangaSearchHistory.filterNot { it.equals(term, ignoreCase = true) }
        mangaSearchHistory = updated
        mangaSearchPrefs.edit().putString("manga_search_history", updated.joinToString("\n")).apply()
    }
    fun clearMangaSearchHistory() {
        mangaSearchHistory = emptyList()
        mangaSearchPrefs.edit().remove("manga_search_history").apply()
    }
    var searchResults by remember { mutableStateOf<List<MediaItem>>(emptyList()) }
    var isSearching by remember { mutableStateOf(false) }
    var searchError by remember { mutableStateOf<String?>(null) }

    var libraryFilter by remember { mutableStateOf(LibraryFilter.SAVED) }
    var sourcesFilter by remember { mutableStateOf(SourcesFilter.ALL) }

    var selectedManga by remember { mutableStateOf<MediaItem?>(null) }
    var selectedDetails by remember { mutableStateOf<MediaDetails?>(null) }
    var isDetailsLoading by remember { mutableStateOf(false) }
    var detailsError by remember { mutableStateOf<String?>(null) }
    var sortChaptersDesc by remember { mutableStateOf(true) }
    var activeReaderSession by remember { mutableStateOf<ActiveReaderSession?>(null) }

    BackHandler(enabled = true) {
        when {
            activeReaderSession != null -> activeReaderSession = null
            showTopProviderMenu -> showTopProviderMenu = false
            selectedManga != null -> {
                selectedManga = null
                selectedDetails = null
                detailsError = null
            }
            activeCategory != null -> activeCategory = null
            activeTab != MangaTab.BROWSE -> activeTab = MangaTab.BROWSE
            else -> onClose()
        }
    }

    LaunchedEffect(activeProvider?.id, homeReloadTick) {
        val provider = activeProvider
        if (provider == null) {
            homeSections = emptyList()
            homeError = null
            isHomeLoading = false
            return@LaunchedEffect
        }
        val cached = mangaHomeCache[provider.id]
        if (cached != null &&
            (System.currentTimeMillis() - cached.first) < mangaCacheTtlMs &&
            cached.second.isNotEmpty()
        ) {
            homeSections = cached.second
            homeError = null
            isHomeLoading = false
            return@LaunchedEffect
        }
        homeSections = emptyList()
        isHomeLoading = true
        homeError = null
        try {
            val sections = repository.loadHome(provider.id, page = 1)
            val tagged = sections.map { sec ->
                sec.copy(items = sec.items.map { item -> item.copy(providerId = provider.id) })
            }
            if (activeProvider?.id == provider.id) {
                homeSections = tagged
                if (tagged.isNotEmpty()) {
                    mangaHomeCache[provider.id] = System.currentTimeMillis() to tagged
                }
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            if (activeProvider?.id == provider.id) {
                homeSections = emptyList()
                homeError = e.message ?: "Failed to load manga catalog"
            }
        } finally {
            if (activeProvider?.id == provider.id) {
                isHomeLoading = false
            }
        }
    }

    LaunchedEffect(activeCategory, categoryReloadTick) {
        val cat = activeCategory ?: return@LaunchedEffect
        categoryError = null
        categoryPage = 1
        categoryHasMore = !cat.isMultiDirectory
        if (cat.isMultiDirectory && cat.initialItems.isNotEmpty()) {
            categoryItems = cat.initialItems
            isCategoryLoading = false
            return@LaunchedEffect
        }
        isCategoryLoading = true
        categoryItems = cat.initialItems
        try {
            val loaded = repository.loadCategory(cat.providerId, cat.categoryId, page = 1)
                ?.map { it.copy(providerId = cat.providerId) }
            if (loaded != null && loaded.isNotEmpty()) {
                categoryItems = loaded.distinctBy { "${it.providerId}|${it.url}" }
                categoryHasMore = !cat.isMultiDirectory
            } else if (cat.initialItems.isNotEmpty()) {
                categoryItems = cat.initialItems.distinctBy { "${it.providerId}|${it.url}" }
                categoryHasMore = false
            } else {
                categoryItems = emptyList()
                categoryHasMore = false
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            if (cat.initialItems.isEmpty()) {
                categoryError = e.message ?: "Failed to load category"
            }
            categoryHasMore = false
        } finally {
            isCategoryLoading = false
        }
    }

    fun loadNextCategoryPage() {
        val cat = activeCategory ?: return
        if (cat.isMultiDirectory || isCategoryLoading || isCategoryLoadingMore || !categoryHasMore) return
        val nextPage = categoryPage + 1
        scope.launch {
            isCategoryLoadingMore = true
            try {
                val loaded = repository.loadCategory(cat.providerId, cat.categoryId, page = nextPage)
                    ?.map { it.copy(providerId = cat.providerId) }
                    .orEmpty()
                val existingKeys = categoryItems.map { "${it.providerId}|${it.url}" }.toHashSet()
                val fresh = loaded.filter { existingKeys.add("${it.providerId}|${it.url}") }
                if (fresh.isEmpty()) {
                    categoryHasMore = false
                } else {
                    categoryItems = categoryItems + fresh
                    categoryPage = nextPage
                }
            } catch (_: Exception) {
                categoryHasMore = false
            } finally {
                isCategoryLoadingMore = false
            }
        }
    }

    LaunchedEffect(searchQuery, visibleProviders, effectiveSearchProviderId) {
        val q = searchQuery.trim()
        val targets = if (effectiveSearchProviderId != null) {
            visibleProviders.filter { it.id == effectiveSearchProviderId }
        } else {
            visibleProviders
        }
        if (q.isEmpty() || targets.isEmpty()) {
            searchResults = emptyList()
            searchError = null
            isSearching = false
            return@LaunchedEffect
        }
        delay(380L)
        isSearching = true
        searchError = null
        try {
            val found = coroutineScope {
                targets.map { provider ->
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
            val deduped = found.distinctBy { "${it.providerId}|${it.url}" }
            val qLower = q.lowercase()
            searchResults = if (effectiveSearchProviderId == null) {
                deduped.sortedWith(
                    compareByDescending<MediaItem> { it.title.lowercase() == qLower }
                        .thenByDescending { it.title.lowercase().startsWith(qLower) }
                        .thenByDescending { it.title.lowercase().contains(qLower) }
                )
            } else {
                deduped
            }
        } catch (e: Exception) {
            searchError = e.message ?: "Search failed"
        } finally {
            isSearching = false
        }
    }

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
            val resolvedQuality = details.item.quality.takeIf { it.isNotBlank() && it != "HD" } ?: target.quality
            selectedDetails = details.copy(item = details.item.copy(providerId = pid, quality = resolvedQuality))
        } catch (e: Exception) {
            detailsError = e.message ?: "Failed to load chapters"
        } finally {
            isDetailsLoading = false
        }
    }

    fun launchReader(openItem: MediaItem, chapter: Episode, startPageOverride: Int? = null) {
        val pid = openItem.providerId
        val isNsfw = isMangaEntryNsfw(false, pid, nsfwProviderIds)
        val allChapters = selectedDetails?.episodes.orEmpty()
        val chIdx = allChapters.indexOfFirst { it.url == chapter.url }.coerceAtLeast(0)
        val mKey = MangaLibraryStore.mangaKey(pid, openItem.url)
        val prevHistory = libraryState.history.firstOrNull { it.key == mKey && it.chapterUrl == chapter.url }
        val startPage = startPageOverride ?: prevHistory?.pageIndex ?: 0
        val qualityTag = selectedDetails?.item?.quality?.takeIf { it.isNotBlank() && it != "HD" } ?: openItem.quality
        val resolvedMode = resolveInitialReaderMode(libraryState, mKey, pid, qualityTag)

        activeReaderSession = ActiveReaderSession(
            mangaKey = mKey,
            providerId = pid,
            mangaTitle = selectedDetails?.item?.title?.ifBlank { openItem.title } ?: openItem.title,
            mangaUrl = openItem.url,
            posterUrl = selectedDetails?.item?.posterUrl?.ifBlank { openItem.posterUrl } ?: openItem.posterUrl,
            isNsfw = isNsfw,
            chapters = if (allChapters.isNotEmpty()) allChapters else listOf(chapter),
            chapterIndex = chIdx,
            initialPageIndex = startPage,
            resolvedMode = resolvedMode
        )
    }

    fun openSectionGrid(section: HomeSection) {
        val provider = activeProvider ?: return
        val catId = section.categoryId.ifBlank { section.title.lowercase().replace(" ", "_") }
        activeCategory = ActiveMangaCategory(
            providerId = provider.id,
            providerName = provider.name,
            categoryId = catId,
            title = section.title,
            initialItems = section.items,
            isMultiDirectory = catId.equals("multi_category", ignoreCase = true)
        )
    }

    fun openGenreFromCard(genreCard: MediaItem) {
        val providerId = genreCard.providerId.ifBlank { activeProvider?.id.orEmpty() }
        if (providerId.isBlank()) return
        val providerName = mangaProviders.firstOrNull { it.id == providerId }?.name ?: activeProvider?.name.orEmpty()
        activeCategory = ActiveMangaCategory(
            providerId = providerId,
            providerName = providerName,
            categoryId = genreCard.id,
            title = genreCard.title,
            initialItems = emptyList(),
            isMultiDirectory = false
        )
    }

    val activeProviderIsNsfw = activeProvider?.effectiveNsfw == true
    val visibleContinueReading = remember(
        libraryState.history,
        isAdultUnlocked,
        activeProviderIsNsfw,
        libraryState.saveAdultHistory,
        nsfwProviderIds
    ) {
        filterMangaContinueReading(
            history = libraryState.history,
            isAdultUnlocked = isAdultUnlocked,
            activeProviderIsNsfw = activeProviderIsNsfw,
            saveAdultHistory = libraryState.saveAdultHistory,
            nsfwProviderIds = nsfwProviderIds
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(GalxColors.DeepSpace)
    ) {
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
            val currentCat = activeCategory
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    GlassCard(
                        cornerRadius = 50.dp,
                        strong = true,
                        accent = MangaViolet,
                        onClick = {
                            when {
                                selectedManga != null -> {
                                    selectedManga = null
                                    selectedDetails = null
                                    detailsError = null
                                }
                                activeCategory != null -> activeCategory = null
                                else -> onClose()
                            }
                        },
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = GalxColors.StarlightText,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Column(
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = when {
                                selectedManga != null -> "MANGA DETAILS"
                                currentCat != null -> currentCat.title.uppercase()
                                else -> "MANGA VERSE"
                            },
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.5.sp,
                            letterSpacing = 0.7.sp,
                            color = MangaAccent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (selectedManga == null && currentCat == null && isAdultUnlocked) {
                                Surface(
                                    shape = RoundedCornerShape(5.dp),
                                    color = MangaRoseAccent.copy(alpha = 0.16f),
                                    border = BorderStroke(1.dp, MangaRoseAccent.copy(alpha = 0.55f))
                                ) {
                                    Text(
                                        text = "18+",
                                        fontFamily = BodyFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 9.sp,
                                        color = MangaRoseAccent,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                    )
                                }
                            }
                            Text(
                                text = when {
                                    selectedManga != null -> selectedManga?.title.orEmpty()
                                    currentCat != null -> "${currentCat.providerName} · ${categoryItems.size} items"
                                    activeProvider != null -> extractMangaHostLabel(activeProvider.effectiveBaseUrl).ifBlank { activeProvider.name }
                                    else -> "Dedicated Manga & Manhwa Hub"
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

                if (selectedManga == null && currentCat != null) {
                    GlassCard(
                        cornerRadius = 50.dp,
                        strong = true,
                        accent = MangaViolet,
                        onClick = { categoryReloadTick++ },
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Refresh Category",
                                tint = MangaAccent,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                } else if (selectedManga == null && currentCat == null && activeTab == MangaTab.BROWSE && activeProvider != null) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GlassCard(
                            cornerRadius = 50.dp,
                            strong = true,
                            accent = MangaViolet,
                            onClick = {
                                mangaHomeCache.remove(activeProvider.id)
                                homeReloadTick++
                            },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = "Refresh",
                                    tint = MangaAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        val pillAccent = if (activeProvider.effectiveNsfw) MangaRoseAccent else MangaViolet
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = Color(0xFF101628),
                            border = BorderStroke(1.dp, pillAccent.copy(alpha = 0.52f)),
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .clickable { showTopProviderMenu = !showTopProviderMenu }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.5.dp)
                                        .clip(CircleShape)
                                        .background(pillAccent)
                                )
                                Text(
                                    text = activeProvider.name.uppercase(),
                                    fontFamily = BodyFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.5.sp,
                                    color = GalxColors.StarlightText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.widthIn(max = 88.dp)
                                )
                                Icon(
                                    imageVector = Icons.Rounded.KeyboardArrowDown,
                                    contentDescription = "Switch Source",
                                    tint = GalxColors.MutedStarText,
                                    modifier = Modifier
                                        .size(15.dp)
                                        .graphicsLayer { rotationZ = if (showTopProviderMenu) 180f else 0f }
                                )
                            }
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                val openItem = selectedManga
                val openCategory = activeCategory
                when {
                    openItem != null -> {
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
                                val isNsfw = isMangaEntryNsfw(false, pid, nsfwProviderIds)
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
                            repository = repository,
                            providerName = mangaProviders.firstOrNull { it.id == openItem.providerId }?.name
                                ?: activeProvider?.name.orEmpty(),
                            isProviderNsfw = mangaProviders.firstOrNull { it.id == openItem.providerId }?.effectiveNsfw == true,
                            onOpenManga = { nextItem -> selectedManga = nextItem },
                            onChapterClick = { chapter -> launchReader(openItem, chapter) }
                        )
                    }

                    openCategory != null -> {
                        MangaCategoryGridContent(
                            category = openCategory,
                            items = categoryItems,
                            isLoading = isCategoryLoading,
                            isLoadingMore = isCategoryLoadingMore,
                            hasMore = categoryHasMore,
                            error = categoryError,
                            onLoadMore = { loadNextCategoryPage() },
                            onOpenManga = { item ->
                                if (openCategory.isMultiDirectory || item.url.contains("/galx-category/")) {
                                    openGenreFromCard(item)
                                } else {
                                    selectedManga = item
                                }
                            }
                        )
                    }

                    else -> when (activeTab) {
                        MangaTab.BROWSE -> MangaBrowseTab(
                            providers = visibleProviders,
                            activeProvider = activeProvider,
                            continueReading = visibleContinueReading,
                            sections = homeSections,
                            isLoading = isHomeLoading,
                            error = homeError,
                            onSelectProvider = { p ->
                                onUpdateLibrary(libraryStore.setActiveProviderId(p.id))
                            },
                            onRetry = {
                                activeProvider?.id?.let { mangaHomeCache.remove(it) }
                                homeReloadTick++
                            },
                            onGoToSources = { activeTab = MangaTab.SOURCES },
                            onOpenSection = { section -> openSectionGrid(section) },
                            onOpenGenre = { genreCard -> openGenreFromCard(genreCard) },
                            onOpenManga = { selectedManga = it },
                            onResumeHistory = { entry ->
                                selectedManga = MediaItem(
                                    id = entry.key,
                                    title = entry.mangaTitle,
                                    url = entry.mangaUrl,
                                    posterUrl = entry.posterUrl,
                                    providerId = entry.providerId
                                )
                            }
                        )

                        MangaTab.SEARCH -> MangaSearchTab(
                            query = searchQuery,
                            onQueryChange = { searchQuery = it },
                            providers = visibleProviders,
                            selectedProviderId = effectiveSearchProviderId,
                            onSelectProviderId = { selectedSearchProviderId = it },
                            results = searchResults,
                            isSearching = isSearching,
                            error = searchError,
                            hasProviders = visibleProviders.isNotEmpty(),
                            recentSearches = mangaSearchHistory,
                            onSelectRecent = { term ->
                                searchQuery = term
                                saveMangaSearchTerm(term)
                            },
                            onRemoveRecent = { term -> removeMangaSearchTerm(term) },
                            onClearRecent = { clearMangaSearchHistory() },
                            onGoToSources = { activeTab = MangaTab.SOURCES },
                            onOpenManga = { clicked ->
                                saveMangaSearchTerm(searchQuery)
                                selectedManga = clicked
                            }
                        )

                        MangaTab.LIBRARY -> MangaLibraryTab(
                            libraryState = libraryState,
                            isAdultUnlocked = isAdultUnlocked,
                            nsfwProviderIds = nsfwProviderIds,
                            onToggleSaveAdultHistory = { enabled ->
                                onUpdateLibrary(libraryStore.setSaveAdultHistory(enabled))
                                onNotify(if (enabled) "18+ Manga History saving enabled" else "18+ Manga History saving paused")
                            },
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
                            saveAdultHistory = libraryState.saveAdultHistory,
                            onToggleSaveAdultHistory = { enabled ->
                                onUpdateLibrary(libraryStore.setSaveAdultHistory(enabled))
                                onNotify(if (enabled) "18+ Manga History saving enabled" else "18+ Manga History saving paused")
                            },
                            filter = sourcesFilter,
                            onFilterChange = { sourcesFilter = it },
                            isBusy = isSourcesBusy,
                            testingProviderId = testingProviderId,
                            onToggleAdultLock = {
                                if (isAdultUnlocked) {
                                    onUpdateLibrary(libraryStore.setAdultVaultUnlocked(false))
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
                                        homeReloadTick++
                                        onNotify("Synced ${summary.reposChecked} repo(s)")
                                    } catch (e: Exception) {
                                        onNotify(e.message ?: "Sync failed")
                                    } finally {
                                        isSourcesBusy = false
                                    }
                                }
                            },
                            onTestAll = {
                                scope.launch {
                                    val targets = if (isAdultUnlocked) mangaProviders else mangaProviders.filter { !it.effectiveNsfw }
                                    if (targets.isEmpty()) {
                                        onNotify("No installed manga sources to test")
                                        return@launch
                                    }
                                    isSourcesBusy = true
                                    var passedCount = 0
                                    try {
                                        for (p in targets) {
                                            testingProviderId = p.id
                                            try {
                                                val report = repository.testProvider(p.id)
                                                if (report.runtimeOk) passedCount++
                                                onRefreshProviders()
                                            } catch (_: Exception) {
                                                onRefreshProviders()
                                            }
                                        }
                                        onNotify("Tested ${targets.size} sources · $passedCount OK")
                                    } finally {
                                        testingProviderId = null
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
                                    testingProviderId = p.id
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
                                        testingProviderId = null
                                        isSourcesBusy = false
                                    }
                                }
                            },
                            onOpenSettings = { p ->
                                settingsTarget = p
                                settingsDomainInput = p.baseUrlOverride.orEmpty()
                            },
                            onRemoveProvider = { p ->
                                repository.removeProvider(p.id)
                                onRefreshProviders()
                                onNotify("Uninstalled ${p.name}")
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

        val readerSession = activeReaderSession
        if (readerSession != null) {
            MangaReaderScreen(
                repository = repository,
                providerId = readerSession.providerId,
                mangaTitle = readerSession.mangaTitle,
                chapters = readerSession.chapters,
                initialChapterIndex = readerSession.chapterIndex,
                initialPageIndex = readerSession.initialPageIndex,
                initialReaderMode = readerSession.resolvedMode,
                dataSaverEnabled = libraryState.dataSaverEnabled,
                autoDetectMode = libraryState.autoDetectMode,
                keepScreenOn = libraryState.keepScreenOn,
                autoScrollSpeed = libraryState.autoScrollSpeed,
                readChapterKeys = libraryState.readChapterKeys,
                enhancePreset = libraryState.enhancePreset,
                eyeWarmth = libraryState.eyeWarmth,
                nightDimmer = libraryState.nightDimmer,
                softPaperMode = libraryState.softPaperMode,
                seamlessChapters = libraryState.seamlessChapters,
                immersiveFullscreen = libraryState.immersiveFullscreen,
                onUpdateVisualPrefs = { preset, warmth, dimmer, paper, seamless, immersive ->
                    onUpdateLibrary(
                        libraryStore.updateReaderPrefs(
                            enhancePreset = preset,
                            eyeWarmth = warmth,
                            nightDimmer = dimmer,
                            softPaperMode = paper,
                            seamlessChapters = seamless,
                            immersiveFullscreen = immersive
                        )
                    )
                },
                onSaveProgress = { ch, pageIdx, total ->
                    val entryIsNsfw = isMangaEntryNsfw(readerSession.isNsfw, readerSession.providerId, nsfwProviderIds)
                    val updated = libraryStore.recordProgress(
                        entry = MangaHistoryEntry(
                            key = readerSession.mangaKey,
                            providerId = readerSession.providerId,
                            mangaTitle = readerSession.mangaTitle,
                            mangaUrl = readerSession.mangaUrl,
                            posterUrl = readerSession.posterUrl,
                            chapterId = ch.id,
                            chapterTitle = ch.title,
                            chapterUrl = ch.url,
                            pageIndex = pageIdx,
                            totalPages = total,
                            isNsfw = entryIsNsfw
                        ),
                        chapterKey = MangaLibraryStore.chapterKey(readerSession.providerId, ch.url)
                    )
                    onUpdateLibrary(updated)
                },
                onChangeReaderMode = { mode ->
                    onUpdateLibrary(libraryStore.setReaderMode(mode, mangaKey = readerSession.mangaKey))
                },
                onUpdateReaderPrefs = { saver, autoDetect, keepOn, speed ->
                    onUpdateLibrary(
                        libraryStore.updateReaderPrefs(
                            dataSaverEnabled = saver,
                            autoDetectMode = autoDetect,
                            keepScreenOn = keepOn,
                            autoScrollSpeed = speed
                        )
                    )
                },
                onClose = { activeReaderSession = null }
            )
        }

        if (selectedManga == null && activeCategory == null && activeReaderSession == null) {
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
                        text = "18+ Manga & Manhwa sources contain sexually explicit content. They stay completely isolated from regular manga and video sections. Once unlocked, your choice stays saved until you lock it again.\n\nAre you 18 years or older?",
                        fontFamily = BodyFontFamily,
                        fontSize = 13.sp,
                        color = GalxColors.StarlightText
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            onUpdateLibrary(libraryStore.setAdultVaultUnlocked(true))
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

        val editTarget = settingsTarget
        if (editTarget != null) {
            AlertDialog(
                onDismissRequest = { if (!isSourcesBusy) settingsTarget = null },
                containerColor = Color(0xFF101420),
                title = {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "${editTarget.name} Settings",
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = GalxColors.StarlightText
                        )
                        Text(
                            text = "v${editTarget.version} · ${editTarget.repoName ?: if (editTarget.isBuiltIn) "Built-in" else "Local"}",
                            fontFamily = BodyFontFamily,
                            fontSize = 12.sp,
                            color = GalxColors.MutedStarText
                        )
                    }
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Default domain:\n${editTarget.defaultBaseUrl}",
                            fontFamily = BodyFontFamily,
                            fontSize = 12.sp,
                            color = GalxColors.MutedStarText
                        )
                        OutlinedTextField(
                            value = settingsDomainInput,
                            onValueChange = { settingsDomainInput = it },
                            label = { Text("Custom mirror domain (optional)", fontFamily = BodyFontFamily, fontSize = 12.sp) },
                            placeholder = {
                                Text(
                                    editTarget.defaultBaseUrl,
                                    fontFamily = BodyFontFamily,
                                    fontSize = 12.sp,
                                    color = GalxColors.MutedStarText.copy(alpha = 0.6f)
                                )
                            },
                            singleLine = true,
                            enabled = !isSourcesBusy,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MangaViolet,
                                unfocusedBorderColor = GalxColors.GlassBorderTop,
                                focusedLabelColor = MangaAccent,
                                unfocusedLabelColor = GalxColors.MutedStarText,
                                focusedTextColor = GalxColors.StarlightText,
                                unfocusedTextColor = GalxColors.StarlightText
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (!editTarget.baseUrlOverride.isNullOrBlank()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = GalxColors.WarningAmber.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, GalxColors.WarningAmber.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable(enabled = !isSourcesBusy) {
                                        scope.launch {
                                            isSourcesBusy = true
                                            try {
                                                repository.updateBaseUrlOverride(editTarget.id, null)
                                                onRefreshProviders()
                                                settingsTarget = null
                                                onNotify("Reset ${editTarget.name} domain to default")
                                            } catch (e: Exception) {
                                                onNotify(e.message ?: "Failed to reset domain")
                                            } finally {
                                                isSourcesBusy = false
                                            }
                                        }
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(Icons.Rounded.RestartAlt, contentDescription = null, tint = GalxColors.WarningAmber, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Reset to Default Domain", fontFamily = BodyFontFamily, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = GalxColors.WarningAmber)
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(
                        enabled = !isSourcesBusy,
                        onClick = {
                            scope.launch {
                                isSourcesBusy = true
                                try {
                                    repository.updateBaseUrlOverride(editTarget.id, settingsDomainInput.trim().ifBlank { null })
                                    onRefreshProviders()
                                    settingsTarget = null
                                    onNotify("Updated ${editTarget.name} settings")
                                } catch (e: Exception) {
                                    onNotify(e.message ?: "Invalid domain URL")
                                } finally {
                                    isSourcesBusy = false
                                }
                            }
                        }
                    ) {
                        Text("Save", color = MangaAccent, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(enabled = !isSourcesBusy, onClick = { settingsTarget = null }) {
                        Text("Cancel", color = GalxColors.MutedStarText)
                    }
                }
            )
        }

        if (activeProvider != null) {
            MangaProviderSwitcherOverlay(
                visible = showTopProviderMenu,
                providers = visibleProviders,
                activeProvider = activeProvider,
                onSelectProvider = { picked ->
                    showTopProviderMenu = false
                    onUpdateLibrary(libraryStore.setActiveProviderId(picked.id))
                },
                onManageSources = {
                    showTopProviderMenu = false
                    activeTab = MangaTab.SOURCES
                },
                onDismiss = { showTopProviderMenu = false }
            )
        }
    }
}

@Composable
private fun MangaProviderSwitcherOverlay(
    visible: Boolean,
    providers: List<StoredProviderMeta>,
    activeProvider: StoredProviderMeta,
    onSelectProvider: (StoredProviderMeta) -> Unit,
    onManageSources: () -> Unit,
    onDismiss: () -> Unit
) {
    val sfwList = remember(providers) { providers.filter { !it.effectiveNsfw } }
    val nsfwList = remember(providers) { providers.filter { it.effectiveNsfw } }

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(animationSpec = tween(160)),
            exit = fadeOut(animationSpec = tween(140))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x77020308))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss
                    )
            )
        }

        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(animationSpec = tween(160)) + scaleIn(
                initialScale = 0.88f,
                transformOrigin = TransformOrigin(0.92f, 0f),
                animationSpec = spring(dampingRatio = 0.78f, stiffness = 460f)
            ),
            exit = fadeOut(animationSpec = tween(130)) + scaleOut(
                targetScale = 0.90f,
                transformOrigin = TransformOrigin(0.92f, 0f),
                animationSpec = tween(130)
            ),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(top = 60.dp, end = 14.dp)
        ) {
            GlassCard(
                cornerRadius = 22.dp,
                strong = true,
                accent = MangaViolet,
                modifier = Modifier.width(284.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xF20B1020))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "MANGA SOURCES",
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp,
                            letterSpacing = 1.sp,
                            color = MangaAccent
                        )
                        Text(
                            text = "${providers.size} ACTIVE",
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 11.sp,
                            color = GalxColors.MutedStarText
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 360.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        sfwList.forEach { p ->
                            MangaSwitcherRowCard(
                                provider = p,
                                isSelected = p.id == activeProvider.id,
                                onClick = { onSelectProvider(p) }
                            )
                        }
                        if (nsfwList.isNotEmpty()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp, bottom = 2.dp, start = 4.dp, end = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "18+ VAULT",
                                    fontFamily = BodyFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    letterSpacing = 0.9.sp,
                                    color = MangaRoseAccent
                                )
                                HorizontalDivider(
                                    modifier = Modifier.weight(1f),
                                    color = MangaRoseAccent.copy(alpha = 0.28f)
                                )
                            }
                            nsfwList.forEach { p ->
                                MangaSwitcherRowCard(
                                    provider = p,
                                    isSelected = p.id == activeProvider.id,
                                    onClick = { onSelectProvider(p) }
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFF141B30),
                        border = BorderStroke(1.dp, MangaViolet.copy(alpha = 0.42f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onManageSources)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 11.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Extension,
                                contentDescription = null,
                                tint = MangaAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "MANAGE SOURCES",
                                fontFamily = BodyFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                letterSpacing = 0.7.sp,
                                color = GalxColors.StarlightText
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MangaSwitcherRowCard(
    provider: StoredProviderMeta,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val isNsfw = provider.effectiveNsfw
    val accent = if (isNsfw) MangaRoseAccent else MangaViolet
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isSelected) accent.copy(alpha = 0.18f) else Color(0xFF111728),
        border = BorderStroke(
            width = 1.dp,
            color = if (isSelected) accent.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.07f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MangaProviderAvatar(
                id = provider.id,
                name = provider.name,
                iconUrl = provider.iconUrl,
                baseUrl = provider.effectiveBaseUrl,
                size = 38.dp
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(if (isSelected) GalxColors.SuccessMint else accent)
                    )
                    Text(
                        text = provider.name,
                        fontFamily = BodyFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        color = GalxColors.StarlightText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = accent.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = if (isNsfw) "18+" else "Manga",
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 9.5.sp,
                            color = if (isNsfw) MangaRoseAccent else MangaAccent,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.5.dp)
                        )
                    }
                }
                Text(
                    text = provider.effectiveBaseUrl,
                    fontFamily = BodyFontFamily,
                    fontSize = 10.5.sp,
                    color = GalxColors.MutedStarText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (isSelected) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Active",
                    tint = GalxColors.SuccessMint,
                    modifier = Modifier.size(18.dp)
                )
            }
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
                            colors = listOf(Color.White.copy(alpha = 0.09f), Color.Transparent),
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
                                        colors = listOf(Color.White.copy(alpha = 0.18f), Color.Transparent),
                                        startY = 0f,
                                        endY = sheenH
                                    ),
                                    size = Size(size.width, sheenH),
                                    cornerRadius = CornerRadius(cr, cr)
                                )
                            }
                    )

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
private fun SeeAllPillButton(onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        color = MangaViolet.copy(alpha = 0.13f),
        shape = RoundedCornerShape(999.dp),
        border = BorderStroke(1.dp, MangaViolet.copy(alpha = 0.44f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = "SEE ALL",
                fontFamily = BodyFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                letterSpacing = 0.8.sp,
                color = MangaAccent,
                maxLines = 1,
                softWrap = false
            )
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = "See all",
                tint = MangaAccent,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@Composable
private fun MangaBrowseTab(
    providers: List<StoredProviderMeta>,
    activeProvider: StoredProviderMeta?,
    continueReading: List<MangaHistoryEntry>,
    sections: List<HomeSection>,
    isLoading: Boolean,
    error: String?,
    onSelectProvider: (StoredProviderMeta) -> Unit,
    onRetry: () -> Unit,
    onGoToSources: () -> Unit,
    onOpenSection: (HomeSection) -> Unit,
    onOpenGenre: (MediaItem) -> Unit,
    onOpenManga: (MediaItem) -> Unit,
    onResumeHistory: (MangaHistoryEntry) -> Unit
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

    val normalSections = remember(sections) {
        sections.filterNot { it.categoryId.equals("multi_category", ignoreCase = true) }
    }
    val multiSection = remember(sections) {
        sections.firstOrNull { it.categoryId.equals("multi_category", ignoreCase = true) }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = FloatingDockClearance),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        if (continueReading.isNotEmpty()) {
            item(key = "continue_reading_strip") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "CONTINUE READING",
                        fontFamily = BodyFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        letterSpacing = 0.8.sp,
                        color = GalxColors.StarlightText,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(11.dp)
                    ) {
                        items(continueReading, key = { "cr_${it.key}" }) { entry ->
                            ContinueReadingCard(entry = entry, onClick = { onResumeHistory(entry) })
                        }
                    }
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
        } else if (normalSections.isEmpty() && multiSection == null) {
            item(key = "manga_empty") {
                MangaEmptyCard(
                    title = "No Titles Found",
                    subtitle = "Tap refresh or try another manga source.",
                    actionLabel = "Retry",
                    onAction = onRetry
                )
            }
        } else {
            items(normalSections, key = { it.title + "_" + it.categoryId }) { section ->
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = section.title.uppercase(),
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            letterSpacing = 0.6.sp,
                            color = GalxColors.StarlightText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f).padding(end = 10.dp)
                        )
                        SeeAllPillButton(onClick = { onOpenSection(section) })
                    }
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(11.dp)
                    ) {
                        items(section.items, key = { "${it.providerId}|${it.url}|${it.id}" }) { item ->
                            AdaptiveRowMangaCard(
                                item = item,
                                posterHeight = 176.dp,
                                onClick = { onOpenManga(item) }
                            )
                        }
                    }
                }
            }

            if (multiSection != null && multiSection.items.isNotEmpty()) {
                item(key = "multi_category_block") {
                    Column(verticalArrangement = Arrangement.spacedBy(11.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.GridView,
                                    contentDescription = null,
                                    tint = MangaAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "MULTI-CATEGORY",
                                    fontFamily = BodyFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    letterSpacing = 0.7.sp,
                                    color = GalxColors.StarlightText
                                )
                            }
                            SeeAllPillButton(onClick = { onOpenSection(multiSection) })
                        }

                        val rows = remember(multiSection.items) { multiSection.items.chunked(2) }
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rows.forEach { pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    pair.forEach { genreCard ->
                                        MultiCategoryVisualCard(
                                            card = genreCard,
                                            onClick = { onOpenGenre(genreCard) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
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
private fun ContinueReadingCard(
    entry: MangaHistoryEntry,
    onClick: () -> Unit
) {
    val progress = if (entry.totalPages > 0) {
        ((entry.pageIndex + 1).toFloat() / entry.totalPages.toFloat()).coerceIn(0.05f, 1f)
    } else {
        0.15f
    }
    GlassCard(
        cornerRadius = 16.dp,
        strong = true,
        accent = MangaViolet,
        onClick = onClick,
        modifier = Modifier.width(228.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AsyncImage(
                    model = buildMangaImageRequest(LocalContext.current, entry.posterUrl),
                    contentDescription = entry.mangaTitle,
                    contentScale = ContentScale.Crop,
                    filterQuality = FilterQuality.High,
                    modifier = Modifier
                        .width(44.dp)
                        .height(60.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White.copy(alpha = 0.06f))
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = entry.mangaTitle,
                        fontFamily = BodyFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp,
                        color = GalxColors.StarlightText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = entry.chapterTitle,
                        fontFamily = BodyFontFamily,
                        fontSize = 11.sp,
                        color = MangaAccent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (entry.totalPages > 0) {
                        Text(
                            text = "Page ${entry.pageIndex + 1} / ${entry.totalPages}",
                            fontFamily = BodyFontFamily,
                            fontSize = 10.sp,
                            color = GalxColors.MutedStarText
                        )
                    }
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(Color.White.copy(alpha = 0.09f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress)
                        .fillMaxHeight()
                        .background(Brush.horizontalGradient(listOf(MangaVioletDeep, MangaAccent)))
                )
            }
        }
    }
}

@Composable
private fun MultiCategoryVisualCard(
    card: MediaItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = if (card.quality.equals("18+", ignoreCase = true)) MangaRoseAccent else MangaViolet
    GlassCard(
        cornerRadius = 16.dp,
        strong = true,
        accent = accent,
        onClick = onClick,
        modifier = modifier.height(74.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (card.posterUrl.isNotBlank()) {
                AsyncImage(
                    model = buildMangaImageRequest(LocalContext.current, card.posterUrl),
                    contentDescription = card.title,
                    contentScale = ContentScale.Crop,
                    filterQuality = FilterQuality.High,
                    modifier = Modifier
                        .fillMaxSize()
                        .alpha(0.36f)
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(Color(0xE00C0D16), Color(0x99121022), Color(0x660C0D16))
                        )
                    )
            )
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = card.title,
                    fontFamily = BodyFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = GalxColors.StarlightText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun MangaCategoryGridContent(
    category: ActiveMangaCategory,
    items: List<MediaItem>,
    isLoading: Boolean,
    isLoadingMore: Boolean,
    hasMore: Boolean,
    error: String?,
    onLoadMore: () -> Unit,
    onOpenManga: (MediaItem) -> Unit
) {
    val gridState = rememberLazyGridState()

    val shouldLoadMore by remember {
        derivedStateOf {
            val info = gridState.layoutInfo
            val total = info.totalItemsCount
            val lastVisible = info.visibleItemsInfo.lastOrNull()?.index ?: 0
            total > 0 && lastVisible >= total - 6
        }
    }

    LaunchedEffect(shouldLoadMore, isLoadingMore, hasMore) {
        if (shouldLoadMore && !isLoadingMore && hasMore) {
            onLoadMore()
        }
    }

    when {
        isLoading && items.isEmpty() -> Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = MangaAccent, strokeWidth = 2.5.dp)
        }

        error != null && items.isEmpty() -> Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            MangaEmptyCard(title = "Couldn't Load ${category.title}", subtitle = error)
        }

        items.isEmpty() -> Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            MangaEmptyCard(title = "Nothing Found", subtitle = "No items returned for ${category.title}.")
        }

        category.isMultiDirectory -> {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 36.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                gridItems(items, key = { "dir_${it.id}_${it.url}" }) { card ->
                    MultiCategoryVisualCard(
                        card = card,
                        onClick = { onOpenManga(card) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        else -> {
            LazyVerticalGrid(
                state = gridState,
                columns = GridCells.Fixed(3),
                contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 6.dp, bottom = 36.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                gridItems(items, key = { "cat_${it.providerId}|${it.url}|${it.id}" }) { item ->
                    AdaptiveGridMangaCard(
                        item = item,
                        onClick = { onOpenManga(item) }
                    )
                }

                if (isLoadingMore || hasMore) {
                    item(span = { GridItemSpan(maxLineSpan) }, key = "cat_footer") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 18.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isLoadingMore) {
                                CircularProgressIndicator(
                                    color = MangaAccent,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(24.dp)
                                )
                            } else {
                                LiquidChip(
                                    text = "Load More",
                                    selected = true,
                                    accent = MangaViolet,
                                    onClick = onLoadMore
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
private fun MangaSearchTab(
    query: String,
    onQueryChange: (String) -> Unit,
    providers: List<StoredProviderMeta>,
    selectedProviderId: String?,
    onSelectProviderId: (String?) -> Unit,
    results: List<MediaItem>,
    isSearching: Boolean,
    error: String?,
    hasProviders: Boolean,
    recentSearches: List<String>,
    onSelectRecent: (String) -> Unit,
    onRemoveRecent: (String) -> Unit,
    onClearRecent: () -> Unit,
    onGoToSources: () -> Unit,
    onOpenManga: (MediaItem) -> Unit
) {
    var showSourceSheet by remember { mutableStateOf(false) }
    val selectedProvider = remember(providers, selectedProviderId) {
        providers.firstOrNull { it.id == selectedProviderId }
    }
    val pillAccent = if (selectedProvider?.effectiveNsfw == true) MangaRoseAccent else MangaViolet

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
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

        if (hasProviders) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = pillAccent.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, pillAccent.copy(alpha = 0.48f)),
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { showSourceSheet = true }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Icon(
                            imageVector = if (selectedProvider == null) Icons.Rounded.Public else Icons.Rounded.Source,
                            contentDescription = null,
                            tint = if (selectedProvider?.effectiveNsfw == true) MangaRoseAccent else MangaAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = selectedProvider?.name?.uppercase() ?: "ALL PROVIDERS",
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp,
                            letterSpacing = 0.6.sp,
                            color = GalxColors.StarlightText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.widthIn(max = 170.dp)
                        )
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = "Pick Search Source",
                            tint = GalxColors.MutedStarText,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                if (query.trim().isNotEmpty() && !isSearching && results.isNotEmpty()) {
                    Text(
                        text = "${results.size} matches",
                        fontFamily = BodyFontFamily,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = GalxColors.MutedStarText
                    )
                }
            }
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
            query.trim().isEmpty() -> if (recentSearches.isNotEmpty()) {
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentPadding = PaddingValues(bottom = FloatingDockClearance),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item(key = "manga_recent_hdr") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Recent Searches",
                                fontFamily = BodyFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = GalxColors.StarlightText
                            )
                            Text(
                                text = "Clear All",
                                fontFamily = BodyFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.5.sp,
                                color = MangaAccent,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onClearRecent() }
                                    .padding(horizontal = 6.dp, vertical = 4.dp)
                            )
                        }
                    }
                    item(key = "manga_recent_card") {
                        GlassCard(
                            cornerRadius = 18.dp,
                            strong = false,
                            accent = MangaViolet,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                recentSearches.forEachIndexed { idx, term ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onSelectRecent(term) }
                                            .padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.History,
                                            contentDescription = null,
                                            tint = GalxColors.MutedStarText,
                                            modifier = Modifier.size(17.dp)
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
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Remove",
                                            tint = GalxColors.MutedStarText,
                                            modifier = Modifier
                                                .size(18.dp)
                                                .clickable { onRemoveRecent(term) }
                                        )
                                    }
                                    if (idx < recentSearches.lastIndex) {
                                        HorizontalDivider(color = Color.White.copy(alpha = 0.06f))
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth().padding(bottom = FloatingDockClearance),
                    contentAlignment = Alignment.Center
                ) {
                    MangaEmptyCard(
                        title = "Search Manga Verse",
                        subtitle = "Type any title — results load automatically across your active manga sources."
                    )
                }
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
                gridItems(results, key = { "sr_${it.providerId}|${it.url}" }) { item ->
                    AdaptiveGridMangaCard(
                        item = item,
                        onClick = { onOpenManga(item) }
                    )
                }
            }
        }
    }

    if (showSourceSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val sfwProviders = remember(providers) { providers.filter { !it.effectiveNsfw } }
        val nsfwProviders = remember(providers) { providers.filter { it.effectiveNsfw } }
        ModalBottomSheet(
            onDismissRequest = { showSourceSheet = false },
            sheetState = sheetState,
            containerColor = Color(0xFF0E1322),
            contentColor = GalxColors.StarlightText
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 18.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Search Source",
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp,
                            color = GalxColors.StarlightText
                        )
                        Text(
                            text = "Pick All Providers or search a specific manga source",
                            fontFamily = BodyFontFamily,
                            fontSize = 12.sp,
                            color = GalxColors.MutedStarText
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFF1A2238),
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .clickable { showSourceSheet = false }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close",
                                tint = GalxColors.StarlightText,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 420.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    val isAllSelected = selectedProviderId == null
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (isAllSelected) MangaViolet.copy(alpha = 0.18f) else Color(0xFF141B2D),
                        border = BorderStroke(
                            1.dp,
                            if (isAllSelected) MangaAccent.copy(alpha = 0.72f) else Color.White.copy(alpha = 0.08f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable {
                                onSelectProviderId(null)
                                showSourceSheet = false
                            }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Brush.linearGradient(listOf(GalxColors.NebulaCyan, MangaViolet))),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Public,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = "All Providers",
                                    fontFamily = BodyFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = if (isAllSelected) MangaAccent else GalxColors.StarlightText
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
                                    tint = MangaAccent,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }

                    sfwProviders.forEach { p ->
                        MangaSearchSourceSheetRow(
                            provider = p,
                            isSelected = p.id == selectedProviderId,
                            onClick = {
                                onSelectProviderId(p.id)
                                showSourceSheet = false
                            }
                        )
                    }

                    if (nsfwProviders.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp, bottom = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "18+ VAULT SOURCES",
                                fontFamily = BodyFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.5.sp,
                                letterSpacing = 0.9.sp,
                                color = MangaRoseAccent
                            )
                            HorizontalDivider(
                                modifier = Modifier.weight(1f),
                                color = MangaRoseAccent.copy(alpha = 0.28f)
                            )
                        }
                        nsfwProviders.forEach { p ->
                            MangaSearchSourceSheetRow(
                                provider = p,
                                isSelected = p.id == selectedProviderId,
                                onClick = {
                                    onSelectProviderId(p.id)
                                    showSourceSheet = false
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MangaSearchSourceSheetRow(
    provider: StoredProviderMeta,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val isNsfw = provider.effectiveNsfw
    val accent = if (isNsfw) MangaRoseAccent else MangaViolet
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isSelected) accent.copy(alpha = 0.16f) else Color(0xFF13192B),
        border = BorderStroke(
            1.dp,
            if (isSelected) accent.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.08f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MangaProviderAvatar(
                id = provider.id,
                name = provider.name,
                iconUrl = provider.iconUrl,
                baseUrl = provider.effectiveBaseUrl,
                size = 40.dp
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = provider.name,
                        fontFamily = BodyFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.5.sp,
                        color = GalxColors.StarlightText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "v${provider.version}",
                        fontFamily = BodyFontFamily,
                        fontSize = 11.sp,
                        color = GalxColors.MutedStarText
                    )
                    if (isNsfw) {
                        PixelBadge(text = "18+", accent = MangaRoseAccent)
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.5.dp)
                            .clip(CircleShape)
                            .background(
                                when (provider.lastTestPassed) {
                                    true -> GalxColors.SuccessMint
                                    false -> Color(0xFFFB7185)
                                    null -> GalxColors.MutedStarText.copy(alpha = 0.7f)
                                }
                            )
                    )
                    Text(
                        text = when (provider.lastTestPassed) {
                            true -> "Healthy"
                            false -> "Check source"
                            null -> extractMangaHostLabel(provider.effectiveBaseUrl)
                        },
                        fontFamily = BodyFontFamily,
                        fontSize = 11.5.sp,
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
                    tint = if (isNsfw) MangaRoseAccent else MangaAccent,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun MangaLibraryTab(
    libraryState: MangaLibraryState,
    isAdultUnlocked: Boolean,
    nsfwProviderIds: Set<String>,
    onToggleSaveAdultHistory: (Boolean) -> Unit,
    filter: LibraryFilter,
    onFilterChange: (LibraryFilter) -> Unit,
    onOpenSaved: (SavedMangaEntry) -> Unit,
    onOpenHistory: (MangaHistoryEntry) -> Unit,
    onRemoveHistory: (String) -> Unit
) {
    val visibleSaved = remember(libraryState.saved, isAdultUnlocked, nsfwProviderIds) {
        if (isAdultUnlocked) libraryState.saved
        else libraryState.saved.filter { !isMangaEntryNsfw(it.isNsfw, it.providerId, nsfwProviderIds) }
    }
    val visibleHistory = remember(libraryState.history, isAdultUnlocked, libraryState.saveAdultHistory, nsfwProviderIds) {
        if (isAdultUnlocked && libraryState.saveAdultHistory) libraryState.history
        else libraryState.history.filter { !isMangaEntryNsfw(it.isNsfw, it.providerId, nsfwProviderIds) }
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
                            .background(if (selected) MangaVioletDeep.copy(alpha = 0.24f) else Color.Transparent)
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
                    gridItems(visibleSaved, key = { "lib_${it.key}" }) { entry ->
                        AdaptiveGridMangaCard(
                            item = MediaItem(
                                id = entry.key,
                                title = entry.title,
                                url = entry.url,
                                posterUrl = entry.posterUrl,
                                providerId = entry.providerId
                            ),
                            onClick = { onOpenSaved(entry) }
                        )
                    }
                }
            }
        } else {
            if (isAdultUnlocked) {
                AdultHistoryToggleCard(
                    enabled = libraryState.saveAdultHistory,
                    onToggle = onToggleSaveAdultHistory
                )
            }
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
                                    filterQuality = FilterQuality.High,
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
    saveAdultHistory: Boolean,
    onToggleSaveAdultHistory: (Boolean) -> Unit,
    filter: SourcesFilter,
    onFilterChange: (SourcesFilter) -> Unit,
    isBusy: Boolean,
    testingProviderId: String?,
    onToggleAdultLock: () -> Unit,
    onOpenInstallUrl: () -> Unit,
    onSyncRepos: () -> Unit,
    onTestAll: () -> Unit,
    onSelectActive: (StoredProviderMeta) -> Unit,
    onTestProvider: (StoredProviderMeta) -> Unit,
    onOpenSettings: (StoredProviderMeta) -> Unit,
    onRemoveProvider: (StoredProviderMeta) -> Unit,
    onInstallCatalogEntry: (String, RepoCatalogProvider) -> Unit
) {
    val installedIds = remember(installedManga) { installedManga.map { it.id }.toSet() }
    val visibleInstalled = remember(installedManga, isAdultUnlocked) {
        val list = if (isAdultUnlocked) installedManga else installedManga.filter { !it.effectiveNsfw }
        list.sortedWith(compareBy<StoredProviderMeta> { it.effectiveNsfw }.thenBy { it.name.lowercase() })
    }
    val availableManga = remember(savedRepos, installedIds, isAdultUnlocked) {
        buildList {
            for (repo in savedRepos) {
                for (entry in repo.providers) {
                    if (!entry.isManga) continue
                    if (entry.id in installedIds) continue
                    if (entry.effectiveNsfw && !isAdultUnlocked) continue
                    add(Triple(repo.url, repo.name, entry))
                }
            }
        }
    }

    val totalCount = visibleInstalled.size + availableManga.size
    val showInstalled = filter == SourcesFilter.ALL || filter == SourcesFilter.INSTALLED
    val showAvailable = filter == SourcesFilter.ALL || filter == SourcesFilter.AVAILABLE

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 2.dp, bottom = FloatingDockClearance),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "manga_sources_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Providers",
                        fontFamily = BodyFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 21.sp,
                        color = GalxColors.StarlightText
                    )
                    Surface(
                        shape = CircleShape,
                        color = MangaViolet.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, MangaViolet.copy(alpha = 0.42f))
                    ) {
                        Text(
                            text = "$totalCount",
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = MangaAccent,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    GlassCard(
                        cornerRadius = 14.dp,
                        strong = true,
                        accent = MangaViolet,
                        onClick = if (!isBusy) onSyncRepos else null,
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Sync", tint = MangaAccent, modifier = Modifier.size(18.dp))
                        }
                    }
                    GlassCard(
                        cornerRadius = 14.dp,
                        strong = true,
                        accent = GalxColors.NebulaCyan,
                        onClick = if (!isBusy) onOpenInstallUrl else null,
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Add, contentDescription = "Add URL", tint = GalxColors.NebulaCyan, modifier = Modifier.size(19.dp))
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MangaVioletDeep.copy(alpha = 0.22f),
                        border = BorderStroke(1.dp, MangaViolet.copy(alpha = 0.48f)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(enabled = !isBusy && visibleInstalled.isNotEmpty()) { onTestAll() }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(Icons.Rounded.Science, contentDescription = null, tint = MangaAccent, modifier = Modifier.size(16.dp))
                            Text(
                                text = "Test All",
                                fontFamily = BodyFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.5.sp,
                                color = GalxColors.StarlightText
                            )
                        }
                    }
                }
            }
        }

        item(key = "manga_sources_filters") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LiquidChip(
                    text = "All ($totalCount)",
                    selected = filter == SourcesFilter.ALL,
                    accent = MangaViolet,
                    onClick = { onFilterChange(SourcesFilter.ALL) }
                )
                LiquidChip(
                    text = "Installed (${visibleInstalled.size})",
                    selected = filter == SourcesFilter.INSTALLED,
                    accent = MangaViolet,
                    onClick = { onFilterChange(SourcesFilter.INSTALLED) }
                )
                LiquidChip(
                    text = "Available (${availableManga.size})",
                    selected = filter == SourcesFilter.AVAILABLE,
                    accent = MangaViolet,
                    onClick = { onFilterChange(SourcesFilter.AVAILABLE) }
                )
                Surface(
                    shape = RoundedCornerShape(13.dp),
                    color = if (isAdultUnlocked) MangaRoseAccent.copy(alpha = 0.20f) else MangaRoseAccent.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, MangaRoseAccent.copy(alpha = if (isAdultUnlocked) 0.72f else 0.42f)),
                    modifier = Modifier
                        .clip(RoundedCornerShape(13.dp))
                        .clickable { onToggleAdultLock() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = if (isAdultUnlocked) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                            contentDescription = "18+",
                            tint = MangaRoseAccent,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (isAdultUnlocked) "18+ On" else "18+",
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.5.sp,
                            color = MangaRoseAccent
                        )
                    }
                }
            }
        }

        if (isAdultUnlocked) {
            item(key = "manga_sources_adult_history_toggle") {
                AdultHistoryToggleCard(
                    enabled = saveAdultHistory,
                    onToggle = onToggleSaveAdultHistory
                )
            }
        }

        if (isBusy && testingProviderId == null) {
            item(key = "manga_sources_busy") {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator(color = MangaAccent, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Syncing manga sources...", fontFamily = BodyFontFamily, fontSize = 12.sp, color = GalxColors.MutedStarText)
                }
            }
        }

        if (showInstalled) {
            if (visibleInstalled.isEmpty()) {
                item(key = "empty_installed") {
                    MangaEmptyCard(
                        title = "No Manga Sources Installed",
                        subtitle = "Tap Sync or install a source from Available below to start reading."
                    )
                }
            } else {
                items(visibleInstalled, key = { "inst_${it.id}" }) { meta ->
                    MangaInstalledProviderCard(
                        meta = meta,
                        isActive = meta.id == activeProviderId,
                        isTesting = testingProviderId == meta.id,
                        isBusy = isBusy,
                        onSelect = { onSelectActive(meta) },
                        onTest = { onTestProvider(meta) },
                        onSettings = { onOpenSettings(meta) },
                        onUninstall = { onRemoveProvider(meta) }
                    )
                }
            }
        }

        if (showAvailable && availableManga.isNotEmpty()) {
            item(key = "hdr_available") {
                Text(
                    text = "Available to install (${availableManga.size})",
                    fontFamily = BodyFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = GalxColors.MutedStarText,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            items(availableManga, key = { "avail_${it.first}|${it.third.id}" }) { (repoUrl, repoName, entry) ->
                MangaAvailableProviderCard(
                    entry = entry,
                    repoName = repoName,
                    isBusy = isBusy,
                    onInstall = { onInstallCatalogEntry(repoUrl, entry) }
                )
            }
        }
    }
}

@Composable
private fun MangaInstalledProviderCard(
    meta: StoredProviderMeta,
    isActive: Boolean,
    isTesting: Boolean,
    isBusy: Boolean,
    onSelect: () -> Unit,
    onTest: () -> Unit,
    onSettings: () -> Unit,
    onUninstall: () -> Unit
) {
    val accent = if (meta.effectiveNsfw) MangaRoseAccent else MangaViolet
    val borderBrush = if (isActive) {
        Brush.linearGradient(colors = listOf(accent.copy(alpha = 0.80f), GalxColors.NebulaCyan.copy(alpha = 0.45f)))
    } else {
        Brush.linearGradient(colors = listOf(GalxColors.GlassBorderTop, GalxColors.GlassBorderBottom))
    }
    val cardBg = if (isActive) Color(0xF0151326) else GalxColors.GlassFill

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = cardBg,
        border = BorderStroke(if (isActive) 1.3.dp else 1.dp, borderBrush),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable { onSelect() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                MangaProviderAvatar(id = meta.id, name = meta.name, iconUrl = meta.iconUrl, baseUrl = meta.effectiveBaseUrl)
                Spacer(Modifier.width(12.dp))
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = meta.name,
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = if (meta.effectiveNsfw) MangaRoseAccent else GalxColors.StarlightText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Text(
                            text = "v${meta.version}",
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 11.sp,
                            color = GalxColors.MutedStarText
                        )
                        if (isActive) {
                            Surface(
                                shape = CircleShape,
                                color = accent.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, accent.copy(alpha = 0.48f))
                            ) {
                                Text(
                                    text = "ACTIVE",
                                    fontFamily = BodyFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.sp,
                                    color = accent,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                        if (meta.effectiveNsfw) {
                            Surface(
                                shape = CircleShape,
                                color = MangaRoseAccent.copy(alpha = 0.15f),
                                border = BorderStroke(1.dp, MangaRoseAccent.copy(alpha = 0.45f))
                            ) {
                                Text(
                                    text = "18+",
                                    fontFamily = BodyFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.sp,
                                    color = MangaRoseAccent,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MangaMetaTagPill(
                            icon = Icons.Rounded.Public,
                            text = extractMangaHostLabel(meta.effectiveBaseUrl),
                            accent = if (!meta.baseUrlOverride.isNullOrBlank()) GalxColors.WarningAmber else GalxColors.MutedStarText
                        )
                        MangaMetaTagPill(
                            icon = Icons.Rounded.Source,
                            text = meta.repoName?.takeIf { it.isNotBlank() } ?: if (meta.isBuiltIn) "Built-in" else "Local",
                            accent = GalxColors.MutedStarText
                        )
                    }
                }
                Spacer(Modifier.width(6.dp))
                MangaHealthStatusPill(
                    isTesting = isTesting,
                    passed = meta.lastTestPassed,
                    elapsedMs = meta.lastTestElapsedMs
                )
            }

            if (!meta.lastTestSummary.isNullOrBlank()) {
                Text(
                    text = meta.lastTestSummary,
                    fontFamily = BodyFontFamily,
                    fontSize = 11.5.sp,
                    color = if (meta.lastTestPassed == true) GalxColors.SuccessMint else CoralDanger,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MangaCardActionPill(
                    icon = Icons.Rounded.Science,
                    label = "Test",
                    tint = MangaAccent,
                    enabled = !isBusy,
                    modifier = Modifier.weight(1f),
                    onClick = onTest
                )
                MangaCardActionPill(
                    icon = Icons.Rounded.Settings,
                    label = "Settings",
                    tint = GalxColors.StarlightText,
                    enabled = !isBusy,
                    modifier = Modifier.weight(1f),
                    onClick = onSettings
                )
                MangaCardActionPill(
                    icon = Icons.Rounded.DeleteOutline,
                    label = "Uninstall",
                    tint = CoralDanger,
                    enabled = !isBusy,
                    modifier = Modifier.weight(1f),
                    onClick = onUninstall
                )
            }
        }
    }
}

@Composable
private fun MangaAvailableProviderCard(
    entry: RepoCatalogProvider,
    repoName: String,
    isBusy: Boolean,
    onInstall: () -> Unit
) {
    val accent = if (entry.effectiveNsfw) MangaRoseAccent else MangaViolet
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = GalxColors.GlassFill,
        border = BorderStroke(1.dp, GalxColors.GlassBorderTop),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MangaProviderAvatar(id = entry.id, name = entry.name, iconUrl = entry.iconUrl)
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = entry.name,
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.5.sp,
                            color = if (entry.effectiveNsfw) MangaRoseAccent else GalxColors.StarlightText
                        )
                        if (entry.effectiveNsfw) {
                            PixelBadge(text = "18+", accent = MangaRoseAccent)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        MangaMetaTagPill(icon = Icons.Rounded.Public, text = entry.region.ifBlank { "Global" }, accent = GalxColors.MutedStarText)
                        MangaMetaTagPill(icon = Icons.Rounded.Source, text = repoName, accent = GalxColors.MutedStarText)
                    }
                }
            }
            MangaLiquidPillButton(
                label = "Install",
                icon = Icons.Rounded.Download,
                accent = accent,
                enabled = !isBusy,
                onClick = onInstall,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun MangaProviderAvatar(id: String, name: String, iconUrl: String?, baseUrl: String? = null, size: Dp = 48.dp) {
    val palette = remember(id) {
        val pairs = listOf(
            Color(0xFF0EA5E9) to Color(0xFF6366F1),
            Color(0xFF8B5CF6) to Color(0xFFEC4899),
            Color(0xFF10B981) to Color(0xFF06B6D4),
            Color(0xFFF59E0B) to Color(0xFFEF4444),
            Color(0xFF38BDF8) to Color(0xFF818CF8)
        )
        pairs[abs(id.hashCode()) % pairs.size]
    }
    val initials = remember(name) {
        val clean = name.trim()
        if (clean.length >= 2) clean.take(2).uppercase() else clean.uppercase().ifBlank { "MV" }
    }
    val resolvedIconUrl = remember(iconUrl, baseUrl) {
        com.samir.galxplay.domain.model.UrlNormalizer.resolveProviderIconUrl(iconUrl, baseUrl)
    }
    var iconLoaded by remember(resolvedIconUrl) { mutableStateOf(false) }
    val corner = if (size <= 40.dp) 11.dp else 14.dp
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(corner))
            .background(
                if (iconLoaded) Brush.linearGradient(listOf(Color(0xFF10172A), Color(0xFF161F38)))
                else Brush.linearGradient(listOf(palette.first, palette.second))
            )
            .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(corner)),
        contentAlignment = Alignment.Center
    ) {
        if (!iconLoaded) {
            Text(
                text = initials,
                fontFamily = BodyFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = if (size <= 40.dp) 13.sp else 16.sp,
                color = Color.White
            )
        }
        if (!resolvedIconUrl.isNullOrBlank()) {
            AsyncImage(
                model = resolvedIconUrl,
                contentDescription = name,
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
}

@Composable
private fun MangaMetaTagPill(icon: ImageVector, text: String, accent: Color) {
    Surface(
        shape = RoundedCornerShape(9.dp),
        color = Color.White.copy(alpha = 0.05f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = accent, modifier = Modifier.size(11.dp))
            Text(
                text = if (text.contains("GalxPlay Official", ignoreCase = true)) "Official" else text,
                fontFamily = BodyFontFamily,
                fontSize = 10.sp,
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun MangaHealthStatusPill(isTesting: Boolean, passed: Boolean?, elapsedMs: Long) {
    val dotColor = when {
        isTesting -> MangaAccent
        passed == true -> GalxColors.SuccessMint
        passed == false -> CoralDanger
        else -> GalxColors.MutedStarText
    }
    val label = when {
        isTesting -> "Testing"
        passed == true -> if (elapsedMs > 0L) "OK · ${formatMangaDurationMs(elapsedMs)}" else "OK"
        passed == false -> "Failed"
        else -> "Not tested"
    }
    Surface(
        shape = CircleShape,
        color = dotColor.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, dotColor.copy(alpha = 0.30f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (isTesting) {
                CircularProgressIndicator(modifier = Modifier.size(9.dp), strokeWidth = 1.5.dp, color = MangaAccent)
            } else {
                Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(dotColor))
            }
            Text(
                text = label,
                fontFamily = BodyFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 10.sp,
                color = dotColor
            )
        }
    }
}

@Composable
private fun MangaCardActionPill(
    icon: ImageVector,
    label: String,
    tint: Color,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(13.dp),
        color = Color(0xFF171C28),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
        modifier = modifier
            .clip(RoundedCornerShape(13.dp))
            .clickable(enabled = enabled) { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (enabled) tint else tint.copy(alpha = 0.4f),
                modifier = Modifier.size(15.dp)
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = label,
                fontFamily = BodyFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                color = if (enabled) GalxColors.StarlightText else GalxColors.MutedStarText.copy(alpha = 0.5f),
                maxLines = 1
            )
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
    repository: ProviderRepository,
    providerName: String = "",
    isProviderNsfw: Boolean = false,
    onOpenManga: (MediaItem) -> Unit,
    onChapterClick: (Episode) -> Unit
) {
    val manga = details?.item ?: item
    val mangaKey = MangaLibraryStore.mangaKey(item.providerId, item.url)
    val isSaved = libraryState.saved.any { it.key == mangaKey }
    val resumeEntry = remember(libraryState.history, mangaKey) {
        libraryState.history.firstOrNull { it.key == mangaKey }
    }
    val allChapters = details?.episodes.orEmpty()
    val chapters = remember(allChapters, sortDesc) {
        if (allChapters.size <= 1) {
            allChapters
        } else {
            val firstNum = Regex("\\d+(?:\\.\\d+)?").find(allChapters.first().title)?.value?.toDoubleOrNull()
            val lastNum = Regex("\\d+(?:\\.\\d+)?").find(allChapters.last().title)?.value?.toDoubleOrNull()
            val isSourceAscending = when {
                firstNum != null && lastNum != null -> firstNum <= lastNum
                else -> allChapters.first().number <= allChapters.last().number
            }
            if (sortDesc) {
                if (isSourceAscending) allChapters.reversed() else allChapters
            } else {
                if (isSourceAscending) allChapters else allChapters.reversed()
            }
        }
    }
    var selectedDetailTab by remember(item.url) { mutableIntStateOf(0) }
    var aniListInfo by remember(manga.title) { mutableStateOf<com.samir.galxplay.data.AniListMangaInfo?>(null) }
    var genreFallbackItems by remember(item.url) { mutableStateOf<List<MediaItem>>(emptyList()) }
    var isAniListLoading by remember(manga.title, item.url) { mutableStateOf(false) }
    LaunchedEffect(manga.title, manga.genres, item.url, isProviderNsfw) {
        isAniListLoading = true
        val al = if (isProviderNsfw) null else com.samir.galxplay.data.AniListMangaEnricher.fetchByTitle(manga.title)
        aniListInfo = al
        if (al == null || al.recommendations.isEmpty()) {
            val tagQuery = manga.genres
                .firstOrNull { it.trim().length in 3..24 }
                ?.trim()
                ?: manga.title
                    .replace(Regex("\\[[^\\]]*\\]"), " ")
                    .split(Regex("\\s+"))
                    .firstOrNull { it.length >= 4 }
                    .orEmpty()
            if (tagQuery.length >= 3) {
                val found = runCatching {
                    repository.search(item.providerId, tagQuery, page = 1)
                }.getOrDefault(emptyList())
                genreFallbackItems = found
                    .filterNot { it.url == item.url }
                    .distinctBy { it.url }
                    .take(10)
            }
        }
        isAniListLoading = false
    }
    val cleanSynopsis = remember(manga.synopsis, aniListInfo) {
        val raw = manga.synopsis.ifBlank { aniListInfo?.description.orEmpty() }
        com.samir.galxplay.data.AniListMangaEnricher.decodeHtmlEntities(raw)
            .replace("\\-", "-")
            .replace(Regex("[*_`]+"), "")
            .trim()
    }
    val detailTags = remember(manga.genres, aniListInfo, manga.quality, manga.title, cleanSynopsis, allChapters.size, isProviderNsfw) {
        resolveMangaDetailTags(
            providerGenres = manga.genres,
            aniListGenres = aniListInfo?.genres.orEmpty(),
            qualityTag = manga.quality,
            title = manga.title,
            synopsis = cleanSynopsis,
            chapterCount = allChapters.size,
            isNsfw = isProviderNsfw
        )
    }
    val resumeChapter = remember(allChapters, resumeEntry) {
        if (resumeEntry != null) {
            allChapters.firstOrNull { it.url == resumeEntry.chapterUrl } ?: allChapters.lastOrNull()
        } else {
            allChapters.lastOrNull()
        }
    }

    var coverRatio by remember(manga.posterUrl) {
        mutableFloatStateOf(mangaPosterRatioCache[manga.posterUrl] ?: 0.68f)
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
                Box(modifier = Modifier.fillMaxWidth()) {
                    if (manga.posterUrl.isNotBlank()) {
                        AsyncImage(
                            model = buildMangaImageRequest(LocalContext.current, manga.posterUrl),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .matchParentSize()
                                .alpha(0.18f)
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color(0x990D0E16), Color(0xF00B0C12))
                                    )
                                )
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val isWideCover = coverRatio >= 1.10f
                            AsyncImage(
                                model = buildMangaImageRequest(LocalContext.current, manga.posterUrl),
                                contentDescription = manga.title,
                                contentScale = ContentScale.Crop,
                                filterQuality = FilterQuality.High,
                                onSuccess = { st ->
                                    val d = st.result.drawable
                                    if (d.intrinsicWidth > 0 && d.intrinsicHeight > 0) {
                                        val r = (d.intrinsicWidth.toFloat() / d.intrinsicHeight.toFloat()).coerceIn(0.62f, 1.70f)
                                        mangaPosterRatioCache[manga.posterUrl] = r
                                        coverRatio = r
                                    }
                                },
                                modifier = Modifier
                                    .width(if (isWideCover) 144.dp else 104.dp)
                                    .aspectRatio(coverRatio.coerceIn(0.66f, 1.50f))
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color.White.copy(alpha = 0.06f))
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                if (manga.quality.isNotBlank() && manga.quality != "HD") {
                                    MangaTypeMiniPill(tag = manga.quality)
                                }
                                Text(
                                    text = manga.title,
                                    fontFamily = BodyFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp,
                                    color = GalxColors.StarlightText,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (detailTags.isNotEmpty()) {
                                    Text(
                                        text = detailTags.take(4).joinToString(" · "),
                                        fontFamily = BodyFontFamily,
                                        fontSize = 11.5.sp,
                                        color = if (isProviderNsfw) MangaRoseAccent else MangaAccent,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (resumeChapter != null) {
                                MangaLiquidPillButton(
                                    label = if (resumeEntry != null) "Resume · ${resumeEntry.chapterTitle.take(14)}" else "Start Reading",
                                    icon = Icons.Rounded.PlayArrow,
                                    accent = MangaAccent,
                                    enabled = true,
                                    onClick = { onChapterClick(resumeChapter) },
                                    modifier = Modifier.weight(1.35f)
                                )
                            }
                            MangaLiquidPillButton(
                                label = if (isSaved) "Saved" else "Save",
                                icon = if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                accent = if (isSaved) GalxColors.SuccessMint else MangaViolet,
                                enabled = true,
                                onClick = onToggleSave,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        item(key = "manga_detail_tabs") {
            val detailTabs = listOf("Chapters", "Details", "More Like This")
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFF101524),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    detailTabs.forEachIndexed { idx, label ->
                        val active = selectedDetailTab == idx
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (active) MangaViolet.copy(alpha = 0.22f) else Color.Transparent,
                            border = if (active) BorderStroke(1.dp, MangaViolet.copy(alpha = 0.55f)) else null,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { selectedDetailTab = idx }
                        ) {
                            Text(
                                text = label,
                                fontFamily = BodyFontFamily,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 12.sp,
                                color = if (active) GalxColors.StarlightText else GalxColors.MutedStarText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 9.dp, horizontal = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        if (selectedDetailTab == 1) {
            item(key = "manga_details_tab_content") {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val info = aniListInfo
                    val formatLabel = manga.quality.takeIf { it.isNotBlank() && !it.equals("HD", ignoreCase = true) }
                        ?.lowercase()?.split(" ")?.joinToString(" ") { w -> w.replaceFirstChar { it.uppercase() } }
                        ?: "Manga"
                    val pagesHint = Regex("""(\d+)\s*pages?""", RegexOption.IGNORE_CASE)
                        .find("$cleanSynopsis ${allChapters.firstOrNull()?.title.orEmpty()}")
                        ?.groupValues?.getOrNull(1)
                    val contentCountLabel = when {
                        allChapters.size > 1 -> "${allChapters.size} Chapters"
                        pagesHint != null -> "$pagesHint Pages"
                        allChapters.size == 1 -> "1 Chapter"
                        info?.chapters != null -> "${info.chapters} Chapters"
                        else -> "Available"
                    }
                    val statusLabel = info?.status ?: if (isProviderNsfw) "18+ Vault" else "Available"
                    val sourceLabel = providerName.ifBlank { item.providerId.replaceFirstChar { it.uppercase() } }
                    val tagAccent = if (isProviderNsfw) MangaRoseAccent else MangaAccent

                    // 1. Quick Info 2x2 Grid
                    GlassCard(
                        cornerRadius = 18.dp,
                        strong = false,
                        accent = if (isProviderNsfw) MangaRoseAccent else MangaViolet,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (info != null && (info.scoreOutOfTen != null || info.status != null || info.volumes != null)) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    info.scoreOutOfTen?.let { sc ->
                                        PixelBadge(text = "AniList ★ $sc", accent = Color(0xFFFBBF24))
                                    }
                                    info.status?.let { st ->
                                        PixelBadge(text = st, accent = GalxColors.SuccessMint)
                                    }
                                    info.volumes?.let { vol ->
                                        PixelBadge(text = "$vol Vols", accent = MangaAccent)
                                    }
                                }
                            } else if (isProviderNsfw) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    PixelBadge(text = "18+ VAULT", accent = MangaRoseAccent)
                                    PixelBadge(text = formatLabel.uppercase(), accent = MangaAccent)
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(9.dp)
                            ) {
                                MangaDetailInfoTile(
                                    label = "FORMAT",
                                    value = formatLabel,
                                    accent = MangaAccent,
                                    modifier = Modifier.weight(1f)
                                )
                                MangaDetailInfoTile(
                                    label = "CONTENT",
                                    value = contentCountLabel,
                                    accent = GalxColors.NebulaCyan,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(9.dp)
                            ) {
                                MangaDetailInfoTile(
                                    label = "STATUS",
                                    value = statusLabel,
                                    accent = if (isProviderNsfw) MangaRoseAccent else GalxColors.SuccessMint,
                                    modifier = Modifier.weight(1f)
                                )
                                MangaDetailInfoTile(
                                    label = "SOURCE",
                                    value = sourceLabel,
                                    accent = MangaViolet,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // 2. Categories & Tags Card (always populated for both SFW & 18+)
                    if (detailTags.isNotEmpty()) {
                        GlassCard(
                            cornerRadius = 18.dp,
                            strong = false,
                            accent = if (isProviderNsfw) MangaRoseAccent else MangaViolet,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "Categories & Tags",
                                    fontFamily = BodyFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = GalxColors.StarlightText
                                )
                                @OptIn(ExperimentalLayoutApi::class)
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    detailTags.forEach { tag ->
                                        Surface(
                                            shape = RoundedCornerShape(999.dp),
                                            color = tagAccent.copy(alpha = 0.13f),
                                            border = BorderStroke(1.dp, tagAccent.copy(alpha = 0.42f))
                                        ) {
                                            Text(
                                                text = tag,
                                                fontFamily = BodyFontFamily,
                                                fontWeight = FontWeight.Medium,
                                                fontSize = 11.5.sp,
                                                color = GalxColors.StarlightText,
                                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 3. Clean Decoded Synopsis Card
                    GlassCard(
                        cornerRadius = 18.dp,
                        strong = false,
                        accent = MangaViolet,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Synopsis",
                                fontFamily = BodyFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = GalxColors.StarlightText
                            )
                            Text(
                                text = cleanSynopsis.ifBlank { "No description available from this source." },
                                fontFamily = BodyFontFamily,
                                fontSize = 12.5.sp,
                                lineHeight = 19.sp,
                                color = GalxColors.MutedStarText
                            )
                        }
                    }
                }
            }
        } else if (selectedDetailTab == 2) {
            val recs = aniListInfo?.recommendations.orEmpty()
            when {
                isAniListLoading -> item(key = "recs_loading") {
                    Box(modifier = Modifier.fillMaxWidth().padding(vertical = 28.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = MangaAccent, strokeWidth = 2.5.dp)
                    }
                }
                recs.isEmpty() && genreFallbackItems.isNotEmpty() -> items(genreFallbackItems, key = { "sim_${it.url}" }) { sim ->
                    GlassCard(
                        cornerRadius = 16.dp,
                        strong = false,
                        accent = MangaViolet,
                        onClick = { onOpenManga(sim) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AsyncImage(
                                model = sim.posterUrl.ifBlank { null },
                                contentDescription = sim.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(width = 52.dp, height = 74.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF141826))
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(
                                    text = sim.title,
                                    fontFamily = BodyFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp,
                                    color = GalxColors.StarlightText,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                val tagLabel = manga.genres.firstOrNull()?.takeIf { it.isNotBlank() } ?: "Similar"
                                PixelBadge(text = tagLabel.uppercase(), accent = MangaAccent)
                            }
                        }
                    }
                }
                recs.isEmpty() -> item(key = "manga_more_like_this") {
                    MangaEmptyCard(
                        title = "No Similar Manga Found",
                        subtitle = "No matching titles were returned for this genre yet."
                    )
                }
                else -> items(recs, key = { it.title }) { rec ->
                    GlassCard(
                        cornerRadius = 16.dp,
                        strong = false,
                        accent = MangaViolet,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AsyncImage(
                                model = rec.coverUrl.ifBlank { null },
                                contentDescription = rec.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(width = 52.dp, height = 74.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF141826))
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(
                                    text = rec.title,
                                    fontFamily = BodyFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp,
                                    color = GalxColors.StarlightText,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                rec.scoreOutOfTen?.let { sc ->
                                    PixelBadge(text = "AniList ★ $sc", accent = Color(0xFFFBBF24))
                                }
                            }
                        }
                    }
                }
            }
        } else {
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
        }

        if (selectedDetailTab == 0) when {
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
private fun MangaTypeMiniPill(tag: String, modifier: Modifier = Modifier) {
    val clean = tag.trim().uppercase()
    val accent = when (clean) {
        "MANHWA", "WEBTOON" -> GalxColors.NebulaCyan
        "MANHUA" -> GalxColors.SuccessMint
        "18+", "DOUJINSHI" -> MangaRoseAccent
        "NOVEL" -> GalxColors.WarningAmber
        else -> MangaAccent
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(7.dp),
        color = Color(0xCC0A0C12),
        border = BorderStroke(0.75.dp, accent.copy(alpha = 0.55f))
    ) {
        Text(
            text = clean,
            fontFamily = BodyFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 8.5.sp,
            letterSpacing = 0.4.sp,
            color = accent,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun MangaDetailInfoTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFF101627),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.28f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = label,
                fontFamily = BodyFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 9.5.sp,
                letterSpacing = 0.8.sp,
                color = GalxColors.MutedStarText
            )
            Text(
                text = value,
                fontFamily = BodyFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                color = GalxColors.StarlightText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun AdaptiveRowMangaCard(
    item: MediaItem,
    posterHeight: Dp,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val imageReq = remember(item.posterUrl) { buildMangaImageRequest(context, item.posterUrl) }
    var naturalRatio by remember(item.posterUrl) {
        mutableFloatStateOf(mangaPosterRatioCache[item.posterUrl] ?: 0.68f)
    }
    val cardWidth = remember(naturalRatio, posterHeight) {
        val hVal = posterHeight.value
        val wVal = when {
            naturalRatio >= 1.12f -> hVal * naturalRatio.coerceIn(1.18f, 1.62f)
            naturalRatio >= 0.90f -> hVal * 0.95f
            else -> hVal * 0.68f
        }
        wVal.dp
    }

    Column(
        modifier = Modifier.width(cardWidth),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        GlassCard(
            cornerRadius = 16.dp,
            strong = false,
            accent = MangaViolet,
            modifier = Modifier
                .fillMaxWidth()
                .height(posterHeight)
                .liquidTouch(shape = RoundedCornerShape(16.dp), accent = MangaViolet, pressScale = 0.96f, onClick = onClick)
        ) {
            AsyncImage(
                model = imageReq,
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                filterQuality = FilterQuality.High,
                onSuccess = { state ->
                    val d = state.result.drawable
                    if (d.intrinsicWidth > 0 && d.intrinsicHeight > 0) {
                        val r = (d.intrinsicWidth.toFloat() / d.intrinsicHeight.toFloat()).coerceIn(0.62f, 1.75f)
                        mangaPosterRatioCache[item.posterUrl] = r
                        if (kotlin.math.abs(r - naturalRatio) > 0.08f) {
                            naturalRatio = r
                        }
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
            if (item.quality.isNotBlank() && item.quality != "HD") {
                MangaTypeMiniPill(
                    tag = item.quality,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(5.dp)
                )
            }
        }
        Text(
            text = item.title,
            fontFamily = BodyFontFamily,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = GalxColors.StarlightText,
            minLines = 2,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            lineHeight = 15.5.sp,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onClick
                )
                .padding(horizontal = 2.dp)
        )
    }
}

@Composable
private fun AdultHistoryToggleCard(
    enabled: Boolean,
    onToggle: (Boolean) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (enabled) MangaRoseAccent.copy(alpha = 0.13f) else Color(0xFF111626),
        border = BorderStroke(
            1.dp,
            if (enabled) MangaRoseAccent.copy(alpha = 0.50f) else MangaRoseAccent.copy(alpha = 0.25f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable { onToggle(!enabled) }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 13.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MangaRoseAccent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.History,
                    contentDescription = null,
                    tint = MangaRoseAccent,
                    modifier = Modifier.size(18.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "Save 18+ Manga History",
                    fontFamily = BodyFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = GalxColors.StarlightText
                )
                Text(
                    text = if (enabled) "Saving 18+ progress (isolated from SFW)" else "Paused · 18+ chapters won't be saved",
                    fontFamily = BodyFontFamily,
                    fontSize = 11.sp,
                    color = GalxColors.MutedStarText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Switch(
                checked = enabled,
                onCheckedChange = onToggle,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = MangaRoseAccent,
                    uncheckedThumbColor = GalxColors.MutedStarText,
                    uncheckedTrackColor = Color(0xFF1D243B),
                    uncheckedBorderColor = Color.White.copy(alpha = 0.16f)
                )
            )
        }
    }
}

@Composable
private fun AdaptiveGridMangaCard(
    item: MediaItem,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val imageReq = remember(item.posterUrl) { buildMangaImageRequest(context, item.posterUrl) }
    var useAmbientFrame by remember(item.posterUrl) {
        mutableStateOf(needsAmbientMangaFrame(mangaPosterRatioCache[item.posterUrl] ?: 0.68f))
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        GlassCard(
            cornerRadius = 16.dp,
            strong = false,
            accent = MangaViolet,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.68f)
                .liquidTouch(shape = RoundedCornerShape(16.dp), accent = MangaViolet, pressScale = 0.96f, onClick = onClick)
        ) {
            if (useAmbientFrame) {
                AsyncImage(
                    model = imageReq,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .alpha(0.32f)
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0x99090D18),
                                    Color(0x55090D18),
                                    Color(0xAA090D18)
                                )
                            )
                        )
                )
            }
            AsyncImage(
                model = imageReq,
                contentDescription = item.title,
                contentScale = if (useAmbientFrame) ContentScale.Fit else ContentScale.Crop,
                filterQuality = FilterQuality.High,
                onSuccess = { state ->
                    val d = state.result.drawable
                    if (d.intrinsicWidth > 0 && d.intrinsicHeight > 0) {
                        val raw = (d.intrinsicWidth.toFloat() / d.intrinsicHeight.toFloat()).coerceIn(0.62f, 1.75f)
                        mangaPosterRatioCache[item.posterUrl] = raw
                        val needsAmbient = needsAmbientMangaFrame(raw)
                        if (needsAmbient != useAmbientFrame) {
                            useAmbientFrame = needsAmbient
                        }
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
            if (item.quality.isNotBlank() && item.quality != "HD") {
                MangaTypeMiniPill(
                    tag = item.quality,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(5.dp)
                )
            }
        }
        Text(
            text = item.title,
            fontFamily = BodyFontFamily,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = GalxColors.StarlightText,
            minLines = 2,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            lineHeight = 15.5.sp,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onClick
                )
                .padding(horizontal = 2.dp)
        )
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
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = GalxColors.StarlightText, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(
                text = label,
                fontFamily = BodyFontFamily,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = GalxColors.StarlightText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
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
                        colors = listOf(MangaVioletDeep.copy(alpha = 0.12f), Color.Transparent)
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
                            colors = listOf(MangaViolet.copy(alpha = 0.28f), MangaVioletDeep.copy(alpha = 0.08f))
                        )
                    )
                    .border(
                        1.dp,
                        Brush.verticalGradient(
                            colors = listOf(Color.White.copy(alpha = 0.35f), MangaAccent.copy(alpha = 0.25f))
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
