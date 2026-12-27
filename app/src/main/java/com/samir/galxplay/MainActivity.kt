package com.samir.galxplay

import android.content.Context
import android.graphics.Color as AndroidColor
import android.os.Bundle
import android.Manifest
import android.os.Build
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.samir.galxplay.data.SavedMediaStore
import com.samir.galxplay.data.WatchHistoryEntry
import com.samir.galxplay.data.WatchHistoryStore
import com.samir.galxplay.download.GalxDownloadEngine
import com.samir.galxplay.domain.model.Episode
import com.samir.galxplay.domain.model.HomeSection
import com.samir.galxplay.domain.model.MediaItem
import com.samir.galxplay.domain.model.MediaType
import com.samir.galxplay.domain.model.ProviderInfo
import com.samir.galxplay.domain.model.ProviderStatus
import com.samir.galxplay.domain.model.StreamSource
import com.samir.galxplay.engine.DeepProviderTestReport
import com.samir.galxplay.engine.SavedRepoSource
import com.samir.galxplay.engine.ProviderRepository
import com.samir.galxplay.ui.components.GalaxyBackground
import com.samir.galxplay.ui.components.GlassCard
import com.samir.galxplay.ui.components.GalxTab
import com.samir.galxplay.ui.components.GlassBottomBar
import com.samir.galxplay.ui.components.ProviderDropdownOverlay
import com.samir.galxplay.ui.player.ExternalPlayerLauncher
import com.samir.galxplay.ui.player.GalxPlayerScreen
import com.samir.galxplay.ui.screens.CatalogGridScreen
import com.samir.galxplay.ui.screens.GalaxyDrawerPanel
import com.samir.galxplay.ui.screens.HomeScreen
import com.samir.galxplay.ui.screens.MeScreen
import com.samir.galxplay.ui.screens.MediaDetailsScreen
import com.samir.galxplay.ui.screens.OfflineScreen
import com.samir.galxplay.ui.screens.ProvidersHubScreen
import com.samir.galxplay.ui.screens.SavedScreen
import com.samir.galxplay.ui.screens.SearchScreen
import com.samir.galxplay.ui.theme.GalxColors
import com.samir.galxplay.ui.theme.BodyFontFamily
import com.samir.galxplay.ui.theme.GalxPlayTheme
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

private data class PlaybackSession(
    val mediaItem: MediaItem,
    val title: String,
    val activeStream: StreamSource,
    val allStreams: List<StreamSource>,
    val episodes: List<Episode> = emptyList(),
    val currentEpisode: Episode? = null,
    val initialPositionMs: Long = 0L,
    val offlineCacheKey: String? = null
)

private data class ActiveCatalog(
    val title: String,
    val categoryId: String,
    val initialItems: List<MediaItem> = emptyList(),
    val subtitle: String = ""
)

