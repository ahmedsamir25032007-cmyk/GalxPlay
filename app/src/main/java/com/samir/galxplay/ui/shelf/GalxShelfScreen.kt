package com.samir.galxplay.ui.shelf

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.FormatListNumbered
import androidx.compose.material.icons.rounded.LocalMovies
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.samir.galxplay.engine.OkHttpGalxFetcher
import com.samir.galxplay.shelf.BookLeatherTheme
import com.samir.galxplay.shelf.CachedShelfMeta
import com.samir.galxplay.shelf.CustomShelfRecord
import com.samir.galxplay.shelf.GalxShelfCatalog
import com.samir.galxplay.shelf.GalxShelfMetadataFetcher
import com.samir.galxplay.shelf.GalxShelfSoundEngine
import com.samir.galxplay.shelf.GalxShelfStore
import com.samir.galxplay.shelf.ShelfBook
import com.samir.galxplay.shelf.ShelfMediaKind
import com.samir.galxplay.shelf.ShelfRack
import com.samir.galxplay.shelf.ShelfSearchCandidate
import com.samir.galxplay.ui.theme.BodyFontFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class ShelfScreenStage {
    DOORS,
    HALL
}

private enum class ShelfHallTab(val label: String) {
    MOVIES("Movies"),
    SERIES("Web Series"),
    MY_SHELVES("My Shelves")
}

