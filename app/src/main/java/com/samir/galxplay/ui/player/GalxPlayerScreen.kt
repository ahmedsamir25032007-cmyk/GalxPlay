package com.samir.galxplay.ui.player

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import android.view.View
import android.view.WindowManager
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.okhttp.OkHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.samir.galxplay.domain.model.StreamSource
import com.samir.galxplay.engine.OkHttpGalxFetcher
import com.samir.galxplay.ui.components.GlassCard
import com.samir.galxplay.ui.components.LiquidButton
import com.samir.galxplay.ui.components.PixelBadge
import com.samir.galxplay.ui.theme.BodyFontFamily
import com.samir.galxplay.ui.theme.GalxColors
import com.samir.galxplay.ui.theme.PixelFontFamily
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@OptIn(UnstableApi::class)
@Composable
fun GalxPlayerScreen(
    title: String,
    activeStream: StreamSource,
    allStreams: List<StreamSource>,
    onSelectStream: (StreamSource) -> Unit,
    onOpenExternal: (StreamSource) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val lifecycleOwner = activity as? LifecycleOwner

    var isLandscape by remember { mutableStateOf(true) }
    var resizeModeIndex by remember { mutableIntStateOf(0) }
    var showTopHud by remember { mutableStateOf(true) }
    var showQualityDialog by remember { mutableStateOf(false) }
    var isBuffering by remember { mutableStateOf(true) }
    var playerError by remember { mutableStateOf<String?>(null) }
    var retryTick by remember { mutableIntStateOf(0) }
    var savedPositionMs by remember { mutableLongStateOf(0L) }

    val resizeModes = remember {
        listOf(
            AspectRatioFrameLayout.RESIZE_MODE_FIT to "FIT",
            AspectRatioFrameLayout.RESIZE_MODE_ZOOM to "ZOOM",
            AspectRatioFrameLayout.RESIZE_MODE_FILL to "FILL"
        )
    }
    val currentResize = resizeModes[resizeModeIndex % resizeModes.size]

    // Manage fullscreen immersive system bars & keep screen awake
    DisposableEffect(activity) {
        val window = activity?.window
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
                val controller = WindowCompat.getInsetsController(window, window.decorView)
                controller.show(WindowInsetsCompat.Type.systemBars())
            }
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

    // Apply requested orientation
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

    val exoPlayer = remember(activeStream.url, activeStream.headers, retryTick) {
        playerError = null
        isBuffering = true

        val userAgent = activeStream.headers.entries
            .firstOrNull { it.key.equals("User-Agent", ignoreCase = true) }
            ?.value
            ?.takeIf { it.isNotBlank() }
            ?: OkHttpGalxFetcher.DEFAULT_USER_AGENT

        val extraHeaders = activeStream.headers.filterKeys {
            !it.equals("User-Agent", ignoreCase = true) && !it.equals("Host", ignoreCase = true)
        }

        val dataSourceFactory = OkHttpDataSource.Factory(okHttpClient)
            .setUserAgent(userAgent)
            .apply {
                if (extraHeaders.isNotEmpty()) {
                    setDefaultRequestProperties(extraHeaders)
                }
            }

        val mediaItemBuilder = ExoMediaItem.Builder().setUri(activeStream.url)
        if (activeStream.isHls || activeStream.url.contains(".m3u8", ignoreCase = true)) {
            mediaItemBuilder.setMimeType(MimeTypes.APPLICATION_M3U8)
        }

        ExoPlayer.Builder(context)
            .setMediaSourceFactory(DefaultMediaSourceFactory(dataSourceFactory))
            .build()
            .apply {
                setMediaItem(mediaItemBuilder.build())
                if (savedPositionMs > 0L) {
                    seekTo(savedPositionMs)
                }
                playWhenReady = true
                prepare()
            }
    }

    // Listen to playback state/errors and release cleanly
    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                isBuffering = playbackState == Player.STATE_BUFFERING
                if (playbackState == Player.STATE_READY) {
                    playerError = null
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                isBuffering = false
                playerError = error.localizedMessage ?: "Playback error (${error.errorCodeName})"
            }
        }
        exoPlayer.addListener(listener)

        val lifecycleObserver = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> {
                    savedPositionMs = exoPlayer.currentPosition.coerceAtLeast(0L)
                    exoPlayer.pause()
                }
                else -> Unit
            }
        }
        lifecycleOwner?.lifecycle?.addObserver(lifecycleObserver)

        onDispose {
            savedPositionMs = exoPlayer.currentPosition.coerceAtLeast(0L)
            lifecycleOwner?.lifecycle?.removeObserver(lifecycleObserver)
            exoPlayer.removeListener(listener)
            exoPlayer.release()
        }
    }

    if (showQualityDialog) {
        AlertDialog(
            onDismissRequest = { showQualityDialog = false },
            containerColor = Color(0xFF0C1022),
            titleContentColor = GalxColors.StarlightText,
            textContentColor = GalxColors.MutedStarText,
            title = {
                Text(
                    text = "SELECT STREAM",
                    fontFamily = PixelFontFamily,
                    fontSize = 15.sp,
                    color = GalxColors.NebulaCyan
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    allStreams.forEach { candidate ->
                        val isCurrent = candidate.url == activeStream.url &&
                            candidate.quality == activeStream.quality
                        GlassCard(
                            modifier = Modifier.fillMaxWidth(),
                            cornerRadius = 14.dp,
                            strong = isCurrent,
                            accent = if (isCurrent) GalxColors.SuccessMint else GalxColors.NebulaCyan,
                            onClick = {
                                savedPositionMs = exoPlayer.currentPosition.coerceAtLeast(0L)
                                showQualityDialog = false
                                onSelectStream(candidate)
                            }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    PixelBadge(text = candidate.quality, accent = GalxColors.NebulaCyan)
                                    PixelBadge(
                                        text = if (candidate.isHls) "HLS" else "MP4",
                                        accent = Color(0xFFC4B5FD)
                                    )
                                    if (candidate.audioLanguages.isNotEmpty()) {
                                        PixelBadge(
                                            text = candidate.audioLanguages.joinToString("/"),
                                            accent = GalxColors.SuccessMint
                                        )
                                    }
                                }
                                if (isCurrent) {
                                    PixelBadge(text = "PLAYING", accent = GalxColors.SuccessMint)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showQualityDialog = false }) {
                    Text("CLOSE", fontFamily = PixelFontFamily, color = GalxColors.MutedStarText)
                }
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    player = exoPlayer
                    useController = true
                    setShowBuffering(PlayerView.SHOW_BUFFERING_NEVER)
                    setShowSubtitleButton(true)
                    setControllerVisibilityListener(
                        PlayerView.ControllerVisibilityListener { visibility ->
                            showTopHud = visibility == View.VISIBLE
                        }
                    )
                    resizeMode = currentResize.first
                }
            },
            update = { view ->
                if (view.player !== exoPlayer) {
                    view.player = exoPlayer
                }
                view.resizeMode = currentResize.first
            },
            modifier = Modifier.fillMaxSize()
        )

        // Top Liquid Glass overlay HUD synced with controller visibility
        AnimatedVisibility(
            visible = showTopHud || playerError != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xCC04060E), Color.Transparent)
                        )
                    )
                    .statusBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    GlassCard(
                        modifier = Modifier.size(38.dp),
                        cornerRadius = 19.dp,
                        strong = true,
                        onClick = onBack
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = GalxColors.StarlightText,
                            modifier = Modifier
                                .align(Alignment.Center)
                                .size(19.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = GalxColors.StarlightText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            PixelBadge(text = activeStream.quality, accent = GalxColors.NebulaCyan)
                            PixelBadge(
                                text = currentResize.second,
                                accent = Color(0xFFC4B5FD)
                            )
                        }
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (allStreams.size > 1) {
                        GlassCard(
                            modifier = Modifier.size(36.dp),
                            cornerRadius = 18.dp,
                            strong = true,
                            onClick = { showQualityDialog = true }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.HighQuality,
                                contentDescription = "Switch quality",
                                tint = GalxColors.NebulaCyan,
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .size(18.dp)
                            )
                        }
                    }

                    GlassCard(
                        modifier = Modifier.size(36.dp),
                        cornerRadius = 18.dp,
                        strong = true,
                        onClick = { resizeModeIndex = (resizeModeIndex + 1) % resizeModes.size }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AspectRatio,
                            contentDescription = "Resize video",
                            tint = GalxColors.StarlightText,
                            modifier = Modifier
                                .align(Alignment.Center)
                                .size(18.dp)
                        )
                    }

                    GlassCard(
                        modifier = Modifier.size(36.dp),
                        cornerRadius = 18.dp,
                        strong = true,
                        onClick = { isLandscape = !isLandscape }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ScreenRotation,
                            contentDescription = "Toggle orientation",
                            tint = GalxColors.StarlightText,
                            modifier = Modifier
                                .align(Alignment.Center)
                                .size(18.dp)
                        )
                    }

                    GlassCard(
                        modifier = Modifier.size(36.dp),
                        cornerRadius = 18.dp,
                        strong = true,
                        onClick = { onOpenExternal(activeStream) }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = "Open external player",
                            tint = GalxColors.NebulaCyan,
                            modifier = Modifier
                                .align(Alignment.Center)
                                .size(18.dp)
                        )
                    }
                }
            }
        }

        if (isBuffering && playerError == null) {
            CircularProgressIndicator(
                color = GalxColors.NebulaCyan,
                strokeWidth = 3.dp,
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(44.dp)
            )
        }

        val err = playerError
        if (err != null) {
            GlassCard(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 24.dp),
                cornerRadius = 20.dp,
                strong = true,
                accent = Color(0xFFF87171)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ErrorOutline,
                        contentDescription = null,
                        tint = Color(0xFFF87171),
                        modifier = Modifier.size(28.dp)
                    )
                    Text(
                        text = "Stream Playback Failed",
                        fontFamily = BodyFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = GalxColors.StarlightText
                    )
                    Text(
                        text = err,
                        fontFamily = BodyFontFamily,
                        fontSize = 12.sp,
                        color = Color(0xFFFCA5A5),
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        LiquidButton(
                            text = "RETRY",
                            icon = Icons.Rounded.Refresh,
                            primary = true,
                            onClick = { retryTick++ }
                        )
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
