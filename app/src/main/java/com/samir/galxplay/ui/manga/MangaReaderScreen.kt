package com.samir.galxplay.ui.manga

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material.icons.rounded.ViewCarousel
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.compose.AsyncImagePainter
import coil.disk.DiskCache
import coil.imageLoader
import coil.memory.MemoryCache
import coil.request.CachePolicy
import coil.request.ImageRequest
import coil.size.Size
import com.samir.galxplay.data.MangaLibraryStore
import com.samir.galxplay.domain.model.Episode
import com.samir.galxplay.domain.model.MangaPage
import com.samir.galxplay.engine.GalxDnsManager
import com.samir.galxplay.engine.ProviderRepository
import com.samir.galxplay.ui.components.GlassCard
import com.samir.galxplay.ui.components.LiquidChip
import com.samir.galxplay.ui.components.PixelBadge
import com.samir.galxplay.ui.components.liquidTouch
import com.samir.galxplay.ui.theme.BodyFontFamily
import com.samir.galxplay.ui.theme.GalxColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import okhttp3.ConnectionPool
import okhttp3.Dispatcher
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit
import kotlin.math.abs

private val LocalReaderImageLoader = staticCompositionLocalOf<ImageLoader?> { null }

private val ReaderAccent = Color(0xFFC4B5FD)
private val ReaderViolet = Color(0xFFA78BFA)
private val ReaderVioletDeep = Color(0xFF7C3AED)

private const val READER_DEFAULT_UA =
    "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36"

private fun canUseDataSaverProxy(page: MangaPage): Boolean {
    val hasCustomReferer = page.headers.entries.any { (k, v) ->
        k.equals("Referer", ignoreCase = true) && v.isNotBlank()
    }
    if (hasCustomReferer) return false
    val url = page.imageUrl.lowercase()
    return "readdetectiveconan" !in url && "atsu.moe" !in url
}

