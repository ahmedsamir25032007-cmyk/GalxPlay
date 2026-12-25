package com.samir.galxplay.ui.manga

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material.icons.rounded.ViewCarousel
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.samir.galxplay.domain.model.Episode
import com.samir.galxplay.domain.model.MangaPage
import com.samir.galxplay.engine.ProviderRepository
import com.samir.galxplay.ui.components.GlassCard
import com.samir.galxplay.ui.components.LiquidChip
import com.samir.galxplay.ui.components.PixelBadge
import com.samir.galxplay.ui.theme.BodyFontFamily
import com.samir.galxplay.ui.theme.GalxColors
import kotlinx.coroutines.launch

private val ReaderAccent = Color(0xFFC4B5FD)
private val ReaderViolet = Color(0xFFA78BFA)

@Composable
fun MangaReaderScreen(
    repository: ProviderRepository,
    providerId: String,
    mangaTitle: String,
    chapters: List<Episode>,
    initialChapterIndex: Int,
    initialPageIndex: Int,
    initialReaderMode: String,
    onSaveProgress: (chapter: Episode, pageIndex: Int, totalPages: Int) -> Unit,
    onChangeReaderMode: (String) -> Unit,
    onClose: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val safeStartIdx = initialChapterIndex.coerceIn(0, (chapters.size - 1).coerceAtLeast(0))
    var currentChapterIdx by remember { mutableIntStateOf(safeStartIdx) }
    var readerMode by remember { mutableStateOf(initialReaderMode.ifBlank { "webtoon" }) }
    var showHud by remember { mutableStateOf(true) }

    var pages by remember { mutableStateOf<List<MangaPage>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var reloadTick by remember { mutableIntStateOf(0) }
    var currentPageIdx by remember { mutableIntStateOf(initialPageIndex.coerceAtLeast(0)) }

    val currentChapter = chapters.getOrNull(currentChapterIdx)

    BackHandler(enabled = true) {
        onClose()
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
                onSaveProgress(ch, targetPage, loaded.size)
            }
        } catch (e: Exception) {
            loadError = e.message ?: "Failed to load chapter pages"
        } finally {
            isLoading = false
        }
    }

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
                    WebtoonStripReader(
                        pages = pages,
                        initialPage = currentPageIdx,
                        onPageChanged = { idx ->
                            currentPageIdx = idx
                            currentChapter?.let { onSaveProgress(it, idx, pages.size) }
                        },
                        onToggleHud = { showHud = !showHud }
                    )
                } else {
                    PagedMangaReader(
                        pages = pages,
                        initialPage = currentPageIdx,
                        reverseLayout = readerMode == "paged_rtl",
                        onPageChanged = { idx ->
                            currentPageIdx = idx
                            currentChapter?.let { onSaveProgress(it, idx, pages.size) }
                        },
                        onToggleHud = { showHud = !showHud }
                    )
                }
            }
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
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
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
                            readerMode = nextMode
                            onChangeReaderMode(nextMode)
                        }
                    )
                }
            }
        }

        // Bottom Liquid Glass HUD
        AnimatedVisibility(
            visible = showHud && pages.isNotEmpty(),
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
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
                        val hasPrev = currentChapterIdx < chapters.lastIndex
                        val hasNext = currentChapterIdx > 0

                        LiquidChip(
                            text = "Prev",
                            selected = hasPrev,
                            accent = ReaderViolet,
                            trailingIcon = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                            onClick = {
                                if (hasPrev) {
                                    currentChapterIdx += 1
                                    currentPageIdx = 0
                                }
                            }
                        )

                        PixelBadge(
                            text = "${currentPageIdx + 1} / ${pages.size}",
                            accent = ReaderAccent
                        )

                        LiquidChip(
                            text = "Next",
                            selected = hasNext,
                            accent = ReaderViolet,
                            trailingIcon = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            onClick = {
                                if (hasNext) {
                                    currentChapterIdx -= 1
                                    currentPageIdx = 0
                                }
                            }
                        )
                    }

                    if (pages.size > 1) {
                        Slider(
                            value = currentPageIdx.toFloat().coerceIn(0f, pages.lastIndex.toFloat()),
                            onValueChange = { v ->
                                val target = v.toInt().coerceIn(0, pages.lastIndex)
                                currentPageIdx = target
                            },
                            valueRange = 0f..pages.lastIndex.toFloat(),
                            colors = SliderDefaults.colors(
                                thumbColor = ReaderAccent,
                                activeTrackColor = ReaderViolet,
                                inactiveTrackColor = Color.White.copy(alpha = 0.16f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WebtoonStripReader(
    pages: List<MangaPage>,
    initialPage: Int,
    onPageChanged: (Int) -> Unit,
    onToggleHud: () -> Unit
) {
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialPage.coerceIn(0, pages.lastIndex))
    var zoomScale by remember { mutableFloatStateOf(1f) }

    val visibleIdx by remember {
        derivedStateOf { listState.firstVisibleItemIndex.coerceIn(0, pages.lastIndex) }
    }

    LaunchedEffect(visibleIdx) {
        onPageChanged(visibleIdx)
    }

    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                scaleX = zoomScale
                scaleY = zoomScale
            }
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = { onToggleHud() },
                    onDoubleTap = { zoomScale = if (zoomScale > 1.05f) 1f else 2f }
                )
            },
        contentPadding = PaddingValues(vertical = 4.dp)
    ) {
        itemsIndexed(pages, key = { idx, p -> "${idx}_${p.imageUrl}" }) { idx, page ->
            MangaPageImageBox(
                page = page,
                pageNumber = idx + 1,
                contentScale = ContentScale.FillWidth,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun PagedMangaReader(
    pages: List<MangaPage>,
    initialPage: Int,
    reverseLayout: Boolean,
    onPageChanged: (Int) -> Unit,
    onToggleHud: () -> Unit
) {
    val pagerState = rememberPagerState(
        initialPage = initialPage.coerceIn(0, pages.lastIndex),
        pageCount = { pages.size }
    )

    LaunchedEffect(pagerState.currentPage) {
        onPageChanged(pagerState.currentPage)
    }

    HorizontalPager(
        state = pagerState,
        reverseLayout = reverseLayout,
        modifier = Modifier.fillMaxSize()
    ) { idx ->
        var scale by remember(idx) { mutableFloatStateOf(1f) }
        var offsetX by remember(idx) { mutableFloatStateOf(0f) }
        var offsetY by remember(idx) { mutableFloatStateOf(0f) }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(idx) {
                    detectTapGestures(
                        onTap = { onToggleHud() },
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
                .pointerInput(idx) {
                    detectTransformGestures { _, pan, zoom, _ ->
                        val nextScale = (scale * zoom).coerceIn(1f, 3.5f)
                        scale = nextScale
                        if (nextScale > 1.05f) {
                            offsetX += pan.x
                            offsetY += pan.y
                        } else {
                            offsetX = 0f
                            offsetY = 0f
                        }
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            MangaPageImageBox(
                page = pages[idx],
                pageNumber = idx + 1,
                contentScale = ContentScale.Fit,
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
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var retryTick by remember(page.imageUrl) { mutableIntStateOf(0) }
    var isLoading by remember(page.imageUrl, retryTick) { mutableStateOf(true) }
    var isError by remember(page.imageUrl, retryTick) { mutableStateOf(false) }

    key(page.imageUrl, retryTick) {
        val request = remember(page.imageUrl, page.headers, retryTick) {
            ImageRequest.Builder(context)
                .data(page.imageUrl)
                .crossfade(false)
                .apply {
                    page.headers.forEach { (k, v) ->
                        if (k.isNotBlank() && v.isNotBlank()) addHeader(k, v)
                    }
                }
                .build()
        }

        Box(
            modifier = modifier,
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = request,
                contentDescription = "Page $pageNumber",
                contentScale = contentScale,
                onLoading = {
                    isLoading = true
                    isError = false
                },
                onSuccess = {
                    isLoading = false
                    isError = false
                },
                onError = {
                    isLoading = false
                    isError = true
                },
                modifier = Modifier.fillMaxWidth()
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
