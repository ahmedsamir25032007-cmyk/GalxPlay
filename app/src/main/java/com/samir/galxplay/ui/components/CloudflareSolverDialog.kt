package com.samir.galxplay.ui.components

import android.annotation.SuppressLint
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.google.gson.Gson
import com.samir.galxplay.engine.CloudflareChallengeRequest
import com.samir.galxplay.engine.CloudflareSolveResult
import com.samir.galxplay.engine.CloudflareWafManager
import com.samir.galxplay.ui.theme.BodyFontFamily
import com.samir.galxplay.ui.theme.GalxColors
import kotlinx.coroutines.delay

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun CloudflareSolverDialog(
    request: CloudflareChallengeRequest,
    onSolved: (CloudflareSolveResult) -> Unit,
    onCancel: () -> Unit
) {
    val gson = remember { Gson() }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var statusText by remember { mutableStateOf("Loading security check...") }
    var alreadySolved by remember { mutableStateOf(false) }

    fun finishWithWebView(wv: WebView, force: Boolean) {
        if (alreadySolved) return
        val currentUrl = wv.url ?: request.url
        val cookies = runCatching {
            CookieManager.getInstance().getCookie(currentUrl)
                ?: CookieManager.getInstance().getCookie(request.url)
                ?: ""
        }.getOrDefault("")
        val ua = runCatching { wv.settings.userAgentString.orEmpty() }.getOrDefault("")
        val hasClearance = cookies.contains("cf_clearance=", ignoreCase = true)

        if (!force && !hasClearance) return

        wv.evaluateJavascript("(function(){return document.documentElement ? document.documentElement.outerHTML : '';})()") { raw ->
            if (alreadySolved) return@evaluateJavascript
            val decodedHtml = runCatching {
                gson.fromJson(raw, String::class.java).orEmpty()
            }.getOrDefault("")
            val stillChallenge = CloudflareWafManager.isChallenge(403, emptyMap(), decodedHtml)
            if (force || (hasClearance && !stillChallenge && decodedHtml.length > 200)) {
                alreadySolved = true
                runCatching { CookieManager.getInstance().flush() }
                onSolved(
                    CloudflareSolveResult(
                        url = currentUrl,
                        cookies = cookies,
                        userAgent = ua,
                        html = if (stillChallenge) "" else decodedHtml
                    )
                )
            }
        }
    }

    LaunchedEffect(request.url) {
        while (!alreadySolved) {
            delay(1300L)
            val wv = webViewRef ?: continue
            val currentUrl = wv.url ?: request.url
            val cookies = runCatching { CookieManager.getInstance().getCookie(currentUrl).orEmpty() }.getOrDefault("")
            if (cookies.contains("cf_clearance=", ignoreCase = true)) {
                statusText = "Verification detected, completing..."
                finishWithWebView(wv, force = false)
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            runCatching {
                webViewRef?.stopLoading()
                webViewRef?.destroy()
                webViewRef = null
            }
        }
    }

    Dialog(
        onDismissRequest = onCancel,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = false
        )
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = Color(0xFF0B1020),
            border = BorderStroke(1.dp, GalxColors.NebulaCyan.copy(alpha = 0.35f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 22.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF10172B))
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(GalxColors.NebulaCyan.copy(alpha = 0.14f))
                            .border(1.dp, GalxColors.NebulaCyan.copy(alpha = 0.4f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = GalxColors.NebulaCyan,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Cloudflare Verification",
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.5.sp,
                            color = GalxColors.StarlightText
                        )
                        Text(
                            text = request.host,
                            fontFamily = BodyFontFamily,
                            fontSize = 11.5.sp,
                            color = GalxColors.NebulaCyan,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.08f))
                            .clickable { onCancel() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Cancel",
                            tint = GalxColors.MutedStarText,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }

                // Helper banner
                Text(
                    text = "Complete the check below. This window closes automatically once verified.",
                    fontFamily = BodyFontFamily,
                    fontSize = 11.5.sp,
                    color = GalxColors.MutedStarText,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF0D1426))
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                )

                // WebView container
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(430.dp)
                        .background(Color(0xFF0A0E1A))
                ) {
                    AndroidView(
                        modifier = Modifier.fillMaxSize(),
                        factory = { ctx ->
                            WebView(ctx).apply {
                                val cm = CookieManager.getInstance()
                                cm.setAcceptCookie(true)
                                cm.setAcceptThirdPartyCookies(this, true)
                                settings.javaScriptEnabled = true
                                settings.domStorageEnabled = true
                                settings.databaseEnabled = true
                                settings.useWideViewPort = true
                                settings.loadWithOverviewMode = true
                                settings.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                                webChromeClient = WebChromeClient()
                                webViewClient = object : WebViewClient() {
                                    override fun shouldOverrideUrlLoading(
                                        view: WebView?,
                                        req: WebResourceRequest?
                                    ): Boolean = false

                                    override fun onPageFinished(view: WebView?, url: String?) {
                                        super.onPageFinished(view, url)
                                        statusText = "Waiting for verification..."
                                        if (view != null) {
                                            finishWithWebView(view, force = false)
                                        }
                                    }
                                }
                                webViewRef = this
                                val extraHeaders = request.headers
                                    .filterKeys { !it.equals("User-Agent", ignoreCase = true) && !it.equals("Cookie", ignoreCase = true) }
                                if (extraHeaders.isNotEmpty()) {
                                    loadUrl(request.url, extraHeaders)
                                } else {
                                    loadUrl(request.url)
                                }
                            }
                        }
                    )
                }

                // Footer bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF10172B))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        CircularProgressIndicator(
                            color = GalxColors.NebulaCyan,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = statusText,
                            fontFamily = BodyFontFamily,
                            fontSize = 11.5.sp,
                            color = GalxColors.MutedStarText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = GalxColors.SuccessMint.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, GalxColors.SuccessMint.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                webViewRef?.let { finishWithWebView(it, force = true) }
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = GalxColors.SuccessMint,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "Done",
                                fontFamily = BodyFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = GalxColors.SuccessMint
                            )
                        }
                    }
                }
            }
        }
    }
}
