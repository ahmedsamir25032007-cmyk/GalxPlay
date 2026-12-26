package com.samir.galxplay.ui.manga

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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material.icons.rounded.ViewCarousel
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import java.util.concurrent.TimeUnit
import okhttp3.OkHttpClient
import okhttp3.Dispatcher
import okhttp3.ConnectionPool
import com.samir.galxplay.engine.GalxDnsManager
import coil.memory.MemoryCache
import coil.disk.DiskCache
import coil.compose.AsyncImagePainter
import coil.ImageLoader
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.CompositionLocalProvider
import coil.imageLoader
import coil.request.ImageRequest
import coil.size.Size
import coil.request.CachePolicy
import com.samir.galxplay.domain.model.Episode
import com.samir.galxplay.domain.model.MangaPage
import com.samir.galxplay.engine.ProviderRepository
import com.samir.galxplay.ui.components.GlassCard
import com.samir.galxplay.ui.components.LiquidChip
import com.samir.galxplay.ui.components.PixelBadge
import com.samir.galxplay.ui.components.liquidTouch
import com.samir.galxplay.ui.theme.BodyFontFamily
import com.samir.galxplay.ui.theme.GalxColors
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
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
    onSaveProgress: (chapter: Episode, pageIndex: Int, totalPages: Int) -> Unit,
    onChangeReaderMode: (String) -> Unit,
    onUpdateReaderPrefs: (dataSaver: Boolean?, autoDetect: Boolean?, keepScreenOn: Boolean?, scrollSpeed: Int?) -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val view = LocalView.current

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
    var readerMode by remember { mutableStateOf(initialReaderMode.ifBlank { "webtoon" }) }
    var showHud by remember { mutableStateOf(true) }
    var showSettingsSheet by remember { mutableStateOf(false) }

    var localDataSaver by remember(dataSaverEnabled) { mutableStateOf(dataSaverEnabled) }
    var localAutoDetect by remember(autoDetectMode) { mutableStateOf(autoDetectMode) }
    var localKeepScreenOn by remember(keepScreenOn) { mutableStateOf(keepScreenOn) }
    var localScrollSpeed by remember(autoScrollSpeed) { mutableIntStateOf(autoScrollSpeed.coerceIn(1, 5)) }
    var autoScrollActive by remember { mutableStateOf(false) }

    var pages by remember { mutableStateOf<List<MangaPage>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var reloadTick by remember { mutableIntStateOf(0) }
    var currentPageIdx by remember { mutableIntStateOf(initialPageIndex.coerceAtLeast(0)) }

    // Explicit seek command so Slider jumps reliably in Webtoon, RTL, and LTR
    var isScrubbing by remember { mutableStateOf(false) }
    var sliderPreviewIdx by remember { mutableIntStateOf(initialPageIndex.coerceAtLeast(0)) }
    var seekTargetPage by remember { mutableIntStateOf(initialPageIndex.coerceAtLeast(0)) }
    var seekTick by remember { mutableIntStateOf(0) }

    val currentChapter = chapters.getOrNull(currentChapterIdx)

    // Smart chapter order detection (newest-first vs oldest-first)
    val isAscendingOrder = remember(chapters) {
        chapters.size >= 2 && chapters.first().number < chapters.last().number
    }
    val prevChapterIdx = if (isAscendingOrder) currentChapterIdx - 1 else currentChapterIdx + 1
    val nextChapterIdx = if (isAscendingOrder) currentChapterIdx + 1 else currentChapterIdx - 1
    val hasPrevChapter = prevChapterIdx in chapters.indices
    val hasNextChapter = nextChapterIdx in chapters.indices

    // Keep screen awake while reading
    DisposableEffect(localKeepScreenOn) {
        view.keepScreenOn = localKeepScreenOn
        onDispose { view.keepScreenOn = false }
    }

    BackHandler(enabled = true) {
        if (showSettingsSheet) {
            showSettingsSheet = false
        } else {
            onClose()
        }
    }

    // Load chapter pages from QuickJS provider
    LaunchedEffect(currentChapter?.url, reloadTick) {
        val ch = currentChapter
        if (ch == null) {
            pages = emptyList()
            loadError = "Chapter not found"
            isLoading = false
            return@LaunchedEffect
        }
        autoScrollActive = false
        isLoading = true
        loadError = null
        pages = emptyList()
        try {
            val loaded = repository.loadPages(providerId, ch.url)
            if (loaded.isEmpty()) {
                loadError = "No readable pages returned for this chapter."
            } else {
                pages = loaded
                val targetPage = if (currentChapterIdx == safeStartIdx && reloadTick == 0) {
                    initialPageIndex.coerceIn(0, loaded.lastIndex)
                } else {
                    0
                }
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

    // Komikku-style background preloading for next 3 pages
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

    val displayedPageIdx = if (isScrubbing) sliderPreviewIdx else currentPageIdx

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
                            onClick = { reloadTick++ }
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
                            onStopAutoScroll = { autoScrollActive = false },
                            onPageChanged = { idx ->
                                currentPageIdx = idx
                                if (!isScrubbing) sliderPreviewIdx = idx
                                currentChapter?.let { onSaveProgress(it, idx, pages.size) }
                            },
                            onToggleHud = {
                                if (showSettingsSheet) showSettingsSheet = false
                                else showHud = !showHud
                            }
                        )
                    }
                } else {
                    val isRtl = readerMode == "paged_rtl"
                    key(currentChapter?.url, readerMode) {
                        PagedMangaReader(
                            pages = pages,
                            initialPage = currentPageIdx,
                            seekTargetPage = seekTargetPage,
                            seekTick = seekTick,
                            isScrubbing = isScrubbing,
                            reverseLayout = isRtl,
                            dataSaverEnabled = localDataSaver,
                            onPageChanged = { idx ->
                                currentPageIdx = idx
                                if (!isScrubbing) sliderPreviewIdx = idx
                                currentChapter?.let { onSaveProgress(it, idx, pages.size) }
                            },
                            onToggleHud = {
                                if (showSettingsSheet) showSettingsSheet = false
                                else showHud = !showHud
                            }
                        )
                    }
                }
            }
        }

        // Subtle permanent top status-bar scrim so clock/battery stay readable over white manga pages
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(if (showHud) 128.dp else 44.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = if (showHud) 0.86f else 0.58f),
                            Color.Transparent
                        )
                    )
                )
        )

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
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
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

                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Text(
                            text = mangaTitle,
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp,
                            color = GalxColors.StarlightText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = currentChapter?.title.orEmpty(),
                            fontFamily = BodyFontFamily,
                            fontSize = 11.sp,
                            color = ReaderAccent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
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

                    GlassCard(
                        cornerRadius = 50.dp,
                        strong = showSettingsSheet,
                        accent = ReaderViolet,
                        onClick = { showSettingsSheet = !showSettingsSheet },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Tune,
                                contentDescription = "Reader Settings",
                                tint = if (showSettingsSheet) ReaderAccent else GalxColors.StarlightText,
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
            visible = showHud && pages.isNotEmpty() && !showSettingsSheet,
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
                                        currentChapterIdx = prevChapterIdx
                                        currentPageIdx = 0
                                        sliderPreviewIdx = 0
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
                                        currentChapterIdx = nextChapterIdx
                                        currentPageIdx = 0
                                        sliderPreviewIdx = 0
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

        // Liquid Glass Reader Settings Sheet (Komikku-inspired)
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
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Reader Settings",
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

                    Text(
                        text = if (readerMode == "webtoon") {
                            "Tip: Double-tap to zoom · Center tap toggles controls"
                        } else {
                            "Tip: Swipe or tap Left/Right edges to flip pages · Pinch or double-tap to zoom"
                        },
                        fontFamily = BodyFontFamily,
                        fontSize = 11.sp,
                        color = GalxColors.MutedStarText,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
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
    onStopAutoScroll: () -> Unit,
    onPageChanged: (Int) -> Unit,
    onToggleHud: () -> Unit
) {
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialPage.coerceIn(0, pages.lastIndex))
    var zoomScale by remember { mutableFloatStateOf(1f) }
    var panX by remember { mutableFloatStateOf(0f) }
    var boxSize by remember { mutableStateOf(IntSize.Zero) }

    val visibleIdx by remember {
        derivedStateOf { listState.firstVisibleItemIndex.coerceIn(0, pages.lastIndex) }
    }

    LaunchedEffect(visibleIdx, isScrubbing) {
        if (!isScrubbing) {
            onPageChanged(visibleIdx)
        }
    }

    // Respond immediately to Slider page jump
    LaunchedEffect(seekTick) {
        if (seekTick > 0) {
            val target = seekTargetPage.coerceIn(0, pages.lastIndex)
            if (listState.firstVisibleItemIndex != target) {
                listState.scrollToItem(target)
            }
        }
    }

    // Smooth Komikku-style Auto-Scroll loop
    LaunchedEffect(autoScrollActive, autoScrollSpeed) {
        if (!autoScrollActive) return@LaunchedEffect
        while (autoScrollActive) {
            val deltaPx = autoScrollSpeed * 2.4f
            val consumed = listState.scrollBy(deltaPx)
            if (consumed == 0f) {
                onStopAutoScroll()
                break
            }
            delay(16L)
        }
    }

    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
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
        contentPadding = PaddingValues(vertical = 4.dp)
    ) {
        itemsIndexed(pages, key = { idx, p -> "${idx}_${p.imageUrl}" }) { idx, page ->
            MangaPageImageBox(
                page = page,
                pageNumber = idx + 1,
                contentScale = ContentScale.FillWidth,
                dataSaverEnabled = dataSaverEnabled,
                modifier = Modifier.fillMaxWidth()
            )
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
    onPageChanged: (Int) -> Unit,
    onToggleHud: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val pagerState = rememberPagerState(
        initialPage = initialPage.coerceIn(0, pages.lastIndex),
        pageCount = { pages.size }
    )

    LaunchedEffect(pagerState.currentPage, isScrubbing) {
        if (!isScrubbing) {
            onPageChanged(pagerState.currentPage)
        }
    }

    // Respond immediately to Slider page jump
    LaunchedEffect(seekTick) {
        if (seekTick > 0) {
            val target = seekTargetPage.coerceIn(0, pages.lastIndex)
            if (pagerState.currentPage != target) {
                pagerState.scrollToPage(target)
            }
        }
    }

    HorizontalPager(
        state = pagerState,
        reverseLayout = reverseLayout,
        beyondViewportPageCount = 1,
        modifier = Modifier.fillMaxSize()
    ) { idx ->
        var scale by remember(idx) { mutableFloatStateOf(1f) }
        var offsetX by remember(idx) { mutableFloatStateOf(0f) }
        var offsetY by remember(idx) { mutableFloatStateOf(0f) }
        var boxSize by remember { mutableStateOf(IntSize.Zero) }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .onSizeChanged { boxSize = it }
                .pointerInput(idx, reverseLayout) {
                    detectTapGestures(
                        onTap = { tapOffset ->
                            if (scale <= 1.05f && boxSize.width > 0) {
                                val xRatio = tapOffset.x / boxSize.width.toFloat()
                                when {
                                    xRatio < 0.28f -> {
                                        val delta = if (reverseLayout) 1 else -1
                                        val target = (pagerState.currentPage + delta).coerceIn(0, pages.lastIndex)
                                        if (target != pagerState.currentPage) {
                                            scope.launch { pagerState.animateScrollToPage(target) }
                                        }
                                    }
                                    xRatio > 0.72f -> {
                                        val delta = if (reverseLayout) -1 else 1
                                        val target = (pagerState.currentPage + delta).coerceIn(0, pages.lastIndex)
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
                // Smart zoom/pan: NEVER steals 1-finger swipe at 1x zoom so RTL/LTR HorizontalPager works smoothly
                .pointerInput(idx) {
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
                page = pages[idx],
                pageNumber = idx + 1,
                contentScale = ContentScale.Fit,
                dataSaverEnabled = dataSaverEnabled,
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

@Composable
private fun MangaPageImageBox(
    page: MangaPage,
    pageNumber: Int,
    contentScale: ContentScale,
    dataSaverEnabled: Boolean,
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
            val imageModifier = if (contentScale == ContentScale.FillWidth && imageAspectRatio != null) {
                Modifier
                    .fillMaxWidth()
                    .aspectRatio(imageAspectRatio!!)
            } else {
                Modifier.fillMaxWidth()
            }
            val activeLoader = LocalReaderImageLoader.current ?: context.imageLoader
            AsyncImage(
                model = request,
                contentDescription = "Page $pageNumber",
                imageLoader = activeLoader,
                contentScale = contentScale,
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