private data class OpenedEnvelopeState(
    val book: ShelfBook,
    val customShelfId: String? = null
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun GalxShelfScreen(
    shelfStore: GalxShelfStore,
    hapticsEnabled: Boolean,
    onWatchTitle: (String) -> Unit,
    onNotify: (String) -> Unit,
    onClose: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current

    val soundEngine = remember { GalxShelfSoundEngine() }
    val metadataFetcher = remember { GalxShelfMetadataFetcher() }
    var shelfState by remember { mutableStateOf(shelfStore.load()) }

    DisposableEffect(Unit) {
        soundEngine.enabled = shelfState.soundEnabled
        onDispose { soundEngine.release() }
    }

    LaunchedEffect(shelfState.soundEnabled) {
        soundEngine.enabled = shelfState.soundEnabled
    }

    var stage by remember { mutableStateOf(ShelfScreenStage.DOORS) }
    var activeHall by remember { mutableStateOf(ShelfHallTab.MOVIES) }

    // 3D Wooden Door opening animatables
    val leftDoorProgress = remember { Animatable(0f) }
    val rightDoorProgress = remember { Animatable(0f) }
    val doorZoom = remember { Animatable(1f) }
    var isOpeningDoor by remember { mutableStateOf(false) }

    // Hall interactive states
    var showSearchBar by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var showIndexLedger by remember { mutableStateOf(false) }
    var highlightedBookId by remember { mutableStateOf<String?>(null) }
    var isCompassSpinning by remember { mutableStateOf(false) }
    val compassRotation = remember { Animatable(0f) }

    // Envelope card overlay & live metadata cache
    var openedEnvelope by remember { mutableStateOf<OpenedEnvelopeState?>(null) }
    var isLoadingEnvelopeMeta by remember { mutableStateOf(false) }
    val memoryMetaCache = remember { mutableStateMapOf<String, CachedShelfMeta>() }

    // Make Your Shelf dialogs & sheets
    var showCreateShelfDialog by remember { mutableStateOf(false) }
    var addingToCustomShelf by remember { mutableStateOf<CustomShelfRecord?>(null) }
    var pinningBookToShelf by remember { mutableStateOf<ShelfBook?>(null) }
    var editingNoteTarget by remember { mutableStateOf<Pair<String, ShelfBook>?>(null) }
    var deletingCustomShelf by remember { mutableStateOf<CustomShelfRecord?>(null) }

    // Scroll states for shelves so Index Ledger & Compass can jump directly to any book
    val hallListState = rememberLazyListState()
    val rowStates = remember { mutableMapOf<String, LazyListState>() }

    fun rackRowState(rackId: String): LazyListState {
        return rowStates.getOrPut(rackId) { LazyListState() }
    }

    fun cacheKeyFor(book: ShelfBook): String =
        book.imdbId.takeIf { it.isNotBlank() } ?: "${book.kind.name}_${book.title.lowercase()}"

    fun openBookEnvelope(book: ShelfBook, customShelfId: String? = null) {
        if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        soundEngine.playBookPull()
        openedEnvelope = OpenedEnvelopeState(book = book, customShelfId = customShelfId)
        val key = cacheKeyFor(book)
        val cached = memoryMetaCache[key] ?: shelfState.metaCache[key]
        if (cached != null) {
            memoryMetaCache[key] = cached
            isLoadingEnvelopeMeta = false
            scope.launch {
                delay(180L)
                soundEngine.playEnvelopeReveal()
            }
        } else {
            isLoadingEnvelopeMeta = true
            scope.launch {
                delay(180L)
                soundEngine.playEnvelopeReveal()
                val fetched = metadataFetcher.fetchBookMeta(book)
                memoryMetaCache[key] = fetched
                if (fetched.posterUrl.isNotBlank() || fetched.imdbRating.isNotBlank()) {
                    shelfState = shelfStore.cacheMeta(key, fetched)
                }
                isLoadingEnvelopeMeta = false
            }
        }
    }

    fun enterHallWithDoorAnimation(target: ShelfHallTab) {
        if (isOpeningDoor) return
        scope.launch {
            isOpeningDoor = true
            if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            soundEngine.playDoorOpen()
            when (target) {
                ShelfHallTab.MOVIES -> {
                    launch {
                        leftDoorProgress.animateTo(1f, tween(430, easing = FastOutSlowInEasing))
                    }
                    doorZoom.animateTo(1.09f, tween(430, easing = FastOutSlowInEasing))
                }
                ShelfHallTab.SERIES -> {
                    launch {
                        rightDoorProgress.animateTo(1f, tween(430, easing = FastOutSlowInEasing))
                    }
                    doorZoom.animateTo(1.09f, tween(430, easing = FastOutSlowInEasing))
                }
                ShelfHallTab.MY_SHELVES -> {
                    doorZoom.animateTo(1.04f, tween(220, easing = FastOutSlowInEasing))
                }
            }
            activeHall = target
            stage = ShelfScreenStage.HALL
            leftDoorProgress.snapTo(0f)
            rightDoorProgress.snapTo(0f)
            doorZoom.snapTo(1f)
            isOpeningDoor = false
        }
    }

    val currentRacks: List<ShelfRack> = remember(activeHall, shelfState.customShelves) {
        when (activeHall) {
            ShelfHallTab.MOVIES -> GalxShelfCatalog.movieRacks
            ShelfHallTab.SERIES -> GalxShelfCatalog.seriesRacks
            ShelfHallTab.MY_SHELVES -> shelfState.customShelves.mapIndexed { idx, cs ->
                ShelfRack(
                    id = cs.id,
                    title = cs.name,
                    rangeLabel = "SHELF ${idx + 1}",
                    kind = ShelfMediaKind.MOVIE,
                    theme = cs.theme,
                    books = cs.books,
                    isCustom = true
                )
            }
        }
    }

    val filteredRacks: List<ShelfRack> = remember(currentRacks, searchQuery, shelfState.watchedIds) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) {
            currentRacks
        } else {
            currentRacks.mapNotNull { rack ->
                val matches = rack.books.filter { book ->
                    val isWatched = book.id in shelfState.watchedIds
                    when (q) {
                        "watched", "seen" -> isWatched
                        "unwatched", "unseen" -> !isWatched
                        else -> {
                            val numStr = book.number.toString()
                            val padded = numStr.padStart(2, '0')
                            book.title.lowercase().contains(q) ||
                                numStr == q ||
                                padded == q ||
                                "#$numStr" == q ||
                                "#$padded" == q ||
                                book.year.lowercase().contains(q) ||
                                book.country.lowercase().contains(q) ||
                                book.genres.any { it.lowercase().contains(q) } ||
                                book.customNote.lowercase().contains(q)
                        }
                    }
                }
                if (matches.isEmpty()) null else rack.copy(books = matches)
            }
        }
    }

    val activeHallBooks: List<ShelfBook> = remember(currentRacks) {
        currentRacks.flatMap { it.books }
    }
    val watchedInHallCount = remember(activeHallBooks, shelfState.watchedIds) {
        activeHallBooks.count { it.id in shelfState.watchedIds }
    }

    fun jumpToBookOnShelf(target: ShelfBook, openEnvelopeAfter: Boolean) {
        val rackIdx = currentRacks.indexOfFirst { r -> r.books.any { it.id == target.id } }
        if (rackIdx < 0) {
            if (openEnvelopeAfter) openBookEnvelope(target)
            return
        }
        val rack = currentRacks[rackIdx]
        val bookIdx = rack.books.indexOfFirst { it.id == target.id }.coerceAtLeast(0)
        scope.launch {
            searchQuery = ""
            showSearchBar = false
            hallListState.animateScrollToItem(rackIdx)
            rackRowState(rack.id).animateScrollToItem(bookIdx)
            highlightedBookId = target.id
            if (openEnvelopeAfter) {
                delay(320L)
                openBookEnvelope(target, customShelfId = if (rack.isCustom) rack.id else null)
            } else {
                delay(2200L)
                if (highlightedBookId == target.id) highlightedBookId = null
            }
        }
    }

    fun triggerMysteryPick() {
        if (isCompassSpinning || activeHallBooks.isEmpty()) return
        val pool = activeHallBooks.filterNot { it.id in shelfState.watchedIds }.ifEmpty { activeHallBooks }
        val chosen = pool.random()
        scope.launch {
            isCompassSpinning = true
            repeat(5) {
                soundEngine.playCompassTick()
                if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                delay(90L)
            }
            compassRotation.animateTo(
                targetValue = compassRotation.value + 720f,
                animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing)
            )
            isCompassSpinning = false
            onNotify("Tonight's Pick: #${chosen.number.toString().padStart(2, '0')} ${chosen.title}")
            jumpToBookOnShelf(chosen, openEnvelopeAfter = true)
        }
    }

    BackHandler {
        when {
            openedEnvelope != null -> openedEnvelope = null
            showIndexLedger -> showIndexLedger = false
            addingToCustomShelf != null -> addingToCustomShelf = null
            pinningBookToShelf != null -> pinningBookToShelf = null
            showCreateShelfDialog -> showCreateShelfDialog = false
            editingNoteTarget != null -> editingNoteTarget = null
            stage == ShelfScreenStage.HALL -> {
                showSearchBar = false
                searchQuery = ""
                stage = ShelfScreenStage.DOORS
            }
            else -> onClose()
        }
    }

    AntiqueWoodWallBackground {
        AnimatedContent(
            targetState = stage,
            transitionSpec = {
                fadeIn(tween(300)) togetherWith fadeOut(tween(240))
            },
            label = "shelfStageTransition",
            modifier = Modifier.fillMaxSize()
        ) { currentStage ->
            when (currentStage) {
                ShelfScreenStage.DOORS -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                            .navigationBarsPadding()
                            .padding(horizontal = 18.dp, vertical = 12.dp)
                            .graphicsLayer {
                                scaleX = doorZoom.value
                                scaleY = doorZoom.value
                            },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Top antique bar: Back + Sound toggle
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AntiqueCircleIconButton(
                                icon = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Exit Galx Shelf",
                                onClick = onClose
                            )

                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = Color(0x881C110A),
                                border = BorderStroke(0.9.dp, AntiquePalette.BrassMid.copy(alpha = 0.55f))
                            ) {
                                Text(
                                    text = "EST. GALX ARCHIVE",
                                    fontFamily = FontFamily.Serif,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    letterSpacing = 1.8.sp,
                                    color = AntiquePalette.BrassBright,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }

                            AntiqueCircleIconButton(
                                icon = if (shelfState.soundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                                contentDescription = "Toggle library sounds",
                                tint = if (shelfState.soundEnabled) AntiquePalette.BrassBright else AntiquePalette.MutedBrassText,
                                onClick = {
                                    val next = !shelfState.soundEnabled
                                    shelfState = shelfStore.setSoundEnabled(next)
                                    onNotify(if (next) "Library ASMR sounds ON" else "Library sounds muted")
                                }
                            )
                        }

                        // Grand Carved Title Crest
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = "GALX SHELF",
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold,
                                fontSize = 30.sp,
                                letterSpacing = 3.2.sp,
                                color = AntiquePalette.BrassBright
                            )
                            Text(
                                text = "Choose a wooden door to step inside the cinema library",
                                fontFamily = BodyFontFamily,
                                fontSize = 12.5.sp,
                                color = AntiquePalette.MutedBrassText,
                                textAlign = TextAlign.Center
                            )
                        }

                        // Twin Carved Wooden 3D Doors (Movies | Web Series)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val watchedMovies = GalxShelfCatalog.allMovies.count { it.id in shelfState.watchedIds }
                            val watchedSeries = GalxShelfCatalog.allSeries.count { it.id in shelfState.watchedIds }

                            AntiqueDoorPanel(
                                title = "MOVIES",
                                subtitle = "100 Must-Watch",
                                badge = "$watchedMovies / 100 Seen",
                                icon = Icons.Rounded.LocalMovies,
                                hingeOnLeft = true,
                                openProgress = leftDoorProgress.value,
                                accent = Color(0xFFD97706),
                                onClick = { enterHallWithDoorAnimation(ShelfHallTab.MOVIES) },
                                modifier = Modifier.weight(1f)
                            )

                            AntiqueDoorPanel(
                                title = "WEB SERIES",
                                subtitle = "40 Essentials",
                                badge = "$watchedSeries / 40 Seen",
                                icon = Icons.Rounded.Tv,
                                hingeOnLeft = false,
                                openProgress = rightDoorProgress.value,
                                accent = Color(0xFF38BDF8),
                                onClick = { enterHallWithDoorAnimation(ShelfHallTab.SERIES) },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        // Below the twin doors: Carved Brass "Make Your Shelf" Plaque
                        MakeYourShelfDoorPlaque(
                            customShelfCount = shelfState.customShelves.size,
                            totalCustomBooks = shelfState.customShelves.sumOf { it.books.size },
                            onClick = { enterHallWithDoorAnimation(ShelfHallTab.MY_SHELVES) },
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }
                }

                ShelfScreenStage.HALL -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                            .navigationBarsPadding()
                    ) {
                        // Top Antique Brass Library Toolbar
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                AntiqueCircleIconButton(
                                    icon = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Back to wooden doors",
                                    onClick = {
                                        showSearchBar = false
                                        searchQuery = ""
                                        stage = ShelfScreenStage.DOORS
                                    }
                                )
                                Column {
                                    Text(
                                        text = "GALX SHELF",
                                        fontFamily = FontFamily.Serif,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        letterSpacing = 1.4.sp,
                                        color = AntiquePalette.BrassBright
                                    )
                                    Text(
                                        text = "$watchedInHallCount / ${activeHallBooks.size} Watched",
                                        fontFamily = BodyFontFamily,
                                        fontSize = 11.sp,
                                        color = AntiquePalette.MutedBrassText
                                    )
                                }
                            }

                            // Corner Smart Tools: Search, Brass Compass (Mystery Pick), Numbered Index Ledger, Sound
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                AntiqueCircleIconButton(
                                    icon = Icons.Rounded.Search,
                                    contentDescription = "Smart library search",
                                    tint = if (showSearchBar || searchQuery.isNotBlank()) AntiquePalette.LanternGlow else AntiquePalette.CreamText,
                                    onClick = {
                                        showSearchBar = !showSearchBar
                                        if (!showSearchBar) searchQuery = ""
                                    }
                                )
                                AntiqueCircleIconButton(
                                    icon = Icons.Rounded.Explore,
                                    contentDescription = "Mystery pick compass",
                                    tint = AntiquePalette.BrassBright,
                                    iconRotation = compassRotation.value,
                                    onClick = { triggerMysteryPick() }
                                )
                                AntiqueCircleIconButton(
                                    icon = Icons.Rounded.FormatListNumbered,
                                    contentDescription = "Numbered index ledger",
                                    tint = AntiquePalette.CreamText,
                                    onClick = { showIndexLedger = true }
                                )
                                AntiqueCircleIconButton(
                                    icon = if (shelfState.soundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                                    contentDescription = "Sound",
                                    tint = if (shelfState.soundEnabled) AntiquePalette.BrassBright else AntiquePalette.MutedBrassText,
                                    onClick = {
                                        val next = !shelfState.soundEnabled
                                        shelfState = shelfStore.setSoundEnabled(next)
                                    }
                                )
                            }
                        }

                        // Hall Switcher Pills (Movies | Web Series | My Shelves)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp)
                                .padding(bottom = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ShelfHallTab.entries.forEach { tab ->
                                val selected = activeHall == tab
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (selected) AntiquePalette.BrassMid.copy(alpha = 0.28f) else Color(0x661C120B),
                                    border = BorderStroke(
                                        width = if (selected) 1.2.dp else 0.8.dp,
                                        color = if (selected) AntiquePalette.BrassBright else AntiquePalette.BrassDark.copy(alpha = 0.55f)
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(999.dp))
                                        .clickable {
                                            activeHall = tab
                                            highlightedBookId = null
                                            scope.launch { hallListState.scrollToItem(0) }
                                        }
                                ) {
                                    Text(
                                        text = tab.label,
                                        fontFamily = FontFamily.Serif,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        fontSize = 12.sp,
                                        color = if (selected) AntiquePalette.BrassBright else AntiquePalette.MutedBrassText,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1,
                                        modifier = Modifier.padding(vertical = 7.dp, horizontal = 6.dp)
                                    )
                                }
                            }
                        }

                        // Expandable Smart Search Bar (title, number, genre, country, watched/unwatched)
                        AnimatedVisibility(visible = showSearchBar) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp)
                                    .padding(bottom = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                OutlinedTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    placeholder = {
                                        Text(
                                            text = "Search name, #16, Sci-Fi, Indian, unwatched...",
                                            fontSize = 12.5.sp,
                                            color = AntiquePalette.MutedBrassText
                                        )
                                    },
                                    singleLine = true,
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Rounded.Search,
                                            contentDescription = null,
                                            tint = AntiquePalette.BrassBright,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    },
                                    trailingIcon = {
                                        if (searchQuery.isNotEmpty()) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = "Clear",
                                                tint = AntiquePalette.MutedBrassText,
                                                modifier = Modifier
                                                    .size(18.dp)
                                                    .clickable { searchQuery = "" }
                                            )
                                        }
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = AntiquePalette.BrassBright,
                                        unfocusedBorderColor = AntiquePalette.BrassDark,
                                        focusedContainerColor = Color(0x991A100A),
                                        unfocusedContainerColor = Color(0x88160E09),
                                        focusedTextColor = AntiquePalette.CreamText,
                                        unfocusedTextColor = AntiquePalette.CreamText
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                // Quick smart filter chips
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    listOf("Unwatched", "Watched", "Sci-Fi", "Thriller", "Crime", "Indian", "Animation").forEach { chip ->
                                        val isChipActive = searchQuery.equals(chip, ignoreCase = true)
                                        Surface(
                                            shape = RoundedCornerShape(999.dp),
                                            color = if (isChipActive) AntiquePalette.BrassMid.copy(alpha = 0.30f) else Color(0x771E130C),
                                            border = BorderStroke(
                                                0.8.dp,
                                                if (isChipActive) AntiquePalette.BrassBright else AntiquePalette.BrassDark.copy(alpha = 0.6f)
                                            ),
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(999.dp))
                                                .clickable {
                                                    searchQuery = if (isChipActive) "" else chip
                                                }
                                        ) {
                                            Text(
                                                text = chip,
                                                fontFamily = BodyFontFamily,
                                                fontSize = 11.sp,
                                                color = if (isChipActive) AntiquePalette.BrassBright else AntiquePalette.CreamText,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Multi-Shelf Wooden Bookcase Body
                        if (activeHall == ShelfHallTab.MY_SHELVES && shelfState.customShelves.isEmpty()) {
                            // Inviting Empty State for "Make Your Shelf"
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .padding(horizontal = 22.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(22.dp),
                                    color = Color(0xCC21140C),
                                    border = BorderStroke(1.2.dp, AntiquePalette.BrassMid.copy(alpha = 0.65f))
                                ) {
                                    Column(
                                        modifier = Modifier.padding(24.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(58.dp)
                                                .clip(CircleShape)
                                                .background(AntiquePalette.BrassMid.copy(alpha = 0.20f))
                                                .border(1.dp, AntiquePalette.BrassBright.copy(alpha = 0.65f), CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.AutoAwesome,
                                                contentDescription = null,
                                                tint = AntiquePalette.BrassBright,
                                                modifier = Modifier.size(28.dp)
                                            )
                                        }
                                        Text(
                                            text = "Craft Your Own Cinema Shelf",
                                            fontFamily = FontFamily.Serif,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 18.sp,
                                            color = AntiquePalette.CreamText,
                                            textAlign = TextAlign.Center
                                        )
                                        Text(
                                            text = "Create named wooden shelves like “My Top 10”, “Weekend Thrillers” or “Anime Gems”, then search live titles or pin classics from Galx Shelf.",
                                            fontFamily = BodyFontFamily,
                                            fontSize = 12.5.sp,
                                            lineHeight = 18.sp,
                                            color = AntiquePalette.MutedBrassText,
                                            textAlign = TextAlign.Center
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = AntiquePalette.BrassBright,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(14.dp))
                                                .clickable { showCreateShelfDialog = true }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(vertical = 12.dp),
                                                horizontalArrangement = Arrangement.Center,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Add,
                                                    contentDescription = null,
                                                    tint = AntiquePalette.InkBrown,
                                                    modifier = Modifier.size(19.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = "Create First Shelf",
                                                    fontFamily = BodyFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 14.sp,
                                                    color = AntiquePalette.InkBrown
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        } else if (filteredRacks.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.MenuBook,
                                        contentDescription = null,
                                        tint = AntiquePalette.BrassMid,
                                        modifier = Modifier.size(36.dp)
                                    )
                                    Text(
                                        text = "No matching volumes on these shelves",
                                        fontFamily = FontFamily.Serif,
                                        fontSize = 14.sp,
                                        color = AntiquePalette.MutedBrassText
                                    )
                                }
                            }
                        } else {
                            LazyColumn(
                                state = hallListState,
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(top = 6.dp, bottom = 36.dp),
                                verticalArrangement = Arrangement.spacedBy(18.dp)
                            ) {
                                // New Shelf button at top of My Shelves hall
                                if (activeHall == ShelfHallTab.MY_SHELVES) {
                                    item(key = "create_new_custom_shelf_btn") {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 16.dp),
                                            horizontalArrangement = Arrangement.End
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(999.dp),
                                                color = AntiquePalette.BrassMid.copy(alpha = 0.26f),
                                                border = BorderStroke(1.dp, AntiquePalette.BrassBright.copy(alpha = 0.72f)),
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(999.dp))
                                                    .clickable { showCreateShelfDialog = true }
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Add,
                                                        contentDescription = null,
                                                        tint = AntiquePalette.BrassBright,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Text(
                                                        text = "New Shelf",
                                                        fontFamily = FontFamily.Serif,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 12.sp,
                                                        color = AntiquePalette.BrassBright
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                items(
                                    items = filteredRacks,
                                    key = { it.id }
                                ) { rack ->
                                    val customRec = if (rack.isCustom) {
                                        shelfState.customShelves.firstOrNull { it.id == rack.id }
                                    } else {
                                        null
                                    }
                                    val watchedOnRack = rack.books.count { it.id in shelfState.watchedIds }

                                    Column(modifier = Modifier.fillMaxWidth()) {
                                        BrassShelfHeaderPlaque(
                                            rangeLabel = rack.rangeLabel,
                                            title = rack.title,
                                            watchedCount = watchedOnRack,
                                            totalCount = rack.books.size,
                                            trailingAction = if (customRec != null) {
                                                {
                                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                        Surface(
                                                            shape = RoundedCornerShape(999.dp),
                                                            color = AntiquePalette.BrassMid.copy(alpha = 0.24f),
                                                            border = BorderStroke(0.8.dp, AntiquePalette.BrassBright.copy(alpha = 0.65f)),
                                                            modifier = Modifier
                                                                .clip(RoundedCornerShape(999.dp))
                                                                .clickable { addingToCustomShelf = customRec }
                                                        ) {
                                                            Row(
                                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                                                verticalAlignment = Alignment.CenterVertically,
                                                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                                                            ) {
                                                                Icon(
                                                                    imageVector = Icons.Rounded.Add,
                                                                    contentDescription = "Add book",
                                                                    tint = AntiquePalette.BrassBright,
                                                                    modifier = Modifier.size(13.dp)
                                                                )
                                                                Text(
                                                                    text = "Book",
                                                                    fontFamily = BodyFontFamily,
                                                                    fontWeight = FontWeight.Bold,
                                                                    fontSize = 10.5.sp,
                                                                    color = AntiquePalette.BrassBright
                                                                )
                                                            }
                                                        }
                                                        Box(
                                                            modifier = Modifier
                                                                .size(24.dp)
                                                                .clip(CircleShape)
                                                                .background(Color(0x28F87171))
                                                                .clickable { deletingCustomShelf = customRec },
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Rounded.DeleteOutline,
                                                                contentDescription = "Delete shelf",
                                                                tint = Color(0xFFFCA5A5),
                                                                modifier = Modifier.size(14.dp)
                                                            )
                                                        }
                                                    }
                                                }
                                            } else {
                                                null
                                            }
                                        )

                                        Spacer(modifier = Modifier.height(8.dp))

                                        if (rack.books.isEmpty() && customRec != null) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(110.dp)
                                                    .padding(horizontal = 16.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Surface(
                                                    shape = RoundedCornerShape(14.dp),
                                                    color = Color(0x661C110A),
                                                    border = BorderStroke(0.9.dp, AntiquePalette.BrassDark.copy(alpha = 0.7f)),
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(14.dp))
                                                        .clickable { addingToCustomShelf = customRec }
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.Add,
                                                            contentDescription = null,
                                                            tint = AntiquePalette.BrassBright,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                        Text(
                                                            text = "Tap to bind your first Movie or Series to this shelf",
                                                            fontFamily = BodyFontFamily,
                                                            fontSize = 12.sp,
                                                            color = AntiquePalette.CreamText
                                                        )
                                                    }
                                                }
                                            }
                                        } else {
                                            LazyRow(
                                                state = rackRowState(rack.id),
                                                contentPadding = PaddingValues(horizontal = 16.dp),
                                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                verticalAlignment = Alignment.Bottom
                                            ) {
                                                items(
                                                    items = rack.books,
                                                    key = { it.id }
                                                ) { book ->
                                                    AntiqueBookSpine(
                                                        book = book,
                                                        isWatched = book.id in shelfState.watchedIds,
                                                        isHighlighted = highlightedBookId == book.id,
                                                        onClick = {
                                                            openBookEnvelope(
                                                                book = book,
                                                                customShelfId = if (rack.isCustom) rack.id else null
                                                            )
                                                        }
                                                    )
                                                }
                                            }
                                        }

                                        WoodenShelfPlank()
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Showstopper Envelope-to-Card Reveal Overlay
        val activeEnv = openedEnvelope
        if (activeEnv != null) {
            val envKey = cacheKeyFor(activeEnv.book)
            val envMeta = memoryMetaCache[envKey] ?: shelfState.metaCache[envKey]
            val envWatched = activeEnv.book.id in shelfState.watchedIds

            AntiqueEnvelopeRevealOverlay(
                book = activeEnv.book,
                meta = envMeta,
                isLoadingMeta = isLoadingEnvelopeMeta,
                isWatched = envWatched,
                customShelfId = activeEnv.customShelfId,
                onToggleWatched = {
                    if (hapticsEnabled) haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    soundEngine.playWaxSeal()
                    shelfState = shelfStore.toggleWatched(activeEnv.book.id)
                },
                onWatchInGalxPlay = {
                    val query = activeEnv.book.searchQueryTitle
                    openedEnvelope = null
                    onWatchTitle(query)
                },
                onPinToMyShelf = {
                    pinningBookToShelf = activeEnv.book
                },
                onEditCustomNote = activeEnv.customShelfId?.let { csId ->
                    { editingNoteTarget = csId to activeEnv.book }
                },
                onRemoveFromCustomShelf = activeEnv.customShelfId?.let { csId ->
                    {
                        shelfState = shelfStore.removeBookFromCustomShelf(csId, activeEnv.book.id)
                        openedEnvelope = null
                        onNotify("Removed from shelf")
                    }
                },
                onDismiss = { openedEnvelope = null }
            )
        }
    }

    // Corner Numbered Catalogue Index Ledger Sheet (#01 - #100 / #01 - #40)
    if (showIndexLedger) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var ledgerFilter by remember { mutableStateOf("") }
        val ledgerItems = remember(activeHallBooks, ledgerFilter) {
            val q = ledgerFilter.trim().lowercase()
            if (q.isEmpty()) activeHallBooks else activeHallBooks.filter {
                it.title.lowercase().contains(q) ||
                    it.number.toString() == q ||
                    it.number.toString().padStart(2, '0') == q ||
                    it.genres.any { g -> g.lowercase().contains(q) }
            }
        }

        ModalBottomSheet(
            onDismissRequest = { showIndexLedger = false },
            sheetState = sheetState,
            containerColor = Color(0xFF170F0A),
            scrimColor = Color.Black.copy(alpha = 0.72f),
            shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(540.dp)
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Catalogue Index · ${activeHall.label}",
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = AntiquePalette.BrassBright
                        )
                        Text(
                            text = "Tap any title to pull its card, or tap Locate to glide to its shelf",
                            fontFamily = BodyFontFamily,
                            fontSize = 11.5.sp,
                            color = AntiquePalette.MutedBrassText
                        )
                    }
                    AntiqueCircleIconButton(
                        icon = Icons.Rounded.Close,
                        contentDescription = "Close index",
                        onClick = { showIndexLedger = false }
                    )
                }

                OutlinedTextField(
                    value = ledgerFilter,
                    onValueChange = { ledgerFilter = it },
                    placeholder = { Text("Jump to number (e.g. 16) or title...", fontSize = 12.5.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AntiquePalette.BrassBright,
                        unfocusedBorderColor = AntiquePalette.BrassDark,
                        focusedTextColor = AntiquePalette.CreamText,
                        unfocusedTextColor = AntiquePalette.CreamText
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    itemsIndexed(
                        items = ledgerItems,
                        key = { _, b -> "ledger_${b.id}" }
                    ) { _, book ->
                        val isSeen = book.id in shelfState.watchedIds
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFF22150D),
                            border = BorderStroke(
                                0.8.dp,
                                if (isSeen) AntiquePalette.BrassMid.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.08f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    showIndexLedger = false
                                    jumpToBookOnShelf(book, openEnvelopeAfter = true)
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = "#${book.number.toString().padStart(2, '0')}",
                                        fontFamily = FontFamily.Serif,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = AntiquePalette.BrassBright
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = book.title,
                                            fontFamily = BodyFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 13.5.sp,
                                            color = AntiquePalette.CreamText,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = listOf(book.year, book.genres.take(2).joinToString(" · "))
                                                .filter { it.isNotBlank() }
                                                .joinToString(" · "),
                                            fontFamily = BodyFontFamily,
                                            fontSize = 11.sp,
                                            color = AntiquePalette.MutedBrassText,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (isSeen) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = "Watched",
                                            tint = AntiquePalette.BrassBright,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = AntiquePalette.BrassMid.copy(alpha = 0.20f),
                                        border = BorderStroke(0.75.dp, AntiquePalette.BrassMid.copy(alpha = 0.55f)),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(999.dp))
                                            .clickable {
                                                showIndexLedger = false
                                                jumpToBookOnShelf(book, openEnvelopeAfter = false)
                                            }
                                    ) {
                                        Text(
                                            text = "Locate",
                                            fontFamily = BodyFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 10.5.sp,
                                            color = AntiquePalette.BrassBright,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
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

    // Create Custom Shelf Dialog
    if (showCreateShelfDialog) {
        CreateCustomShelfDialog(
            onCreate = { name, theme ->
                shelfState = shelfStore.createCustomShelf(name, theme)
                showCreateShelfDialog = false
                onNotify("Created shelf “$name”")
            },
            onDismiss = { showCreateShelfDialog = false }
        )
    }

    // Pin Existing Book from 100 Movies / 40 Series into any Custom Shelf
    val pinTarget = pinningBookToShelf
    if (pinTarget != null) {
        AlertDialog(
            onDismissRequest = { pinningBookToShelf = null },
            containerColor = Color(0xFF1A110B),
            title = {
                Text(
                    text = "Pin to My Shelf",
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    color = AntiquePalette.BrassBright
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Choose a personal wooden shelf for “${pinTarget.title}”:",
                        fontFamily = BodyFontFamily,
                        fontSize = 12.5.sp,
                        color = AntiquePalette.MutedBrassText
                    )
                    if (shelfState.customShelves.isEmpty()) {
                        Text(
                            text = "You haven't created a shelf yet. Create one right now!",
                            fontFamily = BodyFontFamily,
                            fontSize = 12.5.sp,
                            color = AntiquePalette.CreamText
                        )
                    } else {
                        shelfState.customShelves.forEach { cs ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = cs.theme.spineMid.copy(alpha = 0.45f),
                                border = BorderStroke(0.9.dp, AntiquePalette.BrassMid.copy(alpha = 0.55f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        shelfState = shelfStore.addBookToCustomShelf(cs.id, pinTarget)
                                        pinningBookToShelf = null
                                        onNotify("Bound into “${cs.name}”")
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = cs.name,
                                        fontFamily = FontFamily.Serif,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.5.sp,
                                        color = AntiquePalette.CreamText
                                    )
                                    Text(
                                        text = "${cs.books.size} books",
                                        fontFamily = BodyFontFamily,
                                        fontSize = 11.sp,
                                        color = AntiquePalette.BrassBright
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        pinningBookToShelf = null
                        showCreateShelfDialog = true
                    }
                ) {
                    Text("+ New Shelf", color = AntiquePalette.BrassBright)
                }
            },
            dismissButton = {
                TextButton(onClick = { pinningBookToShelf = null }) {
                    Text("Cancel", color = AntiquePalette.MutedBrassText)
                }
            }
        )
    }

    // Add Book to Custom Shelf Sheet (Live Search + Manual Binding)
    val addShelfTarget = addingToCustomShelf
    if (addShelfTarget != null) {
        AddBookToShelfSheet(
            shelf = addShelfTarget,
            fetcher = metadataFetcher,
            onAddBook = { newBook ->
                shelfState = shelfStore.addBookToCustomShelf(addShelfTarget.id, newBook)
                onNotify("Bound “${newBook.title}” onto ${addShelfTarget.name}")
            },
            onDismiss = { addingToCustomShelf = null }
        )
    }

    // Edit Personal Note on Custom Book Dialog
    val noteTarget = editingNoteTarget
    if (noteTarget != null) {
        var noteInput by remember(noteTarget.second.id) { mutableStateOf(noteTarget.second.customNote) }
        AlertDialog(
            onDismissRequest = { editingNoteTarget = null },
            containerColor = Color(0xFF1A110B),
            title = {
                Text(
                    text = "Personal Note",
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    color = AntiquePalette.BrassBright
                )
            },
            text = {
                OutlinedTextField(
                    value = noteInput,
                    onValueChange = { noteInput = it },
                    placeholder = { Text("Write a short memory or watch note...") },
                    minLines = 2,
                    maxLines = 4,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AntiquePalette.BrassBright,
                        unfocusedBorderColor = AntiquePalette.BrassDark,
                        focusedTextColor = AntiquePalette.CreamText,
                        unfocusedTextColor = AntiquePalette.CreamText
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        shelfState = shelfStore.updateCustomBookNote(noteTarget.first, noteTarget.second.id, noteInput)
                        openedEnvelope = openedEnvelope?.let { cur ->
                            if (cur.book.id == noteTarget.second.id) {
                                cur.copy(book = cur.book.copy(customNote = noteInput.trim()))
                            } else {
                                cur
                            }
                        }
                        editingNoteTarget = null
                        onNotify("Note saved")
                    }
                ) {
                    Text("Save", color = AntiquePalette.BrassBright)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingNoteTarget = null }) {
                    Text("Cancel", color = AntiquePalette.MutedBrassText)
                }
            }
        )
    }

    // Delete Custom Shelf Confirmation Dialog
    val delShelf = deletingCustomShelf
    if (delShelf != null) {
        AlertDialog(
            onDismissRequest = { deletingCustomShelf = null },
            containerColor = Color(0xFF1A110B),
            title = {
                Text(
                    text = "Delete Shelf?",
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFCA5A5)
                )
            },
            text = {
                Text(
                    text = "Remove “${delShelf.name}” and its ${delShelf.books.size} custom bound books?",
                    fontFamily = BodyFontFamily,
                    color = AntiquePalette.CreamText
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        shelfState = shelfStore.deleteCustomShelf(delShelf.id)
                        deletingCustomShelf = null
                        onNotify("Shelf deleted")
                    }
                ) {
                    Text("Delete", color = Color(0xFFF87171))
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingCustomShelf = null }) {
                    Text("Cancel", color = AntiquePalette.MutedBrassText)
                }
            }
        )
    }
}

