package com.samir.galxplay.ui.player

import android.view.LayoutInflater
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.runtime.key
import com.samir.galxplay.R
import com.samir.galxplay.domain.model.SkipInterval
import com.samir.galxplay.engine.SkipTimingsFetcher

import android.app.Activity
import android.app.PictureInPictureParams
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import android.graphics.Color as AndroidColor
import android.media.AudioManager
import android.net.Uri
import android.provider.Settings
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.Audiotrack
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.BrightnessLow
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.ClosedCaption
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import com.samir.galxplay.data.PlayerSettings
import androidx.compose.foundation.border
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.media3.common.MediaItem as ExoMediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.Tracks
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.okhttp.OkHttpDataSource
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.DefaultRenderersFactory
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.SeekParameters
import androidx.media3.extractor.DefaultExtractorsFactory
import androidx.media3.extractor.Extractor
import androidx.media3.extractor.ExtractorsFactory
import androidx.media3.extractor.mkv.MatroskaExtractor
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.CaptionStyleCompat
import androidx.media3.ui.PlayerView
import android.graphics.Bitmap
import android.os.Handler
import android.os.Looper
import android.view.PixelCopy
import android.view.SurfaceView
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.ui.text.style.TextAlign
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.runtime.rememberCoroutineScope
import androidx.media3.common.C
import androidx.media3.datasource.DefaultDataSource
import com.samir.galxplay.data.PlayerPreferencesStore
import com.samir.galxplay.data.ScenePin
import com.samir.galxplay.data.ScenePinStore
import com.samir.galxplay.engine.OnlineSubtitleFetcher
import com.samir.galxplay.engine.OnlineSubtitleOption
import com.samir.galxplay.engine.OnlineSubtitleSearchResult
import kotlinx.coroutines.launch
import java.io.File
import com.samir.galxplay.domain.model.Episode
import com.samir.galxplay.domain.model.StreamSource
import com.samir.galxplay.download.GalxDownloadEngine
import com.samir.galxplay.engine.OkHttpGalxFetcher
import com.samir.galxplay.ui.components.GlassCard
import com.samir.galxplay.ui.components.LiquidButton
import com.samir.galxplay.ui.components.LiquidChip
import com.samir.galxplay.ui.components.PixelBadge
import com.samir.galxplay.ui.components.liquidTouch
import com.samir.galxplay.ui.theme.BodyFontFamily
import com.samir.galxplay.ui.theme.GalxColors
import com.samir.galxplay.ui.theme.PixelFontFamily
import kotlinx.coroutines.delay
import okhttp3.OkHttpClient
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.abs
import kotlin.math.roundToInt

private enum class GestureAxis { NONE, BRIGHTNESS, VOLUME, SEEK }
private enum class PlayerDialogType { NONE, QUALITY, SERVER, AUDIO, SUBTITLE, SPEED, PINS, ENHANCE }

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

private fun formatDurationMs(ms: Long): String {
    val safe = ms.coerceAtLeast(0L) / 1000L
    val hours = safe / 3600L
    val minutes = (safe % 3600L) / 60L
    val seconds = safe % 60L
    return if (hours > 0L) {
        String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format(Locale.US, "%02d:%02d", minutes, seconds)
    }
}

private fun formatSignedDeltaMs(deltaMs: Long): String {
    val sign = if (deltaMs >= 0L) "+" else "-"
    return "$sign${formatDurationMs(abs(deltaMs))}"
}

