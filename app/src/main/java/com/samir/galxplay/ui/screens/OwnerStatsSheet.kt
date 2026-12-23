package com.samir.galxplay.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.samir.galxplay.BuildConfig
import com.samir.galxplay.data.ActiveUserStats
import com.samir.galxplay.data.GalxAnalyticsManager
import com.samir.galxplay.data.GitHubDownloadStats
import com.samir.galxplay.ui.components.GlassCard
import com.samir.galxplay.ui.theme.BodyFontFamily
import com.samir.galxplay.ui.theme.GalxColors
import com.samir.galxplay.ui.theme.PixelFontFamily
import kotlinx.coroutines.launch

@Composable
internal fun OwnerStatsSheetContent(
    onNotify: (String) -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var isLoadingDownloads by remember { mutableStateOf(true) }
    var downloadStats by remember { mutableStateOf<GitHubDownloadStats?>(null) }
    var downloadsError by remember { mutableStateOf<String?>(null) }

    var isSignedIn by remember { mutableStateOf(GalxAnalyticsManager.hasSavedOwnerSession(context)) }
    var ownerEmailDisplay by remember { mutableStateOf(GalxAnalyticsManager.getSavedOwnerEmail(context).orEmpty()) }

    var emailInput by remember { mutableStateOf(ownerEmailDisplay) }
    var passwordInput by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var isSigningIn by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf<String?>(null) }

    var isLoadingUsers by remember { mutableStateOf(false) }
    var userStats by remember { mutableStateOf<ActiveUserStats?>(null) }
    var usersError by remember { mutableStateOf<String?>(null) }
    var isPingingDevice by remember { mutableStateOf(false) }

    fun refreshDownloads() {
        scope.launch {
            isLoadingDownloads = true
            downloadsError = null
            val res = GalxAnalyticsManager.fetchGitHubDownloadStats()
            res.onSuccess { downloadStats = it }
                .onFailure { downloadsError = it.message ?: "Failed to load GitHub downloads" }
            isLoadingDownloads = false
        }
    }

    fun refreshUsers() {
        scope.launch {
            isLoadingUsers = true
            usersError = null
            val res = GalxAnalyticsManager.fetchActiveUserStats(context)
            res.onSuccess { userStats = it }
                .onFailure { usersError = it.message ?: "Failed to load active users" }
            isLoadingUsers = false
        }
    }

    LaunchedEffect(Unit) {
        refreshDownloads()
        if (isSignedIn) {
            refreshUsers()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(GalxColors.NebulaCyan.copy(alpha = 0.16f))
                        .border(0.9.dp, GalxColors.NebulaCyan.copy(alpha = 0.4f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Insights,
                        contentDescription = null,
                        tint = GalxColors.NebulaCyan,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column {
                    Text(
                        text = "Owner Analytics",
                        fontFamily = BodyFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = GalxColors.StarlightText
                    )
                    Text(
                        text = "GalxPlay v${BuildConfig.VERSION_NAME} · Live Stats",
                        fontFamily = PixelFontFamily,
                        fontSize = 10.sp,
                        color = GalxColors.MutedStarText
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = {
                        refreshDownloads()
                        if (isSignedIn) refreshUsers()
                    }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Refresh",
                        tint = GalxColors.NebulaCyan
                    )
                }
                IconButton(onClick = onClose) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close",
                        tint = GalxColors.MutedStarText
                    )
                }
            }
        }

        // Section 1: Active Users (Firebase Realtime DB)
        GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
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
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Groups,
                            contentDescription = null,
                            tint = Color(0xFF34D399),
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Active Users (Live)",
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp,
                            color = GalxColors.StarlightText
                        )
                    }
                    if (isSignedIn) {
                        Text(
                            text = "Sign Out",
                            fontFamily = PixelFontFamily,
                            fontSize = 10.sp,
                            color = Color(0xFFFB7185),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    GalxAnalyticsManager.signOutOwner(context)
                                    isSignedIn = false
                                    userStats = null
                                    usersError = null
                                    passwordInput = ""
                                    onNotify("Signed out of Owner Analytics")
                                }
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                if (!isSignedIn) {
                    Text(
                        text = "Sign in with your Firebase Owner account to view live active users & version breakdown.",
                        fontFamily = BodyFontFamily,
                        fontSize = 12.5.sp,
                        color = GalxColors.MutedStarText
                    )
                    OutlinedTextField(
                        value = emailInput,
                        onValueChange = { emailInput = it },
                        label = { Text("Owner Email") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GalxColors.NebulaCyan,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                            focusedTextColor = GalxColors.StarlightText,
                            unfocusedTextColor = GalxColors.StarlightText,
                            focusedLabelColor = GalxColors.NebulaCyan,
                            unfocusedLabelColor = GalxColors.MutedStarText,
                            cursorColor = GalxColors.NebulaCyan
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = passwordInput,
                        onValueChange = { passwordInput = it },
                        label = { Text("Password") },
                        singleLine = true,
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        trailingIcon = {
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(
                                    imageVector = if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                    contentDescription = "Toggle password",
                                    tint = GalxColors.MutedStarText
                                )
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GalxColors.NebulaCyan,
                            unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                            focusedTextColor = GalxColors.StarlightText,
                            unfocusedTextColor = GalxColors.StarlightText,
                            focusedLabelColor = GalxColors.NebulaCyan,
                            unfocusedLabelColor = GalxColors.MutedStarText,
                            cursorColor = GalxColors.NebulaCyan
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (!authError.isNullOrBlank()) {
                        Text(
                            text = authError.orEmpty(),
                            fontFamily = BodyFontFamily,
                            fontSize = 12.sp,
                            color = Color(0xFFF87171)
                        )
                    }
                    Button(
                        onClick = {
                            scope.launch {
                                isSigningIn = true
                                authError = null
                                val res = GalxAnalyticsManager.signInOwner(context, emailInput, passwordInput)
                                isSigningIn = false
                                if (res.success) {
                                    isSignedIn = true
                                    ownerEmailDisplay = res.email
                                    passwordInput = ""
                                    onNotify("Owner Analytics unlocked")
                                    refreshUsers()
                                } else {
                                    authError = res.error ?: "Sign-in failed"
                                }
                            }
                        },
                        enabled = !isSigningIn,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = GalxColors.NebulaCyan,
                            contentColor = Color(0xFF041019)
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (isSigningIn) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = Color(0xFF041019)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Sign In & Load User Stats", fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    if (ownerEmailDisplay.isNotBlank()) {
                        Text(
                            text = "Signed in: $ownerEmailDisplay",
                            fontFamily = PixelFontFamily,
                            fontSize = 10.sp,
                            color = GalxColors.MutedStarText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (isLoadingUsers) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(vertical = 8.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = Color(0xFF34D399)
                            )
                            Text(
                                text = "Fetching live device stats...",
                                fontFamily = BodyFontFamily,
                                fontSize = 13.sp,
                                color = GalxColors.MutedStarText
                            )
                        }
                    } else if (!usersError.isNullOrBlank()) {
                        Text(
                            text = usersError.orEmpty(),
                            fontFamily = BodyFontFamily,
                            fontSize = 12.5.sp,
                            color = Color(0xFFF87171)
                        )
                    } else {
                        val stats = userStats
                        if (stats != null) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OwnerStatTile(
                                    label = "ONLINE (15M)",
                                    value = stats.onlineLast15Min.toString(),
                                    accent = Color(0xFF34D399),
                                    showLiveDot = stats.onlineLast15Min > 0,
                                    modifier = Modifier.weight(1f)
                                )
                                OwnerStatTile(
                                    label = "ACTIVE TODAY",
                                    value = stats.activeToday.toString(),
                                    accent = GalxColors.NebulaCyan,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OwnerStatTile(
                                    label = "LAST 7 DAYS",
                                    value = stats.activeLast7Days.toString(),
                                    accent = Color(0xFFA78BFA),
                                    modifier = Modifier.weight(1f)
                                )
                                OwnerStatTile(
                                    label = "TOTAL DEVICES",
                                    value = stats.totalUniqueDevices.toString(),
                                    accent = Color(0xFFFBBF24),
                                    subNote = if (stats.newToday > 0) "+${stats.newToday} new today" else null,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            if (stats.versionBreakdown.isNotEmpty()) {
                                HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
                                Text(
                                    text = "USERS BY APP VERSION",
                                    fontFamily = PixelFontFamily,
                                    fontSize = 10.sp,
                                    color = GalxColors.MutedStarText
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    stats.versionBreakdown.take(8).forEach { entry ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "v${entry.version}",
                                                fontFamily = BodyFontFamily,
                                                fontWeight = FontWeight.Medium,
                                                fontSize = 13.sp,
                                                color = GalxColors.StarlightText
                                            )
                                            Text(
                                                text = "${entry.count} ${if (entry.count == 1) "device" else "devices"}",
                                                fontFamily = PixelFontFamily,
                                                fontSize = 11.sp,
                                                color = GalxColors.NebulaCyan
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                isPingingDevice = true
                                val ok = GalxAnalyticsManager.sendDeviceHeartbeat(context)
                                isPingingDevice = false
                                if (ok) {
                                    onNotify("Heartbeat sent — refreshing stats")
                                    refreshUsers()
                                } else {
                                    onNotify("Heartbeat failed — check internet or Firebase rules")
                                }
                            }
                        },
                        enabled = !isPingingDevice,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = null,
                            tint = GalxColors.NebulaCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isPingingDevice) "Pinging..." else "Ping This Device Now",
                            color = GalxColors.StarlightText,
                            fontSize = 12.5.sp
                        )
                    }
                }
            }
        }

        if (isSignedIn) {
            OwnerBroadcastAndCrashCard(onNotify = onNotify)
        }

        // Section 2: GitHub APK Downloads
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
                            imageVector = Icons.Rounded.Download,
                            contentDescription = null,
                            tint = Color(0xFF38BDF8),
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "GitHub APK Downloads",
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 15.sp,
                            color = GalxColors.StarlightText
                        )
                    }
                    downloadStats?.let {
                        Text(
                            text = "TOTAL: ${it.totalDownloads}",
                            fontFamily = PixelFontFamily,
                            fontSize = 11.sp,
                            color = Color(0xFF38BDF8)
                        )
                    }
                }

                if (isLoadingDownloads) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(vertical = 6.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = Color(0xFF38BDF8)
                        )
                        Text(
                            text = "Loading release downloads...",
                            fontFamily = BodyFontFamily,
                            fontSize = 13.sp,
                            color = GalxColors.MutedStarText
                        )
                    }
                } else if (!downloadsError.isNullOrBlank()) {
                    Text(
                        text = downloadsError.orEmpty(),
                        fontFamily = BodyFontFamily,
                        fontSize = 12.5.sp,
                        color = Color(0xFFF87171)
                    )
                } else {
                    val dl = downloadStats
                    if (dl == null || dl.releases.isEmpty()) {
                        Text(
                            text = "No releases found.",
                            fontFamily = BodyFontFamily,
                            fontSize = 12.5.sp,
                            color = GalxColors.MutedStarText
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            dl.releases.take(12).forEach { rel ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = rel.tagName,
                                            fontFamily = BodyFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 13.sp,
                                            color = GalxColors.StarlightText
                                        )
                                        if (rel.publishedAt.isNotBlank()) {
                                            Text(
                                                text = rel.publishedAt,
                                                fontFamily = PixelFontFamily,
                                                fontSize = 9.5.sp,
                                                color = GalxColors.MutedStarText
                                            )
                                        }
                                    }
                                    Text(
                                        text = "${rel.downloads} ${if (rel.downloads == 1) "download" else "downloads"}",
                                        fontFamily = PixelFontFamily,
                                        fontSize = 11.sp,
                                        color = if (rel.downloads > 0) Color(0xFF38BDF8) else GalxColors.MutedStarText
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
private fun OwnerStatTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
    showLiveDot: Boolean = false,
    subNote: String? = null
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.04f))
            .border(0.8.dp, accent.copy(alpha = 0.28f), RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (showLiveDot) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(accent)
                )
            }
            Text(
                text = label,
                fontFamily = PixelFontFamily,
                fontSize = 9.sp,
                color = GalxColors.MutedStarText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            text = value,
            fontFamily = BodyFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            color = accent
        )
        if (!subNote.isNullOrBlank()) {
            Text(
                text = subNote,
                fontFamily = PixelFontFamily,
                fontSize = 9.sp,
                color = Color(0xFF34D399)
            )
        }
    }
}