class MainActivity : ComponentActivity() {
    private var incomingLocalVideoUri by mutableStateOf<android.net.Uri?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (intent?.action == android.content.Intent.ACTION_VIEW && intent.data != null) {
            incomingLocalVideoUri = intent.data
        }
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        setContent {
            GalxPlayTheme {
                GalxPlayRoot(
                    incomingLocalVideoUri = incomingLocalVideoUri,
                    onConsumeIncomingVideo = { incomingLocalVideoUri = null }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        com.samir.galxplay.data.GalxAnalyticsManager.onAppResumed(this)
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.action == android.content.Intent.ACTION_VIEW && intent.data != null) {
            incomingLocalVideoUri = intent.data
        }
    }
}

private fun resolveDisplayNameForUri(context: Context, uri: android.net.Uri): String {
    val queried = runCatching {
        context.contentResolver.query(
            uri,
            arrayOf(android.provider.OpenableColumns.DISPLAY_NAME),
            null,
            null,
            null
        )?.use { cursor ->
            if (cursor.moveToFirst()) cursor.getString(0) else null
        }
    }.getOrNull()
    val raw = queried?.takeIf { it.isNotBlank() }
        ?: uri.lastPathSegment?.substringAfterLast('/')
        ?: "Local Video"
    return raw.substringBeforeLast('.').ifBlank { raw }
}

@Composable
private fun GalxPlayRoot(
    incomingLocalVideoUri: android.net.Uri? = null,
    onConsumeIncomingVideo: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs = remember { context.getSharedPreferences("galxplay_prefs", Context.MODE_PRIVATE) }
    val repository = remember {
        ProviderRepository(storageDir = File(context.filesDir, "galxplay_providers"))
    }
    val savedStore = remember {
        SavedMediaStore(storageFile = File(context.filesDir, "galxplay_saved.json"))
    }
    val downloadEngine = remember(context) { GalxDownloadEngine.getInstance(context) }
    LaunchedEffect(repository, downloadEngine) {
        downloadEngine.onRefreshDownloadStream = { rec ->
            val pid = rec.mediaItem.providerId
            val targetUrl = rec.episode?.url?.takeIf { it.isNotBlank() } ?: rec.mediaItem.url
            if (pid.isBlank() || pid == "local_storage" || targetUrl.isBlank()) {
                null
            } else {
                val freshStreams = runCatching {
                    repository.loadStreams(pid, targetUrl, isDownload = true)
                }.getOrDefault(emptyList())
                GalxDownloadEngine.pickRefreshedDownloadStream(freshStreams, rec.stream)
            }
        }
    }
    val watchHistoryStore = remember {
        WatchHistoryStore(storageFile = File(context.filesDir, "galxplay_watch_history.json"))
    }
    val galxShelfStore = remember {
        com.samir.galxplay.shelf.GalxShelfStore(storageFile = File(context.filesDir, "galxplay_shelf.json"))
    }
    val cinemaTicketStore = remember {
        com.samir.galxplay.data.CinemaTicketStore(storageFile = File(context.filesDir, "galxplay_tickets.json"))
    }
    val metadataEnricher = remember {
        com.samir.galxplay.engine.CinemetaMetadataEnricher()
    }

    // Provider state
    var storedProviders by remember { mutableStateOf(repository.listProviders()) }
    var savedRepos by remember { mutableStateOf(repository.listSavedRepos()) }
    var activeProviderId by remember { mutableStateOf(repository.getActiveProvider()?.id) }
    var testingProviderId by remember { mutableStateOf<String?>(null) }
    var installingCatalogKey by remember { mutableStateOf<String?>(null) }
    var isPluginBusy by remember { mutableStateOf(false) }
    var isSyncingRepos by remember { mutableStateOf(false) }
    var batchTestProgress by remember { mutableStateOf<String?>(null) }
    var activeTestReport by remember { mutableStateOf<DeepProviderTestReport?>(null) }

    // Live Home & Watch History state
    var homeSections by remember { mutableStateOf<List<HomeSection>>(emptyList()) }
    var continueWatching by remember { mutableStateOf(watchHistoryStore.listContinueWatching()) }
    var isHomeLoading by remember { mutableStateOf(false) }
    var homeError by remember { mutableStateOf<String?>(null) }
    var homeRefreshTick by remember { mutableIntStateOf(0) }
    val homeMemoryCache = remember { mutableMapOf<String, Pair<Long, List<HomeSection>>>() }
    val homeCacheTtlMs = 5L * 60L * 1000L

    // Live Search state
    var searchQuery by remember { mutableStateOf("") }
    var searchProviderId by remember { mutableStateOf<String?>(null) }
    var searchResults by remember { mutableStateOf<List<MediaItem>>(emptyList()) }
    var isSearching by remember { mutableStateOf(false) }
    var searchError by remember { mutableStateOf<String?>(null) }
    var searchSubmitTick by remember { mutableIntStateOf(0) }
    var searchHistory by remember { mutableStateOf(loadSearchHistory(prefs)) }
    val recordSearchHistory: (String) -> Unit = { raw ->
        val clean = raw.trim()
        if (clean.length >= 2) {
            val updated = (listOf(clean) + searchHistory.filterNot { it.equals(clean, ignoreCase = true) }).take(12)
            searchHistory = updated
            saveSearchHistory(prefs, updated)
        }
    }

    // Live Details, Streams & Player state
    var selectedMedia by remember { mutableStateOf<MediaItem?>(null) }
    var detailItem by remember { mutableStateOf<MediaItem?>(null) }
    var detailEpisodes by remember { mutableStateOf<List<Episode>>(emptyList()) }
    var isLoadingDetails by remember { mutableStateOf(false) }
    var detailsError by remember { mutableStateOf<String?>(null) }
    var isResolvingStreams by remember { mutableStateOf(false) }
    var resumingTitle by remember { mutableStateOf<String?>(null) }
    val downloadItems by downloadEngine.items.collectAsState()
    val maxParallelDownloads by downloadEngine.maxParallelDownloadsFlow.collectAsState()
    var isDownloadQueueMode by remember { mutableStateOf(false) }
    var isSwitchingEpisode by remember { mutableStateOf(false) }
    var streamDialogTitle by remember { mutableStateOf<String?>(null) }
    var streamDialogEpisode by remember { mutableStateOf<Episode?>(null) }
    var resolvedStreams by remember { mutableStateOf<List<StreamSource>?>(null) }
    var playbackSession by remember { mutableStateOf<PlaybackSession?>(null) }

    // Navigation & Preferences state
    var selectedTab by remember { mutableStateOf(GalxTab.HOME) }
    var showPluginsHub by remember { mutableStateOf(false) }
    var showGalxShelf by remember { mutableStateOf(false) }
    var cinemaTickets by remember { mutableStateOf(cinemaTicketStore.listTickets()) }
    var showTicketBox by remember { mutableStateOf(false) }
    val mangaAppContext = androidx.compose.ui.platform.LocalContext.current
    val mangaLibraryStore = remember(mangaAppContext) { com.samir.galxplay.data.MangaLibraryStore(mangaAppContext) }
    var mangaLibraryState by remember { mutableStateOf(mangaLibraryStore.load()) }
    var showMangaVerse by remember { mutableStateOf(false) }
    val videoProviders = remember(storedProviders) { storedProviders.filter { !it.isManga } }
    val mangaProviders = remember(storedProviders) { storedProviders.filter { it.isManga } }
    var showMoodPicker by remember { mutableStateOf(false) }
    var smartFallbackOffer by remember { mutableStateOf<com.samir.galxplay.engine.SmartFallbackResult?>(null) }
    var isSearchingFallback by remember { mutableStateOf(false) }
    var pendingTicketClaim by remember { mutableStateOf<com.samir.galxplay.ui.ticket.TicketClaimPrompt?>(null) }
    var playbackFinishedForTicket by remember { mutableStateOf(false) }
    var showProviderDropdown by remember { mutableStateOf(false) }
    var isDrawerOpen by remember { mutableStateOf(false) }
    var drawerFilter by remember { mutableStateOf<String?>(null) }
    var activeCatalog by remember { mutableStateOf<ActiveCatalog?>(null) }
    var catalogItems by remember { mutableStateOf<List<MediaItem>>(emptyList()) }
    var catalogPage by remember { mutableIntStateOf(1) }
    var isCatalogLoading by remember { mutableStateOf(false) }
    var isCatalogLoadingMore by remember { mutableStateOf(false) }
    var canLoadMoreCatalog by remember { mutableStateOf(false) }
    var catalogError by remember { mutableStateOf<String?>(null) }
    var catalogReloadTick by remember { mutableIntStateOf(0) }
    var savedItems by remember { mutableStateOf(savedStore.listSaved()) }
    var liveSpaceEffects by remember {
        mutableStateOf(prefs.getBoolean("live_space_effects", true))
    }
    var dialFeedbackEnabled by remember {
        mutableStateOf(prefs.getBoolean("dial_feedback_enabled", true))
    }
    var wifiOnlyDownloads by remember {
        mutableStateOf(prefs.getBoolean("wifi_only_downloads", true))
    }
    var useExternalPlayer by remember {
        mutableStateOf(prefs.getBoolean("use_external_player", false))
    }
    var dohMode by remember {
        mutableStateOf(com.samir.galxplay.engine.GalxDnsManager.getMode())
    }
    var cinematicIntroEnabled by remember {
        mutableStateOf(prefs.getBoolean("cinematic_intro_enabled", true))
    }
    var playerSettings by remember {
        mutableStateOf(com.samir.galxplay.data.PlayerPreferencesStore.load(prefs))
    }
    var showIntroOverlay by remember {
        mutableStateOf(prefs.getBoolean("cinematic_intro_enabled", true))
    }
    var askedNotifPermission by remember { mutableStateOf(false) }
    var pendingAppUpdate by remember { mutableStateOf<com.samir.galxplay.data.UpdateCheckResult.UpdateAvailable?>(null) }
    var showAutoUpdateDialog by remember { mutableStateOf(false) }
    var didCheckAutoUpdate by remember { mutableStateOf(false) }
    var remoteNotice by remember { mutableStateOf<com.samir.galxplay.data.RemoteAnnouncement?>(null) }

    val refreshProviderMetaOnly: () -> Unit = {
        storedProviders = repository.listProviders()
        savedRepos = repository.listSavedRepos()
    }

    val refreshProviders: () -> Unit = {
        storedProviders = repository.listProviders()
        savedRepos = repository.listSavedRepos()
        activeProviderId = repository.getActiveProvider()?.id
        homeRefreshTick++
    }

    val refreshWatchHistory: () -> Unit = {
        continueWatching = watchHistoryStore.listContinueWatching()
    }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }
    LaunchedEffect(showIntroOverlay) {
        if (!showIntroOverlay && !askedNotifPermission) {
            askedNotifPermission = true
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }
    LaunchedEffect(Unit) {
        com.samir.galxplay.data.InAppApkUpdater.cleanupOldApks(context)
        com.samir.galxplay.data.GalxAnalyticsManager.initAndPingOnLaunch(context)
        val fetchedNotice = com.samir.galxplay.data.GalxAnalyticsManager.fetchRemoteAnnouncement(context)
        if (fetchedNotice != null) {
            val dismissedId = prefs.getString("dismissed_announcement_id", "").orEmpty()
            if (dismissedId != fetchedNotice.id) {
                remoteNotice = fetchedNotice
            }
        }
    }
    LaunchedEffect(showIntroOverlay) {
        if (!showIntroOverlay && !didCheckAutoUpdate) {
            didCheckAutoUpdate = true
            val cachedTag = prefs.getString("cached_update_tag", "").orEmpty()
            val cachedUrl = prefs.getString("cached_update_url", "").orEmpty()
            val cachedNotes = prefs.getString("cached_update_notes", "").orEmpty()
            val lastCheckMs = prefs.getLong("last_auto_update_check_ms", 0L)
            val nowMs = System.currentTimeMillis()
            if (com.samir.galxplay.data.GalxMaintenanceManager.shouldRunAutoUpdateCheck(lastCheckMs, nowMs)) {
                val res = com.samir.galxplay.data.GalxMaintenanceManager.checkForUpdates()
                if (res is com.samir.galxplay.data.UpdateCheckResult.UpdateAvailable) {
                    prefs.edit()
                        .putLong("last_auto_update_check_ms", nowMs)
                        .putString("cached_update_tag", res.latestVersion)
                        .putString("cached_update_url", res.downloadUrl)
                        .putString("cached_update_notes", res.releaseNotes)
                        .apply()
                    pendingAppUpdate = res
                    val dismissedVer = prefs.getString("dismissed_update_version", "").orEmpty()
                    if (dismissedVer != res.latestVersion) {
                        showAutoUpdateDialog = true
                    }
                } else if (res is com.samir.galxplay.data.UpdateCheckResult.UpToDate) {
                    prefs.edit()
                        .putLong("last_auto_update_check_ms", nowMs)
                        .remove("cached_update_tag")
                        .remove("cached_update_url")
                        .remove("cached_update_notes")
                        .apply()
                    pendingAppUpdate = null
                }
            } else if (cachedTag.isNotBlank() && cachedUrl.isNotBlank() && cachedTag.trimStart('v', 'V') != BuildConfig.VERSION_NAME.trimStart('v', 'V')) {
                val cached = com.samir.galxplay.data.UpdateCheckResult.UpdateAvailable(
                    latestVersion = cachedTag,
                    releaseNotes = cachedNotes,
                    downloadUrl = cachedUrl
                )
                pendingAppUpdate = cached
                val dismissedVer = prefs.getString("dismissed_update_version", "").orEmpty()
                if (dismissedVer != cachedTag) {
                    showAutoUpdateDialog = true
                }
            }
        }
    }
    LaunchedEffect(Unit) {
        val bundledScripts = withContext(Dispatchers.IO) {
            listOf("providers/hdplay4u.js", "providers/hdhub4u.js").mapNotNull { assetPath ->
                try {
                    context.assets.open(assetPath).bufferedReader(Charsets.UTF_8).use { it.readText() }
                } catch (_: Exception) {
                    null
                }
            }
        }
        if (bundledScripts.isNotEmpty()) {
            val changed = repository.ensureBuiltInProviders(
                builtInScripts = bundledScripts,
                preferredDefaultId = "hdplay4u"
            )
            if (changed || storedProviders.isEmpty()) {
                refreshProviders()
            }
            if (repository.listProviders().isEmpty()) {
                repository.lastSeedError?.let { err ->
                    Toast.makeText(context, "Provider init: $err", Toast.LENGTH_LONG).show()
                }
            }
        }
        if (repository.listSavedRepos().isNotEmpty()) {
            isSyncingRepos = true
            try {
                val summary = repository.syncSavedRepos()
                savedRepos = repository.listSavedRepos()
                if (summary.updatedCount > 0 || summary.newlyInstalledCount > 0) {
                    refreshProviders()
                    val parts = buildList {
                        if (summary.updatedCount > 0) add("${summary.updatedCount} updated")
                        if (summary.newlyInstalledCount > 0) add("${summary.newlyInstalledCount} new")
                    }
                    Toast.makeText(
                        context,
                        "Providers synced (${parts.joinToString(", ")})",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (_: Exception) {
                // Silent background sync on startup
            } finally {
                isSyncingRepos = false
            }
        }
    }
    var activeToast by remember { mutableStateOf<Toast?>(null) }
    val notify: (String) -> Unit = { msg ->
        activeToast?.cancel()
        val t = Toast.makeText(context, msg, Toast.LENGTH_SHORT)
        activeToast = t
        t.show()
    }

    val launchStream: (MediaItem, String, StreamSource, List<StreamSource>, List<Episode>, Episode?) -> Unit =
        { mediaItem, title, chosen, all, episodes, episode ->
            val resumeMs = watchHistoryStore.getResumePositionMs(
                providerId = mediaItem.providerId,
                mediaId = mediaItem.id,
                episodeId = episode?.id
            )
            if (useExternalPlayer) {
                ExternalPlayerLauncher.open(context, title, chosen)
                    .onFailure { err ->
                        notify(err.message ?: "Could not open external player")
                    }
            } else {
                playbackSession = PlaybackSession(
                    mediaItem = mediaItem,
                    title = title,
                    activeStream = chosen,
                    allStreams = all.ifEmpty { listOf(chosen) },
                    episodes = episodes,
                    currentEpisode = episode,
                    initialPositionMs = resumeMs
                )
            }
        }

    // Automatically load live Home feed whenever the active provider changes or refreshes
    LaunchedEffect(activeProviderId, homeRefreshTick) {
        val pid = activeProviderId
        if (pid.isNullOrBlank()) {
            homeSections = emptyList()
            homeError = null
            isHomeLoading = false
            return@LaunchedEffect
        }
        val cachedEntry = homeMemoryCache[pid]
        if (cachedEntry != null &&
            (System.currentTimeMillis() - cachedEntry.first) < homeCacheTtlMs &&
            cachedEntry.second.isNotEmpty()
        ) {
            homeSections = cachedEntry.second
            homeError = null
            isHomeLoading = false
            return@LaunchedEffect
        }
        homeSections = emptyList()
        isHomeLoading = true
        homeError = null
        try {
            val loadedSections = repository.loadHome(pid, page = 1)
            if (activeProviderId == pid) {
                homeSections = loadedSections
                if (loadedSections.isNotEmpty()) {
                    homeMemoryCache[pid] = System.currentTimeMillis() to loadedSections
                }
            }
            com.samir.galxplay.data.GalxAnalyticsManager.logProviderHealth(
                context = context, providerId = pid, operation = "home",
                success = loadedSections.isNotEmpty(), itemCount = loadedSections.sumOf { it.items.size }
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (activeProviderId == pid) {
                homeSections = emptyList()
                homeError = e.message ?: "Could not load home feed"
            }
            com.samir.galxplay.data.GalxAnalyticsManager.logProviderHealth(
                context = context, providerId = pid, operation = "home",
                success = false, errorHint = e.message
            )
        } finally {
            if (activeProviderId == pid) {
                isHomeLoading = false
            }
        }

        val missingHomePosters = homeSections
            .flatMap { it.items }
            .filter { it.posterUrl.isBlank() }
            .distinctBy { "${it.providerId}:${it.id}:${it.url}" }
            .take(10)
        if (missingHomePosters.isNotEmpty()) {
            try {
                val resolvedPosters = coroutineScope {
                    missingHomePosters.map { mi ->
                        async {
                            val key = "${mi.providerId}:${mi.id}:${mi.url}"
                            key to metadataEnricher.resolveMissingPoster(mi)
                        }
                    }.awaitAll()
                }.mapNotNull { (k, v) -> v?.takeIf { it.isNotBlank() }?.let { k to it } }.toMap()
                if (resolvedPosters.isNotEmpty() && activeProviderId == pid) {
                    val enrichedSections = homeSections.map { sec ->
                        sec.copy(
                            items = sec.items.map { mi ->
                                val fixed = resolvedPosters["${mi.providerId}:${mi.id}:${mi.url}"]
                                if (fixed != null && mi.posterUrl.isBlank()) {
                                    mi.copy(
                                        posterUrl = fixed,
                                        backdropUrl = mi.backdropUrl.ifBlank { fixed }
                                    )
                                } else {
                                    mi
                                }
                            }
                        )
                    }
                    homeSections = enrichedSections
                    if (enrichedSections.isNotEmpty()) {
                        homeMemoryCache[pid] = System.currentTimeMillis() to enrichedSections
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Keep home feed smoothly if Cinemeta lookup fails
            }
        }
    }

    // Live Category / See All catalog loader
    LaunchedEffect(activeCatalog, activeProviderId, catalogReloadTick) {
        val cat = activeCatalog
        if (cat == null) {
            catalogItems = emptyList()
            catalogPage = 1
            isCatalogLoading = false
            isCatalogLoadingMore = false
            canLoadMoreCatalog = false
            catalogError = null
            return@LaunchedEffect
        }
        val pid = activeProviderId
        catalogItems = cat.initialItems
        catalogPage = 1
        catalogError = null
        isCatalogLoadingMore = false
        if (pid.isNullOrBlank()) {
            isCatalogLoading = false
            canLoadMoreCatalog = false
            return@LaunchedEffect
        }
        isCatalogLoading = true
        try {
            val fetched = repository.loadCategory(pid, cat.categoryId, page = 1)
            if (fetched == null) {
                if (cat.initialItems.isNotEmpty()) {
                    catalogItems = cat.initialItems
                } else {
                    catalogItems = homeSections
                        .flatMap { it.items }
                        .distinctBy { "${it.providerId}:${it.id}:${it.url}" }
                        .filter { item ->
                            item.genres.any { it.equals(cat.title, ignoreCase = true) } ||
                                item.languages.any { cat.title.startsWith(it, ignoreCase = true) } ||
                                item.title.contains(cat.title, ignoreCase = true)
                        }
                }
                canLoadMoreCatalog = false
            } else {
                val merged = if (fetched.isNotEmpty()) fetched else cat.initialItems
                catalogItems = merged.distinctBy { "${it.providerId}:${it.id}:${it.url}" }
                canLoadMoreCatalog = fetched.isNotEmpty()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (catalogItems.isEmpty()) {
                catalogError = e.message ?: "Could not load ${cat.title}"
            } else {
                notify(e.message ?: "Could not refresh ${cat.title}")
            }
            canLoadMoreCatalog = false
        } finally {
            isCatalogLoading = false
        }
    }

    val loadMoreCatalog: () -> Unit = {
        val cat = activeCatalog
        val pid = activeProviderId
        if (cat != null && !pid.isNullOrBlank() && !isCatalogLoadingMore && !isCatalogLoading && canLoadMoreCatalog) {
            scope.launch {
                isCatalogLoadingMore = true
                try {
                    val nextPage = catalogPage + 1
                    val more = repository.loadCategory(pid, cat.categoryId, page = nextPage)
                    if (more.isNullOrEmpty()) {
                        canLoadMoreCatalog = false
                        notify("No more titles in ${cat.title}")
                    } else {
                        val merged = (catalogItems + more).distinctBy { "${it.providerId}:${it.id}:${it.url}" }
                        if (merged.size > catalogItems.size) {
                            catalogItems = merged
                            catalogPage = nextPage
                            canLoadMoreCatalog = true
                        } else {
                            canLoadMoreCatalog = false
                            notify("All titles loaded")
                        }
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    notify(e.message ?: "Could not load more titles")
                } finally {
                    isCatalogLoadingMore = false
                }
            }
        }
    }

    // Live debounced Search across All Video Providers or a user-selected video provider
    LaunchedEffect(searchQuery, searchProviderId, activeProviderId, videoProviders, searchSubmitTick) {
        val rawTrimmed = searchQuery.trim()
        if (rawTrimmed.isEmpty() || videoProviders.isEmpty()) {
            searchResults = emptyList()
            searchError = null
            isSearching = false
            return@LaunchedEffect
        }
        val effectiveScopeId = searchProviderId?.takeIf { id -> videoProviders.any { it.id == id } }
        if (searchProviderId != null && effectiveScopeId == null) {
            searchProviderId = null
        }

        val normalizedQuery = rawTrimmed
            .replace('\u2019', '\'')
            .replace('\u2018', '\'')
            .replace('\u201C', '"')
            .replace('\u201D', '"')
            .replace(Regex("\\s+"), " ")
            .trim()
        val apostropheFreeQuery = normalizedQuery.replace("'", "").replace(Regex("\\s+"), " ").trim()

        delay(380L)
        isSearching = true
        searchError = null
        try {
            val targetIds = if (effectiveScopeId == null) {
                videoProviders.map { it.id }
            } else {
                listOf(effectiveScopeId)
            }

            var lastFailure: String? = null
            val perProviderResults = coroutineScope {
                targetIds.map { pid ->
                    async {
                        try {
                            var found = repository.search(pid, normalizedQuery, page = 1)
                            if (found.isEmpty() && apostropheFreeQuery.isNotBlank() && apostropheFreeQuery != normalizedQuery) {
                                found = repository.search(pid, apostropheFreeQuery, page = 1)
                            }
                            com.samir.galxplay.data.GalxAnalyticsManager.logProviderHealth(
                                context = context, providerId = pid, operation = "search",
                                success = true, itemCount = found.size
                            )
                            found to null
                        } catch (e: CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            com.samir.galxplay.data.GalxAnalyticsManager.logProviderHealth(
                                context = context, providerId = pid, operation = "search",
                                success = false, errorHint = e.message
                            )
                            emptyList<MediaItem>() to (e.message ?: "Search failed")
                        }
                    }
                }.awaitAll()
            }

            val combined = mutableListOf<MediaItem>()
            for ((items, err) in perProviderResults) {
                combined.addAll(items)
                if (err != null) lastFailure = err
            }

            val deduped = combined.distinctBy { "${it.providerId}:${it.id}:${it.url}" }
            val queryWordCount = normalizedQuery
                .replace("'", "")
                .replace(Regex("[^a-zA-Z0-9]+"), " ")
                .trim()
                .split(" ")
                .count { it.isNotEmpty() }

            val scored = deduped.mapIndexed { idx, item ->
                val titleScore = scoreSearchMatch(item.title, normalizedQuery)
                val metaText = (item.genres + item.languages).joinToString(" ")
                val metaScore = if (metaText.isNotBlank()) scoreSearchMatch(metaText, normalizedQuery) else 0
                val relevanceScore = maxOf(titleScore, if (metaScore >= 60) 70 else 0)
                val bonus = (if (item.posterUrl.isNotBlank()) 10 else 0) +
                    (if (item.providerId == activeProviderId) 5 else 0)
                val rankScore = relevanceScore * 100 + bonus * 10 - idx.coerceAtMost(99)
                Triple(item, relevanceScore, rankScore)
            }
            val keepAllResults = effectiveScopeId != null || queryWordCount <= 1
            val matchedOnly = scored.filter { it.second >= 60 }
            val ordered = (if (!keepAllResults && matchedOnly.isNotEmpty()) matchedOnly else scored)
                .sortedByDescending { it.third }
                .map { it.first }
            searchResults = ordered
            if (searchResults.isEmpty() && lastFailure != null) {
                searchError = lastFailure
            }
        } catch (e: CancellationException) {
            throw e
        } finally {
            isSearching = false
        }

        val missingSearchPosters = searchResults
            .filter { it.posterUrl.isBlank() }
            .take(8)
        if (missingSearchPosters.isNotEmpty()) {
            try {
                val resolvedPosters = coroutineScope {
                    missingSearchPosters.map { mi ->
                        async {
                            val key = "${mi.providerId}:${mi.id}:${mi.url}"
                            key to metadataEnricher.resolveMissingPoster(mi)
                        }
                    }.awaitAll()
                }.mapNotNull { (k, v) -> v?.takeIf { it.isNotBlank() }?.let { k to it } }.toMap()
                if (resolvedPosters.isNotEmpty()) {
                    searchResults = searchResults.map { mi ->
                        val fixed = resolvedPosters["${mi.providerId}:${mi.id}:${mi.url}"]
                        if (fixed != null && mi.posterUrl.isBlank()) {
                            mi.copy(
                                posterUrl = fixed,
                                backdropUrl = mi.backdropUrl.ifBlank { fixed }
                            )
                        } else {
                            mi
                        }
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Keep search results smoothly if Cinemeta lookup fails
            }
        }
    }

    // Load live MediaDetails & Episodes whenever a title is opened
    LaunchedEffect(selectedMedia) {
        val current = selectedMedia
        if (current == null) {
            detailItem = null
            detailEpisodes = emptyList()
            detailsError = null
            isLoadingDetails = false
            resolvedStreams = null
            streamDialogTitle = null
            streamDialogEpisode = null
            return@LaunchedEffect
        }
        detailItem = current
        detailEpisodes = emptyList()
        detailsError = null
        resolvedStreams = null
        streamDialogTitle = null
        streamDialogEpisode = null

        val pid = current.providerId.takeIf { id -> storedProviders.any { it.id == id } }
            ?: activeProviderId
            ?: return@LaunchedEffect

        isLoadingDetails = true
        var baseDetail = current
        var baseEpisodes = emptyList<Episode>()
        try {
            val loaded = repository.loadDetails(pid, current.url)
            val merged = loaded.item.copy(
                posterUrl = loaded.item.posterUrl.ifBlank { current.posterUrl },
                backdropUrl = loaded.item.backdropUrl.ifBlank { current.backdropUrl },
                year = loaded.item.year.ifBlank { current.year },
                quality = loaded.item.quality.ifBlank { current.quality },
                rating = loaded.item.rating.ifBlank { current.rating },
                synopsis = loaded.item.synopsis.ifBlank { current.synopsis },
                genres = loaded.item.genres.ifEmpty { current.genres },
                languages = loaded.item.languages.ifEmpty { current.languages },
                providerId = pid
            )
            baseDetail = merged
            baseEpisodes = loaded.episodes
            detailItem = merged
            detailEpisodes = loaded.episodes
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            detailsError = e.message ?: "Provider did not return extra details"
        } finally {
            isLoadingDetails = false
        }

        // Universal free metadata enrichment (IMDb rating, cast, directors, runtime, 16:9 episode stills)
        try {
            val enriched = metadataEnricher.enrich(baseDetail, baseEpisodes)
            detailItem = enriched.item
            detailEpisodes = enriched.episodes
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Keep provider metadata cleanly if Cinemeta is unreachable
        }
    }

    val jsFilePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            isPluginBusy = true
            try {
                val scriptText = withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.use { stream ->
                        val bytes = stream.readBytes()
                        if (bytes.size > ProviderRepository.MAX_SCRIPT_BYTES) {
                            throw IllegalArgumentException("Script file exceeds 512 KB limit.")
                        }
                        String(bytes, Charsets.UTF_8)
                    } ?: throw IllegalStateException("Could not read selected file.")
                }
                val installed = repository.importFromScript(scriptText, sourceUrl = uri.toString())
                refreshProviders()
                notify("Imported ${installed.name} (${installed.version})")
            } catch (e: Exception) {
                notify(e.message ?: "Import failed")
            } finally {
                isPluginBusy = false
            }
        }
    }

    val launchLocalVideoUri: (android.net.Uri) -> Unit = { uri ->
        runCatching {
            context.contentResolver.takePersistableUriPermission(
                uri,
                android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        }
        val cleanName = resolveDisplayNameForUri(context, uri)
        val localItem = MediaItem(
            id = "local_${uri.toString().hashCode()}",
            title = cleanName,
            url = uri.toString(),
            posterUrl = "",
            type = MediaType.MOVIE,
            quality = "LOCAL",
            providerId = "local_storage"
        )
        val localStream = StreamSource(
            url = uri.toString(),
            quality = "Local",
            isHls = uri.toString().contains(".m3u8", ignoreCase = true)
        )
        playbackSession = PlaybackSession(
            mediaItem = localItem,
            title = cleanName,
            activeStream = localStream,
            allStreams = listOf(localStream)
        )
    }

    val localVideoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            launchLocalVideoUri(uri)
        }
    }

    LaunchedEffect(incomingLocalVideoUri) {
        val uri = incomingLocalVideoUri ?: return@LaunchedEffect
        onConsumeIncomingVideo()
        launchLocalVideoUri(uri)
    }

    val backupExportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            try {
                val payload = withContext(Dispatchers.IO) {
                    val savedFile = File(context.filesDir, "galxplay_saved.json")
                    val historyFile = File(context.filesDir, "galxplay_watch_history.json")
                    val shelfFile = File(context.filesDir, "galxplay_shelf.json")
                    val pinsFile = File(context.filesDir, "galxplay_scene_pins.json")
                    val ticketsFile = File(context.filesDir, "galxplay_tickets.json")
                    val root = org.json.JSONObject()
                    root.put("schemaVersion", 2)
                    root.put("exportedAtMs", System.currentTimeMillis())
                    root.put("savedRaw", if (savedFile.exists()) savedFile.readText(Charsets.UTF_8) else "[]")
                    root.put("historyRaw", if (historyFile.exists()) historyFile.readText(Charsets.UTF_8) else "{}")
                    root.put("shelfRaw", if (shelfFile.exists()) shelfFile.readText(Charsets.UTF_8) else "{}")
                    root.put("pinsRaw", if (pinsFile.exists()) pinsFile.readText(Charsets.UTF_8) else "[]")
                    root.put("ticketsRaw", if (ticketsFile.exists()) ticketsFile.readText(Charsets.UTF_8) else "[]")
                    val histArr = org.json.JSONArray()
                    searchHistory.forEach { histArr.put(it) }
                    root.put("searchHistory", histArr)
                    val prefObj = org.json.JSONObject().apply {
                        put("live_space_effects", liveSpaceEffects)
                        put("dial_feedback_enabled", dialFeedbackEnabled)
                        put("wifi_only_downloads", wifiOnlyDownloads)
                        put("use_external_player", useExternalPlayer)
                        put("cinematic_intro_enabled", cinematicIntroEnabled)
                        put("player_default_resize_mode", playerSettings.defaultResizeMode)
                        put("player_default_landscape", playerSettings.defaultLandscape)
                        put("player_seek_step_sec", playerSettings.seekStepSeconds)
                        put("player_preferred_audio", playerSettings.preferredAudioLanguage)
                        put("player_auto_next_episode", playerSettings.autoNextEpisode)
                        put("player_default_quality", playerSettings.defaultStreamQuality)
                        put("player_auto_skip_intro", playerSettings.autoSkipIntro)
                        put("player_video_enhance", playerSettings.videoEnhancePreset)
                        put("player_hide_adult_history", playerSettings.hideAdultHistory)
                    }
                    root.put("preferences", prefObj)
                    val reposArr = org.json.JSONArray()
                    repository.listSavedRepos().forEach { r ->
                        reposArr.put(
                            org.json.JSONObject().apply {
                                put("url", r.url)
                                put("name", r.name)
                            }
                        )
                    }
                    root.put("savedRepos", reposArr)
                    val overridesObj = org.json.JSONObject()
                    repository.listProviders().forEach { p ->
                        val ov = p.baseUrlOverride?.trim().orEmpty()
                        if (ov.isNotBlank()) overridesObj.put(p.id, ov)
                    }
                    root.put("domainOverrides", overridesObj)
                    activeProviderId?.takeIf { it.isNotBlank() }?.let { root.put("activeProviderId", it) }
                    root.toString(2)
                }
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(payload.toByteArray(Charsets.UTF_8))
                    } ?: throw IllegalStateException("Could not write backup file")
                }
                notify("Backup exported successfully")
            } catch (e: Exception) {
                notify("Backup failed: ${e.message ?: "Unknown error"}")
            }
        }
    }

    val backupImportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            try {
                val raw = withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.use {
                        String(it.readBytes(), Charsets.UTF_8)
                    } ?: throw IllegalStateException("Could not read backup file")
                }
                val root = org.json.JSONObject(raw)
                withContext(Dispatchers.IO) {
                    val savedRaw = root.optString("savedRaw", "")
                    if (savedRaw.trim().startsWith("[")) {
                        File(context.filesDir, "galxplay_saved.json").writeText(savedRaw, Charsets.UTF_8)
                    }
                    val historyRaw = root.optString("historyRaw", "")
                    if (historyRaw.trim().startsWith("{")) {
                        File(context.filesDir, "galxplay_watch_history.json").writeText(historyRaw, Charsets.UTF_8)
                    }
                    val shelfRaw = root.optString("shelfRaw", "")
                    if (shelfRaw.trim().startsWith("{")) {
                        File(context.filesDir, "galxplay_shelf.json").writeText(shelfRaw, Charsets.UTF_8)
                    }
                    val pinsRaw = root.optString("pinsRaw", "")
                    if (pinsRaw.trim().startsWith("[")) {
                        File(context.filesDir, "galxplay_scene_pins.json").writeText(pinsRaw, Charsets.UTF_8)
                    }
                    val ticketsRaw = root.optString("ticketsRaw", "")
                    if (ticketsRaw.trim().startsWith("[")) {
                        File(context.filesDir, "galxplay_tickets.json").writeText(ticketsRaw, Charsets.UTF_8)
                    }
                }
                val histArr = root.optJSONArray("searchHistory")
                if (histArr != null) {
                    val restored = mutableListOf<String>()
                    for (i in 0 until histArr.length()) {
                        val term = histArr.optString(i).trim()
                        if (term.isNotEmpty() && restored.none { it.equals(term, ignoreCase = true) }) {
                            restored.add(term)
                        }
                    }
                    searchHistory = restored.take(12)
                    saveSearchHistory(prefs, searchHistory)
                }
                val prefObj = root.optJSONObject("preferences")
                if (prefObj != null) {
                    liveSpaceEffects = prefObj.optBoolean("live_space_effects", liveSpaceEffects)
                    dialFeedbackEnabled = prefObj.optBoolean("dial_feedback_enabled", dialFeedbackEnabled)
                    wifiOnlyDownloads = prefObj.optBoolean("wifi_only_downloads", wifiOnlyDownloads)
                    useExternalPlayer = prefObj.optBoolean("use_external_player", useExternalPlayer)
                    cinematicIntroEnabled = prefObj.optBoolean("cinematic_intro_enabled", cinematicIntroEnabled)
                    prefs.edit()
                        .putBoolean("live_space_effects", liveSpaceEffects)
                        .putBoolean("dial_feedback_enabled", dialFeedbackEnabled)
                        .putBoolean("wifi_only_downloads", wifiOnlyDownloads)
                        .putBoolean("use_external_player", useExternalPlayer)
                        .putBoolean("cinematic_intro_enabled", cinematicIntroEnabled)
                        .apply()
                    val restoredPlayer = com.samir.galxplay.data.PlayerSettings(
                        defaultResizeMode = prefObj.optInt("player_default_resize_mode", playerSettings.defaultResizeMode),
                        defaultLandscape = prefObj.optBoolean("player_default_landscape", playerSettings.defaultLandscape),
                        seekStepSeconds = prefObj.optInt("player_seek_step_sec", playerSettings.seekStepSeconds),
                        preferredAudioLanguage = prefObj.optString("player_preferred_audio", playerSettings.preferredAudioLanguage),
                        autoNextEpisode = prefObj.optBoolean("player_auto_next_episode", playerSettings.autoNextEpisode),
                        defaultStreamQuality = prefObj.optString("player_default_quality", playerSettings.defaultStreamQuality),
                        autoSkipIntro = prefObj.optBoolean("player_auto_skip_intro", playerSettings.autoSkipIntro),
                        videoEnhancePreset = prefObj.optString("player_video_enhance", playerSettings.videoEnhancePreset),
                        hideAdultHistory = prefObj.optBoolean("player_hide_adult_history", playerSettings.hideAdultHistory)
                    )
                    playerSettings = restoredPlayer
                    com.samir.galxplay.data.PlayerPreferencesStore.save(prefs, restoredPlayer)
                }
                val repoUrlsToRestore = mutableListOf<String>()
                val savedReposArr = root.optJSONArray("savedRepos")
                if (savedReposArr != null) {
                    for (i in 0 until savedReposArr.length()) {
                        val el = savedReposArr.opt(i)
                        val rUrl = when (el) {
                            is org.json.JSONObject -> el.optString("url", "").trim()
                            is String -> el.trim()
                            else -> ""
                        }
                        if (rUrl.isNotBlank()) repoUrlsToRestore.add(rUrl)
                    }
                }
                val overridesToRestore = linkedMapOf<String, String>()
                val overridesJson = root.optJSONObject("domainOverrides")
                if (overridesJson != null) {
                    val keys = overridesJson.keys()
                    while (keys.hasNext()) {
                        val k = keys.next()
                        val v = overridesJson.optString(k, "").trim()
                        if (k.isNotBlank() && v.isNotBlank()) overridesToRestore[k] = v
                    }
                }
                val restoredActiveId = root.optString("activeProviderId", "").takeIf { it.isNotBlank() }
                if (repoUrlsToRestore.isNotEmpty() || overridesToRestore.isNotEmpty() || restoredActiveId != null) {
                    repository.restoreBackupProviderConfig(
                        repoUrls = repoUrlsToRestore,
                        domainOverrides = overridesToRestore,
                        preferredActiveId = restoredActiveId
                    )
                    refreshProviders()
                }
                savedItems = savedStore.listSaved()
                refreshWatchHistory()
                notify("Backup restored successfully")
            } catch (e: Exception) {
                notify("Restore failed: ${e.message ?: "Invalid backup file"}")
            }
        }
    }