@Composable
private fun AntiqueCircleIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    tint: Color = AntiquePalette.CreamText,
    iconRotation: Float = 0f,
    onClick: () -> Unit
) {
    Surface(
        shape = CircleShape,
        color = Color(0x991C110A),
        border = BorderStroke(0.9.dp, AntiquePalette.BrassMid.copy(alpha = 0.50f)),
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier
                    .size(18.dp)
                    .graphicsLayer { rotationZ = iconRotation }
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CreateCustomShelfDialog(
    onCreate: (String, BookLeatherTheme) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var selectedTheme by remember { mutableStateOf(BookLeatherTheme.ANTIQUE_BRONZE) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF1A110B),
        title = {
            Text(
                text = "Create Personal Shelf",
                fontFamily = FontFamily.Serif,
                fontWeight = FontWeight.Bold,
                color = AntiquePalette.BrassBright
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Shelf Name (e.g. My Top 10)") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AntiquePalette.BrassBright,
                        unfocusedBorderColor = AntiquePalette.BrassDark,
                        focusedLabelColor = AntiquePalette.BrassBright,
                        unfocusedLabelColor = AntiquePalette.MutedBrassText,
                        focusedTextColor = AntiquePalette.CreamText,
                        unfocusedTextColor = AntiquePalette.CreamText
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "Book Leather Binding Theme",
                    fontFamily = BodyFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    color = AntiquePalette.MutedBrassText
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BookLeatherTheme.entries.forEach { theme ->
                        val active = theme == selectedTheme
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = theme.spineMid,
                            border = BorderStroke(
                                width = if (active) 1.6.dp else 0.8.dp,
                                color = if (active) AntiquePalette.BrassBright else theme.foilGold.copy(alpha = 0.35f)
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .clickable { selectedTheme = theme }
                        ) {
                            Text(
                                text = theme.displayName,
                                fontFamily = BodyFontFamily,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 11.sp,
                                color = AntiquePalette.CreamText,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = name.trim().isNotEmpty(),
                onClick = { onCreate(name.trim(), selectedTheme) }
            ) {
                Text("Create Shelf", color = AntiquePalette.BrassBright)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = AntiquePalette.MutedBrassText)
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun AddBookToShelfSheet(
    shelf: CustomShelfRecord,
    fetcher: GalxShelfMetadataFetcher,
    onAddBook: (ShelfBook) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var manualMode by remember { mutableStateOf(false) }

    // Live Search state
    var query by remember { mutableStateOf("") }
    var isSearching by remember { mutableStateOf(false) }
    var results by remember { mutableStateOf<List<ShelfSearchCandidate>>(emptyList()) }

    // Manual Book state
    var manualTitle by remember { mutableStateOf("") }
    var manualYear by remember { mutableStateOf("") }
    var manualNote by remember { mutableStateOf("") }
    var manualKind by remember { mutableStateOf(ShelfMediaKind.MOVIE) }
    var manualTheme by remember { mutableStateOf(shelf.theme) }

    LaunchedEffect(query, manualMode) {
        if (manualMode) return@LaunchedEffect
        val trimmed = query.trim()
        if (trimmed.length < 2) {
            results = emptyList()
            isSearching = false
            return@LaunchedEffect
        }
        isSearching = true
        delay(320L)
        results = fetcher.searchForCustomShelf(trimmed)
        isSearching = false
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFF170F0A),
        scrimColor = Color.Black.copy(alpha = 0.72f),
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(540.dp)
                .padding(horizontal = 16.dp)
                .padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Bind Book to “${shelf.name}”",
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = AntiquePalette.BrassBright,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Search live posters & ratings, or bind a custom volume",
                        fontFamily = BodyFontFamily,
                        fontSize = 11.5.sp,
                        color = AntiquePalette.MutedBrassText
                    )
                }
                AntiqueCircleIconButton(
                    icon = Icons.Rounded.Close,
                    contentDescription = "Close",
                    onClick = onDismiss
                )
            }

            // Mode toggle (Live Search | Custom Manual)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(false to "Live Search", true to "Manual Bind").forEach { (isMan, label) ->
                    val selected = manualMode == isMan
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (selected) AntiquePalette.BrassMid.copy(alpha = 0.28f) else Color(0xFF23160E),
                        border = BorderStroke(
                            1.dp,
                            if (selected) AntiquePalette.BrassBright else AntiquePalette.BrassDark
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(999.dp))
                            .clickable { manualMode = isMan }
                    ) {
                        Text(
                            text = label,
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.5.sp,
                            color = if (selected) AntiquePalette.BrassBright else AntiquePalette.MutedBrassText,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                }
            }

            if (!manualMode) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Type any Movie or Series (e.g. Oppenheimer, Loki)...", fontSize = 12.5.sp) },
                    singleLine = true,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = AntiquePalette.BrassBright,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = AntiquePalette.BrassBright,
                        unfocusedBorderColor = AntiquePalette.BrassDark,
                        focusedTextColor = AntiquePalette.CreamText,
                        unfocusedTextColor = AntiquePalette.CreamText
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                if (isSearching) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = AntiquePalette.BrassBright, strokeWidth = 2.4.dp)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(results) { cand ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0xFF22150D),
                                border = BorderStroke(0.8.dp, AntiquePalette.BrassDark.copy(alpha = 0.7f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(width = 44.dp, height = 64.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(shelf.theme.spineDark)
                                    ) {
                                        if (cand.posterUrl.isNotBlank()) {
                                            AsyncImage(
                                                model = ImageRequest.Builder(context)
                                                    .data(cand.posterUrl)
                                                    .crossfade(true)
                                                    .addHeader("User-Agent", OkHttpGalxFetcher.DEFAULT_USER_AGENT)
                                                    .build(),
                                                contentDescription = cand.title,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        }
                                    }

                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = cand.title,
                                            fontFamily = BodyFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 13.5.sp,
                                            color = AntiquePalette.CreamText,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = listOf(cand.kind.label, cand.year, cand.ratingHint.takeIf { it.isNotBlank() }?.let { "★ $it" }.orEmpty())
                                                .filter { it.isNotBlank() }
                                                .joinToString(" · "),
                                            fontFamily = BodyFontFamily,
                                            fontSize = 11.sp,
                                            color = AntiquePalette.MutedBrassText
                                        )
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = AntiquePalette.BrassBright,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(999.dp))
                                            .clickable {
                                                val themes = BookLeatherTheme.entries
                                                val pickedTheme = if (shelf.books.size % 2 == 0) {
                                                    shelf.theme
                                                } else {
                                                    themes[(shelf.theme.ordinal + shelf.books.size) % themes.size]
                                                }
                                                onAddBook(
                                                    ShelfBook(
                                                        id = "cb_${System.currentTimeMillis()}",
                                                        number = shelf.books.size + 1,
                                                        title = cand.title,
                                                        year = cand.year,
                                                        kind = cand.kind,
                                                        imdbId = cand.imdbId,
                                                        genres = cand.genres,
                                                        ratingHint = cand.ratingHint,
                                                        hook = cand.overview,
                                                        leatherTheme = pickedTheme,
                                                        isCustom = true,
                                                        posterUrlOverride = cand.posterUrl
                                                    )
                                                )
                                            }
                                    ) {
                                        Text(
                                            text = "+ Bind",
                                            fontFamily = BodyFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.5.sp,
                                            color = AntiquePalette.InkBrown,
                                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // Manual Book Binding Form
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = manualTitle,
                        onValueChange = { manualTitle = it },
                        label = { Text("Movie or Series Title") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AntiquePalette.BrassBright,
                            unfocusedBorderColor = AntiquePalette.BrassDark,
                            focusedTextColor = AntiquePalette.CreamText,
                            unfocusedTextColor = AntiquePalette.CreamText
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = manualYear,
                            onValueChange = { manualYear = it },
                            label = { Text("Year") },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = AntiquePalette.BrassBright,
                                unfocusedBorderColor = AntiquePalette.BrassDark,
                                focusedTextColor = AntiquePalette.CreamText,
                                unfocusedTextColor = AntiquePalette.CreamText
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        Row(
                            modifier = Modifier
                                .weight(1.4f)
                                .padding(top = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            ShelfMediaKind.entries.forEach { k ->
                                val active = manualKind == k
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (active) AntiquePalette.BrassMid.copy(alpha = 0.30f) else Color(0xFF23160E),
                                    border = BorderStroke(1.dp, if (active) AntiquePalette.BrassBright else AntiquePalette.BrassDark),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { manualKind = k }
                                ) {
                                    Text(
                                        text = k.label,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (active) AntiquePalette.BrassBright else AntiquePalette.MutedBrassText,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(vertical = 12.dp)
                                    )
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = manualNote,
                        onValueChange = { manualNote = it },
                        label = { Text("Personal Note (Optional)") },
                        maxLines = 3,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = AntiquePalette.BrassBright,
                            unfocusedBorderColor = AntiquePalette.BrassDark,
                            focusedTextColor = AntiquePalette.CreamText,
                            unfocusedTextColor = AntiquePalette.CreamText
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        BookLeatherTheme.entries.forEach { t ->
                            val active = manualTheme == t
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = t.spineMid,
                                border = BorderStroke(if (active) 1.5.dp else 0.7.dp, if (active) AntiquePalette.BrassBright else t.foilGold.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .clickable { manualTheme = t }
                            ) {
                                Text(
                                    text = t.displayName,
                                    fontSize = 10.5.sp,
                                    color = AntiquePalette.CreamText,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (manualTitle.trim().isNotEmpty()) AntiquePalette.BrassBright else AntiquePalette.BrassDark,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(enabled = manualTitle.trim().isNotEmpty()) {
                                onAddBook(
                                    ShelfBook(
                                        id = "cb_${System.currentTimeMillis()}",
                                        number = shelf.books.size + 1,
                                        title = manualTitle.trim(),
                                        year = manualYear.trim(),
                                        kind = manualKind,
                                        imdbId = "",
                                        genres = listOf("Personal Pick"),
                                        ratingHint = "",
                                        hook = "",
                                        leatherTheme = manualTheme,
                                        isCustom = true,
                                        customNote = manualNote.trim()
                                    )
                                )
                                manualTitle = ""
                                manualYear = ""
                                manualNote = ""
                            }
                    ) {
                        Text(
                            text = "Bind Custom Book onto Shelf",
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = AntiquePalette.InkBrown,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    }
                }
            }
        }
    }
}