@OptIn(UnstableApi::class)
@Composable
fun GalxPlayerScreen(
    title: String,
    mediaItem: com.samir.galxplay.domain.model.MediaItem? = null,
    isNsfwProvider: Boolean = false,
    activeStream: StreamSource,
    allStreams: List<StreamSource>,
    episodes: List<Episode> = emptyList(),
    currentEpisode: Episode? = null,
    isSwitchingEpisode: Boolean = false,
    initialPositionMs: Long = 0L,
    offlineCacheKey: String? = null,
    playerSettings: PlayerSettings = PlayerSettings(),
    onUpdatePlayerSettings: (PlayerSettings) -> Unit = {},
    onSelectStream: (StreamSource) -> Unit,
    onSelectEpisode: (Episode) -> Unit = {},
    onSaveProgress: (positionMs: Long, durationMs: Long) -> Unit = { _, _ -> },
    hasBackupProviders: Boolean = false,
    onTryOtherProvider: () -> Unit = {},
    onOpenExternal: (StreamSource) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val lifecycleOwner = activity as? LifecycleOwner
    val audioManager = remember(context) {
        context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    }

    val orderedEpisodes = remember(episodes) {
        episodes.sortedWith(compareBy<Episode>({ it.season }, { it.number }))
    }
    val seasons = remember(orderedEpisodes) {
        orderedEpisodes.map { it.season }.distinct().sorted()
    }
    val currentEpIndex = remember(orderedEpisodes, currentEpisode) {
        if (currentEpisode == null) {
            -1
        } else {
            orderedEpisodes.indexOfFirst {
                it.id == currentEpisode.id &&
                    it.season == currentEpisode.season &&
                    it.number == currentEpisode.number
            }
        }
    }
    val prevEpisode = if (currentEpIndex > 0) orderedEpisodes[currentEpIndex - 1] else null
    val nextEpisode = if (currentEpIndex in 0 until orderedEpisodes.lastIndex) {
        orderedEpisodes[currentEpIndex + 1]
    } else {
        null
    }

    val episodeKey = currentEpisode?.let { "${it.id}_${it.season}_${it.number}" } ?: "single"

    var isLandscape by remember { mutableStateOf(playerSettings.defaultLandscape) }
    var resizeModeIndex by remember { mutableIntStateOf(playerSettings.defaultResizeMode.coerceIn(0, 2)) }
    val seekStepSeconds = playerSettings.seekStepSeconds.coerceIn(5, 30)
    val seekStepMs = seekStepSeconds * 1000L
    var autoNextTriggered by remember(episodeKey) { mutableStateOf(false) }
    var appliedPreferredAudio by remember(episodeKey, activeStream.url) { mutableStateOf(false) }
    var isLocked by remember { mutableStateOf(false) }
    var showControls by remember { mutableStateOf(true) }
    var activeDialog by remember { mutableStateOf(PlayerDialogType.NONE) }
    val proScope = rememberCoroutineScope()
    val playerPrefs = remember(context) { context.getSharedPreferences("galxplay_prefs", Context.MODE_PRIVATE) }
    var liveSettings by remember(playerSettings) { mutableStateOf(playerSettings) }
    fun updateProSettings(transform: (PlayerSettings) -> PlayerSettings) {
        val next = transform(liveSettings)
        liveSettings = next
        PlayerPreferencesStore.save(playerPrefs, next)
        onUpdatePlayerSettings(next)
    }

    // Dialogue Boost (Voice Enhancer)
    val audioEnhancer = remember { GalxAudioEnhancer() }

    // Scene Pins store for current movie/episode
    val scenePinStore = remember(context) {
        ScenePinStore(File(context.filesDir, "galxplay_scene_pins.json"))
    }
    val pinMediaKey = remember(title, episodeKey) {
        "${title.substringBefore(" ·").trim().lowercase()}_$episodeKey"
    }
    var scenePins by remember(pinMediaKey) { mutableStateOf(scenePinStore.listPins(pinMediaKey)) }
    var pinNoteDraft by remember { mutableStateOf("") }

    // Pro Subtitle Studio states (Exact Season/Episode Online search + Style tab)
    var subtitleStudioTab by remember { mutableIntStateOf(0) } // 0 = Tracks/Online, 1 = Style/Position
    val onlineSubFetcher = remember { OnlineSubtitleFetcher() }
    val defaultSubTitle = remember(title, mediaItem?.title) {
        (mediaItem?.title?.takeIf { it.isNotBlank() } ?: title.substringBefore(" ·").trim())
            .replace(Regex("""\s*[Ss]\d{1,2}\s*[·.\-_ ]?\s*[Ee]\d{1,3}.*$"""), "")
            .trim()
            .ifBlank { title.substringBefore(" ·").trim() }
    }
    val isCurrentMediaSeries = remember(episodeKey, currentEpisode, episodes.size, mediaItem?.type) {
        currentEpisode != null ||
            episodes.isNotEmpty() ||
            mediaItem?.type == com.samir.galxplay.domain.model.MediaType.SERIES
    }
    var subSearchQuery by remember(defaultSubTitle, episodeKey) { mutableStateOf(defaultSubTitle) }
    var subIsSeriesMode by remember(episodeKey, isCurrentMediaSeries) { mutableStateOf(isCurrentMediaSeries) }
    var subSeason by remember(episodeKey, currentEpisode?.season) {
        mutableIntStateOf((currentEpisode?.season ?: 1).coerceAtLeast(1))
    }
    var subEpisode by remember(episodeKey, currentEpisode?.number) {
        mutableIntStateOf((currentEpisode?.number ?: 1).coerceAtLeast(1))
    }
    var subSearchLang by remember { mutableStateOf("all") }
    var subSearchLoading by remember(episodeKey) { mutableStateOf(false) }
    var subSearchDone by remember(episodeKey) { mutableStateOf(false) }
    var subSearchMeta by remember(episodeKey) { mutableStateOf<OnlineSubtitleSearchResult?>(null) }
    var subSearchResults by remember(episodeKey) { mutableStateOf<List<OnlineSubtitleOption>>(emptyList()) }
    var subDownloadingId by remember(episodeKey) { mutableStateOf<String?>(null) }
    var showEpisodeSheet by remember { mutableStateOf(false) }
    var selectedSheetSeason by remember(seasons, currentEpisode?.season) {
        mutableIntStateOf(currentEpisode?.season ?: seasons.firstOrNull() ?: 1)
    }
    var showRemainingTime by remember { mutableStateOf(false) }

    var isBuffering by remember { mutableStateOf(true) }
    var isPlaying by remember { mutableStateOf(true) }
    var playerError by remember { mutableStateOf<String?>(null) }
    var retryTick by remember { mutableIntStateOf(0) }
    var playbackSpeed by remember { mutableFloatStateOf(1.0f) }
    var isHold2xActive by remember { mutableStateOf(false) }
    var hold2xSpeed by remember { mutableFloatStateOf(2.0f) }
    val haptic = LocalHapticFeedback.current
    var useSoftwareAudio by remember { mutableStateOf(true) }

    var savedPositionMs by remember(episodeKey) {
        mutableLongStateOf(initialPositionMs.coerceAtLeast(0L))
    }
    var currentPositionMs by remember(episodeKey) {
        mutableLongStateOf(initialPositionMs.coerceAtLeast(0L))
    }
    var bufferedPositionMs by remember(episodeKey) { mutableLongStateOf(0L) }
    var durationMs by remember(episodeKey) { mutableLongStateOf(0L) }
    var isScrubbing by remember { mutableStateOf(false) }
    var scrubPositionMs by remember { mutableLongStateOf(0L) }

    var videoQualities by remember { mutableStateOf<List<VideoQualityOption>>(emptyList()) }
    var isAutoQuality by remember { mutableStateOf(true) }
    var audioTracks by remember { mutableStateOf<List<MediaTrackOption>>(emptyList()) }
    var subtitleTracks by remember { mutableStateOf<List<MediaTrackOption>>(emptyList()) }

    // Gesture visual indicators
    var containerSize by remember { mutableStateOf(IntSize.Zero) }
    var activeGesture by remember { mutableStateOf(GestureAxis.NONE) }
    var brightnessLevel by remember {
        val sysBrightness = try {
            Settings.System.getInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS, 140) / 255f
        } catch (_: Exception) {
            0.55f
        }
        mutableFloatStateOf(sysBrightness.coerceIn(0.05f, 1.0f))
    }
    var volumeLevel by remember {
        val maxVol = audioManager?.getStreamMaxVolume(AudioManager.STREAM_MUSIC)?.coerceAtLeast(1) ?: 15
        val curVol = audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: 8
        mutableFloatStateOf((curVol.toFloat() / maxVol.toFloat()).coerceIn(0f, 1f))
    }
    var gestureSeekTargetMs by remember { mutableLongStateOf(0L) }
    var gestureSeekDeltaMs by remember { mutableLongStateOf(0L) }
    var quickFeedbackText by remember { mutableStateOf<String?>(null) }
    var quickFeedbackTick by remember { mutableIntStateOf(0) }

    val resizeModes = remember {
        listOf(
            AspectRatioFrameLayout.RESIZE_MODE_FIT to "FIT",
            AspectRatioFrameLayout.RESIZE_MODE_ZOOM to "ZOOM",
            AspectRatioFrameLayout.RESIZE_MODE_FILL to "FILL"
        )
    }
    val currentResize = resizeModes[resizeModeIndex % resizeModes.size]
    val speedOptions = remember { listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 1.75f, 2.0f) }

    val latestOnSaveProgress by rememberUpdatedState(onSaveProgress)
    val latestPlaybackSpeed by rememberUpdatedState(playbackSpeed)
    val latestActiveDialog by rememberUpdatedState(activeDialog)
    val latestShowEpisodeSheet by rememberUpdatedState(showEpisodeSheet)
    val latestActiveGesture by rememberUpdatedState(activeGesture)
    val latestPlayerError by rememberUpdatedState(playerError)
    val latestHaptic by rememberUpdatedState(haptic)

    BackHandler(enabled = showEpisodeSheet || activeDialog != PlayerDialogType.NONE) {
        when {
            showEpisodeSheet -> showEpisodeSheet = false
            activeDialog != PlayerDialogType.NONE -> activeDialog = PlayerDialogType.NONE
        }
    }

    // Fullscreen immersive bars & screen-on flag
    DisposableEffect(activity) {
        val window = activity?.window
        val initialBrightness = window?.attributes?.screenBrightness ?: WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
        if (window != null) {
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            val controller = WindowCompat.getInsetsController(window, window.decorView)
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            controller.hide(WindowInsetsCompat.Type.systemBars())
        }
        onDispose {
            if (window != null) {
                window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                val lp = window.attributes
                lp.screenBrightness = initialBrightness
                window.attributes = lp
                val controller = WindowCompat.getInsetsController(window, window.decorView)
                controller.show(WindowInsetsCompat.Type.systemBars())
            }
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

    DisposableEffect(activity, isLandscape) {
        activity?.requestedOrientation = if (isLandscape) {
            ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        } else {
            ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        }
        onDispose {}
    }

    val okHttpClient = remember {
        OkHttpClient.Builder()
            .dns(com.samir.galxplay.engine.GalxDnsManager.dns)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
    }

    val exoPlayer = remember(episodeKey, activeStream.url, activeStream.headers, activeStream.subtitles, retryTick, useSoftwareAudio, offlineCacheKey) {
        playerError = null
        isBuffering = true
        videoQualities = emptyList()
        isAutoQuality = true
        audioTracks = emptyList()
        subtitleTracks = emptyList()

        val userAgent = activeStream.headers.entries
            .firstOrNull { it.key.equals("User-Agent", ignoreCase = true) }
            ?.value
            ?.takeIf { it.isNotBlank() }
            ?: OkHttpGalxFetcher.DEFAULT_USER_AGENT

        val extraHeaders = buildMap {
            put("Accept-Encoding", "identity")
            activeStream.headers.forEach { (k, v) ->
                if (!k.equals("User-Agent", ignoreCase = true) && !k.equals("Host", ignoreCase = true)) {
                    put(k, v)
                }
            }
        }

        val upstreamFactory = OkHttpDataSource.Factory(okHttpClient)
            .setUserAgent(userAgent)
            .setDefaultRequestProperties(extraHeaders)
        val httpOrCacheFactory: DataSource.Factory = if (!offlineCacheKey.isNullOrBlank()) {
            GalxDownloadEngine.getInstance(context).buildOfflineFirstDataSourceFactory(upstreamFactory)
        } else {
            upstreamFactory
        }
        val dataSourceFactory: DataSource.Factory = DefaultDataSource.Factory(context, httpOrCacheFactory)

        val isHlsStream = activeStream.isHls || activeStream.url.contains(".m3u8", ignoreCase = true)
        val mediaItemBuilder = ExoMediaItem.Builder().setUri(activeStream.url)
        if (isHlsStream) {
            mediaItemBuilder.setMimeType(MimeTypes.APPLICATION_M3U8)
            if (!offlineCacheKey.isNullOrBlank()) {
                val offlineKeys = GalxDownloadEngine.getInstance(context)
                    .getDownloadedStreamKeys(offlineCacheKey)
                if (offlineKeys.isNotEmpty()) {
                    mediaItemBuilder.setStreamKeys(offlineKeys)
                }
            }
        } else if (!offlineCacheKey.isNullOrBlank()) {
            mediaItemBuilder.setCustomCacheKey(offlineCacheKey)
        }

        val subtitleConfigs = activeStream.subtitles.mapNotNull { sub ->
            val subUri = try {
                Uri.parse(sub.url)
            } catch (_: Exception) {
                null
            } ?: return@mapNotNull null

            val mime = sub.mimeType.takeIf { it.isNotBlank() } ?: when {
                sub.url.contains(".srt", ignoreCase = true) -> MimeTypes.APPLICATION_SUBRIP
                sub.url.contains(".ass", ignoreCase = true) || sub.url.contains(".ssa", ignoreCase = true) ->
                    MimeTypes.TEXT_SSA
                sub.url.contains(".ttml", ignoreCase = true) || sub.url.contains(".xml", ignoreCase = true) ->
                    MimeTypes.APPLICATION_TTML
                else -> MimeTypes.TEXT_VTT
            }

            ExoMediaItem.SubtitleConfiguration.Builder(subUri)
                .setMimeType(mime)
                .setLanguage(sub.language.takeIf { it.isNotBlank() })
                .setLabel(sub.label.takeIf { it.isNotBlank() })
                .build()
        }
        if (subtitleConfigs.isNotEmpty()) {
            mediaItemBuilder.setSubtitleConfigurations(subtitleConfigs)
        }

        val renderersFactory = DefaultRenderersFactory(context)
            .setExtensionRendererMode(
                if (useSoftwareAudio) {
                    DefaultRenderersFactory.EXTENSION_RENDERER_MODE_PREFER
                } else {
                    DefaultRenderersFactory.EXTENSION_RENDERER_MODE_ON
                }
            )
            .setEnableDecoderFallback(true)

        val baseExtractorsFactory = DefaultExtractorsFactory()
            .setConstantBitrateSeekingEnabled(true)
            .setConstantBitrateSeekingAlwaysEnabled(true)

        val wrapExtractors: (Array<Extractor>) -> Array<Extractor> = { list ->
            list.map { ext ->
                if (ext is MatroskaExtractor) GalxMatroskaExtractor(ext) else ext
            }.toTypedArray()
        }

        val extractorsFactory = object : ExtractorsFactory {
            override fun createExtractors(): Array<Extractor> =
                wrapExtractors(baseExtractorsFactory.createExtractors())

            override fun createExtractors(
                uri: Uri,
                responseHeaders: Map<String, List<String>>
            ): Array<Extractor> =
                wrapExtractors(baseExtractorsFactory.createExtractors(uri, responseHeaders))
        }

        val loadControl = DefaultLoadControl.Builder()
            .setBackBuffer(30_000, true)
            .build()

        ExoPlayer.Builder(context, renderersFactory)
            .setMediaSourceFactory(DefaultMediaSourceFactory(dataSourceFactory, extractorsFactory))
            .setLoadControl(loadControl)
            .build()
            .apply {
                setSeekParameters(SeekParameters.CLOSEST_SYNC)
                setMediaItem(mediaItemBuilder.build())
                if (savedPositionMs > 0L) {
                    seekTo(savedPositionMs)
                }
                setPlaybackSpeed(playbackSpeed)
                playWhenReady = true
                prepare()
            }
    }

    // Helper to hot-attach downloaded online or local .srt/.vtt subtitle at current playback position
    fun attachExternalSubtitle(subUri: Uri, mimeType: String, lang: String, label: String) {
        val resumePos = exoPlayer.currentPosition.coerceAtLeast(0L)
        val wasPlaying = exoPlayer.playWhenReady
        val curItem = exoPlayer.currentMediaItem ?: return
        val existingConfigs = (curItem.localConfiguration?.subtitleConfigurations ?: emptyList())
            .map { cfg -> cfg.buildUpon().setSelectionFlags(0).build() }
        val newConfig = ExoMediaItem.SubtitleConfiguration.Builder(subUri)
            .setMimeType(mimeType)
            .setLanguage(lang.takeIf { it.isNotBlank() } ?: "und")
            .setLabel(label.ifBlank { "External Subtitle" })
            .setSelectionFlags(C.SELECTION_FLAG_DEFAULT or C.SELECTION_FLAG_FORCED)
            .build()
        val updatedItem = curItem.buildUpon()
            .setSubtitleConfigurations(existingConfigs + newConfig)
            .build()
        exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
            .buildUpon()
            .clearOverridesOfType(C.TRACK_TYPE_TEXT)
            .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
            .build()
        exoPlayer.setMediaItem(updatedItem, resumePos)
        exoPlayer.playWhenReady = wasPlaying
        exoPlayer.prepare()
    }

    // Attach Dialogue / Voice Boost enhancer safely to ExoPlayer's audio session
    DisposableEffect(exoPlayer) {
        val boostListener = object : Player.Listener {
            override fun onAudioSessionIdChanged(audioSessionId: Int) {
                audioEnhancer.apply(audioSessionId, DialogueBoostLevel.fromName(liveSettings.dialogueBoost))
            }
            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_READY) {
                    audioEnhancer.apply(exoPlayer.audioSessionId, DialogueBoostLevel.fromName(liveSettings.dialogueBoost))
                }
            }
        }
        exoPlayer.addListener(boostListener)
        audioEnhancer.apply(exoPlayer.audioSessionId, DialogueBoostLevel.fromName(liveSettings.dialogueBoost))
        onDispose {
            exoPlayer.removeListener(boostListener)
            audioEnhancer.release()
        }
    }

    LaunchedEffect(liveSettings.dialogueBoost, exoPlayer) {
        audioEnhancer.apply(exoPlayer.audioSessionId, DialogueBoostLevel.fromName(liveSettings.dialogueBoost))
    }

    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                isBuffering = playbackState == Player.STATE_BUFFERING
                if (playbackState == Player.STATE_READY) {
                    playerError = null
                    durationMs = exoPlayer.duration.coerceAtLeast(0L)
                }
                if (playbackState == Player.STATE_ENDED) {
                    val dur = exoPlayer.duration.coerceAtLeast(0L)
                    if (dur > 0L) {
                        latestOnSaveProgress(dur, dur)
                    }
                    if (playerSettings.autoNextEpisode && nextEpisode != null && !isSwitchingEpisode) {
                        autoNextTriggered = true
                    }
                }
            }

            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }

            override fun onTracksChanged(tracks: Tracks) {
                videoQualities = PlayerTrackManager.extractVideoQualities(tracks)
                isAutoQuality = PlayerTrackManager.isAutoVideoQuality(exoPlayer)
                val extractedAudio = PlayerTrackManager.extractAudioTracks(tracks)
                audioTracks = extractedAudio
                subtitleTracks = PlayerTrackManager.extractSubtitleTracks(tracks)
                val prefAudio = playerSettings.preferredAudioLanguage.trim()
                if (
                    !appliedPreferredAudio &&
                    extractedAudio.size > 1 &&
                    prefAudio.isNotBlank() &&
                    !prefAudio.equals("Auto", ignoreCase = true) &&
                    !prefAudio.equals("Original", ignoreCase = true)
                ) {
                    appliedPreferredAudio = true
                    val match = extractedAudio.firstOrNull {
                        it.label.contains(prefAudio, ignoreCase = true) ||
                            it.language.contains(prefAudio, ignoreCase = true)
                    }
                    if (match != null && !match.isSelected) {
                        PlayerTrackManager.selectAudioTrack(exoPlayer, match)
                    }
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                isBuffering = false
                isPlaying = false
                playerError = PlayerTrackManager.formatDetailedError(error)
            }
        }
        exoPlayer.addListener(listener)

        val lifecycleObserver = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> {
                    val pos = exoPlayer.currentPosition.coerceAtLeast(0L)
                    val dur = exoPlayer.duration.coerceAtLeast(0L)
                    savedPositionMs = pos
                    latestOnSaveProgress(pos, dur)
                    exoPlayer.pause()
                }
                else -> Unit
            }
        }
        lifecycleOwner?.lifecycle?.addObserver(lifecycleObserver)

        onDispose {
            val pos = exoPlayer.currentPosition.coerceAtLeast(0L)
            val dur = exoPlayer.duration.coerceAtLeast(0L)
            savedPositionMs = pos
            latestOnSaveProgress(pos, dur)
            lifecycleOwner?.lifecycle?.removeObserver(lifecycleObserver)
            exoPlayer.removeListener(listener)
            exoPlayer.release()
        }
    }

    // Smooth timeline polling + periodic watch-history checkpoint every 5s
    LaunchedEffect(exoPlayer) {
        var saveCounter = 0
        while (true) {
            if (!isScrubbing && activeGesture != GestureAxis.SEEK) {
                currentPositionMs = exoPlayer.currentPosition.coerceAtLeast(0L)
                bufferedPositionMs = exoPlayer.bufferedPosition.coerceAtLeast(0L)
                val d = exoPlayer.duration
                if (d > 0L) durationMs = d
                if (exoPlayer.isPlaying) {
                    saveCounter++
                    if (saveCounter >= 20) {
                        saveCounter = 0
                        latestOnSaveProgress(currentPositionMs, durationMs)
                    }
                }
            }
            delay(250L)
        }
    }

    // Auto-hide HUD after 3.5 seconds while playing
    LaunchedEffect(
        showControls,
        isPlaying,
        isScrubbing,
        activeDialog,
        showEpisodeSheet,
        isLocked,
        activeGesture
    ) {
        if (showControls && isPlaying && !isScrubbing && !showEpisodeSheet &&
            activeDialog == PlayerDialogType.NONE && activeGesture == GestureAxis.NONE
        ) {
            delay(3500L)
            showControls = false
        }
    }

    // Clear quick seek/toggle pill after 750 ms
    LaunchedEffect(quickFeedbackTick) {
        if (quickFeedbackText != null) {
            delay(750L)
            quickFeedbackText = null
        }
    }

    val latestPlayer by rememberUpdatedState(exoPlayer)
    val latestIsLocked by rememberUpdatedState(isLocked)
    val latestDurationMs by rememberUpdatedState(durationMs)
    val latestContainerSize by rememberUpdatedState(containerSize)

    val triggerFeedback: (String) -> Unit = { msg ->
        quickFeedbackText = msg
        quickFeedbackTick++
    }

    val seekSafely: (ExoPlayer, Long, String?) -> Unit = { player, targetMs, msg ->
        val dur = player.duration.takeIf { it > 0L } ?: durationMs
        if (!player.isCurrentMediaItemSeekable) {
            triggerFeedback("Stream does not support seek")
        } else {
            val clamped = if (dur > 0L) targetMs.coerceIn(0L, dur) else targetMs.coerceAtLeast(0L)
            player.seekTo(clamped)
            currentPositionMs = clamped
            savedPositionMs = clamped
            if (msg != null) triggerFeedback(msg)
        }
    }

    val switchEpisodeCleanly: (Episode) -> Unit = { targetEp ->
        if (!isSwitchingEpisode) {
            val pos = exoPlayer.currentPosition.coerceAtLeast(0L)
            val dur = exoPlayer.duration.coerceAtLeast(0L)
            latestOnSaveProgress(pos, dur)
            showEpisodeSheet = false
            onSelectEpisode(targetEp)
        }
    }

    LaunchedEffect(autoNextTriggered) {
        if (autoNextTriggered && playerSettings.autoNextEpisode) {
            val target = nextEpisode
            if (target != null && !isSwitchingEpisode) {
                triggerFeedback("Next: S${target.season}E${target.number}")
                delay(700L)
                switchEpisodeCleanly(target)
            }
        }
    }


    val localSubtitlePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val lower = uri.toString().lowercase()
        val mime = when {
            lower.contains(".vtt") -> MimeTypes.TEXT_VTT
            lower.contains(".ass") || lower.contains(".ssa") -> MimeTypes.TEXT_SSA
            lower.contains(".ttml") || lower.contains(".xml") -> MimeTypes.APPLICATION_TTML
            else -> MimeTypes.APPLICATION_SUBRIP
        }
        attachExternalSubtitle(uri, mime, "und", "Local Subtitle")
        activeDialog = PlayerDialogType.NONE
        triggerFeedback("Loaded local subtitle")
    }

    // Smart Ambient Cinema Glow: OFF by default; when ON, samples only saturated edge colors in Fit mode
    // Dark/black/grey scenes automatically fade to pure OLED transparent so no foggy grey halo appears.
    var playerViewRef by remember { mutableStateOf<PlayerView?>(null) }
    DisposableEffect(Unit) {
        onDispose { playerViewRef = null }
    }

    // Milestone 3: Smart Auto-Skip (Provider skip -> AniSkip -> TheIntroDB; auto-disabled on 18+)
    var skipIntervals by remember(episodeKey, activeStream.url) {
        mutableStateOf(activeStream.skipTimings)
    }
    var dismissedSkipKeys by remember(episodeKey, activeStream.url) {
        mutableStateOf<Set<String>>(emptySet())
    }
    LaunchedEffect(
        activeStream.url,
        episodeKey,
        liveSettings.autoSkipIntro,
        isNsfwProvider,
        mediaItem?.id,
        mediaItem?.imdbId
    ) {
        if (!liveSettings.autoSkipIntro || isNsfwProvider) {
            skipIntervals = emptyList()
            return@LaunchedEffect
        }
        skipIntervals = SkipTimingsFetcher.fetchSkipTimings(
            mediaItem = mediaItem,
            season = currentEpisode?.season,
            episodeNumber = currentEpisode?.number,
            providerTimings = activeStream.skipTimings,
            isNsfwProvider = isNsfwProvider,
            enabled = liveSettings.autoSkipIntro
        )
    }
    val activeSkipInterval = remember(skipIntervals, currentPositionMs, durationMs, dismissedSkipKeys, liveSettings.autoSkipIntro, isNsfwProvider) {
        if (!liveSettings.autoSkipIntro || isNsfwProvider) null
        else {
            val found = SkipTimingsFetcher.findActiveInterval(skipIntervals, currentPositionMs, durationMs)
            val key = found?.let { "${it.title}_${it.fromSec.toInt()}" }
            if (found != null && key !in dismissedSkipKeys) found else null
        }
    }

    val enhancePreset = remember(liveSettings.videoEnhancePreset) {
        VideoEnhancePreset.fromName(liveSettings.videoEnhancePreset)
    }
    val useTextureSurface = enhancePreset != VideoEnhancePreset.OFF

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .onSizeChanged { containerSize = it }
    ) {
        // Pure Media3 video + subtitle surface: native SurfaceView when Enhance=OFF, lightweight GPU TextureView when ON
        key(useTextureSurface) {
            AndroidView(
                factory = { ctx ->
                    val pv = if (useTextureSurface) {
                        runCatching {
                            LayoutInflater.from(ctx).inflate(R.layout.galx_player_texture_view, null) as PlayerView
                        }.getOrElse { PlayerView(ctx) }
                    } else {
                        PlayerView(ctx)
                    }
                    pv.apply {
                    playerViewRef = this
                    player = exoPlayer
                    useController = false
                    setShowBuffering(PlayerView.SHOW_BUFFERING_NEVER)
                    resizeMode = currentResize.first
                    subtitleView?.setApplyEmbeddedStyles(false)
                    subtitleView?.setApplyEmbeddedFontSizes(false)
                    subtitleView?.setStyle(
                        CaptionStyleCompat(
                            AndroidColor.WHITE,
                            AndroidColor.TRANSPARENT,
                            AndroidColor.TRANSPARENT,
                            CaptionStyleCompat.EDGE_TYPE_OUTLINE,
                            AndroidColor.BLACK,
                            null
                        )
                    )
                    subtitleView?.setFractionalTextSize(liveSettings.subtitleSizeFraction)
                    subtitleView?.setBottomPaddingFraction(liveSettings.subtitleBottomPadding)
                }
            },
            update = { view ->
                if (view.player !== exoPlayer) {
                    view.player = exoPlayer
                }
                view.resizeMode = currentResize.first
                val hudVisible = showControls && !isLocked && !showEpisodeSheet
                view.subtitleView?.let { sv ->
                    sv.setApplyEmbeddedStyles(false)
                    sv.setApplyEmbeddedFontSizes(false)
                    val fgColor = when (liveSettings.subtitleColorIndex) {
                        1 -> AndroidColor.rgb(255, 224, 102)
                        2 -> AndroidColor.rgb(165, 243, 252)
                        else -> AndroidColor.WHITE
                    }
                    val (bgColor, edgeType) = when (liveSettings.subtitleBgMode) {
                        1 -> AndroidColor.argb(115, 6, 10, 22) to CaptionStyleCompat.EDGE_TYPE_DROP_SHADOW
                        2 -> AndroidColor.argb(205, 0, 0, 0) to CaptionStyleCompat.EDGE_TYPE_NONE
                        else -> AndroidColor.TRANSPARENT to CaptionStyleCompat.EDGE_TYPE_OUTLINE
                    }
                    sv.setStyle(
                        CaptionStyleCompat(
                            fgColor,
                            bgColor,
                            AndroidColor.TRANSPARENT,
                            edgeType,
                            AndroidColor.BLACK,
                            null
                        )
                    )
                    sv.setFractionalTextSize(liveSettings.subtitleSizeFraction.coerceIn(0.036f, 0.086f))
                    sv.setBottomPaddingFraction(0.04f)
                    val normPos = ((liveSettings.subtitleBottomPadding.coerceIn(0.02f, 0.38f) - 0.02f) / 0.36f)
                        .coerceIn(0f, 1f)
                    val viewH = if (view.height > 0) view.height.toFloat() else containerSize.height.toFloat().coerceAtLeast(720f)
                    val userLiftPx = normPos * viewH * 0.44f
                    val hudLiftPx = if (hudVisible && activeDialog != PlayerDialogType.SUBTITLE) viewH * 0.13f else 0f
                    sv.clipToPadding = false
                    (sv.parent as? android.view.ViewGroup)?.clipChildren = false
                    sv.translationY = -maxOf(userLiftPx, hudLiftPx)
                }
                GalxVideoEnhancer.apply(view, enhancePreset)
            },
            onRelease = { view ->
                GalxVideoEnhancer.apply(view, VideoEnhancePreset.OFF)
                if (playerViewRef === view) {
                    view.player = null
                    playerViewRef = null
                } else {
                    view.player = null
                    playerViewRef?.let { activePv ->
                        activePv.player = null
                        activePv.player = exoPlayer
                        GalxVideoEnhancer.apply(activePv, enhancePreset)
                    }
                }
            },
            modifier = Modifier.fillMaxSize()
            )
        }

        // Pro MX/VLC Gesture Layer (Tap, Double-Tap Seek, Brightness, Volume, Horizontal Seek)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures(
                        onPress = {
                            try {
                                tryAwaitRelease()
                            } finally {
                                if (isHold2xActive) {
                                    isHold2xActive = false
                                    latestPlayer.setPlaybackSpeed(latestPlaybackSpeed)
                                }
                            }
                        },
                        onLongPress = {
                            if (
                                !latestIsLocked &&
                                !latestShowEpisodeSheet &&
                                latestActiveDialog == PlayerDialogType.NONE &&
                                latestActiveGesture == GestureAxis.NONE &&
                                latestPlayerError == null
                            ) {
                                val boost = if (latestPlaybackSpeed < 1.95f) 2.0f else 3.0f
                                hold2xSpeed = boost
                                isHold2xActive = true
                                latestHaptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                latestPlayer.setPlaybackSpeed(boost)
                            }
                        },
                        onTap = {
                            showControls = !showControls
                        },
                        onDoubleTap = { offset ->
                            if (latestIsLocked) {
                                showControls = true
                                return@detectTapGestures
                            }
                            val width = latestContainerSize.width.coerceAtLeast(1).toFloat()
                            val ratio = offset.x / width
                            val p = latestPlayer
                            val dur = latestDurationMs
                            when {
                                ratio < 0.35f -> {
                                    seekSafely(p, p.currentPosition - seekStepMs, "« ${seekStepSeconds}s")
                                }
                                ratio > 0.65f -> {
                                    seekSafely(p, p.currentPosition + seekStepMs, "${seekStepSeconds}s »")
                                }
                                else -> {
                                    if (p.isPlaying) {
                                        p.pause()
                                        triggerFeedback("Paused")
                                    } else {
                                        p.play()
                                        triggerFeedback("Playing")
                                    }
                                }
                            }
                        }
                    )
                }
                .pointerInput(Unit) {
                    var startX = 0f
                    var totalDx = 0f
                    var totalDy = 0f
                    var seekOriginMs = 0L

                    detectDragGestures(
                        onDragStart = { startOffset ->
                            if (latestIsLocked) {
                                activeGesture = GestureAxis.NONE
                                return@detectDragGestures
                            }
                            startX = startOffset.x
                            totalDx = 0f
                            totalDy = 0f
                            activeGesture = GestureAxis.NONE
                            seekOriginMs = latestPlayer.currentPosition.coerceAtLeast(0L)

                            val maxVol = audioManager
                                ?.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
                                ?.coerceAtLeast(1) ?: 15
                            val curVol = audioManager?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: 0
                            volumeLevel = (curVol.toFloat() / maxVol.toFloat()).coerceIn(0f, 1f)
                        },
                        onDragEnd = {
                            if (activeGesture == GestureAxis.SEEK && latestDurationMs > 0L) {
                                seekSafely(latestPlayer, gestureSeekTargetMs, null)
                            }
                            activeGesture = GestureAxis.NONE
                        },
                        onDragCancel = {
                            activeGesture = GestureAxis.NONE
                        },
                        onDrag = { change, dragAmount ->
                            if (latestIsLocked) return@detectDragGestures
                            change.consume()
                            totalDx += dragAmount.x
                            totalDy += dragAmount.y

                            val w = latestContainerSize.width.coerceAtLeast(1).toFloat()
                            val h = latestContainerSize.height.coerceAtLeast(1).toFloat()

                            if (activeGesture == GestureAxis.NONE) {
                                val threshold = 22f
                                if (abs(totalDx) > threshold || abs(totalDy) > threshold) {
                                    activeGesture = if (abs(totalDx) > abs(totalDy)) {
                                        if (latestDurationMs > 0L) GestureAxis.SEEK else GestureAxis.NONE
                                    } else {
                                        if (startX < w * 0.5f) GestureAxis.BRIGHTNESS else GestureAxis.VOLUME
                                    }
                                }
                            }

                            when (activeGesture) {
                                GestureAxis.BRIGHTNESS -> {
                                    val delta = -dragAmount.y / (h * 0.65f)
                                    val next = (brightnessLevel + delta).coerceIn(0.02f, 1.0f)
                                    brightnessLevel = next
                                    activity?.window?.let { win ->
                                        val lp = win.attributes
                                        lp.screenBrightness = next
                                        win.attributes = lp
                                    }
                                }

                                GestureAxis.VOLUME -> {
                                    val delta = -dragAmount.y / (h * 0.65f)
                                    val next = (volumeLevel + delta).coerceIn(0f, 1f)
                                    volumeLevel = next
                                    audioManager?.let { am ->
                                        val maxVol = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
                                            .coerceAtLeast(1)
                                        val targetInt = (next * maxVol).roundToInt().coerceIn(0, maxVol)
                                        am.setStreamVolume(AudioManager.STREAM_MUSIC, targetInt, 0)
                                    }
                                }

                                GestureAxis.SEEK -> {
                                    val dur = latestDurationMs
                                    if (dur > 0L) {
                                        val maxSpanMs = minOf(dur.toFloat(), 180_000f)
                                        val deltaMs = ((totalDx / w) * maxSpanMs).toLong()
                                        val target = (seekOriginMs + deltaMs).coerceIn(0L, dur)
                                        gestureSeekTargetMs = target
                                        gestureSeekDeltaMs = target - seekOriginMs
                                    }
                                }

                                GestureAxis.NONE -> Unit
                            }
                        }
                    )
                }
        )

        // Screen Lock Mode Overlay
        AnimatedVisibility(
            visible = isLocked && showControls,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 24.dp)
        ) {
            GlassCard(
                cornerRadius = 22.dp,
                strong = true,
                accent = GalxColors.NebulaCyan,
                onClick = {
                    isLocked = false
                    showControls = true
                    triggerFeedback("Unlocked")
                }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = "Unlock screen",
                        tint = GalxColors.NebulaCyan,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "UNLOCK",
                        fontFamily = PixelFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = GalxColors.StarlightText
                    )
                }
            }
        }

        // Main Liquid Glass HUD (when unlocked & episode panel closed)
        AnimatedVisibility(
            visible = !isLocked && !showEpisodeSheet && (showControls || playerError != null),
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Top Glass Bar
                val titleParts = remember(title, currentEpisode) {
                    val split = title.split(" · ", limit = 2)
                    val main = split.firstOrNull()?.ifBlank { title } ?: title
                    val sub = currentEpisode?.let { "EPISODE ${it.number}" }
                        ?: split.getOrNull(1).orEmpty()
                    main to sub
                }
                val activeServerIndex = remember(allStreams, activeStream) {
                    allStreams.indexOfFirst {
                        it.url == activeStream.url && it.quality == activeStream.quality
                    }.coerceAtLeast(0)
                }
                val shortQualityLabel = remember(videoQualities, isAutoQuality, activeStream.quality) {
                    val activeTrack = videoQualities.firstOrNull { it.isSelected }
                    if (activeTrack != null) {
                        if (isAutoQuality) "Auto · ${activeTrack.label}" else activeTrack.label
                    } else {
                        val q = activeStream.quality
                        when {
                            q.contains("4k", ignoreCase = true) || q.contains("2160", ignoreCase = true) -> "4K"
                            q.contains("1080", ignoreCase = true) -> "1080p"
                            q.contains("720", ignoreCase = true) -> "720p"
                            q.contains("480", ignoreCase = true) -> "480p"
                            else -> "Auto"
                        }
                    }
                }
                val activeAudioLabel = remember(audioTracks) {
                    audioTracks.firstOrNull { it.isSelected }?.label?.take(12)
                        ?: if (audioTracks.size > 1) "Audio (${audioTracks.size})" else "Audio"
                }
                val activeSubLabel = remember(subtitleTracks) {
                    val raw = subtitleTracks.firstOrNull { it.isSelected }?.label
                    if (raw.isNullOrBlank()) {
                        "Subtitles"
                    } else {
                        val cleaned = raw.replace(Regex("\\s*\\[[^\\]]*]"), "").trim().ifBlank { raw.trim() }
                        if (cleaned.length > 12) cleaned.take(11).trimEnd() + "…" else cleaned
                    }
                }

                // Minimal Cinema Top Bar
                Row(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color(0xCC03050C), Color.Transparent)
                            )
                        )
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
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
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.10f))
                                .clickable {
                                    latestOnSaveProgress(
                                        exoPlayer.currentPosition.coerceAtLeast(0L),
                                        exoPlayer.duration.coerceAtLeast(0L)
                                    )
                                    onBack()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = titleParts.first,
                                fontFamily = BodyFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 16.sp,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (titleParts.second.isNotBlank()) {
                                Text(
                                    text = titleParts.second,
                                    fontFamily = BodyFontFamily,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 12.sp,
                                    color = Color.White.copy(alpha = 0.72f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MinimalTopIconButton(
                            icon = Icons.Rounded.AutoFixHigh,
                            contentDescription = "Video enhance",
                            onClick = { activeDialog = PlayerDialogType.ENHANCE }
                        )
                        MinimalTopIconButton(
                            icon = Icons.Rounded.PushPin,
                            contentDescription = "Scene pins",
                            onClick = { activeDialog = PlayerDialogType.PINS }
                        )
                        MinimalTopIconButton(
                            icon = Icons.Rounded.LockOpen,
                            contentDescription = "Lock controls",
                            onClick = {
                                isLocked = true
                                showControls = false
                            }
                        )
                        MinimalTopIconButton(
                            icon = Icons.Rounded.ScreenRotation,
                            contentDescription = "Rotate screen",
                            onClick = { isLandscape = !isLandscape }
                        )
                        MinimalTopIconButton(
                            icon = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = "Open in external player",
                            onClick = { onOpenExternal(activeStream) }
                        )
                        Surface(
                            onClick = {
                                savedPositionMs = exoPlayer.currentPosition.coerceAtLeast(0L)
                                useSoftwareAudio = !useSoftwareAudio
                                triggerFeedback(
                                    if (useSoftwareAudio) "SW Audio (FFmpeg)" else "HW Audio"
                                )
                            },
                            color = Color.White.copy(alpha = 0.92f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = if (useSoftwareAudio) "SW" else "HW",
                                fontFamily = BodyFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.sp,
                                color = Color(0xFF0A0D16),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                // Clean Minimal Center Controls (-10 / Play-Pause / +10)
                if (playerError == null && activeGesture == GestureAxis.NONE && !isSwitchingEpisode) {
                    Row(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalArrangement = Arrangement.spacedBy(34.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (prevEpisode != null) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .clickable { switchEpisodeCleanly(prevEpisode) },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SkipPrevious,
                                    contentDescription = "Previous episode",
                                    tint = Color.White.copy(alpha = 0.88f),
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .clickable {
                                    seekSafely(exoPlayer, exoPlayer.currentPosition - seekStepMs, "« ${seekStepSeconds}s")
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Replay10,
                                contentDescription = "Rewind 10s",
                                tint = Color.White,
                                modifier = Modifier.size(40.dp)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .clickable {
                                    if (exoPlayer.isPlaying) {
                                        exoPlayer.pause()
                                    } else {
                                        exoPlayer.play()
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isBuffering) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 3.dp,
                                    modifier = Modifier.size(38.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = if (isPlaying) "Pause" else "Play",
                                    tint = Color.White,
                                    modifier = Modifier.size(54.dp)
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .clickable {
                                    seekSafely(exoPlayer, exoPlayer.currentPosition + seekStepMs, "${seekStepSeconds}s »")
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Forward10,
                                contentDescription = "Forward 10s",
                                tint = Color.White,
                                modifier = Modifier.size(40.dp)
                            )
                        }

                        if (nextEpisode != null) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .clickable { switchEpisodeCleanly(nextEpisode) },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SkipNext,
                                    contentDescription = "Next episode",
                                    tint = Color.White.copy(alpha = 0.88f),
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }
                    }
                }

                // Minimal Cinema Bottom Bar (Time + Seekbar + Evenly Spaced Controls with Episodes on Right)
                if (playerError == null) {
                    val displayedPos = if (isScrubbing) scrubPositionMs else currentPositionMs
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color(0xD903050C))
                                )
                            )
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = formatDurationMs(displayedPos),
                                fontFamily = BodyFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp,
                                color = Color.White
                            )
                            LiquidSeekBar(
                                positionMs = displayedPos,
                                bufferedMs = bufferedPositionMs,
                                durationMs = durationMs,
                                onScrubStart = {
                                    isScrubbing = true
                                    scrubPositionMs = currentPositionMs
                                },
                                onScrub = { nextMs ->
                                    scrubPositionMs = nextMs
                                },
                                onScrubEnd = { finalMs ->
                                    isScrubbing = false
                                    seekSafely(exoPlayer, finalMs, null)
                                },
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = if (showRemainingTime && durationMs > 0L) {
                                    "-${formatDurationMs(durationMs - displayedPos)}"
                                } else {
                                    formatDurationMs(durationMs)
                                },
                                fontFamily = BodyFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp,
                                color = Color.White.copy(alpha = 0.85f),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable { showRemainingTime = !showRemainingTime }
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MinimalBottomAction(
                                icon = Icons.Rounded.Audiotrack,
                                label = activeAudioLabel,
                                onClick = { activeDialog = PlayerDialogType.AUDIO }
                            )
                            MinimalBottomAction(
                                icon = Icons.Rounded.ClosedCaption,
                                label = activeSubLabel,
                                onClick = { activeDialog = PlayerDialogType.SUBTITLE }
                            )
                            MinimalBottomAction(
                                icon = Icons.Rounded.Speed,
                                label = formatSpeedLabel(playbackSpeed),
                                onClick = { activeDialog = PlayerDialogType.SPEED }
                            )
                            val skipIntroSec = liveSettings.skipIntroSeconds.coerceIn(15, 180)
                            MinimalBottomAction(
                                icon = Icons.Rounded.FastForward,
                                label = "+${skipIntroSec}s",
                                accent = Color(0xFFFBBF24),
                                onClick = {
                                    val curPos = exoPlayer.currentPosition.coerceAtLeast(0L)
                                    val dur = exoPlayer.duration
                                    val deltaMs = skipIntroSec * 1000L
                                    val target = if (dur > 0L) (curPos + deltaMs).coerceAtMost(dur) else curPos + deltaMs
                                    seekSafely(exoPlayer, target, null)
                                    triggerFeedback("+${skipIntroSec}s Intro Skipped")
                                }
                            )
                            MinimalBottomAction(
                                icon = Icons.Rounded.PictureInPictureAlt,
                                label = "PiP",
                                onClick = {
                                    try {
                                        activity?.enterPictureInPictureMode(
                                            PictureInPictureParams.Builder().build()
                                        )
                                    } catch (_: Exception) {
                                        triggerFeedback("PiP not supported")
                                    }
                                }
                            )
                            MinimalBottomAction(
                                icon = Icons.Rounded.HighQuality,
                                label = shortQualityLabel,
                                onClick = { activeDialog = PlayerDialogType.QUALITY }
                            )
                            if (allStreams.size > 1 && offlineCacheKey == null) {
                                MinimalBottomAction(
                                    icon = Icons.Rounded.Dns,
                                    label = "Server ${activeServerIndex + 1}",
                                    onClick = { activeDialog = PlayerDialogType.SERVER }
                                )
                            }
                            MinimalBottomAction(
                                icon = Icons.Rounded.AspectRatio,
                                label = currentResize.second.lowercase().replaceFirstChar { it.uppercase() },
                                onClick = {
                                    resizeModeIndex = (resizeModeIndex + 1) % resizeModes.size
                                    triggerFeedback("Aspect: ${resizeModes[resizeModeIndex].second}")
                                }
                            )
                            if (orderedEpisodes.isNotEmpty()) {
                                MinimalBottomAction(
                                    icon = Icons.Rounded.VideoLibrary,
                                    label = "Episodes",
                                    accent = GalxColors.NebulaCyan,
                                    onClick = {
                                        selectedSheetSeason = currentEpisode?.season ?: seasons.firstOrNull() ?: 1
                                        showEpisodeSheet = true
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Milestone 3: Floating Smart Auto-Skip Intro / Recap / Outro Pill
        AnimatedVisibility(
            visible = activeSkipInterval != null && !isLocked && !showEpisodeSheet && activeDialog == PlayerDialogType.NONE,
            enter = fadeIn() + slideInHorizontally(initialOffsetX = { it / 2 }),
            exit = fadeOut() + slideOutHorizontally(targetOffsetX = { it / 2 }),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(
                    end = 22.dp,
                    bottom = if (showControls) 124.dp else 28.dp
                )
        ) {
            val iv = activeSkipInterval
            if (iv != null) {
                val skipKey = "${iv.title}_${iv.fromSec.toInt()}"
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color(0xE00A0E1C),
                    border = BorderStroke(1.2.dp, Color(0xFFFBBF24).copy(alpha = 0.85f)),
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .clickable {
                            dismissedSkipKeys = dismissedSkipKeys + skipKey
                            val dur = exoPlayer.duration
                            val targetMs = if (iv.toSec <= 0.0) {
                                if (dur > 2000L) dur - 1500L else exoPlayer.currentPosition + 30_000L
                            } else {
                                (iv.toSec * 1000.0).toLong().let { t ->
                                    if (dur > 0L) t.coerceAtMost(dur) else t
                                }
                            }
                            seekSafely(exoPlayer, targetMs, null)
                            triggerFeedback("Skipped ${iv.title}")
                        }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SkipNext,
                            contentDescription = "Skip ${iv.title}",
                            tint = Color(0xFFFBBF24),
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Skip ${iv.title}",
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Color.White
                        )
                    }
                }
            }
        }

        // Sliding Liquid Glass Season + Episode List Drawer (Web Series)
        AnimatedVisibility(
            visible = showEpisodeSheet && orderedEpisodes.isNotEmpty(),
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x9902040B))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { showEpisodeSheet = false }
                    )
            )
        }

        AnimatedVisibility(
            visible = showEpisodeSheet && orderedEpisodes.isNotEmpty(),
            enter = slideInHorizontally(initialOffsetX = { it }) + fadeIn(),
            exit = slideOutHorizontally(targetOffsetX = { it }) + fadeOut(),
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .fillMaxHeight()
                .widthIn(min = 280.dp, max = 356.dp)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(12.dp)
        ) {
            val sheetEpisodes = remember(orderedEpisodes, selectedSheetSeason) {
                orderedEpisodes.filter { it.season == selectedSheetSeason }
            }

            GlassCard(
                modifier = Modifier.fillMaxSize(),
                cornerRadius = 22.dp,
                strong = true,
                accent = GalxColors.NebulaCyan
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "EPISODES",
                                fontFamily = PixelFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                letterSpacing = 1.sp,
                                color = GalxColors.NebulaCyan
                            )
                            Text(
                                text = "${sheetEpisodes.size} in Season $selectedSheetSeason · ${orderedEpisodes.size} total",
                                fontFamily = BodyFontFamily,
                                fontSize = 11.sp,
                                color = GalxColors.MutedStarText
                            )
                        }
                        GlassCard(
                            modifier = Modifier.size(34.dp),
                            cornerRadius = 17.dp,
                            onClick = { showEpisodeSheet = false }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close episodes",
                                tint = GalxColors.StarlightText,
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .size(16.dp)
                            )
                        }
                    }

                    // Season Tabs at the top
                    if (seasons.isNotEmpty()) {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(vertical = 2.dp)
                        ) {
                            items(seasons) { seasonNum ->
                                LiquidChip(
                                    text = "SEASON $seasonNum",
                                    selected = seasonNum == selectedSheetSeason,
                                    accent = if (seasonNum == selectedSheetSeason) {
                                        GalxColors.NebulaCyan
                                    } else {
                                        GalxColors.CosmicViolet
                                    },
                                    onClick = { selectedSheetSeason = seasonNum }
                                )
                            }
                        }
                    }

                    // Filtered Season Episode List
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(
                            items = sheetEpisodes,
                            key = { "${it.id}_${it.season}_${it.number}" }
                        ) { ep ->
                            val isCurrent = currentEpisode != null &&
                                ep.id == currentEpisode.id &&
                                ep.season == currentEpisode.season &&
                                ep.number == currentEpisode.number

                            GlassCard(
                                modifier = Modifier.fillMaxWidth(),
                                cornerRadius = 14.dp,
                                strong = isCurrent,
                                accent = if (isCurrent) GalxColors.SuccessMint else GalxColors.CosmicViolet,
                                onClick = {
                                    if (isCurrent) {
                                        showEpisodeSheet = false
                                    } else {
                                        switchEpisodeCleanly(ep)
                                    }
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
                                        horizontalArrangement = Arrangement.spacedBy(9.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        PixelBadge(
                                            text = "E${ep.number}",
                                            accent = if (isCurrent) GalxColors.SuccessMint else GalxColors.NebulaCyan
                                        )
                                        Text(
                                            text = ep.title,
                                            fontFamily = BodyFontFamily,
                                            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                            fontSize = 13.sp,
                                            color = GalxColors.StarlightText,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    if (isCurrent) {
                                        PixelBadge(text = "PLAYING", accent = GalxColors.SuccessMint)
                                    } else {
                                        Icon(
                                            imageVector = Icons.Rounded.PlayArrow,
                                            contentDescription = "Play episode",
                                            tint = GalxColors.NebulaCyan,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Switching Episode Loading Pill
        if (isSwitchingEpisode) {
            GlassCard(
                modifier = Modifier.align(Alignment.Center),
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
                        text = "LOADING EPISODE...",
                        fontFamily = PixelFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = GalxColors.StarlightText
                    )
                }
            }
        }

        // Buffering spinner when HUD is hidden
        if (isBuffering && playerError == null && !isSwitchingEpisode && (!showControls || isLocked)) {
            CircularProgressIndicator(
                color = GalxColors.NebulaCyan,
                strokeWidth = 3.dp,
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(42.dp)
            )
        }

        // Gesture Visual Indicators (Brightness, Volume, Horizontal Seek)
        when (activeGesture) {
            GestureAxis.BRIGHTNESS -> {
                VerticalGestureIndicator(
                    icon = if (brightnessLevel > 0.45f) Icons.Rounded.BrightnessHigh else Icons.Rounded.BrightnessLow,
                    label = "${(brightnessLevel * 100f).roundToInt()}%",
                    progress = brightnessLevel,
                    accent = GalxColors.WarningAmber,
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(start = 32.dp)
                )
            }

            GestureAxis.VOLUME -> {
                VerticalGestureIndicator(
                    icon = if (volumeLevel <= 0.01f) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                    label = "${(volumeLevel * 100f).roundToInt()}%",
                    progress = volumeLevel,
                    accent = GalxColors.NebulaCyan,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 32.dp)
                )
            }

            GestureAxis.SEEK -> {
                GlassCard(
                    modifier = Modifier.align(Alignment.Center),
                    cornerRadius = 18.dp,
                    strong = true,
                    accent = GalxColors.NebulaCyan
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 22.dp, vertical = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = formatDurationMs(gestureSeekTargetMs),
                            fontFamily = PixelFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = GalxColors.StarlightText
                        )
                        Text(
                            text = formatSignedDeltaMs(gestureSeekDeltaMs),
                            fontFamily = PixelFontFamily,
                            fontSize = 12.sp,
                            color = GalxColors.NebulaCyan
                        )
                    }
                }
            }

            GestureAxis.NONE -> Unit
        }

        // Quick Feedback Pill (Double-tap seek / Speed / Audio change)
        val feedback = quickFeedbackText
        if (feedback != null && activeGesture == GestureAxis.NONE && !isHold2xActive) {
            GlassCard(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 66.dp),
                cornerRadius = 16.dp,
                strong = true,
                accent = GalxColors.NebulaCyan
            ) {
                Text(
                    text = feedback.uppercase(),
                    fontFamily = PixelFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = GalxColors.StarlightText,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }

        // Hold-to-2x Speed Active Pill (Online + Offline)
        AnimatedVisibility(
            visible = isHold2xActive,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 20.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = Color(0xE6090E1B),
                border = BorderStroke(1.dp, GalxColors.NebulaCyan.copy(alpha = 0.72f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "${formatSpeedLabel(hold2xSpeed)} Speed",
                        fontFamily = BodyFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = GalxColors.StarlightText
                    )
                    Text(
                        text = "»",
                        fontFamily = BodyFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        color = GalxColors.NebulaCyan
                    )
                }
            }
        }

        // Translucent Backdrop Scrim for Side Panels & Speed Card
        AnimatedVisibility(
            visible = activeDialog != PlayerDialogType.NONE,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.56f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { activeDialog = PlayerDialogType.NONE }
                    )
            )
        }

        // Milestone 3: RIGHT Side Panel — Lightweight GPU Video Enhance & Smart Auto-Skip
        AnimatedVisibility(
            visible = activeDialog == PlayerDialogType.ENHANCE,
            enter = slideInHorizontally(initialOffsetX = { it }) + fadeIn(),
            exit = slideOutHorizontally(targetOffsetX = { it }) + fadeOut(),
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .fillMaxHeight()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(end = 16.dp, top = 14.dp, bottom = 14.dp)
        ) {
            PlayerSidePanel(
                title = "Video Enhance",
                onDismiss = { activeDialog = PlayerDialogType.NONE }
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Lightweight GPU color filter. Keep Original for native SurfaceView & true HDR.",
                        fontFamily = BodyFontFamily,
                        fontSize = 11.5.sp,
                        color = GalxColors.MutedStarText
                    )
                    VideoEnhancePreset.entries.forEach { preset ->
                        val isSel = preset == enhancePreset
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSel) Color(0xFFA78BFA).copy(alpha = 0.20f) else Color.White.copy(alpha = 0.05f),
                            border = BorderStroke(
                                1.dp,
                                if (isSel) Color(0xFFA78BFA) else Color.White.copy(alpha = 0.12f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    updateProSettings { it.copy(videoEnhancePreset = preset.name) }
                                    triggerFeedback("Enhance: ${preset.shortLabel}")
                                }
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = preset.title,
                                    fontFamily = BodyFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                    color = if (isSel) Color(0xFFD8B4FE) else Color.White
                                )
                                Text(
                                    text = preset.description,
                                    fontFamily = BodyFontFamily,
                                    fontSize = 11.sp,
                                    color = GalxColors.MutedStarText
                                )
                            }
                        }
                    }
                    if (!isNsfwProvider) {
                        val autoOn = liveSettings.autoSkipIntro
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (autoOn) Color(0xFFFBBF24).copy(alpha = 0.18f) else Color.White.copy(alpha = 0.05f),
                            border = BorderStroke(
                                1.dp,
                                if (autoOn) Color(0xFFFBBF24) else Color.White.copy(alpha = 0.12f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    val nextVal = !autoOn
                                    updateProSettings { it.copy(autoSkipIntro = nextVal) }
                                    triggerFeedback("Smart Auto-Skip: ${if (nextVal) "ON" else "OFF"}")
                                }
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "Smart Auto-Skip: ${if (autoOn) "ON" else "OFF"}",
                                    fontFamily = BodyFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                    color = if (autoOn) Color(0xFFFDE68A) else Color.White
                                )
                                Text(
                                    text = "Float Skip Intro / Recap / Outro button automatically",
                                    fontFamily = BodyFontFamily,
                                    fontSize = 11.sp,
                                    color = GalxColors.MutedStarText
                                )
                            }
                        }
                    }
                }
            }
        }

        // LEFT Side Panel: Audio & Dubbing (Aligned with bottom-left Audio button)
        AnimatedVisibility(
            visible = activeDialog == PlayerDialogType.AUDIO,
            enter = slideInHorizontally(initialOffsetX = { -it }) + fadeIn(),
            exit = slideOutHorizontally(targetOffsetX = { -it }) + fadeOut(),
            modifier = Modifier
                .align(Alignment.CenterStart)
                .fillMaxHeight()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(start = 16.dp, top = 14.dp, bottom = 14.dp)
        ) {
            PlayerSidePanel(
                title = "Audio & Dubbing",
                onDismiss = { activeDialog = PlayerDialogType.NONE }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Dialogue / Voice Boost Pro Control
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White.copy(alpha = 0.05f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.GraphicEq,
                                    contentDescription = null,
                                    tint = GalxColors.NebulaCyan,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "DIALOGUE / VOICE BOOST",
                                    fontFamily = PixelFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = GalxColors.NebulaCyan
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                val currentBoost = DialogueBoostLevel.fromName(liveSettings.dialogueBoost)
                                DialogueBoostLevel.entries.forEach { lvl ->
                                    val sel = lvl == currentBoost
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (sel) GalxColors.NebulaCyan.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.05f),
                                        border = BorderStroke(
                                            1.dp,
                                            if (sel) GalxColors.NebulaCyan else Color.White.copy(alpha = 0.14f)
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable {
                                                updateProSettings { it.copy(dialogueBoost = lvl.name) }
                                                triggerFeedback("Voice Boost: ${lvl.shortLabel}")
                                            }
                                    ) {
                                        Text(
                                            text = lvl.shortLabel,
                                            fontFamily = BodyFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 10.5.sp,
                                            color = if (sel) GalxColors.NebulaCyan else Color.White,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(vertical = 7.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (audioTracks.isEmpty()) {
                        Text(
                            text = "Only the default audio track is available in this stream.",
                            fontFamily = BodyFontFamily,
                            fontSize = 13.sp,
                            color = GalxColors.MutedStarText
                        )
                    } else {
                        audioTracks.forEach { track ->
                            DialogChoiceCard(
                                primaryText = track.label,
                                secondaryText = listOf(track.language, track.detail)
                                    .filter { it.isNotBlank() }
                                    .joinToString(" · ")
                                    .ifBlank { "Audio track" },
                                selected = track.isSelected,
                                onClick = {
                                    PlayerTrackManager.selectAudioTrack(exoPlayer, track)
                                    activeDialog = PlayerDialogType.NONE
                                    triggerFeedback("Audio: ${track.label}")
                                }
                            )
                        }
                    }
                }
            }
        }

        // LEFT Side Panel: Subtitles (CC) (Aligned with bottom-left CC button)
        AnimatedVisibility(
            visible = activeDialog == PlayerDialogType.SUBTITLE,
            enter = slideInHorizontally(initialOffsetX = { -it }) + fadeIn(),
            exit = slideOutHorizontally(targetOffsetX = { -it }) + fadeOut(),
            modifier = Modifier
                .align(Alignment.CenterStart)
                .fillMaxHeight()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(start = 16.dp, top = 14.dp, bottom = 14.dp)
        ) {
            PlayerSidePanel(
                title = "Subtitle Studio",
                onDismiss = { activeDialog = PlayerDialogType.NONE }
            ) {
                // Studio Mode Tabs: Tracks & Online | Style & Position
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(0 to "Tracks & Online", 1 to "Style & Position").forEach { (idx, label) ->
                        val active = subtitleStudioTab == idx
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) GalxColors.NebulaCyan.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.06f),
                            border = BorderStroke(
                                1.dp,
                                if (active) GalxColors.NebulaCyan else Color.White.copy(alpha = 0.14f)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { subtitleStudioTab = idx }
                        ) {
                            Text(
                                text = label,
                                fontFamily = BodyFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp,
                                color = if (active) GalxColors.NebulaCyan else Color.White,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                modifier = Modifier.padding(vertical = 7.dp, horizontal = 4.dp)
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    if (subtitleStudioTab == 0) {
                        val anySelected = subtitleTracks.any { it.isSelected }
                        DialogChoiceCard(
                            primaryText = "Off",
                            secondaryText = "Disable subtitles",
                            selected = !anySelected,
                            onClick = {
                                PlayerTrackManager.selectSubtitleTrack(exoPlayer, null)
                                activeDialog = PlayerDialogType.NONE
                                triggerFeedback("Subtitles: Off")
                            }
                        )

                        subtitleTracks.forEach { track ->
                            DialogChoiceCard(
                                primaryText = track.label,
                                secondaryText = listOf(track.language, track.detail)
                                    .filter { it.isNotBlank() }
                                    .joinToString(" · ")
                                    .ifBlank { "Subtitle track" },
                                selected = track.isSelected,
                                onClick = {
                                    PlayerTrackManager.selectSubtitleTrack(exoPlayer, track)
                                    activeDialog = PlayerDialogType.NONE
                                    triggerFeedback("CC: ${track.label}")
                                }
                            )
                        }

                        // Load local .srt / .vtt from phone storage
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.White.copy(alpha = 0.07f),
                            border = BorderStroke(1.dp, GalxColors.NebulaCyan.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { localSubtitlePicker.launch(arrayOf("*/*")) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.FolderOpen,
                                    contentDescription = null,
                                    tint = GalxColors.NebulaCyan,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Load Local .srt / .vtt File",
                                    fontFamily = BodyFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 12.5.sp,
                                    color = Color.White
                                )
                            }
                        }

                        // Subtitle Studio Pro — Precision Online Subtitle Search
                        val formattedS = subSeason.toString().padStart(2, '0')
                        val formattedE = subEpisode.toString().padStart(2, '0')
                        val activeTargetBadge = if (subIsSeriesMode) "S$formattedS · E$formattedE" else "MOVIE"

                        fun triggerOnlineSubSearch(overrideLang: String = subSearchLang) {
                            if (subSearchLoading || subSearchQuery.trim().length < 2) return
                            proScope.launch {
                                subSearchLoading = true
                                subSearchDone = false
                                val res = onlineSubFetcher.searchSubtitlesDetailed(
                                    rawQuery = subSearchQuery,
                                    season = if (subIsSeriesMode) subSeason else null,
                                    episode = if (subIsSeriesMode) subEpisode else null,
                                    languageFilter = overrideLang,
                                    isSeriesMode = subIsSeriesMode,
                                    knownImdbId = mediaItem?.imdbId,
                                    knownTitle = mediaItem?.title ?: defaultSubTitle,
                                    knownYear = mediaItem?.year
                                )
                                subSearchMeta = res
                                subSearchResults = res.options
                                subSearchLoading = false
                                subSearchDone = true
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color(0xFF0C1220).copy(alpha = 0.88f),
                            border = BorderStroke(1.dp, GalxColors.NebulaCyan.copy(alpha = 0.28f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                // Header row: Title + Exact Target Pill
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "ONLINE SUBTITLE PRO",
                                        fontFamily = PixelFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.5.sp,
                                        color = Color(0xFFFBBF24)
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = GalxColors.NebulaCyan.copy(alpha = 0.16f),
                                        border = BorderStroke(0.8.dp, GalxColors.NebulaCyan.copy(alpha = 0.6f))
                                    ) {
                                        Text(
                                            text = activeTargetBadge,
                                            fontFamily = PixelFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 9.5.sp,
                                            color = GalxColors.NebulaCyan,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }

                                // Mode Toggle (Movie vs Series/Anime) + Auto-Sync Reset
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    listOf(false to "Movie", true to "Series / Anime").forEach { (seriesFlag, lbl) ->
                                        val sel = subIsSeriesMode == seriesFlag
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (sel) GalxColors.NebulaCyan.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.05f),
                                            border = BorderStroke(
                                                0.9.dp,
                                                if (sel) GalxColors.NebulaCyan else Color.White.copy(alpha = 0.12f)
                                            ),
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(10.dp))
                                                .clickable {
                                                    subIsSeriesMode = seriesFlag
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                }
                                        ) {
                                            Text(
                                                text = lbl,
                                                fontFamily = BodyFontFamily,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 11.sp,
                                                color = if (sel) GalxColors.NebulaCyan else Color.White.copy(alpha = 0.85f),
                                                textAlign = TextAlign.Center,
                                                maxLines = 1,
                                                modifier = Modifier.padding(vertical = 6.dp, horizontal = 4.dp)
                                            )
                                        }
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = Color.White.copy(alpha = 0.06f),
                                        border = BorderStroke(0.9.dp, Color.White.copy(alpha = 0.14f)),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable {
                                                subSearchQuery = defaultSubTitle
                                                subIsSeriesMode = isCurrentMediaSeries
                                                subSeason = (currentEpisode?.season ?: 1).coerceAtLeast(1)
                                                subEpisode = (currentEpisode?.number ?: 1).coerceAtLeast(1)
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                triggerFeedback("Synced to current video")
                                            }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Refresh,
                                                contentDescription = "Auto sync",
                                                tint = Color(0xFFFBBF24),
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Text(
                                                text = "Auto",
                                                fontFamily = BodyFontFamily,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 10.5.sp,
                                                color = Color(0xFFFBBF24)
                                            )
                                        }
                                    }
                                }

                                // Title Input
                                OutlinedTextField(
                                    value = subSearchQuery,
                                    onValueChange = { subSearchQuery = it },
                                    singleLine = true,
                                    placeholder = {
                                        Text(
                                            "Movie, Series or Anime title...",
                                            fontSize = 11.5.sp,
                                            color = GalxColors.MutedStarText
                                        )
                                    },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = GalxColors.NebulaCyan,
                                        unfocusedBorderColor = Color.White.copy(alpha = 0.20f),
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White,
                                        focusedContainerColor = Color.White.copy(alpha = 0.04f),
                                        unfocusedContainerColor = Color.White.copy(alpha = 0.03f)
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                // Exact Season & Episode Precision Steppers (Series / Anime mode)
                                if (subIsSeriesMode) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        // Season Stepper Card
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = Color.White.copy(alpha = 0.05f),
                                            border = BorderStroke(0.9.dp, Color.White.copy(alpha = 0.14f)),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Text(
                                                    text = "SEASON",
                                                    fontFamily = PixelFontFamily,
                                                    fontSize = 8.5.sp,
                                                    color = GalxColors.MutedStarText
                                                )
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Surface(
                                                        shape = RoundedCornerShape(8.dp),
                                                        color = Color.White.copy(alpha = 0.10f),
                                                        modifier = Modifier
                                                            .size(28.dp)
                                                            .clip(RoundedCornerShape(8.dp))
                                                            .clickable(enabled = subSeason > 1) {
                                                                subSeason = (subSeason - 1).coerceAtLeast(1)
                                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                            }
                                                    ) {
                                                        Box(contentAlignment = Alignment.Center) {
                                                            Text(
                                                                text = "−",
                                                                fontWeight = FontWeight.Bold,
                                                                fontSize = 15.sp,
                                                                color = if (subSeason > 1) Color.White else Color.White.copy(alpha = 0.3f)
                                                            )
                                                        }
                                                    }
                                                    Text(
                                                        text = "S$formattedS",
                                                        fontFamily = BodyFontFamily,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 13.5.sp,
                                                        color = GalxColors.NebulaCyan
                                                    )
                                                    Surface(
                                                        shape = RoundedCornerShape(8.dp),
                                                        color = Color.White.copy(alpha = 0.10f),
                                                        modifier = Modifier
                                                            .size(28.dp)
                                                            .clip(RoundedCornerShape(8.dp))
                                                            .clickable(enabled = subSeason < 50) {
                                                                subSeason = (subSeason + 1).coerceAtMost(50)
                                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                            }
                                                    ) {
                                                        Box(contentAlignment = Alignment.Center) {
                                                            Text(
                                                                text = "+",
                                                                fontWeight = FontWeight.Bold,
                                                                fontSize = 15.sp,
                                                                color = Color.White
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        // Episode Stepper Card
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = Color.White.copy(alpha = 0.05f),
                                            border = BorderStroke(0.9.dp, Color.White.copy(alpha = 0.14f)),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Text(
                                                    text = "EPISODE",
                                                    fontFamily = PixelFontFamily,
                                                    fontSize = 8.5.sp,
                                                    color = GalxColors.MutedStarText
                                                )
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Surface(
                                                        shape = RoundedCornerShape(8.dp),
                                                        color = Color.White.copy(alpha = 0.10f),
                                                        modifier = Modifier
                                                            .size(28.dp)
                                                            .clip(RoundedCornerShape(8.dp))
                                                            .clickable(enabled = subEpisode > 1) {
                                                                subEpisode = (subEpisode - 1).coerceAtLeast(1)
                                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                            }
                                                    ) {
                                                        Box(contentAlignment = Alignment.Center) {
                                                            Text(
                                                                text = "−",
                                                                fontWeight = FontWeight.Bold,
                                                                fontSize = 15.sp,
                                                                color = if (subEpisode > 1) Color.White else Color.White.copy(alpha = 0.3f)
                                                            )
                                                        }
                                                    }
                                                    Text(
                                                        text = "E$formattedE",
                                                        fontFamily = BodyFontFamily,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 13.5.sp,
                                                        color = Color(0xFFFBBF24)
                                                    )
                                                    Surface(
                                                        shape = RoundedCornerShape(8.dp),
                                                        color = Color.White.copy(alpha = 0.10f),
                                                        modifier = Modifier
                                                            .size(28.dp)
                                                            .clip(RoundedCornerShape(8.dp))
                                                            .clickable(enabled = subEpisode < 2000) {
                                                                subEpisode = (subEpisode + 1).coerceAtMost(2000)
                                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                            }
                                                    ) {
                                                        Box(contentAlignment = Alignment.Center) {
                                                            Text(
                                                                text = "+",
                                                                fontWeight = FontWeight.Bold,
                                                                fontSize = 15.sp,
                                                                color = Color.White
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                // Language Filter Chips
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    listOf("all" to "All", "ben" to "বাংলা", "eng" to "Eng", "hin" to "Hin").forEach { (code, lbl) ->
                                        val sel = subSearchLang == code
                                        Surface(
                                            shape = RoundedCornerShape(9.dp),
                                            color = if (sel) Color(0x33FBBF24) else Color.White.copy(alpha = 0.05f),
                                            border = BorderStroke(
                                                0.9.dp,
                                                if (sel) Color(0xFFFBBF24) else Color.White.copy(alpha = 0.14f)
                                            ),
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(9.dp))
                                                .clickable {
                                                    subSearchLang = code
                                                    if (subSearchDone) triggerOnlineSubSearch(overrideLang = code)
                                                }
                                        ) {
                                            Text(
                                                text = lbl,
                                                fontFamily = BodyFontFamily,
                                                fontSize = 10.5.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = if (sel) Color(0xFFFBBF24) else Color.White,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.padding(vertical = 6.dp)
                                            )
                                        }
                                    }
                                }

                                // Primary Gradient Search CTA
                                val ctaEnabled = !subSearchLoading && subSearchQuery.trim().length >= 2
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            if (ctaEnabled) {
                                                Brush.horizontalGradient(
                                                    listOf(GalxColors.NebulaCyan, Color(0xFF0EA5E9))
                                                )
                                            } else {
                                                Brush.horizontalGradient(
                                                    listOf(Color.White.copy(alpha = 0.10f), Color.White.copy(alpha = 0.08f))
                                                )
                                            }
                                        )
                                        .clickable(enabled = ctaEnabled) { triggerOnlineSubSearch() }
                                        .padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        if (subSearchLoading) {
                                            CircularProgressIndicator(
                                                color = Color.Black,
                                                strokeWidth = 2.dp,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = "Matching $activeTargetBadge...",
                                                fontFamily = BodyFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                color = Color.Black
                                            )
                                        } else {
                                            Icon(
                                                imageVector = Icons.Rounded.Search,
                                                contentDescription = null,
                                                tint = if (ctaEnabled) Color.Black else Color.White.copy(alpha = 0.5f),
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = if (subIsSeriesMode) "Find S$formattedS · E$formattedE Subtitles" else "Find Movie Subtitles",
                                                fontFamily = BodyFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                color = if (ctaEnabled) Color.Black else Color.White.copy(alpha = 0.5f)
                                            )
                                        }
                                    }
                                }

                                // Verified IMDb Match Banner
                                val meta = subSearchMeta
                                if (subSearchDone && meta != null && meta.matchedTitle.isNotBlank()) {
                                    val yr = meta.matchedYear.takeIf { it.isNotBlank() }?.let { " ($it)" }.orEmpty()
                                    val epLabel = if (meta.season != null && meta.episode != null) {
                                        " · S${meta.season.toString().padStart(2, '0')}E${meta.episode.toString().padStart(2, '0')}"
                                    } else {
                                        " · Movie"
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = Color(0xFF10B981).copy(alpha = 0.12f),
                                        border = BorderStroke(0.8.dp, Color(0xFF10B981).copy(alpha = 0.35f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                modifier = Modifier.weight(1f),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = null,
                                                    tint = Color(0xFF34D399),
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Text(
                                                    text = "${meta.matchedTitle}$yr$epLabel",
                                                    fontFamily = BodyFontFamily,
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 11.sp,
                                                    color = Color(0xFFD1FAE5),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            Text(
                                                text = "${subSearchResults.size} found",
                                                fontFamily = PixelFontFamily,
                                                fontSize = 9.sp,
                                                color = Color(0xFF34D399)
                                            )
                                        }
                                    }
                                }

                                // Empty state or Premium Subtitle Result Cards
                                if (subSearchDone && subSearchResults.isEmpty()) {
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(
                                            text = meta?.statusMessage?.takeIf { it.isNotBlank() }
                                                ?: "No subtitles found. Try adjusting Season/Episode or switching to All languages.",
                                            fontFamily = BodyFontFamily,
                                            fontSize = 11.5.sp,
                                            lineHeight = 16.sp,
                                            color = GalxColors.MutedStarText
                                        )
                                        if ((meta?.totalAllLanguages ?: 0) > 0 && subSearchLang != "all") {
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = Color(0x33FBBF24),
                                                border = BorderStroke(0.9.dp, Color(0xFFFBBF24)),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .clickable {
                                                        subSearchLang = "all"
                                                        triggerOnlineSubSearch(overrideLang = "all")
                                                    }
                                            ) {
                                                Text(
                                                    text = "Show All ${meta?.totalAllLanguages} Available Languages",
                                                    fontFamily = BodyFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 11.5.sp,
                                                    color = Color(0xFFFBBF24),
                                                    textAlign = TextAlign.Center,
                                                    modifier = Modifier.padding(vertical = 7.dp)
                                                )
                                            }
                                        }
                                    }
                                } else {
                                    subSearchResults.take(15).forEach { opt ->
                                        val isDl = subDownloadingId == opt.id
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = Color.White.copy(alpha = 0.06f),
                                            border = BorderStroke(
                                                0.9.dp,
                                                if (isDl) GalxColors.NebulaCyan else Color.White.copy(alpha = 0.13f)
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(12.dp))
                                                .clickable(enabled = subDownloadingId == null) {
                                                    proScope.launch {
                                                        subDownloadingId = opt.id
                                                        val downloaded = onlineSubFetcher.downloadSubtitle(opt, context.cacheDir)
                                                        subDownloadingId = null
                                                        if (downloaded != null) {
                                                            attachExternalSubtitle(
                                                                subUri = Uri.fromFile(downloaded.file),
                                                                mimeType = downloaded.mimeType,
                                                                lang = downloaded.languageCode,
                                                                label = downloaded.label
                                                            )
                                                            activeDialog = PlayerDialogType.NONE
                                                            triggerFeedback("CC Active: ${downloaded.label}")
                                                        } else {
                                                            triggerFeedback("Subtitle file invalid or unavailable")
                                                        }
                                                    }
                                                }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(
                                                    modifier = Modifier.weight(1f),
                                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                    ) {
                                                        Text(
                                                            text = opt.languageLabel,
                                                            fontFamily = BodyFontFamily,
                                                            fontWeight = FontWeight.SemiBold,
                                                            fontSize = 12.sp,
                                                            color = Color.White,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                        Surface(
                                                            shape = RoundedCornerShape(5.dp),
                                                            color = Color.White.copy(alpha = 0.10f)
                                                        ) {
                                                            Text(
                                                                text = opt.formatLabel,
                                                                fontFamily = PixelFontFamily,
                                                                fontSize = 8.sp,
                                                                color = Color.White.copy(alpha = 0.85f),
                                                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                                            )
                                                        }
                                                        if (opt.matchBadge.isNotBlank()) {
                                                            Surface(
                                                                shape = RoundedCornerShape(5.dp),
                                                                color = GalxColors.NebulaCyan.copy(alpha = 0.16f)
                                                            ) {
                                                                Text(
                                                                    text = opt.matchBadge,
                                                                    fontFamily = PixelFontFamily,
                                                                    fontSize = 8.sp,
                                                                    color = GalxColors.NebulaCyan,
                                                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                                                )
                                                            }
                                                        }
                                                    }
                                                    Text(
                                                        text = opt.sourceLabel,
                                                        fontFamily = BodyFontFamily,
                                                        fontSize = 10.5.sp,
                                                        color = GalxColors.MutedStarText,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                                Spacer(modifier = Modifier.width(8.dp))
                                                if (isDl) {
                                                    CircularProgressIndicator(
                                                        color = GalxColors.NebulaCyan,
                                                        strokeWidth = 2.dp,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                } else {
                                                    Surface(
                                                        shape = RoundedCornerShape(8.dp),
                                                        color = GalxColors.NebulaCyan.copy(alpha = 0.18f),
                                                        border = BorderStroke(0.8.dp, GalxColors.NebulaCyan.copy(alpha = 0.65f))
                                                    ) {
                                                        Text(
                                                            text = "APPLY",
                                                            fontFamily = PixelFontFamily,
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 9.sp,
                                                            color = GalxColors.NebulaCyan,
                                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        // TAB 2: Live Subtitle Size, Vertical Position, Text Color & Background Mode
                        val sizePct = ((liveSettings.subtitleSizeFraction / 0.054f) * 100f).roundToInt()
                        Text(
                            text = "Subtitle Size · $sizePct%",
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.5.sp,
                            color = Color.White
                        )
                        Slider(
                            value = liveSettings.subtitleSizeFraction,
                            onValueChange = { v -> updateProSettings { it.copy(subtitleSizeFraction = v) } },
                            valueRange = 0.036f..0.086f,
                            colors = SliderDefaults.colors(
                                thumbColor = GalxColors.NebulaCyan,
                                activeTrackColor = GalxColors.NebulaCyan
                            )
                        )

                        val posPct = (((liveSettings.subtitleBottomPadding - 0.02f) / 0.36f) * 100f).roundToInt().coerceIn(0, 100)
                        Text(
                            text = "Vertical Position (Bottom → Up) · $posPct%",
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.5.sp,
                            color = Color.White
                        )
                        Slider(
                            value = liveSettings.subtitleBottomPadding,
                            onValueChange = { v -> updateProSettings { it.copy(subtitleBottomPadding = v) } },
                            valueRange = 0.02f..0.38f,
                            colors = SliderDefaults.colors(
                                thumbColor = Color(0xFFFBBF24),
                                activeTrackColor = Color(0xFFFBBF24)
                            )
                        )

                        Text(
                            text = "Text Color",
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.5.sp,
                            color = Color.White
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(
                                Triple(0, "White", Color.White),
                                Triple(1, "Yellow", Color(0xFFFFE066)),
                                Triple(2, "Cyan", Color(0xFFA5F3FC))
                            ).forEach { (idx, name, tint) ->
                                val sel = liveSettings.subtitleColorIndex == idx
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (sel) tint.copy(alpha = 0.20f) else Color.White.copy(alpha = 0.05f),
                                    border = BorderStroke(1.dp, if (sel) tint else Color.White.copy(alpha = 0.14f)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { updateProSettings { it.copy(subtitleColorIndex = idx) } }
                                ) {
                                    Text(
                                        text = name,
                                        fontFamily = BodyFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.5.sp,
                                        color = tint,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(vertical = 8.dp)
                                    )
                                }
                            }
                        }

                        Text(
                            text = "Background Style",
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.5.sp,
                            color = Color.White
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(0 to "None", 1 to "Glass", 2 to "Box").forEach { (idx, name) ->
                                val sel = liveSettings.subtitleBgMode == idx
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (sel) GalxColors.NebulaCyan.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.05f),
                                    border = BorderStroke(1.dp, if (sel) GalxColors.NebulaCyan else Color.White.copy(alpha = 0.14f)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { updateProSettings { it.copy(subtitleBgMode = idx) } }
                                ) {
                                    Text(
                                        text = name,
                                        fontFamily = BodyFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.5.sp,
                                        color = if (sel) GalxColors.NebulaCyan else Color.White,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(vertical = 8.dp)
                                    )
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color.White.copy(alpha = 0.06f),
                            border = BorderStroke(0.9.dp, Color.White.copy(alpha = 0.16f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    updateProSettings {
                                        it.copy(
                                            subtitleSizeFraction = 0.054f,
                                            subtitleBottomPadding = 0.08f,
                                            subtitleColorIndex = 0,
                                            subtitleBgMode = 0
                                        )
                                    }
                                    triggerFeedback("Subtitle style reset")
                                }
                        ) {
                            Text(
                                text = "Reset to Clean Cinema Default",
                                fontFamily = BodyFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                color = GalxColors.MutedStarText,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 9.dp)
                            )
                        }
                    }
                }
            }
        }

        // RIGHT Side Panel: Scene Pins (Bookmark & Jump to Favourite Moments)
        AnimatedVisibility(
            visible = activeDialog == PlayerDialogType.PINS,
            enter = slideInHorizontally(initialOffsetX = { it }) + fadeIn(),
            exit = slideOutHorizontally(targetOffsetX = { it }) + fadeOut(),
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .fillMaxHeight()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(end = 16.dp, top = 14.dp, bottom = 14.dp)
        ) {
            PlayerSidePanel(
                title = "Scene Pins",
                onDismiss = { activeDialog = PlayerDialogType.NONE }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val nowMs = exoPlayer.currentPosition.coerceAtLeast(0L)
                    OutlinedTextField(
                        value = pinNoteDraft,
                        onValueChange = { pinNoteDraft = it },
                        singleLine = true,
                        placeholder = { Text("Scene note (e.g. Epic fight)...", fontSize = 12.sp) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GalxColors.NebulaCyan,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.22f),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = GalxColors.NebulaCyan.copy(alpha = 0.24f),
                        border = BorderStroke(1.dp, GalxColors.NebulaCyan),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                val pos = exoPlayer.currentPosition.coerceAtLeast(0L)
                                scenePins = scenePinStore.addPin(
                                    mediaKey = pinMediaKey,
                                    title = title,
                                    positionMs = pos,
                                    note = pinNoteDraft
                                )
                                pinNoteDraft = ""
                                triggerFeedback("Pinned @ ${formatDurationMs(pos)}")
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PushPin,
                                contentDescription = null,
                                tint = GalxColors.NebulaCyan,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Pin Scene at ${formatDurationMs(nowMs)}",
                                fontFamily = BodyFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp,
                                color = GalxColors.NebulaCyan
                            )
                        }
                    }

                    if (scenePins.isEmpty()) {
                        Text(
                            text = "No pinned scenes yet. Save your favourite moments and jump back anytime.",
                            fontFamily = BodyFontFamily,
                            fontSize = 12.sp,
                            color = GalxColors.MutedStarText
                        )
                    } else {
                        scenePins.forEach { pin ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color.White.copy(alpha = 0.06f),
                                border = BorderStroke(0.9.dp, Color.White.copy(alpha = 0.14f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        seekSafely(exoPlayer, pin.positionMs, null)
                                        activeDialog = PlayerDialogType.NONE
                                        triggerFeedback("Jumped to ${formatDurationMs(pin.positionMs)}")
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 9.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = formatDurationMs(pin.positionMs),
                                            fontFamily = PixelFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.5.sp,
                                            color = Color(0xFFFBBF24)
                                        )
                                        Text(
                                            text = pin.note,
                                            fontFamily = BodyFontFamily,
                                            fontSize = 12.5.sp,
                                            color = Color.White,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(Color(0x26F87171))
                                            .clickable {
                                                scenePins = scenePinStore.removePin(pinMediaKey, pin.id)
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = "Remove pin",
                                            tint = Color(0xFFFCA5A5),
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // RIGHT Side Panel: Video Quality (Aligned with right-side Quality button)
        AnimatedVisibility(
            visible = activeDialog == PlayerDialogType.QUALITY,
            enter = slideInHorizontally(initialOffsetX = { it }) + fadeIn(),
            exit = slideOutHorizontally(targetOffsetX = { it }) + fadeOut(),
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .fillMaxHeight()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(end = 16.dp, top = 14.dp, bottom = 14.dp)
        ) {
            PlayerSidePanel(
                title = "Video Quality",
                onDismiss = { activeDialog = PlayerDialogType.NONE }
            ) {
                if (videoQualities.isNotEmpty()) {
                    val activeTrack = videoQualities.firstOrNull { it.isSelected }
                    DialogChoiceCard(
                        primaryText = "Auto (Recommended)",
                        secondaryText = activeTrack?.let {
                            "Adapts to network · Playing ${it.label}"
                        } ?: "Automatically picks the best resolution",
                        selected = isAutoQuality,
                        onClick = {
                            PlayerTrackManager.selectVideoQuality(exoPlayer, null)
                            isAutoQuality = true
                            videoQualities = PlayerTrackManager.extractVideoQualities(exoPlayer.currentTracks)
                            activeDialog = PlayerDialogType.NONE
                            triggerFeedback("Quality: Auto")
                        }
                    )
                    videoQualities.forEach { qualityOption ->
                        val isManualSelected = !isAutoQuality && qualityOption.isSelected
                        DialogChoiceCard(
                            primaryText = qualityOption.label,
                            secondaryText = qualityOption.detail.ifBlank { "Adaptive video track" },
                            selected = isManualSelected,
                            onClick = {
                                PlayerTrackManager.selectVideoQuality(exoPlayer, qualityOption)
                                isAutoQuality = false
                                videoQualities = PlayerTrackManager.extractVideoQualities(exoPlayer.currentTracks)
                                activeDialog = PlayerDialogType.NONE
                                triggerFeedback("Quality: ${qualityOption.label}")
                            }
                        )
                    }
                } else {
                    allStreams.forEachIndexed { idx, candidate ->
                        val isCurrent = candidate.url == activeStream.url &&
                            candidate.quality == activeStream.quality
                        val cleanLabel = formatCleanPlayerStreamLabel(candidate, idx)
                        DialogChoiceCard(
                            primaryText = cleanLabel,
                            secondaryText = buildString {
                                append(if (candidate.isHls) "Adaptive Stream" else "Direct Video")
                                if (candidate.audioLanguages.isNotEmpty()) {
                                    append(" · ")
                                    append(candidate.audioLanguages.joinToString(" / "))
                                }
                            },
                            selected = isCurrent,
                            onClick = {
                                savedPositionMs = exoPlayer.currentPosition.coerceAtLeast(0L)
                                activeDialog = PlayerDialogType.NONE
                                onSelectStream(candidate)
                            }
                        )
                    }
                }
            }
        }

        // RIGHT Side Panel: Playback Server (Aligned with right-side Server button)
        AnimatedVisibility(
            visible = activeDialog == PlayerDialogType.SERVER,
            enter = slideInHorizontally(initialOffsetX = { it }) + fadeIn(),
            exit = slideOutHorizontally(targetOffsetX = { it }) + fadeOut(),
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .fillMaxHeight()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(end = 16.dp, top = 14.dp, bottom = 14.dp)
        ) {
            PlayerSidePanel(
                title = "Playback Server",
                onDismiss = { activeDialog = PlayerDialogType.NONE }
            ) {
                allStreams.forEachIndexed { idx, candidate ->
                    val isCurrent = candidate.url == activeStream.url &&
                        candidate.quality == activeStream.quality
                    val serverLabel = if (candidate.isHls) {
                        if (idx == 0) "Server 1 (Primary)" else "Server ${idx + 1}"
                    } else {
                        formatCleanPlayerStreamLabel(candidate, idx)
                    }
                    DialogChoiceCard(
                        primaryText = serverLabel,
                        secondaryText = buildString {
                            append(if (candidate.isHls) "Adaptive HLS" else "Direct MP4")
                            if (candidate.audioLanguages.isNotEmpty()) {
                                append(" · ")
                                append(candidate.audioLanguages.joinToString(" / "))
                            }
                        },
                        selected = isCurrent,
                        onClick = {
                            savedPositionMs = exoPlayer.currentPosition.coerceAtLeast(0L)
                            activeDialog = PlayerDialogType.NONE
                            onSelectStream(candidate)
                            triggerFeedback("Switched to Server ${idx + 1}")
                        }
                    )
                }
            }
        }

        // CENTER Floating Liquid Glass Card: Pro Playback Speed Slider (0.25x - 3.00x)
        AnimatedVisibility(
            visible = activeDialog == PlayerDialogType.SPEED,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 24.dp)
        ) {
            PlaybackSpeedGlassCard(
                currentSpeed = playbackSpeed,
                onSpeedChange = { next ->
                    val snapped = ((next * 20f).roundToInt() / 20f).coerceIn(0.25f, 3.0f)
                    playbackSpeed = snapped
                    exoPlayer.setPlaybackSpeed(snapped)
                },
                onDismiss = { activeDialog = PlayerDialogType.NONE }
            )
        }

        // Clean Error Card (Zero overlapping controls behind it)
        val err = playerError
        if (err != null) {
            GlassCard(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 24.dp),
                cornerRadius = 22.dp,
                strong = true,
                accent = Color(0xFFF87171)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ErrorOutline,
                        contentDescription = null,
                        tint = Color(0xFFF87171),
                        modifier = Modifier.size(30.dp)
                    )
                    Text(
                        text = "Stream Playback Failed",
                        fontFamily = BodyFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = GalxColors.StarlightText
                    )
                    Text(
                        text = err,
                        fontFamily = BodyFontFamily,
                        fontSize = 12.sp,
                        color = Color(0xFFFCA5A5),
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LiquidButton(
                            text = "RETRY",
                            icon = Icons.Rounded.Refresh,
                            primary = true,
                            onClick = { retryTick++ }
                        )
                        if (hasBackupProviders) {
                            LiquidButton(
                                text = "OTHER SOURCE",
                                icon = Icons.Rounded.Dns,
                                primary = false,
                                accent = Color(0xFFFBBF24),
                                onClick = onTryOtherProvider
                            )
                        }
                        if (allStreams.size > 1) {
                            LiquidButton(
                                text = "QUALITY",
                                icon = Icons.Rounded.HighQuality,
                                primary = false,
                                accent = GalxColors.NebulaCyan,
                                onClick = { activeDialog = PlayerDialogType.QUALITY }
                            )
                        }
                        LiquidButton(
                            text = "EXTERNAL",
                            icon = Icons.AutoMirrored.Rounded.OpenInNew,
                            primary = false,
                            accent = GalxColors.CosmicViolet,
                            onClick = { onOpenExternal(activeStream) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PlayerHudPill(
    icon: ImageVector,
    label: String,
    accent: Color = GalxColors.NebulaCyan,
    onClick: () -> Unit
) {
    GlassCard(
        cornerRadius = 14.dp,
        strong = true,
        accent = accent,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = accent,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = label,
                fontFamily = PixelFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 10.sp,
                color = GalxColors.StarlightText,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun VerticalGestureIndicator(
    icon: ImageVector,
    label: String,
    progress: Float,
    accent: Color,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier.width(56.dp),
        cornerRadius = 20.dp,
        strong = true,
        accent = accent
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(20.dp)
            )
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .height(110.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.18f)),
                contentAlignment = Alignment.BottomCenter
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(progress.coerceIn(0f, 1f))
                        .clip(CircleShape)
                        .background(accent)
                )
            }
            Text(
                text = label,
                fontFamily = PixelFontFamily,
                fontSize = 10.sp,
                color = GalxColors.StarlightText
            )
        }
    }
}

@Composable
private fun LiquidSeekBar(
    positionMs: Long,
    bufferedMs: Long,
    durationMs: Long,
    onScrubStart: () -> Unit,
    onScrub: (Long) -> Unit,
    onScrubEnd: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var widthPx by remember { mutableIntStateOf(1) }
    val latestDuration by rememberUpdatedState(durationMs)
    val latestOnStart by rememberUpdatedState(onScrubStart)
    val latestOnScrub by rememberUpdatedState(onScrub)
    val latestOnEnd by rememberUpdatedState(onScrubEnd)

    val fraction = if (durationMs > 0L) (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f
    val bufferedFraction = if (durationMs > 0L) (bufferedMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(26.dp)
            .onSizeChanged { widthPx = it.width.coerceAtLeast(1) }
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val dur = latestDuration
                    if (dur <= 0L) return@detectTapGestures
                    val frac = (offset.x / widthPx.toFloat()).coerceIn(0f, 1f)
                    latestOnEnd((frac * dur).toLong())
                }
            }
            .pointerInput(Unit) {
                var currentDragMs = 0L
                detectHorizontalDragGestures(
                    onDragStart = { startOffset ->
                        val dur = latestDuration
                        if (dur <= 0L) return@detectHorizontalDragGestures
                        latestOnStart()
                        val frac = (startOffset.x / widthPx.toFloat()).coerceIn(0f, 1f)
                        currentDragMs = (frac * dur).toLong()
                        latestOnScrub(currentDragMs)
                    },
                    onHorizontalDrag = { change, _ ->
                        val dur = latestDuration
                        if (dur <= 0L) return@detectHorizontalDragGestures
                        change.consume()
                        val frac = (change.position.x / widthPx.toFloat()).coerceIn(0f, 1f)
                        currentDragMs = (frac * dur).toLong()
                        latestOnScrub(currentDragMs)
                    },
                    onDragEnd = {
                        if (latestDuration > 0L) {
                            latestOnEnd(currentDragMs)
                        }
                    },
                    onDragCancel = {
                        if (latestDuration > 0L) {
                            latestOnEnd(currentDragMs)
                        }
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(26.dp)
        ) {
            val trackH = 4.dp.toPx()
            val cy = size.height / 2f
            val corner = CornerRadius(trackH / 2f, trackH / 2f)

            drawRoundRect(
                color = Color.White.copy(alpha = 0.22f),
                topLeft = Offset(0f, cy - trackH / 2f),
                size = Size(size.width, trackH),
                cornerRadius = corner
            )

            if (bufferedFraction > 0f) {
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.42f),
                    topLeft = Offset(0f, cy - trackH / 2f),
                    size = Size(size.width * bufferedFraction, trackH),
                    cornerRadius = corner
                )
            }

            val playedW = (size.width * fraction).coerceAtLeast(0f)
            if (playedW > 0f) {
                drawRoundRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(GalxColors.CosmicViolet, GalxColors.NebulaCyan)
                    ),
                    topLeft = Offset(0f, cy - trackH / 2f),
                    size = Size(playedW, trackH),
                    cornerRadius = corner
                )
            }

            val thumbX = playedW.coerceIn(7.dp.toPx(), (size.width - 7.dp.toPx()).coerceAtLeast(7.dp.toPx()))
            drawCircle(
                color = GalxColors.NebulaCyan.copy(alpha = 0.34f),
                radius = 11.dp.toPx(),
                center = Offset(thumbX, cy)
            )
            drawCircle(
                color = Color.White,
                radius = 6.dp.toPx(),
                center = Offset(thumbX, cy)
            )
        }
    }
}

@Composable
private fun formatSpeedLabel(speed: Float): String {
    val hundredths = (speed * 100f).roundToInt()
    return when {
        hundredths % 100 == 0 -> "${hundredths / 100}.0x"
        hundredths % 10 == 0 -> String.format(java.util.Locale.US, "%.1fx", hundredths / 100f)
        else -> String.format(java.util.Locale.US, "%.2fx", hundredths / 100f)
    }
}

@Composable
private fun PlayerSidePanel(
    title: String,
    onDismiss: () -> Unit,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color(0xF00B1020),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
        modifier = Modifier
            .widthIn(min = 250.dp, max = 300.dp)
            .fillMaxHeight()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {}
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    fontFamily = BodyFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = GalxColors.StarlightText
                )
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.08f))
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close",
                        tint = GalxColors.MutedStarText,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                content()
            }
        }
    }
}

@Composable
private fun PlaybackSpeedGlassCard(
    currentSpeed: Float,
    onSpeedChange: (Float) -> Unit,
    onDismiss: () -> Unit
) {
    val presets = remember { listOf(0.75f, 1.0f, 1.25f, 1.5f, 2.0f) }
    val minSpeed = 0.25f
    val maxSpeed = 3.0f
    var trackWidthPx by remember { mutableIntStateOf(1) }
    val latestOnSpeedChange by rememberUpdatedState(onSpeedChange)

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color(0xF00B1324),
        border = BorderStroke(
            1.dp,
            Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.24f),
                    GalxColors.NebulaCyan.copy(alpha = 0.24f),
                    Color.White.copy(alpha = 0.08f)
                )
            )
        ),
        modifier = Modifier
            .widthIn(min = 320.dp, max = 440.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {}
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF132238).copy(alpha = 0.55f),
                            Color(0xFF0A101E).copy(alpha = 0.92f)
                        )
                    )
                )
                .padding(horizontal = 22.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Playback Speed",
                    fontFamily = BodyFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    color = GalxColors.StarlightText
                )
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close",
                        tint = GalxColors.StarlightText,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Live speed readout in electric cyan
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = formatSpeedLabel(currentSpeed),
                    fontFamily = BodyFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 28.sp,
                    color = GalxColors.NebulaCyan
                )
            }

            // [-]  ========|--------  [+] Smooth Liquid Slider
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color(0xFF131D30),
                    border = BorderStroke(1.dp, GalxColors.NebulaCyan.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .clickable { onSpeedChange((currentSpeed - 0.05f).coerceAtLeast(minSpeed)) }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "−",
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 20.sp,
                            color = GalxColors.StarlightText
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp)
                        .onSizeChanged { trackWidthPx = it.width.coerceAtLeast(1) }
                        .pointerInput(Unit) {
                            detectTapGestures { offset ->
                                val ratio = (offset.x / trackWidthPx.toFloat()).coerceIn(0f, 1f)
                                val raw = minSpeed + ratio * (maxSpeed - minSpeed)
                                latestOnSpeedChange(raw)
                            }
                        }
                        .pointerInput(Unit) {
                            detectHorizontalDragGestures { change, _ ->
                                change.consume()
                                val ratio = (change.position.x / trackWidthPx.toFloat()).coerceIn(0f, 1f)
                                val raw = minSpeed + ratio * (maxSpeed - minSpeed)
                                latestOnSpeedChange(raw)
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    val fraction = ((currentSpeed - minSpeed) / (maxSpeed - minSpeed)).coerceIn(0f, 1f)
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cy = size.height * 0.5f
                        val barH = 12.dp.toPx()
                        val cornerR = barH * 0.5f
                        val thumbX = (size.width * fraction).coerceIn(4.dp.toPx(), size.width - 4.dp.toPx())

                        // Background inactive track
                        drawRoundRect(
                            color = Color(0xFF475569).copy(alpha = 0.65f),
                            topLeft = Offset(0f, cy - barH * 0.5f),
                            size = Size(size.width, barH),
                            cornerRadius = CornerRadius(cornerR, cornerR)
                        )

                        // Active cyan fill track
                        val activeW = (thumbX - 4.dp.toPx()).coerceAtLeast(0f)
                        if (activeW > 0f) {
                            drawRoundRect(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(Color(0xFF06B6D4), Color(0xFF22D3EE))
                                ),
                                topLeft = Offset(0f, cy - barH * 0.5f),
                                size = Size(activeW, barH),
                                cornerRadius = CornerRadius(cornerR, cornerR)
                            )
                        }

                        // Subtle end indicator dot
                        drawCircle(
                            color = GalxColors.NebulaCyan.copy(alpha = 0.85f),
                            radius = 2.2.dp.toPx(),
                            center = Offset(size.width - 7.dp.toPx(), cy)
                        )

                        // Signature glowing vertical pill handle
                        val handleW = 4.5.dp.toPx()
                        val handleH = 30.dp.toPx()
                        drawRoundRect(
                            color = GalxColors.NebulaCyan.copy(alpha = 0.32f),
                            topLeft = Offset(thumbX - handleW * 1.1f, cy - handleH * 0.54f),
                            size = Size(handleW * 2.2f, handleH * 1.08f),
                            cornerRadius = CornerRadius(handleW, handleW)
                        )
                        drawRoundRect(
                            color = Color(0xFF67E8F9),
                            topLeft = Offset(thumbX - handleW * 0.5f, cy - handleH * 0.5f),
                            size = Size(handleW, handleH),
                            cornerRadius = CornerRadius(handleW * 0.5f, handleW * 0.5f)
                        )
                    }
                }

                Surface(
                    shape = CircleShape,
                    color = Color(0xFF131D30),
                    border = BorderStroke(1.dp, GalxColors.NebulaCyan.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .clickable { onSpeedChange((currentSpeed + 0.05f).coerceAtMost(maxSpeed)) }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "+",
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 20.sp,
                            color = GalxColors.StarlightText
                        )
                    }
                }
            }

            // Quick preset pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                presets.forEach { preset ->
                    val isSelected = abs(currentSpeed - preset) < 0.015f
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (isSelected) Color(0xFF0EA5E9).copy(alpha = 0.88f) else Color(0xFF131C2E),
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (isSelected) Color(0xFF67E8F9) else Color.White.copy(alpha = 0.16f)
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .clickable { onSpeedChange(preset) }
                    ) {
                        Text(
                            text = formatSpeedLabel(preset),
                            fontFamily = BodyFontFamily,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 12.sp,
                            color = if (isSelected) Color.White else GalxColors.StarlightText,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DialogChoiceCard(
    primaryText: String,
    secondaryText: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 14.dp,
        strong = selected,
        accent = if (selected) GalxColors.SuccessMint else GalxColors.NebulaCyan,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = primaryText,
                    fontFamily = BodyFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = GalxColors.StarlightText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (secondaryText.isNotBlank()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = secondaryText,
                        fontFamily = BodyFontFamily,
                        fontSize = 11.sp,
                        color = GalxColors.MutedStarText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = "Selected",
                    tint = GalxColors.SuccessMint,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}


@Composable
private fun MinimalTopIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = Color.White,
            modifier = Modifier.size(21.dp)
        )
    }
}

@Composable
private fun MinimalBottomAction(
    icon: ImageVector,
    label: String,
    accent: Color = Color.White,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = accent,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = label,
            fontFamily = BodyFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            color = accent.copy(alpha = 0.94f),
            maxLines = 1
        )
    }
}

private fun formatCleanPlayerStreamLabel(stream: StreamSource, index: Int): String {
    val q = stream.quality.trim()
    val low = q.lowercase()
    return when {
        low.contains("backup mirror") || low.contains("server ") ->
            if (index == 0) "Server 1 (Primary)" else "Server ${index + 1}"
        low.contains("auto (1080p/720p") -> "Auto (HD)"
        q.isBlank() -> "Server ${index + 1}"
        else -> q
    }
}