    val dropdownProviders: List<ProviderInfo> = remember(videoProviders) {
        if (videoProviders.isNotEmpty()) {
            videoProviders.map { it.toProviderInfo() }
        } else {
            listOf(
                ProviderInfo(
                    id = "none",
                    name = "No Plugin",
                    version = "v0",
                    baseUrl = "Import a .js provider in Me",
                    status = ProviderStatus.DISABLED,
                    isBuiltIn = false
                )
            )
        }
    }

    val activeProviderInfo: ProviderInfo = remember(dropdownProviders, activeProviderId) {
        dropdownProviders.firstOrNull { it.id == activeProviderId } ?: dropdownProviders.first()
    }

    val rawDrawerProgress by animateFloatAsState(
        targetValue = if (isDrawerOpen) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = 380f
        ),
        label = "drawerPush"
    )
    val drawerProgress = rawDrawerProgress.coerceIn(0f, 1f)

    val closePlaybackSession: () -> Unit = {
        val finished = playbackSession
        val eligible = playbackFinishedForTicket
        playbackSession = null
        playbackFinishedForTicket = false
        if (finished != null && eligible) {
            val ep = finished.currentEpisode
            val tKey = if (ep != null) {
                "${finished.mediaItem.id}_s${ep.season}_e${ep.number}"
            } else {
                finished.mediaItem.id
            }
            if (!cinemaTicketStore.hasTicketForMediaKey(tKey)) {
                pendingTicketClaim = com.samir.galxplay.ui.ticket.TicketClaimPrompt(
                    mediaKey = tKey,
                    title = finished.mediaItem.title,
                    subtitle = ep?.let { "S${it.season} · E${it.number}" } ?: "",
                    year = finished.mediaItem.year,
                    mediaType = if (finished.mediaItem.type == MediaType.SERIES) "SERIES" else "MOVIE",
                    posterUrl = finished.mediaItem.posterUrl
                )
            }
        }
    }

    LaunchedEffect(playbackSession?.activeStream?.url, playbackSession?.currentEpisode?.id) {
        playbackFinishedForTicket = false
    }

    val homeListState = rememberLazyListState()
    val catalogGridState = rememberLazyGridState()
    var lastBackPressMs by remember { mutableStateOf(0L) }

    LaunchedEffect(activeProviderId) {
        homeListState.scrollToItem(0)
    }
    LaunchedEffect(activeCatalog, activeProviderId) {
        if (activeCatalog != null) {
            catalogGridState.scrollToItem(0)
        }
    }

    BackHandler(enabled = true) {
        when {
            smartFallbackOffer != null -> smartFallbackOffer = null
            pendingTicketClaim != null -> pendingTicketClaim = null
            showMoodPicker -> showMoodPicker = false
            showTicketBox -> showTicketBox = false
            showMangaVerse -> showMangaVerse = false
            playbackSession != null -> closePlaybackSession()
            resolvedStreams != null -> resolvedStreams = null
            showProviderDropdown -> showProviderDropdown = false
            isDrawerOpen -> isDrawerOpen = false
            selectedMedia != null -> selectedMedia = null
            activeCatalog != null -> activeCatalog = null
            showPluginsHub -> showPluginsHub = false
            showGalxShelf -> showGalxShelf = false
            selectedTab != GalxTab.HOME -> selectedTab = GalxTab.HOME
            else -> {
                val now = System.currentTimeMillis()
                if (now - lastBackPressMs <= 2000L) {
                    (context as? android.app.Activity)?.finish()
                } else {
                    lastBackPressMs = now
                    notify("Press back again to exit")
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF03040A),
                        Color(0xFF0B081C),
                        Color(0xFF050E1A)
                    )
                )
            )
    ) {
        if (drawerProgress > 0.01f) {
            GalaxyDrawerPanel(
                selectedFilter = drawerFilter,
                onSelectFilter = { chosen ->
                    if (chosen.isNullOrBlank()) {
                        drawerFilter = null
                        activeCatalog = null
                    } else if (!activeProviderId.isNullOrBlank()) {
                        drawerFilter = null
                        selectedTab = GalxTab.HOME
                        val providerLabel = storedProviders.firstOrNull { it.id == activeProviderId }?.name ?: "Catalog"
                        activeCatalog = ActiveCatalog(
                            title = chosen,
                            categoryId = chosen.lowercase(),
                            subtitle = "$providerLabel · Category"
                        )
                    } else {
                        drawerFilter = chosen
                    }
                },
                onOpenGalxShelf = {
                    isDrawerOpen = false
                    showProviderDropdown = false
                    showGalxShelf = true
                },
                onClose = { isDrawerOpen = false },
                modifier = Modifier.graphicsLayer {
                    translationX = -28.dp.toPx() * (1f - drawerProgress)
                    alpha = drawerProgress
                }
            )
        }

        val safeCorner = (28f * drawerProgress).coerceAtLeast(0f).dp
        val canvasShape = RoundedCornerShape(safeCorner)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationX = drawerProgress * 246.dp.toPx()
                    val scale = 1f - 0.12f * drawerProgress
                    scaleX = scale
                    scaleY = scale
                    shape = canvasShape
                    clip = drawerProgress > 0.005f
                }
                .then(
                    if (drawerProgress > 0.01f) {
                        Modifier.border(
                            width = 1.dp,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.42f * drawerProgress),
                                    GalxColors.NebulaCyan.copy(alpha = 0.34f * drawerProgress),
                                    GalxColors.CosmicViolet.copy(alpha = 0.34f * drawerProgress)
                                )
                            ),
                            shape = canvasShape
                        )
                    } else {
                        Modifier
                    }
                )
        ) {
            GalaxyBackground(liveEffectsEnabled = liveSpaceEffects && playbackSession == null) {
                val activeDetail = detailItem ?: selectedMedia
                when {
                    activeDetail != null -> {
                        val isSaved = savedItems.any {
                            SavedMediaStore.keyFor(it) == SavedMediaStore.keyFor(activeDetail)
                        }
                        val latestHistory = remember(activeDetail, continueWatching) {
                            watchHistoryStore.getLatestEntryForTitle(activeDetail)
                        }
                        MediaDetailsScreen(
                            item = activeDetail,
                            episodes = detailEpisodes,
                            latestHistory = latestHistory,
                            isLoadingDetails = isLoadingDetails,
                            detailsError = detailsError,
                            isResolvingStreams = isResolvingStreams,
                            streamDialogTitle = streamDialogTitle,
                            resolvedStreams = resolvedStreams,
                            isDownloadMode = isDownloadQueueMode,
                            downloads = downloadItems,
                            relatedItems = remember(activeDetail.id, activeDetail.type, activeDetail.genres, homeSections) {
                                val seen = HashSet<String>()
                                homeSections
                                    .asSequence()
                                    .flatMap { it.items.asSequence() }
                                    .filter { it.id != activeDetail.id && seen.add(it.id) }
                                    .sortedByDescending { cand ->
                                        var score = 0
                                        if (cand.type == activeDetail.type) score += 2
                                        if (cand.genres.any { g -> activeDetail.genres.any { ag -> ag.equals(g, ignoreCase = true) } }) score += 3
                                        if (cand.languages.any { l -> activeDetail.languages.any { al -> al.equals(l, ignoreCase = true) } }) score += 1
                                        score
                                    }
                                    .take(12)
                                    .toList()
                            },
                            onOpenRelated = { rel ->
                                detailItem = null
                                selectedMedia = rel
                            },
                            isSaved = isSaved,
                            onToggleSave = {
                                val nowSaved = savedStore.toggle(activeDetail)
                                savedItems = savedStore.listSaved()
                                notify(if (nowSaved) "Added to Saved" else "Removed from Saved")
                            },
                            onResolveStreams = { targetUrl, label, episode ->
                                val pid = activeDetail.providerId.takeIf { id ->
                                    storedProviders.any { it.id == id }
                                } ?: activeProviderId
                                if (pid.isNullOrBlank()) {
                                    notify("Install a .js provider first")
                                } else {
                                    scope.launch {
                                        isResolvingStreams = true
                                        try {
                                            val streams = repository.loadStreams(pid, targetUrl)
                                            com.samir.galxplay.data.GalxAnalyticsManager.logProviderHealth(
                                                context = context, providerId = pid, operation = "streams",
                                                success = streams.isNotEmpty(), itemCount = streams.size
                                            )
                                            when {
                                                streams.isEmpty() -> {
                                                    if (storedProviders.size > 1) {
                                                        notify("No streams here — checking backup provider...")
                                                        isSearchingFallback = true
                                                        val fb = com.samir.galxplay.engine.SmartProviderFallback.findWorkingFallback(
                                                            repository = repository,
                                                            failedProviderId = pid,
                                                            rawTitle = activeDetail.title,
                                                            preferredType = activeDetail.type,
                                                            targetSeason = episode?.season,
                                                            targetEpisodeNumber = episode?.number
                                                        )
                                                        isSearchingFallback = false
                                                        if (fb != null) {
                                                            smartFallbackOffer = fb
                                                        } else {
                                                            notify("No working streams found on backup providers")
                                                        }
                                                    } else {
                                                        notify("No streams returned by provider")
                                                    }
                                                }
                                                streams.size == 1 -> launchStream(
                                                    activeDetail,
                                                    label,
                                                    streams.first(),
                                                    streams,
                                                    detailEpisodes,
                                                    episode
                                                )
                                                else -> {
                                                    isDownloadQueueMode = false
                                                    streamDialogTitle = label
                                                    streamDialogEpisode = episode
                                                    resolvedStreams = streams
                                                }
                                            }
                                        } catch (e: Exception) {
                                            if (storedProviders.size > 1) {
                                                notify("Source failed — checking backup provider...")
                                                isSearchingFallback = true
                                                val fb = com.samir.galxplay.engine.SmartProviderFallback.findWorkingFallback(
                                                    repository = repository,
                                                    failedProviderId = pid,
                                                    rawTitle = activeDetail.title,
                                                    preferredType = activeDetail.type,
                                                    targetSeason = episode?.season,
                                                    targetEpisodeNumber = episode?.number
                                                )
                                                isSearchingFallback = false
                                                if (fb != null) {
                                                    smartFallbackOffer = fb
                                                } else {
                                                    notify(e.message ?: "Stream extraction failed")
                                                }
                                            } else {
                                                notify(e.message ?: "Stream extraction failed")
                                            }
                                        } finally {
                                            isResolvingStreams = false
                                        }
                                    }
                                }
                            },
                            onDismissStreamDialog = {
                                isDownloadQueueMode = false
                                resolvedStreams = null
                                streamDialogEpisode = null
                            },
                            onSelectStream = { stream, playbackTitle ->
                                val all = resolvedStreams.orEmpty().ifEmpty { listOf(stream) }
                                val ep = streamDialogEpisode
                                val queueDownload = isDownloadQueueMode
                                isDownloadQueueMode = false
                                resolvedStreams = null
                                streamDialogEpisode = null
                                if (queueDownload) {
                                    downloadEngine.enqueueDownload(activeDetail, ep, stream)
                                    notify("Download started: ${activeDetail.title}")
                                } else {
                                    launchStream(activeDetail, playbackTitle, stream, all, detailEpisodes, ep)
                                }
                            },
                            onStartDownload = { stream, streamKeys, estimatedBytes ->
                                val ep = streamDialogEpisode
                                isDownloadQueueMode = false
                                resolvedStreams = null
                                streamDialogEpisode = null
                                downloadEngine.enqueueDownload(
                                    mediaItem = activeDetail,
                                    episode = ep,
                                    stream = stream,
                                    streamKeys = streamKeys,
                                    initialEstimatedBytes = estimatedBytes
                                )
                                notify("Downloading ${stream.quality}: ${activeDetail.title}")
                            },
                            onDownloadEpisode = { targetUrl, label, episode ->
                                val pid = activeDetail.providerId.takeIf { id ->
                                    storedProviders.any { it.id == id }
                                } ?: activeProviderId
                                if (pid.isNullOrBlank()) {
                                    notify("Install a .js provider first")
                                } else {
                                    scope.launch {
                                        isResolvingStreams = true
                                        try {
                                            val streams = repository.loadStreams(pid, targetUrl, isDownload = true)
                                            if (streams.isEmpty()) {
                                                notify("No streams returned by provider")
                                            } else {
                                                isDownloadQueueMode = true
                                                streamDialogTitle = label
                                                streamDialogEpisode = episode
                                                resolvedStreams = streams
                                            }
                                        } catch (e: Exception) {
                                            notify(e.message ?: "Could not load download links")
                                        } finally {
                                            isResolvingStreams = false
                                        }
                                    }
                                }
                            },
                            onBatchDownloadEpisodes = { batchEpisodes, preferredQuality ->
                                val pid = activeDetail.providerId.takeIf { id ->
                                    storedProviders.any { it.id == id }
                                } ?: activeProviderId
                                if (pid.isNullOrBlank()) {
                                    notify("Install a .js provider first")
                                } else if (batchEpisodes.isNotEmpty()) {
                                    val targetItem = activeDetail
                                    notify("Queueing ${batchEpisodes.size} episode${if (batchEpisodes.size == 1) "" else "s"} ($preferredQuality)...")
                                    scope.launch {
                                        var queued = 0
                                        var failed = 0
                                        for (ep in batchEpisodes) {
                                            try {
                                                val streams = repository.loadStreams(pid, ep.url, isDownload = true)
                                                val picked = com.samir.galxplay.download.GalxDownloadEngine.pickBestStreamForQuality(
                                                    streams = streams,
                                                    preferredQuality = preferredQuality
                                                )
                                                if (picked != null) {
                                                    val isHls = picked.isHls || picked.url.contains(".m3u8", ignoreCase = true)
                                                    var keys: List<androidx.media3.common.StreamKey> = emptyList()
                                                    var estBytes = -1L
                                                    if (isHls && !preferredQuality.equals("Best", ignoreCase = true)) {
                                                        val inspection = downloadEngine.inspectHlsForBatch(
                                                            stream = picked,
                                                            runtimeHint = targetItem.runtime
                                                        )
                                                        if (inspection != null && inspection.videoOptions.isNotEmpty()) {
                                                            val targetTier = preferredQuality.filter { it.isDigit() }.toIntOrNull() ?: 1080
                                                            val bestOpt = inspection.videoOptions.minByOrNull { opt ->
                                                                kotlin.math.abs(opt.tier - targetTier)
                                                            } ?: inspection.videoOptions.first()
                                                            val defaultAudios = inspection.audioOptions.filter { it.isDefault }.ifEmpty {
                                                                listOfNotNull(inspection.audioOptions.firstOrNull())
                                                            }
                                                            keys = (bestOpt.streamKeys + defaultAudios.flatMap { it.streamKeys } + inspection.subtitleStreamKeys).distinct()
                                                            estBytes = inspection.estimateBytes(bestOpt, defaultAudios)
                                                        }
                                                    }
                                                    downloadEngine.enqueueDownload(
                                                        mediaItem = targetItem,
                                                        episode = ep,
                                                        stream = picked,
                                                        streamKeys = keys,
                                                        initialEstimatedBytes = estBytes
                                                    )
                                                    queued++
                                                } else {
                                                    failed++
                                                }
                                            } catch (_: Exception) {
                                                failed++
                                            }
                                        }
                                        val msg = if (failed == 0) {
                                            "Queued $queued episode${if (queued == 1) "" else "s"} in Turbo mode"
                                        } else {
                                            "Queued $queued/${batchEpisodes.size} episodes ($failed failed)"
                                        }
                                        notify(msg)
                                    }
                                }
                            },
                            onBack = { selectedMedia = null },
                            onNotify = notify
                        )
                    }

                    showPluginsHub -> {
                        ProvidersHubScreen(
                            providers = videoProviders,
                            savedRepos = savedRepos,
                            activeProviderId = activeProviderId,
                            testingProviderId = testingProviderId,
                            installingCatalogKey = installingCatalogKey,
                            isBusy = isPluginBusy,
                            isSyncing = isSyncingRepos,
                            batchTestProgress = batchTestProgress,
                            activeTestReport = activeTestReport,
                            onBack = { showPluginsHub = false },
                            onImportJsClick = {
                                jsFilePicker.launch(arrayOf("*/*"))
                            },
                            onInstallFromUrl = { url ->
                                scope.launch {
                                    isPluginBusy = true
                                    try {
                                        val res = repository.installFromUrl(url)
                                        refreshProviders()
                                        val repoPrefix = res.repoName?.let { "$it: " }.orEmpty()
                                        if (res.failed.isEmpty()) {
                                            notify("${repoPrefix}Installed ${res.installed.size} provider(s)")
                                        } else {
                                            notify("${repoPrefix}Installed ${res.installed.size}, failed ${res.failed.size}")
                                        }
                                    } catch (e: Exception) {
                                        notify(e.message ?: "Install failed")
                                    } finally {
                                        isPluginBusy = false
                                    }
                                }
                            },
                            onInstallFromCatalog = { repoUrl, entry ->
                                scope.launch {
                                    isPluginBusy = true
                                    installingCatalogKey = "$repoUrl|${entry.id}"
                                    try {
                                        val meta = repository.installFromCatalog(repoUrl, entry)
                                        refreshProviders()
                                        notify("Installed ${meta.name} v${meta.version}")
                                    } catch (e: Exception) {
                                        notify(e.message ?: "Install failed")
                                    } finally {
                                        installingCatalogKey = null
                                        isPluginBusy = false
                                    }
                                }
                            },
                            onSyncRepos = {
                                scope.launch {
                                    if (repository.listSavedRepos().isEmpty()) {
                                        notify("No saved repository yet — tap + to add one")
                                        return@launch
                                    }
                                    isSyncingRepos = true
                                    try {
                                        val summary = repository.syncSavedRepos()
                                        if (summary.updatedCount > 0 || summary.newlyInstalledCount > 0) {
                                            refreshProviders()
                                        } else {
                                            refreshProviderMetaOnly()
                                        }
                                        val msg = when {
                                            summary.failedRepos.isNotEmpty() && summary.updatedCount == 0 && summary.newlyInstalledCount == 0 ->
                                                "Sync failed for ${summary.failedRepos.size} repo(s)"
                                            summary.updatedCount == 0 && summary.newlyInstalledCount == 0 ->
                                                "All providers are up to date"
                                            else -> buildList {
                                                if (summary.updatedCount > 0) add("${summary.updatedCount} updated")
                                                if (summary.newlyInstalledCount > 0) add("${summary.newlyInstalledCount} new")
                                            }.joinToString(", ")
                                        }
                                        notify(msg)
                                    } catch (e: Exception) {
                                        notify(e.message ?: "Sync failed")
                                    } finally {
                                        isSyncingRepos = false
                                    }
                                }
                            },
                            onRemoveSavedRepo = { repoUrl ->
                                if (repository.removeSavedRepo(repoUrl)) {
                                    savedRepos = repository.listSavedRepos()
                                    notify("Repository removed")
                                }
                            },
                            onSelectProvider = { id ->
                                if (repository.setActiveProviderId(id)) {
                                    refreshProviders()
                                    val chosen = storedProviders.firstOrNull { it.id == id }
                                    if (chosen != null) notify("Active: ${chosen.name}")
                                }
                            },
                            onTestProvider = { id ->
                                scope.launch {
                                    isPluginBusy = true
                                    testingProviderId = id
                                    batchTestProgress = null
                                    try {
                                        repository.runDeepProviderTest(id) { progress ->
                                            activeTestReport = progress
                                        }
                                        refreshProviderMetaOnly()
                                    } catch (e: Exception) {
                                        notify(e.message ?: "Test failed")
                                    } finally {
                                        testingProviderId = null
                                        isPluginBusy = false
                                    }
                                }
                            },
                            onTestAllProviders = {
                                scope.launch {
                                    val targets = storedProviders.toList()
                                    if (targets.isEmpty()) return@launch
                                    isPluginBusy = true
                                    var passed = 0
                                    var failed = 0
                                    try {
                                        targets.forEachIndexed { idx, meta ->
                                            testingProviderId = meta.id
                                            batchTestProgress = "${idx + 1}/${targets.size}"
                                            val rep = repository.runDeepProviderTest(meta.id) { progress ->
                                                activeTestReport = progress
                                            }
                                            if (rep.passed) passed++ else failed++
                                            refreshProviderMetaOnly()
                                        }
                                        notify("Test All done: $passed passed, $failed failed")
                                    } catch (e: Exception) {
                                        notify(e.message ?: "Batch test interrupted")
                                    } finally {
                                        batchTestProgress = null
                                        testingProviderId = null
                                        isPluginBusy = false
                                    }
                                }
                            },
                            onDismissTestReport = {
                                if (testingProviderId == null) {
                                    activeTestReport = null
                                }
                            },
                            onSaveDomainOverride = { id, newDomain ->
                                scope.launch {
                                    isPluginBusy = true
                                    try {
                                        repository.updateBaseUrlOverride(id, newDomain)
                                        refreshProviders()
                                        notify(
                                            if (newDomain.isBlank()) "Reset to default domain"
                                            else "Updated domain"
                                        )
                                    } catch (e: Exception) {
                                        notify(e.message ?: "Invalid domain")
                                    } finally {
                                        isPluginBusy = false
                                    }
                                }
                            },
                            onUninstallProvider = { id ->
                                if (repository.removeProvider(id)) {
                                    if (activeTestReport?.providerId == id) activeTestReport = null
                                    refreshProviders()
                                    notify("Provider uninstalled")
                                }
                            }
                        )
                    }

                    activeCatalog != null -> {
                        val cat = activeCatalog!!
                        CatalogGridScreen(
                            title = cat.title,
                            subtitle = if (catalogItems.isNotEmpty()) {
                                "${cat.subtitle} · ${catalogItems.size} titles"
                            } else {
                                cat.subtitle
                            },
                            items = catalogItems,
                            isLoading = isCatalogLoading,
                            isLoadingMore = isCatalogLoadingMore,
                            canLoadMore = canLoadMoreCatalog,
                            errorMessage = catalogError,
                            onBack = { activeCatalog = null },
                            onRetry = { catalogReloadTick++ },
                            onLoadMore = loadMoreCatalog,
                            onOpenDetails = {
                                showProviderDropdown = false
                                selectedMedia = it
                            },
                            gridState = catalogGridState,
                            posterStyle = activeProviderInfo.posterStyle
                        )
                    }

                    else -> {
                        Box(modifier = Modifier.fillMaxSize()) {
                            Crossfade(
                                targetState = selectedTab,
                                animationSpec = tween(durationMillis = 160),
                                label = "tabCrossfade"
                            ) { tab ->
                                when (tab) {
                                    GalxTab.HOME -> HomeScreen(
                                        listState = homeListState,
                                        remoteNotice = remoteNotice,
                                        onDismissRemoteNotice = {
                                            remoteNotice?.let { n ->
                                                prefs.edit().putString("dismissed_announcement_id", n.id).apply()
                                            }
                                            remoteNotice = null
                                        },
                                        onRemoteNoticeAction = { n ->
                                            when {
                                                n.ctaAction.equals("providers", ignoreCase = true) -> showPluginsHub = true
                                                n.ctaAction.equals("updates", ignoreCase = true) -> selectedTab = GalxTab.ME
                                                n.ctaAction.startsWith("http", ignoreCase = true) -> {
                                                    runCatching {
                                                        context.startActivity(
                                                            android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(n.ctaAction))
                                                        )
                                                    }
                                                }
                                            }
                                        },
                                        activeProvider = activeProviderInfo,
                                        hasInstalledProvider = storedProviders.isNotEmpty(),
                                        sections = homeSections,
                                        continueWatching = remember(continueWatching, storedProviders, playerSettings.hideAdultHistory) {
                                            if (!playerSettings.hideAdultHistory) continueWatching
                                            else {
                                                val nsfwIds = storedProviders.filter { it.isNsfw }.map { it.id }.toSet()
                                                continueWatching.filterNot { it.mediaItem.providerId in nsfwIds }
                                            }
                                        },
                                        isLoading = isHomeLoading,
                                        errorMessage = homeError,
                                        isProviderDropdownOpen = showProviderDropdown,
                                        dialFeedbackEnabled = dialFeedbackEnabled,
                                        drawerFilter = drawerFilter,
                                        onClearDrawerFilter = { drawerFilter = null },
                                        onOpenDrawer = {
                                            showProviderDropdown = false
                                            isDrawerOpen = true
                                        },
                                        onOpenProviderSwitcher = {
                                            showProviderDropdown = !showProviderDropdown
                                        },
                                        onRefresh = {
                                            activeProviderId?.let { homeMemoryCache.remove(it) }
                                            homeRefreshTick++
                                        },
                                        onOpenPluginsHub = {
                                            showProviderDropdown = false
                                            showPluginsHub = true
                                        },
                                        onResumeWatching = { entry ->
                                            showProviderDropdown = false
                                            if (isResolvingStreams) return@HomeScreen
                                            val pid = entry.mediaItem.providerId.takeIf { id ->
                                                storedProviders.any { it.id == id }
                                            } ?: activeProviderId
                                            if (pid.isNullOrBlank()) {
                                                notify("Install a .js provider first")
                                            } else {
                                                scope.launch {
                                                    isResolvingStreams = true
                                                    resumingTitle = entry.mediaItem.title
                                                    try {
                                                        val eps = if (entry.mediaItem.type == MediaType.SERIES || entry.episodeId != null) {
                                                            runCatching {
                                                                repository.loadDetails(pid, entry.mediaItem.url).episodes
                                                            }.getOrDefault(emptyList())
                                                        } else {
                                                            emptyList()
                                                        }
                                                        val matchedEp = entry.episodeId?.let { eid ->
                                                            eps.firstOrNull { it.id == eid }
                                                                ?: eps.firstOrNull {
                                                                    entry.season != null && entry.episodeNumber != null &&
                                                                        it.season == entry.season && it.number == entry.episodeNumber
                                                                }
                                                                ?: Episode(
                                                                    id = eid,
                                                                    season = entry.season ?: 1,
                                                                    number = entry.episodeNumber ?: 1,
                                                                    title = entry.episodeTitle ?: "Episode ${entry.episodeNumber ?: 1}",
                                                                    url = entry.targetUrl
                                                                )
                                                        }
                                                        val resolvedTarget = matchedEp?.url?.takeIf { it.isNotBlank() } ?: entry.targetUrl
                                                        val streams = repository.loadStreams(pid, resolvedTarget)
                                                        if (streams.isEmpty()) {
                                                            notify("No streams returned by provider")
                                                        } else {
                                                            val title = matchedEp?.let {
                                                                "${entry.mediaItem.title} · S${it.season}E${it.number} ${it.title}"
                                                            } ?: entry.mediaItem.title
                                                            launchStream(
                                                                entry.mediaItem,
                                                                title,
                                                                streams.first(),
                                                                streams,
                                                                eps,
                                                                matchedEp
                                                            )
                                                        }
                                                    } catch (e: CancellationException) {
                                                        throw e
                                                    } catch (e: Exception) {
                                                        notify(e.message ?: "Could not resume stream")
                                                    } finally {
                                                        isResolvingStreams = false
                                                        resumingTitle = null
                                                    }
                                                }
                                            }
                                        },
                                        onRemoveContinueWatching = { entry ->
                                            watchHistoryStore.removeTitle(
                                                entry.mediaItem.providerId,
                                                entry.mediaItem.id
                                            )
                                            refreshWatchHistory()
                                        },
                                        onOpenDetails = {
                                            showProviderDropdown = false
                                            selectedMedia = it
                                        },
                                        onOpenSection = { section ->
                                            showProviderDropdown = false
                                            val catId = section.categoryId.ifBlank { section.title.lowercase() }
                                            activeCatalog = ActiveCatalog(
                                                title = section.title,
                                                categoryId = catId,
                                                initialItems = section.items,
                                                subtitle = activeProviderInfo.name
                                            )
                                        },
                                        onOpenGalxShelf = {
                                            showProviderDropdown = false
                                            showGalxShelf = true
                                        },
                                        onOpenMoodPicker = {
                                            showProviderDropdown = false
                                            showMoodPicker = true
                                        }
                                    )

                                    GalxTab.SEARCH -> SearchScreen(
                                        query = searchQuery,
                                        providers = videoProviders,
                                        selectedSearchProviderId = searchProviderId,
                                        hasInstalledProvider = videoProviders.isNotEmpty(),
                                        isSearching = isSearching,
                                        errorMessage = searchError,
                                        results = searchResults,
                                        searchHistory = searchHistory,
                                        providerNamesById = remember(storedProviders) {
                                            storedProviders.associate { it.id to it.name }
                                        },
                                        onQueryChange = { searchQuery = it },
                                        onSelectSearchProvider = { pickedId ->
                                            searchProviderId = pickedId
                                            if (searchQuery.isNotBlank()) searchSubmitTick++
                                        },
                                        onSubmitSearch = {
                                            recordSearchHistory(searchQuery)
                                            searchSubmitTick++
                                        },
                                        onSelectHistory = { term ->
                                            searchQuery = term
                                            recordSearchHistory(term)
                                            searchSubmitTick++
                                        },
                                        onRemoveHistory = { term ->
                                            val updated = searchHistory.filterNot { it.equals(term, ignoreCase = true) }
                                            searchHistory = updated
                                            saveSearchHistory(prefs, updated)
                                        },
                                        onClearHistory = {
                                            searchHistory = emptyList()
                                            saveSearchHistory(prefs, emptyList())
                                        },
                                        onOpenPluginsHub = { showPluginsHub = true },
                                        onOpenDetails = { item ->
                                            if (searchQuery.isNotBlank()) recordSearchHistory(searchQuery)
                                            selectedMedia = item
                                        }
                                    )

                                    GalxTab.OFFLINE -> OfflineScreen(
                                    downloads = downloadItems,
                                    maxParallelDownloads = maxParallelDownloads,
                                    onChangeMaxParallelDownloads = { slots ->
                                        downloadEngine.setMaxParallelDownloads(slots)
                                    },
                                    onPlayDownload = { dl ->
                                        val resumeMs = watchHistoryStore.getResumePositionMs(
                                            providerId = dl.record.mediaItem.providerId,
                                            mediaId = dl.record.mediaItem.id,
                                            episodeId = dl.record.episode?.id
                                        )
                                        val localUri = downloadEngine.resolveOfflinePlaybackUri(dl.record.downloadId)
                                        val playStream = if (localUri != null) {
                                            dl.record.stream.copy(
                                                url = localUri.toString(),
                                                isHls = false,
                                                headers = emptyMap()
                                            )
                                        } else {
                                            dl.record.stream
                                        }
                                        playbackSession = PlaybackSession(
                                            mediaItem = dl.record.mediaItem,
                                            title = dl.record.displayTitle,
                                            activeStream = playStream,
                                            allStreams = listOf(playStream),
                                            episodes = emptyList(),
                                            currentEpisode = dl.record.episode,
                                            initialPositionMs = resumeMs,
                                            offlineCacheKey = if (localUri != null) null else dl.record.downloadId
                                        )
                                    },
                                    onPauseDownload = { id -> downloadEngine.pauseDownload(id) },
                                    onResumeDownload = { id -> downloadEngine.resumeDownload(id) },
                                    onRemoveDownload = { id ->
                                        downloadEngine.removeDownload(id)
                                        notify("Removed offline download")
                                    },
                                    onPickLocalVideo = { localVideoPickerLauncher.launch(arrayOf("video/*")) }
                                )

                                    GalxTab.SAVED -> SavedScreen(
                                        savedItems = savedItems,
                                        onOpenDetails = { selectedMedia = it }
                                    )

                                    GalxTab.ME -> MeScreen(
                                        savedCount = savedItems.size,
                                        offlineCount = downloadItems.count { it.isCompleted },
                                        providerCount = videoProviders.size,
                                        ticketCount = cinemaTickets.size,
                                        onOpenTicketBox = {
                                            cinemaTickets = cinemaTicketStore.listTickets()
                                            showTicketBox = true
                                        },
                                        mangaSavedCount = mangaLibraryState.saved.size,
                                        onOpenMangaVerse = {
                                            mangaLibraryState = mangaLibraryStore.load()
                                            showMangaVerse = true
                                        },
                                        watchHistory = continueWatching,
                                        tickets = cinemaTickets,
                                        watchedShelfIds = remember(showGalxShelf, selectedTab) {
                                            galxShelfStore.load().watchedIds
                                        },
                                        playerSettings = playerSettings,
                                        onUpdatePlayerSettings = { updated ->
                                            playerSettings = updated
                                            com.samir.galxplay.data.PlayerPreferencesStore.save(prefs, updated)
                                        },
                                        cinematicIntroEnabled = cinematicIntroEnabled,
                                        onToggleCinematicIntro = { enabled ->
                                            cinematicIntroEnabled = enabled
                                            prefs.edit().putBoolean("cinematic_intro_enabled", enabled).apply()
                                        },
                                        onReplayIntro = { showIntroOverlay = true },
                                        liveSpaceEffects = liveSpaceEffects,
                                        onToggleLiveSpaceEffects = { enabled ->
                                            liveSpaceEffects = enabled
                                            prefs.edit().putBoolean("live_space_effects", enabled).apply()
                                        },
                                        dialFeedbackEnabled = dialFeedbackEnabled,
                                        onToggleDialFeedback = { enabled ->
                                            dialFeedbackEnabled = enabled
                                            prefs.edit().putBoolean("dial_feedback_enabled", enabled).apply()
                                        },
                                        wifiOnlyDownloads = wifiOnlyDownloads,
                                        onToggleWifiOnlyDownloads = { enabled ->
                                            wifiOnlyDownloads = enabled
                                            prefs.edit().putBoolean("wifi_only_downloads", enabled).apply()
                                        },
                                        useExternalPlayer = useExternalPlayer,
                                        onToggleExternalPlayer = { enabled ->
                                            useExternalPlayer = enabled
                                            prefs.edit().putBoolean("use_external_player", enabled).apply()
                                        },
                                        dohMode = dohMode,
                                        onSelectDohMode = { chosen ->
                                            dohMode = chosen
                                            com.samir.galxplay.engine.GalxDnsManager.setMode(prefs, chosen)
                                            homeMemoryCache.clear()
                                            homeRefreshTick++
                                            notify("DNS: ${chosen.label}")
                                        },
                                        onOpenSavedTab = { selectedTab = GalxTab.SAVED },
                                        onOpenOfflineTab = { selectedTab = GalxTab.OFFLINE },
                                        onOpenPlugins = { showPluginsHub = true },
                                        onExportBackup = { backupExportLauncher.launch("galxplay_backup.json") },
                                        onImportBackup = {
                                            backupImportLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                                        },
                                        onNotify = notify
                                    )
                                }
                            }

                            GlassBottomBar(
                                selectedTab = selectedTab,
                                dialFeedbackEnabled = dialFeedbackEnabled,
                                showMeBadge = pendingAppUpdate != null,
                                onSelect = {
                                    showProviderDropdown = false
                                    selectedTab = it
                                },
                                modifier = Modifier.align(Alignment.BottomCenter)
                            )

                            ProviderDropdownOverlay(
                                visible = showProviderDropdown,
                                providers = dropdownProviders,
                                activeProvider = activeProviderInfo,
                                onSelectProvider = { chosen ->
                                    if (repository.setActiveProviderId(chosen.id)) {
                                        refreshProviders()
                                        notify("Switched to ${chosen.name}")
                                    }
                                },
                                onManagePlugins = {
                                    showProviderDropdown = false
                                    selectedTab = GalxTab.ME
                                    showPluginsHub = true
                                },
                                onDismiss = { showProviderDropdown = false }
                            )
                        }
                    }
                }
            }

            if (drawerProgress > 0.01f) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF03040A).copy(alpha = 0.32f * drawerProgress))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { isDrawerOpen = false }
                        )
                )
            }
        }

        // Direct Continue Watching loading overlay
        val activeResume = resumingTitle
        if (activeResume != null && selectedMedia == null && playbackSession == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x9903050C))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    ),
                contentAlignment = Alignment.Center
            ) {
                GlassCard(
                    cornerRadius = 18.dp,
                    strong = true,
                    accent = GalxColors.NebulaCyan
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(
                            color = GalxColors.NebulaCyan,
                            strokeWidth = 2.5.dp,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Resuming $activeResume...",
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
        }
        // Fullscreen Media3 Pro Player overlay
        val activePlayback = playbackSession
        if (activePlayback != null) {
            val isPlaybackNsfw = storedProviders.firstOrNull { it.id == activePlayback.mediaItem.providerId }?.isNsfw == true
            GalxPlayerScreen(
                title = activePlayback.title,
                mediaItem = activePlayback.mediaItem,
                isNsfwProvider = isPlaybackNsfw,
                activeStream = activePlayback.activeStream,
                allStreams = activePlayback.allStreams,
                episodes = activePlayback.episodes,
                currentEpisode = activePlayback.currentEpisode,
                isSwitchingEpisode = isSwitchingEpisode,
                initialPositionMs = activePlayback.initialPositionMs,
                offlineCacheKey = activePlayback.offlineCacheKey,
                playerSettings = playerSettings,
                onUpdatePlayerSettings = { updated ->
                    playerSettings = updated
                    com.samir.galxplay.data.PlayerPreferencesStore.save(prefs, updated)
                },
                onSelectStream = { nextStream ->
                    playbackSession = activePlayback.copy(activeStream = nextStream, offlineCacheKey = null)
                },
                onSelectEpisode = { nextEp ->
                    val pid = activePlayback.mediaItem.providerId.takeIf { id ->
                        storedProviders.any { it.id == id }
                    } ?: activeProviderId
                    if (pid.isNullOrBlank()) {
                        notify("Active provider not found")
                    } else {
                        scope.launch {
                            isSwitchingEpisode = true
                            try {
                                val streams = repository.loadStreams(pid, nextEp.url)
                                if (streams.isEmpty()) {
                                    notify("No streams found for S${nextEp.season}E${nextEp.number}")
                                } else {
                                    val resumeMs = watchHistoryStore.getResumePositionMs(
                                        providerId = activePlayback.mediaItem.providerId,
                                        mediaId = activePlayback.mediaItem.id,
                                        episodeId = nextEp.id
                                    )
                                    val nextTitle = "${activePlayback.mediaItem.title} · S${nextEp.season}E${nextEp.number} ${nextEp.title}"
                                    playbackSession = activePlayback.copy(
                                        title = nextTitle,
                                        activeStream = streams.first(),
                                        allStreams = streams,
                                        currentEpisode = nextEp,
                                        initialPositionMs = resumeMs
                                    )
                                }
                            } catch (e: Exception) {
                                notify(e.message ?: "Failed to load episode")
                            } finally {
                                isSwitchingEpisode = false
                            }
                        }
                    }
                },
                onSaveProgress = { posMs, durMs ->
                    if (!(playerSettings.hideAdultHistory && isPlaybackNsfw)) {
                        watchHistoryStore.saveProgress(
                            mediaItem = activePlayback.mediaItem,
                            episode = activePlayback.currentEpisode,
                            positionMs = posMs,
                            durationMs = durMs
                        )
                        if (durMs >= 60_000L && posMs.toFloat() / durMs.toFloat() >= 0.90f) {
                            playbackFinishedForTicket = true
                        }
                        refreshWatchHistory()
                    }
                },
                hasBackupProviders = storedProviders.size > 1 && activePlayback.mediaItem.providerId != "local_storage",
                onTryOtherProvider = {
                    val failedSession = activePlayback
                    playbackSession = null
                    scope.launch {
                        isSearchingFallback = true
                        notify("Searching backup providers for ${failedSession.mediaItem.title}...")
                        val fb = com.samir.galxplay.engine.SmartProviderFallback.findWorkingFallback(
                            repository = repository,
                            failedProviderId = failedSession.mediaItem.providerId,
                            rawTitle = failedSession.mediaItem.title,
                            preferredType = failedSession.mediaItem.type,
                            targetSeason = failedSession.currentEpisode?.season,
                            targetEpisodeNumber = failedSession.currentEpisode?.number
                        )
                        isSearchingFallback = false
                        if (fb != null) {
                            smartFallbackOffer = fb
                        } else {
                            notify("No backup stream found on other providers")
                        }
                    }
                },
                onOpenExternal = { stream ->
                    ExternalPlayerLauncher.open(context, activePlayback.title, stream)
                        .onFailure { err ->
                            notify(err.message ?: "Could not open external player")
                        }
                },
                onBack = { closePlaybackSession() }
            )
        }

        if (showGalxShelf && playbackSession == null) {
            com.samir.galxplay.ui.shelf.GalxShelfScreen(
                shelfStore = galxShelfStore,
                hapticsEnabled = dialFeedbackEnabled,
                onWatchTitle = { titleQuery ->
                    showGalxShelf = false
                    selectedMedia = null
                    activeCatalog = null
                    showPluginsHub = false
                    selectedTab = GalxTab.SEARCH
                    searchProviderId = null
                    searchQuery = titleQuery
                    recordSearchHistory(titleQuery)
                    searchSubmitTick++
                },
                onClaimTicket = { prompt -> pendingTicketClaim = prompt },
                onNotify = notify,
                onClose = { showGalxShelf = false }
            )
        }

        if (showTicketBox && playbackSession == null) {
            com.samir.galxplay.ui.ticket.MyTicketBoxScreen(
                tickets = cinemaTickets,
                onDeleteTicket = { tid ->
                    cinemaTickets = cinemaTicketStore.deleteTicket(tid)
                },
                onNotify = notify,
                onClose = { showTicketBox = false }
            )
        }

        if (showMangaVerse && playbackSession == null) {
            com.samir.galxplay.ui.manga.MangaVerseScreen(
                repository = repository,
                mangaProviders = mangaProviders,
                savedRepos = savedRepos,
                libraryState = mangaLibraryState,
                onUpdateLibrary = { mangaLibraryState = it },
                libraryStore = mangaLibraryStore,
                onRefreshProviders = { refreshProviders() },
                onNotify = notify,
                onClose = { showMangaVerse = false }
            )
        }

        val activeClaimPrompt = pendingTicketClaim
        if (activeClaimPrompt != null) {
            com.samir.galxplay.ui.ticket.ClaimCinemaTicketOverlay(
                prompt = activeClaimPrompt,
                onClaim = { rating, reviewNote, shareNow ->
                    val minted = cinemaTicketStore.mintOrUpdateTicket(
                        mediaKey = activeClaimPrompt.mediaKey,
                        title = activeClaimPrompt.title,
                        subtitle = activeClaimPrompt.subtitle,
                        year = activeClaimPrompt.year,
                        mediaType = activeClaimPrompt.mediaType,
                        posterUrl = activeClaimPrompt.posterUrl,
                        rating = rating,
                        reviewNote = reviewNote
                    )
                    cinemaTickets = cinemaTicketStore.listTickets()
                    pendingTicketClaim = null
                    notify("Cinema Ticket minted: ${minted.ticketCode}")
                    if (shareNow) {
                        scope.launch {
                            com.samir.galxplay.ui.ticket.CinemaTicketShareHelper
                                .shareTicketAsImage(context, minted)
                                .onFailure { notify("Could not share ticket image") }
                        }
                    }
                },
                onDismiss = { pendingTicketClaim = null }
            )
        }

        if (showMoodPicker && playbackSession == null) {
            com.samir.galxplay.ui.discovery.MoodTimePickerOverlay(
                homeSections = homeSections,
                onOpenProviderMedia = { picked ->
                    showMoodPicker = false
                    selectedMedia = picked
                },
                onSearchShelfTitle = { titleQuery ->
                    showMoodPicker = false
                    selectedMedia = null
                    activeCatalog = null
                    showPluginsHub = false
                    selectedTab = GalxTab.SEARCH
                    searchProviderId = null
                    searchQuery = titleQuery
                    recordSearchHistory(titleQuery)
                    searchSubmitTick++
                },
                onDismiss = { showMoodPicker = false }
            )
        }

        if (isSearchingFallback) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.55f)),
                contentAlignment = Alignment.Center
            ) {
                GlassCard(cornerRadius = 20.dp, strong = true, accent = Color(0xFFFBBF24)) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(
                            color = Color(0xFFFBBF24),
                            strokeWidth = 2.5.dp,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Smart Auto-Fallback: Checking backup provider...",
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = GalxColors.StarlightText
                        )
                    }
                }
            }
        }

        val activeFallback = smartFallbackOffer
        if (activeFallback != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.76f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { smartFallbackOffer = null }
                    ),
                contentAlignment = Alignment.Center
            ) {
                GlassCard(
                    modifier = Modifier
                        .padding(horizontal = 22.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {}
                        ),
                    cornerRadius = 24.dp,
                    strong = true,
                    accent = Color(0xFFFBBF24)
                ) {
                    androidx.compose.foundation.layout.Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "SMART AUTO-FALLBACK READY",
                            fontFamily = com.samir.galxplay.ui.theme.PixelFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = Color(0xFFFBBF24)
                        )
                        Text(
                            text = "Found working streams on ${activeFallback.fallbackProviderName}",
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = GalxColors.StarlightText
                        )
                        Text(
                            text = "${activeFallback.playbackTitle} · ${activeFallback.streams.size} ${if (activeFallback.streams.size == 1) "stream" else "streams"} ready (${activeFallback.sourceProviderName} unavailable)",
                            fontFamily = BodyFontFamily,
                            fontSize = 12.5.sp,
                            color = GalxColors.MutedStarText
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            com.samir.galxplay.ui.components.LiquidButton(
                                text = "PLAY VIA ${activeFallback.fallbackProviderName.uppercase().take(12)}",
                                primary = true,
                                accent = Color(0xFFFBBF24),
                                onClick = {
                                    val fb = activeFallback
                                    smartFallbackOffer = null
                                    launchStream(
                                        fb.matchedMedia,
                                        fb.playbackTitle,
                                        fb.streams.first(),
                                        fb.streams,
                                        fb.episodes,
                                        fb.matchedEpisode
                                    )
                                }
                            )
                            com.samir.galxplay.ui.components.LiquidButton(
                                text = "CANCEL",
                                primary = false,
                                onClick = { smartFallbackOffer = null }
                            )
                        }
                    }
                }
            }
        }

        if (showIntroOverlay) {
            com.samir.galxplay.ui.components.GalxIntroOverlay(
                hapticsEnabled = dialFeedbackEnabled,
                onFinished = { showIntroOverlay = false }
            )
        }

        val activeWafRequest by com.samir.galxplay.engine.CloudflareWafManager.activeRequest.collectAsState()
        activeWafRequest?.let { wafReq ->
            com.samir.galxplay.ui.components.CloudflareSolverDialog(
                request = wafReq,
                onSolved = { solved ->
                    com.samir.galxplay.engine.CloudflareWafManager.completeChallenge(solved)
                },
                onCancel = {
                    com.samir.galxplay.engine.CloudflareWafManager.completeChallenge(null)
                }
            )
        }

        val popupUpdate = pendingAppUpdate
        if (showAutoUpdateDialog && !showIntroOverlay && popupUpdate != null) {
            com.samir.galxplay.ui.screens.AutoUpdateAvailableDialog(
                update = popupUpdate,
                onDownload = {
                    showAutoUpdateDialog = false
                    runCatching {
                        context.startActivity(
                            android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(popupUpdate.downloadUrl))
                        )
                    }.onFailure {
                        notify("Could not open browser for update link")
                    }
                },
                onLater = {
                    prefs.edit().putString("dismissed_update_version", popupUpdate.latestVersion).apply()
                    showAutoUpdateDialog = false
                }
            )
        }
    }
}