private fun buildPageImageRequest(
    context: android.content.Context,
    page: MangaPage,
    useDataSaver: Boolean,
    bypassCache: Boolean = false
): ImageRequest {
    val shouldProxy = useDataSaver && canUseDataSaverProxy(page)
    val finalUrl = if (shouldProxy) {
        "https://wsrv.nl/?url=${Uri.encode(page.imageUrl)}&w=1080&q=74&output=webp"
    } else {
        page.imageUrl
    }
    return ImageRequest.Builder(context)
        .data(finalUrl)
        .size(1440, 4096)
        .crossfade(false)
        .allowRgb565(useDataSaver)
        .apply {
            if (bypassCache) {
                memoryCachePolicy(CachePolicy.DISABLED)
                diskCachePolicy(CachePolicy.DISABLED)
            }
        }
        .apply {
            if (!shouldProxy) {
                var hasUa = false
                page.headers.forEach { (k, v) ->
                    if (k.isNotBlank() && v.isNotBlank()) {
                        if (k.equals("User-Agent", ignoreCase = true)) hasUa = true
                        addHeader(k, v)
                    }
                }
                if (!hasUa) addHeader("User-Agent", READER_DEFAULT_UA)
            } else {
                addHeader("User-Agent", READER_DEFAULT_UA)
            }
        }
        .build()
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

internal fun extractChapterNumber(chapter: Episode): Double? {
    val titled = Regex("""(?:ch(?:apter)?\.?|ep(?:isode)?\.?|#)\s*(\d+(?:\.\d+)?)""", RegexOption.IGNORE_CASE)
        .find(chapter.title)?.groupValues?.getOrNull(1)?.toDoubleOrNull()
    if (titled != null) return titled
    val anyNum = Regex("""\d+(?:\.\d+)?""").find(chapter.title)?.value?.toDoubleOrNull()
    if (anyNum != null) return anyNum
    return chapter.number.takeIf { it > 0 }?.toDouble()
}

internal fun isChaptersAscendingOrder(chapters: List<Episode>): Boolean {
    if (chapters.size < 2) return true
    val firstNum = extractChapterNumber(chapters.first())
    val lastNum = extractChapterNumber(chapters.last())
    if (firstNum != null && lastNum != null && firstNum != lastNum) {
        return firstNum < lastNum
    }
    return chapters.first().number < chapters.last().number
}

internal fun resolveWebtoonPageIndex(
    firstVisibleIndex: Int,
    midpointItemIndex: Int?,
    footerVisible: Boolean,
    canScrollForward: Boolean,
    totalPages: Int
): Int {
    if (totalPages <= 1) return 0
    val lastIdx = totalPages - 1
    if (footerVisible || !canScrollForward) return lastIdx
    val picked = midpointItemIndex ?: firstVisibleIndex
    return picked.coerceIn(0, lastIdx)
}

internal fun buildMangaColorMatrixValues(
    preset: String,
    softPaper: Boolean
): FloatArray? {
    val normalized = MangaLibraryStore.normalizeEnhancePreset(preset)
    if (normalized == "original" && !softPaper) return null

    val (contrast, offset, saturation) = when (normalized) {
        "crisp_ink" -> Triple(1.24f, -24f, 1.0f)
        "vivid" -> Triple(1.12f, -8f, 1.24f)
        "high_contrast" -> Triple(1.36f, -40f, 1.08f)
        else -> Triple(1.0f, 0f, 1.0f)
    }

    val invSat = 1f - saturation
    val rLum = 0.2126f * invSat
    val gLum = 0.7152f * invSat
    val bLum = 0.0722f * invSat
    val t = (1f - contrast) * 128f + offset

    val m = floatArrayOf(
        (rLum + saturation) * contrast, gLum * contrast, bLum * contrast, 0f, t,
        rLum * contrast, (gLum + saturation) * contrast, bLum * contrast, 0f, t,
        rLum * contrast, gLum * contrast, (bLum + saturation) * contrast, 0f, t,
        0f, 0f, 0f, 1f, 0f
    )

    if (softPaper) {
        val rScale = 0.95f
        val gScale = 0.92f
        val bScale = 0.85f
        for (c in 0..4) {
            m[c] *= rScale
            m[5 + c] *= gScale
            m[10 + c] *= bScale
        }
    }
    return m
}

@Composable
fun MangaReaderScreen(
    repository: ProviderRepository,
    providerId: String,
    mangaTitle: String,
    chapters: List<Episode>,
    initialChapterIndex: Int,
    initialPageIndex: Int,
    initialReaderMode: String,
    dataSaverEnabled: Boolean,
    autoDetectMode: Boolean,
    keepScreenOn: Boolean,
    autoScrollSpeed: Int,
    readChapterKeys: Set<String> = emptySet(),
    enhancePreset: String = "original",
    eyeWarmth: Float = 0f,
    nightDimmer: Float = 0f,
    softPaperMode: Boolean = false,
    seamlessChapters: Boolean = true,
    immersiveFullscreen: Boolean = true,
    onUpdateVisualPrefs: (
        enhancePreset: String?,
        eyeWarmth: Float?,
        nightDimmer: Float?,
        softPaperMode: Boolean?,
        seamlessChapters: Boolean?,
        immersiveFullscreen: Boolean?
    ) -> Unit = { _, _, _, _, _, _ -> },
    onSaveProgress: (chapter: Episode, pageIndex: Int, totalPages: Int) -> Unit,
    onChangeReaderMode: (String) -> Unit,
    onUpdateReaderPrefs: (dataSaver: Boolean?, autoDetect: Boolean?, keepScreenOn: Boolean?, scrollSpeed: Int?) -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current
    val haptic = LocalHapticFeedback.current

    val readerClient = remember {
        val disp = Dispatcher().apply {
            maxRequests = 12
            maxRequestsPerHost = 4
        }
        OkHttpClient.Builder()
            .dns(GalxDnsManager.dns)
            .dispatcher(disp)
            .connectionPool(ConnectionPool(8, 1, TimeUnit.MINUTES))
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .callTimeout(18, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .retryOnConnectionFailure(true)
            .build()
    }
    val readerImageLoader = remember(context, readerClient) {
        ImageLoader.Builder(context)
            .okHttpClient(readerClient)
            .memoryCache {
                MemoryCache.Builder(context)
                    .maxSizePercent(0.18)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(context.cacheDir.resolve("manga_reader_cache"))
                    .maxSizeBytes(80L * 1024L * 1024L)
                    .build()
            }
            .crossfade(false)
            .respectCacheHeaders(false)
            .build()
    }
    DisposableEffect(readerImageLoader, readerClient) {
        onDispose {
            runCatching { readerClient.dispatcher.cancelAll() }
            runCatching { readerImageLoader.shutdown() }
        }
    }

    val safeStartIdx = initialChapterIndex.coerceIn(0, (chapters.size - 1).coerceAtLeast(0))
    var currentChapterIdx by remember { mutableIntStateOf(safeStartIdx) }
    var pendingStartPage by remember { mutableIntStateOf(initialPageIndex.coerceAtLeast(0)) }
    var readerMode by remember { mutableStateOf(initialReaderMode.ifBlank { "webtoon" }) }
    var showHud by remember { mutableStateOf(true) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var showChapterSheet by remember { mutableStateOf(false) }
    var settingsTab by remember { mutableIntStateOf(0) } // 0 = Reading, 1 = Enhance & Eye

    var localDataSaver by remember(dataSaverEnabled) { mutableStateOf(dataSaverEnabled) }
    var localAutoDetect by remember(autoDetectMode) { mutableStateOf(autoDetectMode) }
    var localKeepScreenOn by remember(keepScreenOn) { mutableStateOf(keepScreenOn) }
    var localScrollSpeed by remember(autoScrollSpeed) { mutableIntStateOf(autoScrollSpeed.coerceIn(1, 5)) }
    var localEnhancePreset by remember(enhancePreset) { mutableStateOf(MangaLibraryStore.normalizeEnhancePreset(enhancePreset)) }
    var localEyeWarmth by remember(eyeWarmth) { mutableFloatStateOf(eyeWarmth.coerceIn(0f, 0.65f)) }
    var localNightDimmer by remember(nightDimmer) { mutableFloatStateOf(nightDimmer.coerceIn(0f, 0.70f)) }
    var localSoftPaper by remember(softPaperMode) { mutableStateOf(softPaperMode) }
    var localSeamless by remember(seamlessChapters) { mutableStateOf(seamlessChapters) }
    var localImmersive by remember(immersiveFullscreen) { mutableStateOf(immersiveFullscreen) }
    var autoScrollActive by remember { mutableStateOf(false) }

    val chapterPagesCache = remember(providerId) { mutableMapOf<String, List<MangaPage>>() }
    var pages by remember { mutableStateOf<List<MangaPage>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var reloadTick by remember { mutableIntStateOf(0) }
    var currentPageIdx by remember { mutableIntStateOf(initialPageIndex.coerceAtLeast(0)) }

    var isScrubbing by remember { mutableStateOf(false) }
    var sliderPreviewIdx by remember { mutableIntStateOf(initialPageIndex.coerceAtLeast(0)) }
    var seekTargetPage by remember { mutableIntStateOf(initialPageIndex.coerceAtLeast(0)) }
    var seekTick by remember { mutableIntStateOf(0) }

    val currentChapter = chapters.getOrNull(currentChapterIdx)

    // Robust ascending/descending order detection (parses titles + fallback numbers)
    val isAscendingOrder = remember(chapters) { isChaptersAscendingOrder(chapters) }
    val prevChapterIdx = if (isAscendingOrder) currentChapterIdx - 1 else currentChapterIdx + 1
    val nextChapterIdx = if (isAscendingOrder) currentChapterIdx + 1 else currentChapterIdx - 1
    val hasPrevChapter = prevChapterIdx in chapters.indices
    val hasNextChapter = nextChapterIdx in chapters.indices
    val prevChapter = chapters.getOrNull(prevChapterIdx)
    val nextChapter = chapters.getOrNull(nextChapterIdx)

    val pageColorFilter = remember(localEnhancePreset, localSoftPaper) {
        buildMangaColorMatrixValues(localEnhancePreset, localSoftPaper)
            ?.let { ColorFilter.colorMatrix(ColorMatrix(it)) }
    }

    fun jumpToChapter(targetIdx: Int, openAtLastPage: Boolean = false) {
        if (targetIdx !in chapters.indices) return
        autoScrollActive = false
        showChapterSheet = false
        showSettingsSheet = false
        pendingStartPage = if (openAtLastPage) -1 else 0
        currentChapterIdx = targetIdx
    }

    // Keep screen awake while reading
    DisposableEffect(localKeepScreenOn) {
        view.keepScreenOn = localKeepScreenOn
        onDispose { view.keepScreenOn = false }
    }

    // True Immersive Fullscreen when HUD/sheets are hidden
    LaunchedEffect(localImmersive, showHud, showSettingsSheet, showChapterSheet) {
        val window = context.findActivity()?.window ?: return@LaunchedEffect
        val controller = WindowCompat.getInsetsController(window, view)
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        if (localImmersive && !showHud && !showSettingsSheet && !showChapterSheet) {
            controller.hide(WindowInsetsCompat.Type.systemBars())
        } else {
            controller.show(WindowInsetsCompat.Type.systemBars())
        }
    }
    DisposableEffect(Unit) {
        onDispose {
            val window = context.findActivity()?.window
            if (window != null) {
                runCatching {
                    WindowCompat.getInsetsController(window, view).show(WindowInsetsCompat.Type.systemBars())
                }
            }
        }
    }

    BackHandler(enabled = true) {
        when {
            showChapterSheet -> showChapterSheet = false
            showSettingsSheet -> showSettingsSheet = false
            else -> onClose()
        }
    }

    // Load chapter pages (instant when preloaded in chapterPagesCache)
    LaunchedEffect(currentChapter?.url, reloadTick) {
        val ch = currentChapter
        if (ch == null) {
            pages = emptyList()
            loadError = "Chapter not found"
            isLoading = false
            return@LaunchedEffect
        }
        autoScrollActive = false
        loadError = null

        val cached = if (reloadTick == 0) chapterPagesCache[ch.url] else null
        if (!cached.isNullOrEmpty()) {
            pages = cached
            val targetPage = if (pendingStartPage < 0) cached.lastIndex else pendingStartPage.coerceIn(0, cached.lastIndex)
            pendingStartPage = 0
            currentPageIdx = targetPage
            sliderPreviewIdx = targetPage
            seekTargetPage = targetPage
            seekTick++
            isLoading = false
            onSaveProgress(ch, targetPage, cached.size)
            return@LaunchedEffect
        }

        isLoading = true
        pages = emptyList()
        try {
            val loaded = repository.loadPages(providerId, ch.url)
            if (loaded.isEmpty()) {
                loadError = "No readable pages returned for this chapter."
            } else {
                chapterPagesCache[ch.url] = loaded
                pages = loaded
                val targetPage = if (pendingStartPage < 0) loaded.lastIndex else pendingStartPage.coerceIn(0, loaded.lastIndex)
                pendingStartPage = 0
                currentPageIdx = targetPage
                sliderPreviewIdx = targetPage
                seekTargetPage = targetPage
                seekTick++
                onSaveProgress(ch, targetPage, loaded.size)
            }
        } catch (e: Exception) {
            loadError = e.message ?: "Failed to load chapter pages"
        } finally {
            isLoading = false
        }
    }

    // Background preloading for next 2 pages of current chapter
    LaunchedEffect(currentPageIdx, pages, localDataSaver) {
        if (pages.isEmpty()) return@LaunchedEffect
        val loader = readerImageLoader
        val start = (currentPageIdx + 1).coerceAtLeast(0)
        val end = (currentPageIdx + 2).coerceAtMost(pages.lastIndex)
        for (i in start..end) {
            val req = buildPageImageRequest(context, pages[i], localDataSaver)
            loader.enqueue(req)
        }
    }

    // Smart background preloading of NEXT chapter when user reaches ~65% of current chapter
    val nearChapterEnd = pages.isNotEmpty() &&
        currentPageIdx >= ((pages.size * 0.65f).toInt().coerceAtMost((pages.lastIndex - 2).coerceAtLeast(0)))
    LaunchedEffect(currentChapter?.url, nextChapter?.url, nearChapterEnd, localDataSaver) {
        val upcoming = nextChapter ?: return@LaunchedEffect
        if (!nearChapterEnd) return@LaunchedEffect
        if (chapterPagesCache.containsKey(upcoming.url)) return@LaunchedEffect
        val preloaded = runCatching { repository.loadPages(providerId, upcoming.url) }.getOrNull()
        if (!preloaded.isNullOrEmpty()) {
            chapterPagesCache[upcoming.url] = preloaded
            preloaded.take(2).forEach { pg ->
                readerImageLoader.enqueue(buildPageImageRequest(context, pg, localDataSaver))
            }
        }
    }

    val displayedPageIdx = if (isScrubbing) sliderPreviewIdx else currentPageIdx
    val anyVisualFilterActive = localEnhancePreset != "original" || localSoftPaper || localEyeWarmth > 0.01f || localNightDimmer > 0.01f

    CompositionLocalProvider(LocalReaderImageLoader provides readerImageLoader) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            when {
                isLoading -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(color = ReaderAccent, strokeWidth = 2.5.dp)
                        Text(
                            text = currentChapter?.title ?: "Loading chapter...",
                            fontFamily = BodyFontFamily,
                            fontSize = 13.sp,
                            color = GalxColors.MutedStarText
                        )
                    }
                }

                loadError != null -> {
                    GlassCard(
                        cornerRadius = 22.dp,
                        strong = true,
                        accent = ReaderViolet,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "Couldn't Load Chapter",
                                fontFamily = BodyFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = GalxColors.StarlightText
                            )
                            Text(
                                text = loadError.orEmpty(),
                                fontFamily = BodyFontFamily,
                                fontSize = 12.5.sp,
                                color = GalxColors.MutedStarText,
                                textAlign = TextAlign.Center
                            )
                            LiquidChip(
                                text = "Retry",
                                selected = true,
                                accent = ReaderViolet,
                                trailingIcon = Icons.Rounded.Refresh,
                                onClick = {
                                    currentChapter?.url?.let { chapterPagesCache.remove(it) }
                                    reloadTick++
                                }
                            )
                        }
                    }
                }

                pages.isNotEmpty() -> {
                    if (readerMode == "webtoon") {
                        key(currentChapter?.url, "webtoon") {
                            WebtoonStripReader(
                                pages = pages,
                                initialPage = currentPageIdx,
                                seekTargetPage = seekTargetPage,
                                seekTick = seekTick,
                                isScrubbing = isScrubbing,
                                dataSaverEnabled = localDataSaver,
                                autoScrollActive = autoScrollActive,
                                autoScrollSpeed = localScrollSpeed,
                                colorFilter = pageColorFilter,
                                currentChapterTitle = currentChapter?.title.orEmpty(),
                                nextChapterTitle = nextChapter?.title,
                                hasNextChapter = hasNextChapter,
                                seamlessChapters = localSeamless,
                                hasMultipleChapters = chapters.size > 1,
                                onStopAutoScroll = { autoScrollActive = false },
                                onGoNextChapter = {
                                    if (hasNextChapter) {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        jumpToChapter(nextChapterIdx, openAtLastPage = false)
                                    }
                                },
                                onOpenChapterList = {
                                    showSettingsSheet = false
                                    showChapterSheet = true
                                },
                                onPageChanged = { idx ->
                                    currentPageIdx = idx
                                    if (!isScrubbing) sliderPreviewIdx = idx
                                    currentChapter?.let { onSaveProgress(it, idx, pages.size) }
                                },
                                onToggleHud = {
                                    when {
                                        showChapterSheet -> showChapterSheet = false
                                        showSettingsSheet -> showSettingsSheet = false
                                        else -> showHud = !showHud
                                    }
                                }
                            )
                        }
                    } else {
                        val isRtl = readerMode == "paged_rtl"
                        key(currentChapter?.url, readerMode, localSeamless) {
                            PagedMangaReader(
                                pages = pages,
                                initialPage = currentPageIdx,
                                seekTargetPage = seekTargetPage,
                                seekTick = seekTick,
                                isScrubbing = isScrubbing,
                                reverseLayout = isRtl,
                                dataSaverEnabled = localDataSaver,
                                colorFilter = pageColorFilter,
                                currentChapterTitle = currentChapter?.title.orEmpty(),
                                prevChapterTitle = prevChapter?.title,
                                nextChapterTitle = nextChapter?.title,
                                hasPrevChapter = hasPrevChapter,
                                hasNextChapter = hasNextChapter,
                                seamlessChapters = localSeamless,
                                onGoNextChapter = {
                                    if (hasNextChapter) {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        jumpToChapter(nextChapterIdx, openAtLastPage = false)
                                    }
                                },
                                onGoPrevChapterAtEnd = {
                                    if (hasPrevChapter) {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        jumpToChapter(prevChapterIdx, openAtLastPage = true)
                                    }
                                },
                                onPageChanged = { idx ->
                                    currentPageIdx = idx
                                    if (!isScrubbing) sliderPreviewIdx = idx
                                    currentChapter?.let { onSaveProgress(it, idx, pages.size) }
                                },
                                onToggleHud = {
                                    when {
                                        showChapterSheet -> showChapterSheet = false
                                        showSettingsSheet -> showSettingsSheet = false
                                        else -> showHud = !showHud
                                    }
                                }
                            )
                        }
                    }
                }
            }

            // Eye Protection overlays (sit above manga pages, below HUD so controls stay crisp)
            if (localEyeWarmth > 0.005f) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFFFF9E3D).copy(alpha = (localEyeWarmth * 0.42f).coerceIn(0f, 0.30f)))
                )
            }
            if (localNightDimmer > 0.005f) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = localNightDimmer.coerceIn(0f, 0.70f)))
                )
            }

            // Subtle top scrim when HUD or status bar is visible
            if (showHud || !localImmersive) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .height(if (showHud) 128.dp else 44.dp)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = if (showHud) 0.86f else 0.56f),
                                    Color.Transparent
                                )
                            )
                        )
                )
            }

            // Top Liquid Glass HUD
            AnimatedVisibility(
                visible = showHud,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                GlassCard(
                    cornerRadius = 20.dp,
                    strong = true,
                    accent = ReaderViolet,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        GlassCard(
                            cornerRadius = 50.dp,
                            strong = false,
                            accent = ReaderViolet,
                            onClick = onClose,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Close Reader",
                                    tint = GalxColors.StarlightText,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable(enabled = chapters.size > 1) {
                                    showSettingsSheet = false
                                    showChapterSheet = !showChapterSheet
                                }
                                .padding(horizontal = 4.dp, vertical = 2.dp),
                            verticalArrangement = Arrangement.spacedBy(1.dp)
                        ) {
                            Text(
                                text = mangaTitle,
                                fontFamily = BodyFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = GalxColors.StarlightText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = currentChapter?.title.orEmpty(),
                                    fontFamily = BodyFontFamily,
                                    fontSize = 11.sp,
                                    color = ReaderAccent,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                if (chapters.size > 1) {
                                    Icon(
                                        imageVector = Icons.Rounded.KeyboardArrowDown,
                                        contentDescription = "Open Chapters",
                                        tint = ReaderAccent,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }

                        val nextMode = when (readerMode) {
                            "webtoon" -> "paged_rtl"
                            "paged_rtl" -> "paged_ltr"
                            else -> "webtoon"
                        }
                        val modeLabel = when (readerMode) {
                            "webtoon" -> "Webtoon"
                            "paged_rtl" -> "RTL"
                            else -> "LTR"
                        }
                        LiquidChip(
                            text = modeLabel,
                            selected = true,
                            accent = ReaderViolet,
                            trailingIcon = if (readerMode == "webtoon") Icons.Rounded.ViewAgenda else Icons.Rounded.ViewCarousel,
                            onClick = {
                                autoScrollActive = false
                                readerMode = nextMode
                                onChangeReaderMode(nextMode)
                            }
                        )

                        if (chapters.size > 1) {
                            GlassCard(
                                cornerRadius = 50.dp,
                                strong = showChapterSheet,
                                accent = ReaderViolet,
                                onClick = {
                                    showSettingsSheet = false
                                    showChapterSheet = !showChapterSheet
                                },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Menu,
                                        contentDescription = "Chapters",
                                        tint = if (showChapterSheet) ReaderAccent else GalxColors.StarlightText,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        GlassCard(
                            cornerRadius = 50.dp,
                            strong = showSettingsSheet || anyVisualFilterActive,
                            accent = if (anyVisualFilterActive) Color(0xFFF59E0B) else ReaderViolet,
                            onClick = {
                                showChapterSheet = false
                                showSettingsSheet = !showSettingsSheet
                            },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Tune,
                                    contentDescription = "Reader Settings",
                                    tint = when {
                                        showSettingsSheet -> ReaderAccent
                                        anyVisualFilterActive -> Color(0xFFFBBF24)
                                        else -> GalxColors.StarlightText
                                    },
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Quick Auto-Scroll floating badge when active & HUD hidden
            if (autoScrollActive && !showHud && readerMode == "webtoon") {
                GlassCard(
                    cornerRadius = 50.dp,
                    strong = true,
                    accent = ReaderViolet,
                    onClick = { autoScrollActive = false },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .navigationBarsPadding()
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(Icons.Rounded.Pause, contentDescription = "Pause", tint = ReaderAccent, modifier = Modifier.size(16.dp))
                        Text("${localScrollSpeed}x", fontFamily = BodyFontFamily, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = ReaderAccent)
                    }
                }
            }

            // Bottom gradient scrim + Liquid Glass HUD
            AnimatedVisibility(
                visible = showHud && pages.isNotEmpty() && !showSettingsSheet && !showChapterSheet,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.84f))
                            )
                        )
                        .navigationBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    GlassCard(
                        cornerRadius = 22.dp,
                        strong = true,
                        accent = ReaderViolet,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                ReaderNavButton(
                                    label = "Prev",
                                    leadingIcon = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                                    trailingIcon = null,
                                    enabled = hasPrevChapter,
                                    onClick = {
                                        if (hasPrevChapter) {
                                            jumpToChapter(prevChapterIdx, openAtLastPage = false)
                                        }
                                    }
                                )

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    PixelBadge(
                                        text = "${displayedPageIdx + 1} / ${pages.size}",
                                        accent = ReaderAccent
                                    )
                                    if (readerMode == "webtoon") {
                                        GlassCard(
                                            cornerRadius = 10.dp,
                                            strong = autoScrollActive,
                                            accent = ReaderViolet,
                                            onClick = { autoScrollActive = !autoScrollActive },
                                            modifier = Modifier.size(30.dp)
                                        ) {
                                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = if (autoScrollActive) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                                    contentDescription = "Auto Scroll",
                                                    tint = if (autoScrollActive) ReaderAccent else GalxColors.StarlightText,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                ReaderNavButton(
                                    label = "Next",
                                    leadingIcon = null,
                                    trailingIcon = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    enabled = hasNextChapter,
                                    onClick = {
                                        if (hasNextChapter) {
                                            jumpToChapter(nextChapterIdx, openAtLastPage = false)
                                        }
                                    }
                                )
                            }

                            if (pages.size > 1) {
                                Slider(
                                    value = displayedPageIdx.toFloat().coerceIn(0f, pages.lastIndex.toFloat()),
                                    onValueChange = { v ->
                                        val target = v.toInt().coerceIn(0, pages.lastIndex)
                                        isScrubbing = true
                                        sliderPreviewIdx = target
                                        if (target != currentPageIdx) {
                                            currentPageIdx = target
                                            seekTargetPage = target
                                            seekTick++
                                        }
                                    },
                                    onValueChangeFinished = {
                                        val finalTarget = sliderPreviewIdx.coerceIn(0, pages.lastIndex)
                                        currentPageIdx = finalTarget
                                        seekTargetPage = finalTarget
                                        seekTick++
                                        isScrubbing = false
                                        currentChapter?.let { onSaveProgress(it, finalTarget, pages.size) }
                                    },
                                    valueRange = 0f..pages.lastIndex.toFloat(),
                                    colors = SliderDefaults.colors(
                                        thumbColor = ReaderAccent,
                                        activeTrackColor = ReaderViolet,
                                        inactiveTrackColor = Color.White.copy(alpha = 0.18f)
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }

            // In-Reader Chapter List Sheet
            AnimatedVisibility(
                visible = showChapterSheet,
                enter = fadeIn() + slideInVertically { it / 2 },
                exit = fadeOut() + slideOutVertically { it / 2 },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                InReaderChapterListSheet(
                    chapters = chapters,
                    currentChapterIdx = currentChapterIdx,
                    providerId = providerId,
                    readChapterKeys = readChapterKeys,
                    onSelectChapter = { idx -> jumpToChapter(idx, openAtLastPage = false) },
                    onDismiss = { showChapterSheet = false }
                )
            }

            // Liquid Glass Reader Settings Sheet (Reading | Enhance & Eye Care)
            AnimatedVisibility(
                visible = showSettingsSheet,
                enter = fadeIn() + slideInVertically { it / 2 },
                exit = fadeOut() + slideOutVertically { it / 2 },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                GlassCard(
                    cornerRadius = 24.dp,
                    strong = true,
                    accent = ReaderViolet,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xEE0B0F1E))
                            .heightIn(max = 470.dp)
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Reader Studio",
                                fontFamily = BodyFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.5.sp,
                                color = GalxColors.StarlightText
                            )
                            GlassCard(
                                cornerRadius = 50.dp,
                                strong = false,
                                accent = ReaderViolet,
                                onClick = { showSettingsSheet = false },
                                modifier = Modifier.size(30.dp)
                            ) {
                                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = GalxColors.MutedStarText, modifier = Modifier.size(16.dp))
                                }
                            }
                        }

                        // Segmented Tabs: Reading | Enhance & Eye
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            LiquidChip(
                                text = "Reading",
                                selected = settingsTab == 0,
                                accent = ReaderViolet,
                                onClick = { settingsTab = 0 },
                                modifier = Modifier.weight(1f)
                            )
                            LiquidChip(
                                text = if (anyVisualFilterActive) "Enhance & Eye ●" else "Enhance & Eye",
                                selected = settingsTab == 1,
                                accent = Color(0xFFF59E0B),
                                onClick = { settingsTab = 1 },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (settingsTab == 0) {
                                // Mode selector pills
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf(
                                        "webtoon" to "Webtoon",
                                        "paged_rtl" to "Manga RTL",
                                        "paged_ltr" to "Paged LTR"
                                    ).forEach { (key, label) ->
                                        LiquidChip(
                                            text = label,
                                            selected = readerMode == key,
                                            accent = ReaderViolet,
                                            onClick = {
                                                autoScrollActive = false
                                                readerMode = key
                                                onChangeReaderMode(key)
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }

                                ReaderToggleRow(
                                    title = "Seamless Next/Prev Chapter",
                                    subtitle = "Swipe or pull up at chapter end to open next chapter automatically",
                                    checked = localSeamless,
                                    onCheckedChange = {
                                        localSeamless = it
                                        onUpdateVisualPrefs(null, null, null, null, it, null)
                                    }
                                )

                                ReaderToggleRow(
                                    title = "Fullscreen Immersive Mode",
                                    subtitle = "Hide status & navigation bars when reading controls are hidden",
                                    checked = localImmersive,
                                    onCheckedChange = {
                                        localImmersive = it
                                        onUpdateVisualPrefs(null, null, null, null, null, it)
                                    }
                                )

                                ReaderToggleRow(
                                    title = "Auto-Detect Webtoon / Manga",
                                    subtitle = "Opens Manhwa in Webtoon & Manga in RTL automatically",
                                    checked = localAutoDetect,
                                    onCheckedChange = {
                                        localAutoDetect = it
                                        onUpdateReaderPrefs(null, it, null, null)
                                    }
                                )

                                ReaderToggleRow(
                                    title = "Data Saver (Fast Load)",
                                    subtitle = "Compresses heavy pages via WebP proxy with auto-fallback",
                                    checked = localDataSaver,
                                    onCheckedChange = {
                                        localDataSaver = it
                                        onUpdateReaderPrefs(it, null, null, null)
                                    }
                                )

                                ReaderToggleRow(
                                    title = "Keep Screen On",
                                    subtitle = "Prevent screen sleep while reading chapters",
                                    checked = localKeepScreenOn,
                                    onCheckedChange = {
                                        localKeepScreenOn = it
                                        onUpdateReaderPrefs(null, null, it, null)
                                    }
                                )

                                if (readerMode == "webtoon") {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column {
                                            Text(
                                                text = "Auto-Scroll Speed",
                                                fontFamily = BodyFontFamily,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 13.sp,
                                                color = GalxColors.StarlightText
                                            )
                                            Text(
                                                text = "Tap Play in bottom bar to start",
                                                fontFamily = BodyFontFamily,
                                                fontSize = 11.sp,
                                                color = GalxColors.MutedStarText
                                            )
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            (1..5).forEach { spd ->
                                                val selected = localScrollSpeed == spd
                                                Surface(
                                                    shape = CircleShape,
                                                    color = if (selected) ReaderViolet.copy(alpha = 0.28f) else Color.White.copy(alpha = 0.06f),
                                                    border = BorderStroke(1.dp, if (selected) ReaderAccent else Color.White.copy(alpha = 0.10f)),
                                                    modifier = Modifier
                                                        .size(30.dp)
                                                        .clip(CircleShape)
                                                        .clickable {
                                                            localScrollSpeed = spd
                                                            onUpdateReaderPrefs(null, null, null, spd)
                                                        }
                                                ) {
                                                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                                        Text(
                                                            text = "$spd",
                                                            fontFamily = BodyFontFamily,
                                                            fontSize = 11.5.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = if (selected) ReaderAccent else GalxColors.MutedStarText
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            } else {
                                // Tab 2: Zero-Lag GPU Quality Enhance & Eye Protection
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.AutoAwesome,
                                            contentDescription = null,
                                            tint = Color(0xFFFBBF24),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "GPU Quality Enhance",
                                            fontFamily = BodyFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 13.sp,
                                            color = GalxColors.StarlightText
                                        )
                                    }
                                    if (anyVisualFilterActive) {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = Color.White.copy(alpha = 0.08f),
                                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(10.dp))
                                                .clickable {
                                                    localEnhancePreset = "original"
                                                    localEyeWarmth = 0f
                                                    localNightDimmer = 0f
                                                    localSoftPaper = false
                                                    onUpdateVisualPrefs("original", 0f, 0f, false, null, null)
                                                }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(Icons.Rounded.RestartAlt, contentDescription = null, tint = ReaderAccent, modifier = Modifier.size(13.dp))
                                                Text("Reset", fontFamily = BodyFontFamily, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = ReaderAccent)
                                            }
                                        }
                                    }
                                }

                                val presets = listOf(
                                    Triple("original", "Original", "Unmodified source image"),
                                    Triple("crisp_ink", "Crisp Ink", "Deepens faded B&W manga ink"),
                                    Triple("vivid", "Vivid Color", "Richer Manhwa & Webtoon colors"),
                                    Triple("high_contrast", "Sharp Scan", "Boosts blurry low-res scans")
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    presets.chunked(2).forEach { rowItems ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            rowItems.forEach { (key, label, hint) ->
                                                val sel = localEnhancePreset == key
                                                Surface(
                                                    shape = RoundedCornerShape(14.dp),
                                                    color = if (sel) ReaderViolet.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.05f),
                                                    border = BorderStroke(
                                                        1.dp,
                                                        if (sel) ReaderAccent.copy(alpha = 0.72f) else Color.White.copy(alpha = 0.10f)
                                                    ),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .clip(RoundedCornerShape(14.dp))
                                                        .clickable {
                                                            localEnhancePreset = key
                                                            onUpdateVisualPrefs(key, null, null, null, null, null)
                                                        }
                                                ) {
                                                    Column(
                                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                                    ) {
                                                        Text(
                                                            text = label,
                                                            fontFamily = BodyFontFamily,
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 12.sp,
                                                            color = if (sel) ReaderAccent else GalxColors.StarlightText
                                                        )
                                                        Text(
                                                            text = hint,
                                                            fontFamily = BodyFontFamily,
                                                            fontSize = 10.sp,
                                                            color = GalxColors.MutedStarText,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Visibility,
                                        contentDescription = null,
                                        tint = Color(0xFF34D399),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Eye Protection",
                                        fontFamily = BodyFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp,
                                        color = GalxColors.StarlightText
                                    )
                                }

                                ReaderToggleRow(
                                    title = "Soft Paper Mode",
                                    subtitle = "Turns harsh white manga pages into gentle warm paper",
                                    checked = localSoftPaper,
                                    onCheckedChange = {
                                        localSoftPaper = it
                                        onUpdateVisualPrefs(null, null, null, it, null, null)
                                    }
                                )

                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "Warm Eye Care (Blue-Light Filter)",
                                            fontFamily = BodyFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 12.5.sp,
                                            color = GalxColors.StarlightText
                                        )
                                        Text(
                                            text = "${((localEyeWarmth / 0.65f) * 100f).toInt()}%",
                                            fontFamily = BodyFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = Color(0xFFFBBF24)
                                        )
                                    }
                                    Slider(
                                        value = localEyeWarmth,
                                        onValueChange = { localEyeWarmth = it.coerceIn(0f, 0.65f) },
                                        onValueChangeFinished = {
                                            onUpdateVisualPrefs(null, localEyeWarmth, null, null, null, null)
                                        },
                                        valueRange = 0f..0.65f,
                                        colors = SliderDefaults.colors(
                                            thumbColor = Color(0xFFFBBF24),
                                            activeTrackColor = Color(0xFFF59E0B),
                                            inactiveTrackColor = Color.White.copy(alpha = 0.16f)
                                        )
                                    )
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "Night Dimmer (Extra Low Brightness)",
                                            fontFamily = BodyFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 12.5.sp,
                                            color = GalxColors.StarlightText
                                        )
                                        Text(
                                            text = "${((localNightDimmer / 0.70f) * 100f).toInt()}%",
                                            fontFamily = BodyFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = ReaderAccent
                                        )
                                    }
                                    Slider(
                                        value = localNightDimmer,
                                        onValueChange = { localNightDimmer = it.coerceIn(0f, 0.70f) },
                                        onValueChangeFinished = {
                                            onUpdateVisualPrefs(null, null, localNightDimmer, null, null, null)
                                        },
                                        valueRange = 0f..0.70f,
                                        colors = SliderDefaults.colors(
                                            thumbColor = ReaderAccent,
                                            activeTrackColor = ReaderViolet,
                                            inactiveTrackColor = Color.White.copy(alpha = 0.16f)
                                        )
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
private fun InReaderChapterListSheet(
    chapters: List<Episode>,
    currentChapterIdx: Int,
    providerId: String,
    readChapterKeys: Set<String>,
    onSelectChapter: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    var reversed by remember { mutableStateOf(false) }
    val indexedChapters = remember(chapters, reversed) {
        val pairs = chapters.mapIndexed { idx, ep -> idx to ep }
        if (reversed) pairs.reversed() else pairs
    }
    val initialScrollPos = remember(indexedChapters, currentChapterIdx) {
        val found = indexedChapters.indexOfFirst { it.first == currentChapterIdx }
        if (found >= 0) (found - 2).coerceAtLeast(0) else 0
    }
    val sheetListState = rememberLazyListState(initialFirstVisibleItemIndex = initialScrollPos)

    GlassCard(
        cornerRadius = 24.dp,
        strong = true,
        accent = ReaderViolet,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xF20A0F1E))
                .heightIn(max = 480.dp)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Chapters (${chapters.size})",
                        fontFamily = BodyFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.5.sp,
                        color = GalxColors.StarlightText
                    )
                    Text(
                        text = "Tap any chapter to jump immediately",
                        fontFamily = BodyFontFamily,
                        fontSize = 11.sp,
                        color = GalxColors.MutedStarText
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlassCard(
                        cornerRadius = 50.dp,
                        strong = reversed,
                        accent = ReaderViolet,
                        onClick = { reversed = !reversed },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.SwapVert,
                                contentDescription = "Reverse Order",
                                tint = if (reversed) ReaderAccent else GalxColors.StarlightText,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                    }
                    GlassCard(
                        cornerRadius = 50.dp,
                        strong = false,
                        accent = ReaderViolet,
                        onClick = onDismiss,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close",
                                tint = GalxColors.MutedStarText,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            LazyColumn(
                state = sheetListState,
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(7.dp),
                contentPadding = PaddingValues(bottom = 6.dp)
            ) {
                itemsIndexed(indexedChapters, key = { _, pair -> "ch_${pair.first}_${pair.second.url}" }) { _, (origIdx, ep) ->
                    val isCurrent = origIdx == currentChapterIdx
                    val isRead = MangaLibraryStore.chapterKey(providerId, ep.url) in readChapterKeys
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = when {
                            isCurrent -> ReaderViolet.copy(alpha = 0.22f)
                            else -> Color(0xFF12182B)
                        },
                        border = BorderStroke(
                            1.dp,
                            if (isCurrent) ReaderAccent.copy(alpha = 0.72f) else Color.White.copy(alpha = 0.07f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelectChapter(origIdx) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = ep.title.ifBlank { "Chapter ${ep.number}" },
                                    fontFamily = BodyFontFamily,
                                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 13.5.sp,
                                    color = when {
                                        isCurrent -> ReaderAccent
                                        isRead -> GalxColors.MutedStarText
                                        else -> GalxColors.StarlightText
                                    },
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (ep.airDate.isNotBlank()) {
                                    Text(
                                        text = ep.airDate,
                                        fontFamily = BodyFontFamily,
                                        fontSize = 10.5.sp,
                                        color = GalxColors.MutedStarText.copy(alpha = 0.75f),
                                        maxLines = 1
                                    )
                                }
                            }
                            if (isCurrent) {
                                PixelBadge(text = "READING", accent = ReaderAccent)
                            } else if (isRead) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Read",
                                    tint = GalxColors.SuccessMint.copy(alpha = 0.78f),
                                    modifier = Modifier.size(16.dp)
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
private fun ReaderNavButton(
    label: String,
    leadingIcon: androidx.compose.ui.graphics.vector.ImageVector?,
    trailingIcon: androidx.compose.ui.graphics.vector.ImageVector?,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(13.dp)
    Box(
        modifier = Modifier
            .then(
                if (enabled) Modifier.liquidTouch(shape = shape, accent = ReaderViolet, pressScale = 0.95f, onClick = onClick)
                else Modifier.clip(shape)
            )
            .background(
                if (enabled) ReaderVioletDeep.copy(alpha = 0.26f) else Color.White.copy(alpha = 0.04f)
            )
            .border(
                width = 0.9.dp,
                color = if (enabled) ReaderAccent.copy(alpha = 0.42f) else Color.White.copy(alpha = 0.08f),
                shape = shape
            )
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = if (enabled) GalxColors.StarlightText else GalxColors.MutedStarText.copy(alpha = 0.4f),
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = label,
                fontFamily = BodyFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.5.sp,
                color = if (enabled) GalxColors.StarlightText else GalxColors.MutedStarText.copy(alpha = 0.4f)
            )
            if (trailingIcon != null) {
                Icon(
                    imageVector = trailingIcon,
                    contentDescription = null,
                    tint = if (enabled) GalxColors.StarlightText else GalxColors.MutedStarText.copy(alpha = 0.4f),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun ReaderToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp), verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(
                text = title,
                fontFamily = BodyFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                color = GalxColors.StarlightText
            )
            Text(
                text = subtitle,
                fontFamily = BodyFontFamily,
                fontSize = 11.sp,
                color = GalxColors.MutedStarText
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = ReaderVioletDeep,
                uncheckedThumbColor = GalxColors.MutedStarText,
                uncheckedTrackColor = Color.White.copy(alpha = 0.12f)
            )
        )
    }
}

@Composable
private fun WebtoonStripReader(
    pages: List<MangaPage>,
    initialPage: Int,
    seekTargetPage: Int,
    seekTick: Int,
    isScrubbing: Boolean,
    dataSaverEnabled: Boolean,
    autoScrollActive: Boolean,
    autoScrollSpeed: Int,
    colorFilter: ColorFilter?,
    currentChapterTitle: String,
    nextChapterTitle: String?,
    hasNextChapter: Boolean,
    seamlessChapters: Boolean,
    hasMultipleChapters: Boolean,
    onStopAutoScroll: () -> Unit,
    onGoNextChapter: () -> Unit,
    onOpenChapterList: () -> Unit,
    onPageChanged: (Int) -> Unit,
    onToggleHud: () -> Unit
) {
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialPage.coerceIn(0, pages.lastIndex))
    val isDragged by listState.interactionSource.collectIsDraggedAsState()
    val isDraggedState by rememberUpdatedState(isDragged)
    val canSeamlessAdvanceState by rememberUpdatedState(seamlessChapters && hasNextChapter)
    val onGoNextState by rememberUpdatedState(onGoNextChapter)
    val triggerPx = with(LocalDensity.current) { 104.dp.toPx() }

    var zoomScale by remember { mutableFloatStateOf(1f) }
    var panX by remember { mutableFloatStateOf(0f) }
    var boxSize by remember { mutableStateOf(IntSize.Zero) }
    var pullUpPx by remember { mutableFloatStateOf(0f) }
    var pullTriggered by remember { mutableStateOf(false) }

    LaunchedEffect(isDragged) {
        if (!isDragged && !pullTriggered) {
            pullUpPx = 0f
        }
    }

    val pullNextConnection = remember(triggerPx) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (available.y > 0f && pullUpPx > 0f) {
                    pullUpPx = (pullUpPx - available.y).coerceAtLeast(0f)
                }
                return Offset.Zero
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                if (canSeamlessAdvanceState &&
                    isDraggedState &&
                    !pullTriggered &&
                    !listState.canScrollForward &&
                    available.y < -0.5f
                ) {
                    pullUpPx = (pullUpPx + (-available.y)).coerceAtMost(triggerPx * 1.15f)
                    if (pullUpPx >= triggerPx) {
                        pullTriggered = true
                        onGoNextState()
                    }
                }
                return Offset.Zero
            }
        }
    }

    val visibleIdx by remember(pages.size) {
        derivedStateOf {
            val info = listState.layoutInfo
            val visible = info.visibleItemsInfo
            val footerVisible = visible.any { it.index >= pages.size }
            val viewportMid = (info.viewportStartOffset + info.viewportEndOffset) / 2
            val midIdx = visible.firstOrNull { item ->
                item.index in pages.indices && viewportMid in item.offset..(item.offset + item.size)
            }?.index
            resolveWebtoonPageIndex(
                firstVisibleIndex = listState.firstVisibleItemIndex,
                midpointItemIndex = midIdx,
                footerVisible = footerVisible,
                canScrollForward = listState.canScrollForward,
                totalPages = pages.size
            )
        }
    }

    LaunchedEffect(visibleIdx, isScrubbing) {
        if (!isScrubbing) {
            onPageChanged(visibleIdx)
        }
    }

    LaunchedEffect(seekTick) {
        if (seekTick > 0) {
            val target = seekTargetPage.coerceIn(0, pages.lastIndex)
            if (listState.firstVisibleItemIndex != target) {
                listState.scrollToItem(target)
            }
        }
    }

    // Smooth Auto-Scroll loop (advances to next chapter cleanly if seamlessChapters is ON)
    LaunchedEffect(autoScrollActive, autoScrollSpeed, seamlessChapters, hasNextChapter) {
        if (!autoScrollActive) return@LaunchedEffect
        while (autoScrollActive) {
            val deltaPx = autoScrollSpeed * 2.4f
            val consumed = listState.scrollBy(deltaPx)
            if (consumed == 0f) {
                if (seamlessChapters && hasNextChapter && !pullTriggered) {
                    delay(1000L)
                    if (autoScrollActive && !pullTriggered) {
                        pullTriggered = true
                        onGoNextState()
                    }
                } else {
                    onStopAutoScroll()
                }
                break
            }
            delay(16L)
        }
    }

    val pullProgress = (pullUpPx / triggerPx).coerceIn(0f, 1f)

    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(pullNextConnection)
            .onSizeChanged { boxSize = it }
            .graphicsLayer {
                scaleX = zoomScale
                scaleY = zoomScale
                translationX = panX
            }
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = { onToggleHud() },
                    onDoubleTap = {
                        if (zoomScale > 1.05f) {
                            zoomScale = 1f
                            panX = 0f
                        } else {
                            zoomScale = 1.9f
                        }
                    }
                )
            }
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    do {
                        val event = awaitPointerEvent()
                        val pressedCount = event.changes.count { it.pressed }
                        if (pressedCount >= 2) {
                            val zoom = event.calculateZoom()
                            val pan = event.calculatePan()
                            val nextScale = (zoomScale * zoom).coerceIn(1f, 3f)
                            zoomScale = nextScale
                            val maxX = (boxSize.width * (nextScale - 1f)) / 2f
                            panX = if (nextScale > 1.02f) (panX + pan.x).coerceIn(-maxX, maxX) else 0f
                            event.changes.forEach { if (it.positionChanged()) it.consume() }
                        } else if (pressedCount == 1 && zoomScale > 1.02f) {
                            val pan = event.calculatePan()
                            if (abs(pan.x) > abs(pan.y)) {
                                val maxX = (boxSize.width * (zoomScale - 1f)) / 2f
                                panX = (panX + pan.x).coerceIn(-maxX, maxX)
                            }
                        }
                    } while (event.changes.any { it.pressed })
                }
            },
        contentPadding = PaddingValues(top = 4.dp, bottom = 24.dp)
    ) {
        itemsIndexed(pages, key = { idx, p -> "${idx}_${p.imageUrl}" }) { idx, page ->
            MangaPageImageBox(
                page = page,
                pageNumber = idx + 1,
                contentScale = ContentScale.FillWidth,
                dataSaverEnabled = dataSaverEnabled,
                colorFilter = colorFilter,
                modifier = Modifier.fillMaxWidth()
            )
        }

        item(key = "webtoon_chapter_end_card") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 28.dp)
                    .navigationBarsPadding()
            ) {
                GlassCard(
                    cornerRadius = 22.dp,
                    strong = true,
                    accent = ReaderViolet,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xE80C1122))
                            .padding(horizontal = 20.dp, vertical = 22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PixelBadge(
                            text = if (hasNextChapter) "CHAPTER FINISHED" else "UP TO DATE",
                            accent = if (hasNextChapter) ReaderAccent else GalxColors.SuccessMint
                        )
                        Text(
                            text = currentChapterTitle.ifBlank { "End of Chapter" },
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.5.sp,
                            color = GalxColors.StarlightText,
                            textAlign = TextAlign.Center
                        )

                        if (hasNextChapter) {
                            Text(
                                text = "Up Next: ${nextChapterTitle.orEmpty()}",
                                fontFamily = BodyFontFamily,
                                fontSize = 12.5.sp,
                                color = ReaderAccent,
                                textAlign = TextAlign.Center
                            )

                            if (seamlessChapters) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(Color.White.copy(alpha = 0.10f))
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(pullProgress)
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(Brush.horizontalGradient(listOf(GalxColors.NebulaCyan, ReaderViolet)))
                                    )
                                }
                                Text(
                                    text = when {
                                        pullTriggered -> "Opening next chapter..."
                                        pullProgress > 0.1f -> "Keep pulling up to continue..."
                                        else -> "Pull up or tap below to continue seamlessly"
                                    },
                                    fontFamily = BodyFontFamily,
                                    fontSize = 11.sp,
                                    color = GalxColors.MutedStarText,
                                    textAlign = TextAlign.Center
                                )
                            }

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                LiquidChip(
                                    text = "Next Chapter",
                                    selected = true,
                                    accent = ReaderViolet,
                                    trailingIcon = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    onClick = {
                                        if (!pullTriggered) {
                                            pullTriggered = true
                                            onGoNextChapter()
                                        }
                                    }
                                )
                                if (hasMultipleChapters) {
                                    LiquidChip(
                                        text = "Chapters",
                                        selected = false,
                                        accent = ReaderViolet,
                                        onClick = onOpenChapterList
                                    )
                                }
                            }
                        } else {
                            Text(
                                text = "You've reached the last available chapter.",
                                fontFamily = BodyFontFamily,
                                fontSize = 12.sp,
                                color = GalxColors.MutedStarText,
                                textAlign = TextAlign.Center
                            )
                            if (hasMultipleChapters) {
                                LiquidChip(
                                    text = "Browse All Chapters",
                                    selected = true,
                                    accent = ReaderViolet,
                                    onClick = onOpenChapterList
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
private fun PagedMangaReader(
    pages: List<MangaPage>,
    initialPage: Int,
    seekTargetPage: Int,
    seekTick: Int,
    isScrubbing: Boolean,
    reverseLayout: Boolean,
    dataSaverEnabled: Boolean,
    colorFilter: ColorFilter?,
    currentChapterTitle: String,
    prevChapterTitle: String?,
    nextChapterTitle: String?,
    hasPrevChapter: Boolean,
    hasNextChapter: Boolean,
    seamlessChapters: Boolean,
    onGoNextChapter: () -> Unit,
    onGoPrevChapterAtEnd: () -> Unit,
    onPageChanged: (Int) -> Unit,
    onToggleHud: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val hasPrevSlot = seamlessChapters && hasPrevChapter
    val hasNextSlot = seamlessChapters && hasNextChapter
    val pageOffset = if (hasPrevSlot) 1 else 0
    val totalSlots = pages.size + (if (hasPrevSlot) 1 else 0) + (if (hasNextSlot) 1 else 0)
    val nextSlotIndex = pageOffset + pages.size

    val pagerState = rememberPagerState(
        initialPage = initialPage.coerceIn(0, pages.lastIndex) + pageOffset,
        pageCount = { totalSlots }
    )
    var transitionTriggered by remember { mutableStateOf(false) }

    LaunchedEffect(pagerState.currentPage, isScrubbing, pageOffset, pages.size) {
        if (!isScrubbing) {
            val realIdx = pagerState.currentPage - pageOffset
            if (realIdx in pages.indices) {
                onPageChanged(realIdx)
            }
        }
    }

    LaunchedEffect(pagerState.settledPage, hasPrevSlot, hasNextSlot) {
        if (transitionTriggered) return@LaunchedEffect
        when {
            hasNextSlot && pagerState.settledPage == nextSlotIndex -> {
                transitionTriggered = true
                delay(180L)
                onGoNextChapter()
            }
            hasPrevSlot && pagerState.settledPage == 0 -> {
                transitionTriggered = true
                delay(180L)
                onGoPrevChapterAtEnd()
            }
        }
    }

    LaunchedEffect(seekTick) {
        if (seekTick > 0) {
            val targetSlot = seekTargetPage.coerceIn(0, pages.lastIndex) + pageOffset
            if (pagerState.currentPage != targetSlot) {
                pagerState.scrollToPage(targetSlot)
            }
        }
    }

    HorizontalPager(
        state = pagerState,
        reverseLayout = reverseLayout,
        beyondViewportPageCount = 1,
        modifier = Modifier.fillMaxSize()
    ) { slotIdx ->
        val isPrevSlot = hasPrevSlot && slotIdx == 0
        val isNextSlot = hasNextSlot && slotIdx == nextSlotIndex

        if (isPrevSlot || isNextSlot) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {
                            if (!transitionTriggered) {
                                transitionTriggered = true
                                if (isNextSlot) onGoNextChapter() else onGoPrevChapterAtEnd()
                            }
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                GlassCard(
                    cornerRadius = 22.dp,
                    strong = true,
                    accent = ReaderViolet,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 28.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xEE0C1122))
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        PixelBadge(
                            text = if (isNextSlot) "NEXT CHAPTER" else "PREVIOUS CHAPTER",
                            accent = ReaderAccent
                        )
                        Text(
                            text = if (isNextSlot) {
                                nextChapterTitle?.ifBlank { "Next Chapter" } ?: "Next Chapter"
                            } else {
                                prevChapterTitle?.ifBlank { "Previous Chapter" } ?: "Previous Chapter"
                            },
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = GalxColors.StarlightText,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = if (isNextSlot) "Finished $currentChapterTitle" else "Returning from $currentChapterTitle",
                            fontFamily = BodyFontFamily,
                            fontSize = 12.sp,
                            color = GalxColors.MutedStarText,
                            textAlign = TextAlign.Center
                        )
                        CircularProgressIndicator(
                            color = ReaderAccent,
                            strokeWidth = 2.2.dp,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        } else {
            val pageIdx = (slotIdx - pageOffset).coerceIn(0, pages.lastIndex)
            var scale by remember(slotIdx) { mutableFloatStateOf(1f) }
            var offsetX by remember(slotIdx) { mutableFloatStateOf(0f) }
            var offsetY by remember(slotIdx) { mutableFloatStateOf(0f) }
            var boxSize by remember { mutableStateOf(IntSize.Zero) }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .onSizeChanged { boxSize = it }
                    .pointerInput(slotIdx, reverseLayout, totalSlots) {
                        detectTapGestures(
                            onTap = { tapOffset ->
                                if (scale <= 1.05f && boxSize.width > 0) {
                                    val xRatio = tapOffset.x / boxSize.width.toFloat()
                                    when {
                                        xRatio < 0.28f -> {
                                            val delta = if (reverseLayout) 1 else -1
                                            val target = (pagerState.currentPage + delta).coerceIn(0, totalSlots - 1)
                                            if (target != pagerState.currentPage) {
                                                scope.launch { pagerState.animateScrollToPage(target) }
                                            }
                                        }
                                        xRatio > 0.72f -> {
                                            val delta = if (reverseLayout) -1 else 1
                                            val target = (pagerState.currentPage + delta).coerceIn(0, totalSlots - 1)
                                            if (target != pagerState.currentPage) {
                                                scope.launch { pagerState.animateScrollToPage(target) }
                                            }
                                        }
                                        else -> onToggleHud()
                                    }
                                } else {
                                    onToggleHud()
                                }
                            },
                            onDoubleTap = {
                                if (scale > 1.05f) {
                                    scale = 1f
                                    offsetX = 0f
                                    offsetY = 0f
                                } else {
                                    scale = 2.2f
                                }
                            }
                        )
                    }
                    .pointerInput(slotIdx) {
                        awaitEachGesture {
                            awaitFirstDown(requireUnconsumed = false)
                            do {
                                val event = awaitPointerEvent()
                                val pressedCount = event.changes.count { it.pressed }
                                if (pressedCount >= 2) {
                                    val zoom = event.calculateZoom()
                                    val pan = event.calculatePan()
                                    val nextScale = (scale * zoom).coerceIn(1f, 3.5f)
                                    scale = nextScale
                                    if (nextScale > 1.02f) {
                                        val maxX = (boxSize.width * (nextScale - 1f)) / 2f
                                        val maxY = (boxSize.height * (nextScale - 1f)) / 2f
                                        offsetX = (offsetX + pan.x).coerceIn(-maxX, maxX)
                                        offsetY = (offsetY + pan.y).coerceIn(-maxY, maxY)
                                    } else {
                                        offsetX = 0f
                                        offsetY = 0f
                                    }
                                    event.changes.forEach { if (it.positionChanged()) it.consume() }
                                } else if (pressedCount == 1 && scale > 1.02f) {
                                    val pan = event.calculatePan()
                                    val maxX = (boxSize.width * (scale - 1f)) / 2f
                                    val maxY = (boxSize.height * (scale - 1f)) / 2f
                                    val nextX = (offsetX + pan.x).coerceIn(-maxX, maxX)
                                    val nextY = (offsetY + pan.y).coerceIn(-maxY, maxY)
                                    val hittingHorizontalEdge = abs(nextX - offsetX) < 0.5f && abs(pan.x) > abs(pan.y)
                                    if (!hittingHorizontalEdge) {
                                        offsetX = nextX
                                        offsetY = nextY
                                        event.changes.forEach { if (it.positionChanged()) it.consume() }
                                    }
                                }
                            } while (event.changes.any { it.pressed })
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                MangaPageImageBox(
                    page = pages[pageIdx],
                    pageNumber = pageIdx + 1,
                    contentScale = ContentScale.Fit,
                    dataSaverEnabled = dataSaverEnabled,
                    colorFilter = colorFilter,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                            translationX = offsetX
                            translationY = offsetY
                        }
                )
            }
        }
    }
}

@Composable
private fun MangaPageImageBox(
    page: MangaPage,
    pageNumber: Int,
    contentScale: ContentScale,
    dataSaverEnabled: Boolean,
    colorFilter: ColorFilter? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var retryTick by remember(page.imageUrl) { mutableIntStateOf(0) }
    var autoRetried by remember(page.imageUrl) { mutableStateOf(false) }
    var useRawFallback by remember(page.imageUrl, dataSaverEnabled) { mutableStateOf(false) }
    var isLoading by remember(page.imageUrl, retryTick, useRawFallback) { mutableStateOf(true) }
    var isError by remember(page.imageUrl, retryTick, useRawFallback) { mutableStateOf(false) }
    var imageAspectRatio by remember(page.imageUrl) { mutableStateOf<Float?>(null) }

    val effectiveSaver = dataSaverEnabled && !useRawFallback

    key(page.imageUrl, retryTick, effectiveSaver) {
        val request = remember(page.imageUrl, page.headers, retryTick, effectiveSaver) {
            buildPageImageRequest(context, page, effectiveSaver, bypassCache = retryTick > 0)
        }

        Box(
            modifier = modifier,
            contentAlignment = Alignment.Center
        ) {
            val imageModifier = when {
                contentScale == ContentScale.FillWidth && imageAspectRatio != null -> Modifier
                    .fillMaxWidth()
                    .aspectRatio(imageAspectRatio!!)
                contentScale == ContentScale.Fit -> Modifier.fillMaxSize()
                else -> Modifier.fillMaxWidth()
            }
            val activeLoader = LocalReaderImageLoader.current ?: context.imageLoader
            AsyncImage(
                model = request,
                contentDescription = "Page $pageNumber",
                imageLoader = activeLoader,
                contentScale = contentScale,
                colorFilter = colorFilter,
                onState = { state ->
                    when (state) {
                        is AsyncImagePainter.State.Loading -> {
                            isLoading = true
                            isError = false
                        }
                        is AsyncImagePainter.State.Success -> {
                            isLoading = false
                            isError = false
                            val drawable = state.result.drawable
                            val w = drawable.intrinsicWidth
                            val h = drawable.intrinsicHeight
                            if (w > 0 && h > 0) {
                                imageAspectRatio = (w.toFloat() / h.toFloat()).coerceIn(0.15f, 4.0f)
                            }
                        }
                        is AsyncImagePainter.State.Error -> {
                            if (effectiveSaver && canUseDataSaverProxy(page)) {
                                useRawFallback = true
                            } else if (!autoRetried) {
                                autoRetried = true
                                scope.launch {
                                    delay(900L)
                                    retryTick++
                                }
                            } else {
                                isLoading = false
                                isError = true
                            }
                        }
                        else -> Unit
                    }
                },
                modifier = imageModifier
            )

            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator(
                            color = ReaderAccent,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(26.dp)
                        )
                        Text(
                            text = "Page $pageNumber",
                            fontFamily = BodyFontFamily,
                            fontSize = 11.sp,
                            color = GalxColors.MutedStarText
                        )
                    }
                }
            }

            if (isError) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { retryTick++ },
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Page $pageNumber failed to load",
                            fontFamily = BodyFontFamily,
                            fontSize = 12.sp,
                            color = GalxColors.MutedStarText
                        )
                        LiquidChip(
                            text = "Retry Page",
                            selected = true,
                            accent = ReaderViolet,
                            trailingIcon = Icons.Rounded.Refresh,
                            onClick = { retryTick++ }
                        )
                    }
                }
            }
        }
    }
}
