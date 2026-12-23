package com.samir.galxplay.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.samir.galxplay.BuildConfig
import com.samir.galxplay.data.GalxAnalyticsManager
import com.samir.galxplay.data.RemoteAnnouncement
import com.samir.galxplay.data.UpdateCheckResult
import com.samir.galxplay.ui.components.GlassCard
import com.samir.galxplay.ui.theme.BodyFontFamily
import com.samir.galxplay.ui.theme.GalxColors
import com.samir.galxplay.ui.theme.PixelFontFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun AutoUpdateAvailableDialog(
    update: UpdateCheckResult.UpdateAvailable,
    onDownload: () -> Unit,
    onLater: () -> Unit
) {
    Dialog(
        onDismissRequest = onLater,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = Color(0xFF0D111C),
            border = BorderStroke(1.dp, GalxColors.NebulaCyan.copy(alpha = 0.45f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                GalxColors.NebulaCyan.copy(alpha = 0.14f),
                                Color(0xFF0D111C),
                                Color(0xFF090C14)
                            )
                        )
                    )
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(GalxColors.NebulaCyan.copy(alpha = 0.18f))
                            .border(1.dp, GalxColors.NebulaCyan.copy(alpha = 0.48f), RoundedCornerShape(13.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NewReleases,
                            contentDescription = null,
                            tint = GalxColors.NebulaCyan,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "NEW UPDATE AVAILABLE",
                            fontFamily = PixelFontFamily,
                            fontSize = 9.5.sp,
                            color = GalxColors.NebulaCyan
                        )
                        Text(
                            text = "GalxPlay ${update.latestVersion}",
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp,
                            color = GalxColors.StarlightText
                        )
                    }
                    IconButton(onClick = onLater, modifier = Modifier.size(32.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Later",
                            tint = GalxColors.MutedStarText,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color.White.copy(alpha = 0.06f),
                        border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.12f))
                    ) {
                        Text(
                            text = "Current: v${BuildConfig.VERSION_NAME}",
                            fontFamily = PixelFontFamily,
                            fontSize = 9.5.sp,
                            color = GalxColors.MutedStarText,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFF34D399).copy(alpha = 0.14f),
                        border = BorderStroke(0.8.dp, Color(0xFF34D399).copy(alpha = 0.35f))
                    ) {
                        Text(
                            text = "Latest: ${update.latestVersion}",
                            fontFamily = PixelFontFamily,
                            fontSize = 9.5.sp,
                            color = Color(0xFF34D399),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                val cleanNotes = remember(update.releaseNotes) {
                    update.releaseNotes
                        .replace(Regex("(?m)^#{1,4}\\s*"), "")
                        .replace("**", "")
                        .replace("`", "")
                        .trim()
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 200.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.04f))
                        .border(0.8.dp, Color.White.copy(alpha = 0.10f), RoundedCornerShape(14.dp))
                        .verticalScroll(rememberScrollState())
                        .padding(12.dp)
                ) {
                    Text(
                        text = cleanNotes.ifBlank { "New features, bug fixes & playback improvements are ready." },
                        fontFamily = BodyFontFamily,
                        fontSize = 12.5.sp,
                        lineHeight = 18.sp,
                        color = GalxColors.MutedStarText
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onLater,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                        modifier = Modifier.weight(0.9f)
                    ) {
                        Text(
                            text = "Later",
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = GalxColors.MutedStarText
                        )
                    }
                    Button(
                        onClick = onDownload,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GalxColors.NebulaCyan,
                            contentColor = Color(0xFF041019)
                        ),
                        modifier = Modifier.weight(1.3f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Download,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Download Update",
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RemoteNoticeBannerCard(
    notice: RemoteAnnouncement,
    onAction: () -> Unit,
    onDismiss: () -> Unit
) {
    val isAlert = notice.tone.equals("alert", ignoreCase = true) || notice.tone.equals("warn", ignoreCase = true)
    val accent = if (isAlert) Color(0xFFF87171) else GalxColors.NebulaCyan
    val icon = if (isAlert) Icons.Rounded.WarningAmber else Icons.Rounded.NotificationsActive

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color(0xFF0D1220),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            accent.copy(alpha = 0.15f),
                            GalxColors.CosmicViolet.copy(alpha = 0.06f)
                        )
                    )
                )
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(accent.copy(alpha = 0.18f))
                        .border(1.dp, accent.copy(alpha = 0.42f), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(17.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = notice.title.ifBlank { "GalxPlay Notice" },
                        fontFamily = BodyFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        color = GalxColors.StarlightText
                    )
                    Text(
                        text = notice.message,
                        fontFamily = BodyFontFamily,
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        color = GalxColors.MutedStarText
                    )
                }
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.07f))
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Dismiss notice",
                        tint = GalxColors.MutedStarText,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            if (notice.ctaLabel.isNotBlank() && notice.ctaAction.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(11.dp),
                    color = accent.copy(alpha = 0.18f),
                    border = BorderStroke(0.8.dp, accent.copy(alpha = 0.48f)),
                    modifier = Modifier
                        .clip(RoundedCornerShape(11.dp))
                        .clickable(onClick = onAction)
                ) {
                    Text(
                        text = notice.ctaLabel,
                        fontFamily = BodyFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = accent,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun OwnerBroadcastAndCrashCard(
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var noticeTitle by remember { mutableStateOf("") }
    var noticeMessage by remember { mutableStateOf("") }
    var noticeTone by remember { mutableStateOf("info") }
    var noticeAction by remember { mutableStateOf("none") }
    var liveNoticeEnabled by remember { mutableStateOf(false) }
    var isLoadingCurrent by remember { mutableStateOf(true) }
    var isSavingNotice by remember { mutableStateOf(false) }
    var armedTestCrash by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val current = GalxAnalyticsManager.fetchRemoteAnnouncement(context, includeDisabled = true)
        if (current != null) {
            liveNoticeEnabled = current.enabled
            noticeTitle = current.title
            noticeMessage = current.message
            noticeTone = if (current.tone.equals("alert", ignoreCase = true)) "alert" else "info"
            noticeAction = when (current.ctaAction) {
                "providers" -> "providers"
                "updates" -> "updates"
                else -> "none"
            }
        }
        isLoadingCurrent = false
    }

    LaunchedEffect(armedTestCrash) {
        if (armedTestCrash) {
            delay(5_000L)
            armedTestCrash = false
        }
    }

    GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Campaign,
                        contentDescription = null,
                        tint = Color(0xFFF59E0B),
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Remote Notice Banner",
                        fontFamily = BodyFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        color = GalxColors.StarlightText
                    )
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (liveNoticeEnabled) Color(0xFF34D399).copy(alpha = 0.16f) else Color.White.copy(alpha = 0.06f)
                ) {
                    Text(
                        text = if (isLoadingCurrent) "..." else if (liveNoticeEnabled) "LIVE" else "OFF",
                        fontFamily = PixelFontFamily,
                        fontSize = 9.5.sp,
                        color = if (liveNoticeEnabled) Color(0xFF34D399) else GalxColors.MutedStarText,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Text(
                text = "Show an instant announcement on every user's Home screen without releasing a new APK.",
                fontFamily = BodyFontFamily,
                fontSize = 12.sp,
                color = GalxColors.MutedStarText
            )

            OutlinedTextField(
                value = noticeTitle,
                onValueChange = { noticeTitle = it },
                label = { Text("Notice title (e.g. New Provider Update)", fontSize = 12.sp) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GalxColors.NebulaCyan,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.18f),
                    focusedTextColor = GalxColors.StarlightText,
                    unfocusedTextColor = GalxColors.StarlightText
                ),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = noticeMessage,
                onValueChange = { noticeMessage = it },
                label = { Text("Message to all users", fontSize = 12.sp) },
                minLines = 2,
                maxLines = 4,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = GalxColors.NebulaCyan,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.18f),
                    focusedTextColor = GalxColors.StarlightText,
                    unfocusedTextColor = GalxColors.StarlightText
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("info" to "Info Style", "alert" to "Red Alert").forEach { (key, label) ->
                    val selected = noticeTone == key
                    val chipColor = if (key == "alert") Color(0xFFF87171) else GalxColors.NebulaCyan
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) chipColor.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.04f),
                        border = BorderStroke(1.dp, if (selected) chipColor else Color.White.copy(alpha = 0.12f)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { noticeTone = key }
                    ) {
                        Text(
                            text = label,
                            fontFamily = BodyFontFamily,
                            fontSize = 11.5.sp,
                            color = if (selected) chipColor else GalxColors.MutedStarText,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    "none" to "No Button",
                    "providers" to "Open Providers",
                    "updates" to "Open Updates"
                ).forEach { (key, label) ->
                    val selected = noticeAction == key
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) GalxColors.CosmicViolet.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.04f),
                        border = BorderStroke(1.dp, if (selected) GalxColors.CosmicViolet else Color.White.copy(alpha = 0.12f)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { noticeAction = key }
                    ) {
                        Text(
                            text = label,
                            fontFamily = BodyFontFamily,
                            fontSize = 11.sp,
                            color = if (selected) GalxColors.StarlightText else GalxColors.MutedStarText,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        if (noticeMessage.isBlank()) {
                            onNotify("Enter a notice message first")
                            return@Button
                        }
                        scope.launch {
                            isSavingNotice = true
                            val ctaLabel = when (noticeAction) {
                                "providers" -> "Open Providers Hub"
                                "updates" -> "Check Updates"
                                else -> ""
                            }
                            val payload = RemoteAnnouncement(
                                id = "notice_${System.currentTimeMillis()}",
                                enabled = true,
                                title = noticeTitle.trim().ifBlank { "GalxPlay Notice" },
                                message = noticeMessage.trim(),
                                ctaLabel = ctaLabel,
                                ctaAction = if (noticeAction == "none") "" else noticeAction,
                                tone = noticeTone,
                                updatedAtMs = System.currentTimeMillis()
                            )
                            val res = GalxAnalyticsManager.publishRemoteAnnouncement(context, payload)
                            isSavingNotice = false
                            res.onSuccess {
                                liveNoticeEnabled = true
                                onNotify("Live notice published to all users")
                            }.onFailure { err ->
                                onNotify(err.message ?: "Failed to publish notice")
                            }
                        }
                    },
                    enabled = !isSavingNotice,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GalxColors.NebulaCyan,
                        contentColor = Color(0xFF041019)
                    ),
                    modifier = Modifier.weight(1.2f)
                ) {
                    if (isSavingNotice) {
                        CircularProgressIndicator(modifier = Modifier.size(15.dp), strokeWidth = 2.dp, color = Color(0xFF041019))
                    } else {
                        Icon(imageVector = Icons.Rounded.Send, contentDescription = null, modifier = Modifier.size(15.dp))
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Publish Notice", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                }

                OutlinedButton(
                    onClick = {
                        scope.launch {
                            isSavingNotice = true
                            val payload = RemoteAnnouncement(
                                id = "off_${System.currentTimeMillis()}",
                                enabled = false,
                                title = noticeTitle.trim(),
                                message = noticeMessage.trim(),
                                ctaLabel = "",
                                ctaAction = "",
                                tone = noticeTone,
                                updatedAtMs = System.currentTimeMillis()
                            )
                            val res = GalxAnalyticsManager.publishRemoteAnnouncement(context, payload)
                            isSavingNotice = false
                            res.onSuccess {
                                liveNoticeEnabled = false
                                onNotify("Remote notice turned off")
                            }.onFailure { err ->
                                onNotify(err.message ?: "Failed to turn off notice")
                            }
                        }
                    },
                    enabled = !isSavingNotice && liveNoticeEnabled,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(0.8f)
                ) {
                    Text("Turn Off", color = Color(0xFFF87171), fontSize = 12.sp)
                }
            }

            HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Crashlytics Setup Test",
                        fontFamily = BodyFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.5.sp,
                        color = GalxColors.StarlightText
                    )
                    Text(
                        text = if (armedTestCrash) "Tap again to crash & send test report" else "Tap twice to verify Firebase Crashlytics",
                        fontFamily = BodyFontFamily,
                        fontSize = 11.sp,
                        color = if (armedTestCrash) Color(0xFFF87171) else GalxColors.MutedStarText
                    )
                }
                OutlinedButton(
                    onClick = {
                        if (!armedTestCrash) {
                            armedTestCrash = true
                        } else {
                            throw RuntimeException("GalxPlay Owner Test Crash (Crashlytics Verification)")
                        }
                    },
                    shape = RoundedCornerShape(11.dp),
                    border = BorderStroke(1.dp, Color(0xFFF87171).copy(alpha = if (armedTestCrash) 0.85f else 0.35f))
                ) {
                    Icon(
                        imageVector = Icons.Rounded.BugReport,
                        contentDescription = null,
                        tint = Color(0xFFF87171),
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = if (armedTestCrash) "Confirm Crash" else "Test Crash",
                        color = Color(0xFFF87171),
                        fontSize = 11.5.sp
                    )
                }
            }
        }
    }
}