private fun loadSearchHistory(prefs: android.content.SharedPreferences): List<String> {
    val raw = prefs.getString("search_history_json", null) ?: return emptyList()
    return try {
        val arr = org.json.JSONArray(raw)
        val out = mutableListOf<String>()
        for (i in 0 until arr.length()) {
            val v = arr.optString(i).trim()
            if (v.isNotEmpty() && out.none { it.equals(v, ignoreCase = true) }) {
                out.add(v)
            }
        }
        out.take(12)
    } catch (_: Exception) {
        emptyList()
    }
}

private fun saveSearchHistory(prefs: android.content.SharedPreferences, items: List<String>) {
    val arr = org.json.JSONArray()
    items.take(12).forEach { arr.put(it) }
    prefs.edit().putString("search_history_json", arr.toString()).apply()
}

private fun scoreSearchMatch(title: String, query: String): Int {
    fun normalizeForMatch(raw: String): String = raw
        .lowercase(java.util.Locale.US)
        .replace('\u2019', '\'')
        .replace('\u2018', '\'')
        .replace("'", "")
        .replace(Regex("[^a-z0-9]+"), " ")
        .trim()

    val normTitle = normalizeForMatch(title)
    val normQuery = normalizeForMatch(query)
    if (normQuery.isEmpty() || normTitle.isEmpty()) return 0
    if (normTitle == normQuery) return 400
    if (normTitle.startsWith("$normQuery ")) return 320
    if (normTitle.startsWith(normQuery)) return 260
    val titleWords = normTitle.split(" ").filter { it.isNotEmpty() }
    val rawQueryWords = normQuery.split(" ").filter { it.isNotEmpty() }
    val meaningfulQueryWords = rawQueryWords.filter { it.length >= 2 }.ifEmpty { rawQueryWords }
    if (meaningfulQueryWords.all { qw -> titleWords.any { it == qw || it.startsWith(qw) } }) return 220
    if (normTitle.contains(normQuery)) return 160
    val matchedWords = meaningfulQueryWords.count { qw ->
        titleWords.any { tw -> tw == qw || (qw.length >= 3 && tw.startsWith(qw)) }
    }
    if (matchedWords > 0) return 60 + matchedWords * 25
    return 0
}
