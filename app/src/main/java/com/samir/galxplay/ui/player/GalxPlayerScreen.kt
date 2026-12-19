package com.samir.galxplay.ui.player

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
private enum class PlayerDialogType { NONE, QUALITY, SERVER, AUDIO, SUBTITLE, SPEED }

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
    activeStream: StreamSource,
    allStreams: List<StreamSource>,
    episodes: List<Episode> = emptyList(),
    currentEpisode: Episode? = null,
    isSwitchingEpisode: Boolean = false,
    initialPositionMs: Long = 0L,
    offlineCacheKey: String? = null,
    onSelectStream: (StreamSource) -> Unit,
    onSelectEpisode: (Episode) -> Unit = {},
    onSaveProgress: (positionMs: Long, durationMs: Long) -> Unit = { _, _ -> },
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

    var isLandscape by remember { mutableStateOf(true) }
    var resizeModeIndex by remember { mutableIntStateOf(0) }
    var isLocked by remember { mutableStateOf(false) }
    var showControls by remember { mutableStateOf(true) }
    var activeDialog by remember { mutableStateOf(PlayerDialogType.NONE) }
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
        val dataSourceFactory: DataSource.Factory = if (!offlineCacheKey.isNullOrBlank()) {
            GalxDownloadEngine.getInstance(context).buildOfflineFirstDataSourceFactory(upstreamFactory)
        } else {
            upstreamFactory
        }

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
                }
            }

            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }

            override fun onTracksChanged(tracks: Tracks) {
                videoQualities = PlayerTrackManager.extractVideoQualities(tracks)
                isAutoQuality = PlayerTrackManager.isAutoVideoQuality(exoPlayer)
                audioTracks = PlayerTrackManager.extractAudioTracks(tracks)
                subtitleTracks = PlayerTrackManager.extractSubtitleTracks(tracks)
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

    // Dialogs for Quality, Audio/Dubbing, Subtitles & Speed
    when (activeDialog) {
        PlayerDialogType.QUALITY -> {
            PlayerSelectionDialog(
                title = "VIDEO QUALITY",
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

        PlayerDialogType.SERVER -> {
            PlayerSelectionDialog(
                title = "PLAYBACK SERVER",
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

        PlayerDialogType.AUDIO -> {
            PlayerSelectionDialog(
                title = "AUDIO & DUBBING",
                onDismiss = { activeDialog = PlayerDialogType.NONE }
            ) {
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

        PlayerDialogType.SUBTITLE -> {
            PlayerSelectionDialog(
                title = "SUBTITLES (CC)",
                onDismiss = { activeDialog = PlayerDialogType.NONE }
            ) {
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
                if (subtitleTracks.isEmpty()) {
                    Text(
                        text = "No embedded or external subtitle tracks found in this stream.",
                        fontFamily = BodyFontFamily,
                        fontSize = 12.sp,
                        color = GalxColors.MutedStarText,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                } else {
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
                }
            }
        }

        PlayerDialogType.SPEED -> {
            PlayerSelectionDialog(
                title = "PLAYBACK SPEED",
                onDismiss = { activeDialog = PlayerDialogType.NONE }
            ) {
                speedOptions.forEach { speed ->
                    val label = if (speed == 1.0f) "1.0x (Normal)" else "${speed}x"
                    DialogChoiceCard(
                        primaryText = label,
                        secondaryText = "",
                        selected = abs(playbackSpeed - speed) < 0.01f,
                        onClick = {
                            playbackSpeed = speed
                            exoPlayer.setPlaybackSpeed(speed)
                            activeDialog = PlayerDialogType.NONE
                            triggerFeedback("Speed: ${speed}x")
                        }
                    )
                }
            }
        }

        PlayerDialogType.NONE -> Unit
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .onSizeChanged { containerSize = it }
    ) {
        // Pure Media3 video + subtitle surface (no default XML buttons)
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    player = exoPlayer
                    useController = false
                    setShowBuffering(PlayerView.SHOW_BUFFERING_NEVER)
                    resizeMode = currentResize.first
                    subtitleView?.setStyle(
                        CaptionStyleCompat(
                            AndroidColor.WHITE,
                            AndroidColor.argb(150, 5, 7, 15),
                            AndroidColor.TRANSPARENT,
                            CaptionStyleCompat.EDGE_TYPE_DROP_SHADOW,
                            AndroidColor.BLACK,
                            null
                        )
                    )
                    subtitleView?.setFractionalTextSize(0.054f)
                    subtitleView?.setBottomPaddingFraction(0.12f)
                }
            },
            update = { view ->
                if (view.player !== exoPlayer) {
                    view.player = exoPlayer
                }
                view.resizeMode = currentResize.first
                val hudVisible = showControls && !isLocked && !showEpisodeSheet
                view.subtitleView?.setBottomPaddingFraction(if (hudVisible) 0.25f else 0.11f)
            },
            modifier = Modifier.fillMaxSize()
        )

        // Pro MX/VLC Gesture Layer (Tap, Double-Tap Seek, Brightness, Volume, Horizontal Seek)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures(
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
                                    seekSafely(p, p.currentPosition - 10_000L, "« 10s")
                                }
                                ratio > 0.65f -> {
                                    seekSafely(p, p.currentPosition + 10_000L, "10s »")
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
                    subtitleTracks.firstOrNull { it.isSelected }?.label?.take(12) ?: "Subtitles"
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
                                    seekSafely(exoPlayer, exoPlayer.currentPosition - 10_000L, "« 10s")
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
                                    seekSafely(exoPlayer, exoPlayer.currentPosition + 10_000L, "10s »")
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
                                label = "${playbackSpeed}x",
                                onClick = { activeDialog = PlayerDialogType.SPEED }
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
        if (feedback != null && activeGesture == GestureAxis.NONE) {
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
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        LiquidButton(
                            text = "RETRY",
                            icon = Icons.Rounded.Refresh,
                            primary = true,
                            onClick = { retryTick++ }
                        )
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
private fun PlayerSelectionDialog(
    title: String,
    onDismiss: () -> Unit,
    content: @Composable () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF0C1022),
        titleContentColor = GalxColors.StarlightText,
        textContentColor = GalxColors.MutedStarText,
        title = {
            Text(
                text = title,
                fontFamily = PixelFontFamily,
                fontSize = 15.sp,
                color = GalxColors.NebulaCyan
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 240.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                content()
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("CLOSE", fontFamily = PixelFontFamily, color = GalxColors.MutedStarText)
            }
        }
    )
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
