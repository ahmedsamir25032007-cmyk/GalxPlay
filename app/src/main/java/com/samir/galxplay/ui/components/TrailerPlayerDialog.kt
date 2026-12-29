package com.samir.galxplay.ui.components

import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.samir.galxplay.engine.TrailerResolver
import com.samir.galxplay.engine.TrailerVideo
import com.samir.galxplay.ui.theme.BodyFontFamily
import com.samir.galxplay.ui.theme.GalxColors
import com.samir.galxplay.ui.theme.PixelFontFamily
import java.net.URLEncoder

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun TrailerPlayerDialog(
    title: String,
    year: String = "",
    isSeries: Boolean = false,
    imdbId: String = "",
    preloadedTrailerIds: List<String> = emptyList(),
    onDismiss: () -> Unit,
    onNotify: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val resolver = remember { TrailerResolver() }

    var trailers by remember(title, imdbId) { mutableStateOf<List<TrailerVideo>>(emptyList()) }
    var isLoading by remember(title, imdbId) { mutableStateOf(true) }
    var selectedIndex by remember(title, imdbId) { mutableIntStateOf(0) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    LaunchedEffect(title, year, isSeries, imdbId, preloadedTrailerIds) {
        isLoading = true
        val resolved = resolver.resolveTrailers(
            title = title,
            year = year,
            isSeries = isSeries,
            imdbId = imdbId,
            preloadedIds = preloadedTrailerIds
        )
        trailers = resolved
        selectedIndex = 0
        isLoading = false
    }

    DisposableEffect(Unit) {
        onDispose {
            runCatching {
                webViewRef?.apply {
                    stopLoading()
                    loadUrl("about:blank")
                    clearHistory()
                    removeAllViews()
                    destroy()
                }
                webViewRef = null
            }
        }
    }

    val activeTrailer = trailers.getOrNull(selectedIndex)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnClickOutside = true
        )
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = Color(0xFF0A0D16),
            border = BorderStroke(1.dp, GalxColors.NebulaCyan.copy(alpha = 0.32f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Top Header Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 12.dp, top = 14.dp),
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
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Color(0xFFEF4444).copy(alpha = 0.22f),
                                border = BorderStroke(0.8.dp, Color(0xFFEF4444).copy(alpha = 0.7f))
                            ) {
                                Text(
                                    text = "TRAILER",
                                    fontFamily = PixelFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.sp,
                                    color = Color(0xFFFCA5A5),
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            if (activeTrailer != null) {
                                Text(
                                    text = "via ${activeTrailer.source}",
                                    fontFamily = BodyFontFamily,
                                    fontSize = 11.sp,
                                    color = GalxColors.MutedStarText
                                )
                            }
                        }
                        Text(
                            text = title,
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.5.sp,
                            color = GalxColors.StarlightText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.08f),
                        border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.16f)),
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onDismiss)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close trailer",
                                tint = GalxColors.StarlightText,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // 16:9 Cinema Stage
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.Black),
                    contentAlignment = Alignment.Center
                ) {
                    when {
                        isLoading -> {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CircularProgressIndicator(
                                    color = GalxColors.NebulaCyan,
                                    strokeWidth = 2.5.dp,
                                    modifier = Modifier.size(28.dp)
                                )
                                Text(
                                    text = "Finding official trailer...",
                                    fontFamily = BodyFontFamily,
                                    fontSize = 12.5.sp,
                                    color = GalxColors.MutedStarText
                                )
                            }
                        }

                        activeTrailer != null -> {
                            val embedUrl = "https://www.youtube-nocookie.com/embed/${activeTrailer.videoId}" +
                                "?autoplay=1&playsinline=1&rel=0&modestbranding=1&fs=1"
                            AndroidView(
                                factory = { ctx ->
                                    WebView(ctx).apply {
                                        layoutParams = ViewGroup.LayoutParams(
                                            ViewGroup.LayoutParams.MATCH_PARENT,
                                            ViewGroup.LayoutParams.MATCH_PARENT
                                        )
                                        setBackgroundColor(AndroidColor.BLACK)
                                        settings.apply {
                                            javaScriptEnabled = true
                                            domStorageEnabled = true
                                            mediaPlaybackRequiresUserGesture = false
                                            loadWithOverviewMode = true
                                            useWideViewPort = true
                                            mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                                        }
                                        webChromeClient = WebChromeClient()
                                        webViewClient = object : WebViewClient() {
                                            override fun shouldOverrideUrlLoading(
                                                view: WebView?,
                                                request: WebResourceRequest?
                                            ): Boolean {
                                                val u = request?.url?.toString().orEmpty()
                                                if (u.contains("youtube.com/watch") || u.contains("youtu.be/")) {
                                                    openYouTubeVideo(context, activeTrailer.videoId, onNotify)
                                                    return true
                                                }
                                                return false
                                            }
                                        }
                                        tag = activeTrailer.videoId
                                        loadUrl(embedUrl, mapOf("Referer" to "https://www.youtube-nocookie.com/"))
                                        webViewRef = this
                                    }
                                },
                                update = { wv ->
                                    if (wv.tag != activeTrailer.videoId) {
                                        wv.tag = activeTrailer.videoId
                                        wv.loadUrl(embedUrl, mapOf("Referer" to "https://www.youtube-nocookie.com/"))
                                    }
                                },
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        else -> {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "No embedded trailer found for this title.",
                                    fontFamily = BodyFontFamily,
                                    fontSize = 13.sp,
                                    color = GalxColors.MutedStarText
                                )
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color(0xFFEF4444).copy(alpha = 0.22f),
                                    border = BorderStroke(1.dp, Color(0xFFEF4444)),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { openYouTubeSearch(context, title, year, onNotify) }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.PlayArrow,
                                            contentDescription = null,
                                            tint = Color(0xFFFCA5A5),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "Search Trailer on YouTube",
                                            fontFamily = BodyFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 12.5.sp,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Multi-Trailer Selector Chips (when 2+ trailers exist)
                if (trailers.size > 1) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        trailers.forEachIndexed { idx, tr ->
                            val selected = idx == selectedIndex
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) GalxColors.NebulaCyan.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.06f),
                                border = BorderStroke(
                                    0.9.dp,
                                    if (selected) GalxColors.NebulaCyan else Color.White.copy(alpha = 0.14f)
                                ),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { selectedIndex = idx }
                            ) {
                                Text(
                                    text = tr.label,
                                    fontFamily = BodyFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.5.sp,
                                    color = if (selected) GalxColors.NebulaCyan else GalxColors.StarlightText,
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                // Bottom Controls (Open in YouTube App / Fullscreen fallback)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xFFDC2626), Color(0xFF991B1B))
                                )
                            )
                            .clickable {
                                if (activeTrailer != null) {
                                    openYouTubeVideo(context, activeTrailer.videoId, onNotify)
                                } else {
                                    openYouTubeSearch(context, title, year, onNotify)
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Open in YouTube",
                                fontFamily = BodyFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.5.sp,
                                color = Color.White
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White.copy(alpha = 0.07f),
                        border = BorderStroke(0.9.dp, Color.White.copy(alpha = 0.16f)),
                        modifier = Modifier
                            .height(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onDismiss)
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Close",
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
    }
}

private fun openYouTubeVideo(context: Context, videoId: String, onNotify: (String) -> Unit) {
    val appIntent = Intent(Intent.ACTION_VIEW, Uri.parse("vnd.youtube:$videoId")).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/watch?v=$videoId")).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    try {
        context.startActivity(appIntent)
    } catch (_: ActivityNotFoundException) {
        runCatching { context.startActivity(webIntent) }
            .onFailure { onNotify("No browser or YouTube app found") }
    } catch (_: Exception) {
        runCatching { context.startActivity(webIntent) }
            .onFailure { onNotify("Could not open YouTube") }
    }
}

private fun openYouTubeSearch(context: Context, title: String, year: String, onNotify: (String) -> Unit) {
    val q = URLEncoder.encode("$title $year official trailer".trim(), "UTF-8")
    val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/results?search_query=$q")).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(webIntent) }
        .onFailure { onNotify("Could not open YouTube search") }
}
