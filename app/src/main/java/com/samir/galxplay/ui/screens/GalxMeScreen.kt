package com.samir.galxplay.ui.screens

import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.VisibilityOff
import com.samir.galxplay.ui.player.VideoEnhancePreset
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CleaningServices
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QrCode
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.ConfirmationNumber
import androidx.compose.ui.text.font.FontFamily
import com.samir.galxplay.ui.components.PixelBadge
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.Public
import com.samir.galxplay.engine.DohMode
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.samir.galxplay.BuildConfig
import com.samir.galxplay.data.GalxMaintenanceManager
import com.samir.galxplay.data.PlayerSettings
import com.samir.galxplay.data.StorageStats
import com.samir.galxplay.data.UpdateCheckResult
import com.samir.galxplay.ui.components.CrystalSwitch
import com.samir.galxplay.ui.components.GlassCard
import com.samir.galxplay.ui.components.LiquidButton
import com.samir.galxplay.ui.components.LiquidChip
import com.samir.galxplay.ui.components.liquidTouch
import com.samir.galxplay.ui.theme.BodyFontFamily
import com.samir.galxplay.ui.theme.GalxColors
import com.samir.galxplay.ui.theme.PixelFontFamily
import kotlinx.coroutines.launch

private enum class MeActiveSheet {
    NONE,
    UPDATES,
    PLAYER_SETTINGS,
    STORAGE,
    BACKUP,
    SUPPORT_UPI,
    BUG_REPORT,
    SUGGEST_IDEA,
    ABOUT_DEV,
    OWNER_STATS,
    DOH_DNS,
    STREAM_QUALITY
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MeScreen(
    savedCount: Int,
    offlineCount: Int,
    providerCount: Int,
    ticketCount: Int = 0,
    onOpenTicketBox: () -> Unit = {},
    mangaSavedCount: Int = 0,
    onOpenMangaVerse: () -> Unit = {},
    watchHistory: List<com.samir.galxplay.data.WatchHistoryEntry> = emptyList(),
    tickets: List<com.samir.galxplay.data.CinemaTicket> = emptyList(),
    watchedShelfIds: Set<String> = emptySet(),
    playerSettings: PlayerSettings,
    onUpdatePlayerSettings: (PlayerSettings) -> Unit,
    cinematicIntroEnabled: Boolean,
    onToggleCinematicIntro: (Boolean) -> Unit,
    onReplayIntro: () -> Unit,
    liveSpaceEffects: Boolean,
    onToggleLiveSpaceEffects: (Boolean) -> Unit,
    dialFeedbackEnabled: Boolean,
    onToggleDialFeedback: (Boolean) -> Unit,
    wifiOnlyDownloads: Boolean,
    onToggleWifiOnlyDownloads: (Boolean) -> Unit,
    useExternalPlayer: Boolean,
    onToggleExternalPlayer: (Boolean) -> Unit,
    dohMode: DohMode = DohMode.CLOUDFLARE,
    onSelectDohMode: (DohMode) -> Unit = {},
    onOpenSavedTab: () -> Unit,
    onOpenOfflineTab: () -> Unit,
    onOpenPlugins: () -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var activeSheet by remember { mutableStateOf(MeActiveSheet.NONE) }
    var versionTapCount by remember { mutableStateOf(0) }
    var lastVersionTapMs by remember { mutableStateOf(0L) }
    var versionTapToast by remember { mutableStateOf<android.widget.Toast?>(null) }
    var storageStats by remember { mutableStateOf(StorageStats(0L, 0L)) }
    var isClearingCache by remember { mutableStateOf(false) }

    var isCheckingUpdate by remember { mutableStateOf(false) }
    var updateResult by remember { mutableStateOf<UpdateCheckResult?>(null) }

    LaunchedEffect(Unit) {
        storageStats = GalxMaintenanceManager.computeStorageStats(context)
    }

    LaunchedEffect(activeSheet) {
        if (activeSheet == MeActiveSheet.STORAGE) {
            storageStats = GalxMaintenanceManager.computeStorageStats(context)
        } else if (activeSheet == MeActiveSheet.UPDATES) {
            isCheckingUpdate = true
            updateResult = null
            updateResult = GalxMaintenanceManager.checkForUpdates()
            isCheckingUpdate = false
        }
    }

    if (activeSheet != MeActiveSheet.NONE) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { activeSheet = MeActiveSheet.NONE },
            sheetState = sheetState,
            containerColor = Color(0xFF0A0D16),
            scrimColor = Color.Black.copy(alpha = 0.74f),
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            dragHandle = {
                Box(
                    modifier = Modifier
                        .padding(top = 12.dp, bottom = 6.dp)
                        .size(width = 38.dp, height = 4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Color.White.copy(alpha = 0.22f))
                )
            }
        ) {
            when (activeSheet) {
                MeActiveSheet.UPDATES -> UpdateSheetContent(
                    isChecking = isCheckingUpdate,
                    result = updateResult,
                    onRetry = {
                        scope.launch {
                            isCheckingUpdate = true
                            updateResult = null
                            updateResult = GalxMaintenanceManager.checkForUpdates()
                            isCheckingUpdate = false
                        }
                    },
                    onOpenUrl = { url ->
                        if (!GalxMaintenanceManager.openExternalUrl(context, url)) {
                            onNotify("Could not open release page")
                        }
                    },
                    onClose = { activeSheet = MeActiveSheet.NONE }
                )

                MeActiveSheet.PLAYER_SETTINGS -> PlayerSettingsSheetContent(
                    settings = playerSettings,
                    onChange = onUpdatePlayerSettings,
                    onClose = { activeSheet = MeActiveSheet.NONE }
                )

                MeActiveSheet.STORAGE -> StorageSheetContent(
                    stats = storageStats,
                    isClearing = isClearingCache,
                    onClearCache = {
                        scope.launch {
                            isClearingCache = true
                            val freed = GalxMaintenanceManager.clearImageCache(context)
                            storageStats = GalxMaintenanceManager.computeStorageStats(context)
                            isClearingCache = false
                            onNotify("Freed ${GalxMaintenanceManager.formatBytesReadable(freed)} image cache")
                        }
                    },
                    onOpenOffline = {
                        activeSheet = MeActiveSheet.NONE
                        onOpenOfflineTab()
                    },
                    onClose = { activeSheet = MeActiveSheet.NONE }
                )

                MeActiveSheet.DOH_DNS -> DohSelectionSheetContent(
                    selected = dohMode,
                    onSelect = { chosen ->
                        activeSheet = MeActiveSheet.NONE
                        if (chosen != dohMode) {
                            onSelectDohMode(chosen)
                        }
                    },
                    onClose = { activeSheet = MeActiveSheet.NONE }
                )

                MeActiveSheet.STREAM_QUALITY -> StreamQualitySheetContent(
                    selected = playerSettings.defaultStreamQuality,
                    onSelect = { chosen ->
                        activeSheet = MeActiveSheet.NONE
                        if (!chosen.equals(playerSettings.defaultStreamQuality, ignoreCase = true)) {
                            onUpdatePlayerSettings(playerSettings.copy(defaultStreamQuality = chosen))
                            onNotify("Default stream quality: $chosen")
                        }
                    },
                    onClose = { activeSheet = MeActiveSheet.NONE }
                )

                MeActiveSheet.BACKUP -> BackupSheetContent(
                    onExport = {
                        activeSheet = MeActiveSheet.NONE
                        onExportBackup()
                    },
                    onImport = {
                        activeSheet = MeActiveSheet.NONE
                        onImportBackup()
                    },
                    onClose = { activeSheet = MeActiveSheet.NONE }
                )

                MeActiveSheet.SUPPORT_UPI -> SupportUpiSheetContent(
                    onCopyUpi = {
                        GalxMaintenanceManager.copyToClipboard(
                            context,
                            "GalxPlay UPI ID",
                            GalxMaintenanceManager.SUPPORT_UPI_ID
                        )
                        onNotify("UPI ID copied: ${GalxMaintenanceManager.SUPPORT_UPI_ID}")
                    },
                    onPayAmount = { amount ->
                        val ok = GalxMaintenanceManager.launchUpiPayment(context, amount)
                        if (!ok) {
                            GalxMaintenanceManager.copyToClipboard(
                                context,
                                "GalxPlay UPI ID",
                                GalxMaintenanceManager.SUPPORT_UPI_ID
                            )
                            onNotify("No UPI app found — UPI ID copied instead")
                        }
                    },
                    onClose = { activeSheet = MeActiveSheet.NONE }
                )

                MeActiveSheet.BUG_REPORT -> FeedbackEmailSheetContent(
                    isBugReport = true,
                    onSent = { ok ->
                        if (ok) {
                            activeSheet = MeActiveSheet.NONE
                            onNotify("Opening email app with your report...")
                        } else {
                            onNotify("No email app found on this device")
                        }
                    },
                    onClose = { activeSheet = MeActiveSheet.NONE }
                )

                MeActiveSheet.SUGGEST_IDEA -> FeedbackEmailSheetContent(
                    isBugReport = false,
                    onSent = { ok ->
                        if (ok) {
                            activeSheet = MeActiveSheet.NONE
                            onNotify("Opening email app with your idea...")
                        } else {
                            onNotify("No email app found on this device")
                        }
                    },
                    onClose = { activeSheet = MeActiveSheet.NONE }
                )

                MeActiveSheet.ABOUT_DEV -> AboutDeveloperSheetContent(
                    onSupportClick = { activeSheet = MeActiveSheet.SUPPORT_UPI },
                    onShareClick = { GalxMaintenanceManager.shareGalxPlay(context) },
                    onClose = { activeSheet = MeActiveSheet.NONE }
                )

                MeActiveSheet.OWNER_STATS -> OwnerStatsSheetContent(
                    onNotify = onNotify,
                    onClose = { activeSheet = MeActiveSheet.NONE }
                )

                MeActiveSheet.NONE -> Unit
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text(
                text = "Me",
                fontFamily = BodyFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 24.sp,
                color = GalxColors.StarlightText
            )
        }

        // Interactive Stats Row (Tap directly to jump)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MeStatTile(
                    label = "SAVED",
                    value = savedCount.toString(),
                    accent = GalxColors.NebulaCyan,
                    onClick = onOpenSavedTab,
                    modifier = Modifier.weight(1f)
                )
                MeStatTile(
                    label = "OFFLINE",
                    value = offlineCount.toString(),
                    accent = Color(0xFFC4B5FD),
                    onClick = onOpenOfflineTab,
                    modifier = Modifier.weight(1f)
                )
                MeStatTile(
                    label = "PLUGINS",
                    value = providerCount.toString(),
                    accent = GalxColors.SuccessMint,
                    onClick = onOpenPlugins,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Providers & Plugins Hub Hero Card
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 20.dp,
                strong = true,
                onClick = onOpenPlugins
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        MeGlassIconBadge(
                            icon = Icons.Rounded.Extension,
                            tint = GalxColors.NebulaCyan,
                            bgTint = GalxColors.CosmicViolet
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Providers & Plugins",
                                fontFamily = BodyFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.5.sp,
                                color = GalxColors.StarlightText
                            )
                            Text(
                                text = "Import .js sources, repos & health tests",
                                fontFamily = BodyFontFamily,
                                fontSize = 12.sp,
                                color = GalxColors.MutedStarText
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = GalxColors.MutedStarText
                    )
                }
            }
        }

        // Collectible Velvet & Gold Entry Card: My Ticket Box
        item(key = "me_my_ticket_box_card") {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFF1D1116),
                border = BorderStroke(
                    width = 1.2.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFFF0D084),
                            Color(0xFF7A5922),
                            Color(0xFFE7C478)
                        )
                    )
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .clickable(onClick = onOpenTicketBox)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color(0xFF2D1620),
                                    Color(0xFF1B1014),
                                    Color(0xFF25170F)
                                )
                            )
                        )
                        .padding(horizontal = 16.dp, vertical = 14.dp),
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
                                .size(42.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(Color(0x33E7C478))
                                .border(1.dp, Color(0xFFF0D084).copy(alpha = 0.65f), RoundedCornerShape(13.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ConfirmationNumber,
                                contentDescription = "My Ticket Box",
                                tint = Color(0xFFF0D084),
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "MY TICKET BOX",
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.5.sp,
                                letterSpacing = 1.2.sp,
                                color = Color(0xFFF0D084)
                            )
                            Text(
                                text = if (ticketCount == 0) {
                                    "Collect vintage Cinema Tickets as you finish titles"
                                } else {
                                    "$ticketCount Collectible ${if (ticketCount == 1) "Ticket" else "Tickets"} · Share HD Stubs"
                                },
                                fontFamily = BodyFontFamily,
                                fontSize = 11.5.sp,
                                color = Color(0xFFCBB692),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        PixelBadge(
                            text = if (ticketCount == 0) "NEW" else "$ticketCount",
                            accent = Color(0xFFF0D084)
                        )
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = null,
                            tint = Color(0xFFF0D084),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // Dedicated Manga Verse Hub Card
        item(key = "me_manga_verse_card") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .border(
                        width = 1.dp,
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xFFB388FF),
                                Color(0xFF5B3A9E),
                                Color(0xFFA78BFA)
                            )
                        ),
                        shape = RoundedCornerShape(20.dp)
                    )
                    .clickable(onClick = onOpenMangaVerse)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color(0xFF1F1633),
                                    Color(0xFF130F21),
                                    Color(0xFF1A122B)
                                )
                            )
                        )
                        .padding(horizontal = 16.dp, vertical = 14.dp),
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
                                .size(42.dp)
                                .clip(RoundedCornerShape(13.dp))
                                .background(Color(0x33A78BFA))
                                .border(1.dp, Color(0xFFB388FF).copy(alpha = 0.65f), RoundedCornerShape(13.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoStories,
                                contentDescription = "Manga Verse",
                                tint = Color(0xFFC4B5FD),
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "MANGA VERSE",
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.5.sp,
                                letterSpacing = 1.2.sp,
                                color = Color(0xFFC4B5FD)
                            )
                            Text(
                                text = if (mangaSavedCount == 0) {
                                    "Read Manga & Manhwa · Dedicated Hub"
                                } else {
                                    "$mangaSavedCount Saved in Library · Isolated Reader"
                                },
                                fontFamily = BodyFontFamily,
                                fontSize = 11.5.sp,
                                color = Color(0xFFB8A9D6),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        PixelBadge(
                            text = if (mangaSavedCount == 0) "NEW" else "$mangaSavedCount",
                            accent = Color(0xFFC4B5FD)
                        )
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = null,
                            tint = Color(0xFFC4B5FD),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // Offline Personal Cinema DNA Stats Card
        item(key = "me_cinema_dna_card") {
            CinemaDnaStatsCard(
                watchHistory = watchHistory,
                tickets = tickets,
                watchedShelfIds = watchedShelfIds
            )
        }

        // Section 1: App & Player
        item {
            MeSectionHeader("App & Player")
        }
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 22.dp
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    MeNavRow(
                        icon = Icons.Rounded.SystemUpdate,
                        iconTint = Color(0xFF38BDF8),
                        title = "Check for Updates",
                        subtitle = "See new versions & what's new",
                        badgeText = "v${BuildConfig.VERSION_NAME}",
                        badgeAccent = Color(0xFF38BDF8),
                        onClick = { activeSheet = MeActiveSheet.UPDATES }
                    )
                    MeRowDivider()
                    MeNavRow(
                        icon = Icons.Rounded.Tune,
                        iconTint = Color(0xFFA78BFA),
                        title = "Player Settings",
                        subtitle = "${playerSettings.resizeLabel} · ${playerSettings.seekStepSeconds}s seek · ${if (playerSettings.autoSkipIntro) "Auto-Skip ON" else "+${playerSettings.skipIntroSeconds}s skip"} · ${VideoEnhancePreset.fromName(playerSettings.videoEnhancePreset).shortLabel}",
                        onClick = { activeSheet = MeActiveSheet.PLAYER_SETTINGS }
                    )
                    MeRowDivider()
                    MeNavRow(
                        icon = Icons.Rounded.CleaningServices,
                        iconTint = Color(0xFF34D399),
                        title = "Storage & Clear Cache",
                        subtitle = "Downloads ${GalxMaintenanceManager.formatBytesReadable(storageStats.downloadsBytes)} · Cache ${GalxMaintenanceManager.formatBytesReadable(storageStats.imageCacheBytes)}",
                        onClick = { activeSheet = MeActiveSheet.STORAGE }
                    )
                    MeRowDivider()
                    MeNavRow(
                        icon = Icons.Rounded.Backup,
                        iconTint = Color(0xFF60A5FA),
                        title = "Backup & Restore",
                        subtitle = "Export or restore saved list, history & settings",
                        onClick = { activeSheet = MeActiveSheet.BACKUP }
                    )
                }
            }
        }

        // Section 2: Preferences
        item {
            MeSectionHeader("Preferences")
        }
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 22.dp
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                    MeToggleRow(
                        icon = Icons.Rounded.Movie,
                        iconTint = Color(0xFFC084FC),
                        title = "Cinematic Startup Intro",
                        subtitle = "Galaxy opening animation on app launch",
                        checked = cinematicIntroEnabled,
                        onCheckedChange = onToggleCinematicIntro,
                        extraActionLabel = "Replay Intro",
                        onExtraAction = onReplayIntro
                    )
                    MeRowDivider()
                    MeToggleRow(
                        icon = Icons.Rounded.AutoAwesome,
                        iconTint = GalxColors.NebulaCyan,
                        title = "Live Space Effects",
                        subtitle = "Moving starfield & cosmic glow",
                        checked = liveSpaceEffects,
                        onCheckedChange = onToggleLiveSpaceEffects
                    )
                    MeRowDivider()
                    MeToggleRow(
                        icon = Icons.AutoMirrored.Rounded.VolumeUp,
                        iconTint = Color(0xFF38BDF8),
                        title = "Dial Sound & Haptics",
                        subtitle = "Tactile feedback on navigation & gestures",
                        checked = dialFeedbackEnabled,
                        onCheckedChange = onToggleDialFeedback
                    )
                    MeRowDivider()
                    MeToggleRow(
                        icon = Icons.Rounded.Wifi,
                        iconTint = Color(0xFF34D399),
                        title = "Wi-Fi Only Downloads",
                        subtitle = "Pause offline downloads on mobile data",
                        checked = wifiOnlyDownloads,
                        onCheckedChange = onToggleWifiOnlyDownloads
                    )
                    MeRowDivider()
                    MeToggleRow(
                        icon = Icons.AutoMirrored.Rounded.OpenInNew,
                        iconTint = Color(0xFFF59E0B),
                        title = "External Player",
                        subtitle = "Open streams directly in VLC or MX Player",
                        checked = useExternalPlayer,
                        onCheckedChange = onToggleExternalPlayer
                    )
                    MeRowDivider()
                    MeNavRow(
                        icon = Icons.Rounded.HighQuality,
                        iconTint = GalxColors.NebulaCyan,
                        title = "Default Stream Quality",
                        subtitle = "Preferred target resolution when available",
                        badgeText = playerSettings.defaultStreamQuality.uppercase(),
                        badgeAccent = GalxColors.NebulaCyan,
                        onClick = { activeSheet = MeActiveSheet.STREAM_QUALITY }
                    )
                    MeRowDivider()
                    MeNavRow(
                        icon = Icons.Rounded.Public,
                        iconTint = Color(0xFF34D399),
                        title = "Private DNS (DoH)",
                        subtitle = "${dohMode.label} · ${dohMode.subtitle}",
                        badgeText = dohMode.badge,
                        badgeAccent = if (dohMode == DohMode.SYSTEM) Color(0xFF94A3B8) else Color(0xFF34D399),
                        onClick = { activeSheet = MeActiveSheet.DOH_DNS }
                    )
                }
            }
        }

        // Section 3: Community & Info
        item {
            MeSectionHeader("Community & Info")
        }
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 22.dp
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    MeNavRow(
                        icon = Icons.Rounded.Favorite,
                        iconTint = Color(0xFFFB7185),
                        title = "Support Developer",
                        subtitle = "Keep GalxPlay 100% free & ad-free via UPI",
                        badgeText = "UPI",
                        badgeAccent = Color(0xFFFB7185),
                        onClick = { activeSheet = MeActiveSheet.SUPPORT_UPI }
                    )
                    MeRowDivider()
                    MeNavRow(
                        icon = Icons.Rounded.BugReport,
                        iconTint = Color(0xFFF87171),
                        title = "Report a Bug",
                        subtitle = "Send glitches with optional screenshot",
                        onClick = { activeSheet = MeActiveSheet.BUG_REPORT }
                    )
                    MeRowDivider()
                    MeNavRow(
                        icon = Icons.Rounded.Lightbulb,
                        iconTint = Color(0xFFFACC15),
                        title = "Suggest a New Idea",
                        subtitle = "Request features or UI improvements",
                        onClick = { activeSheet = MeActiveSheet.SUGGEST_IDEA }
                    )
                    MeRowDivider()
                    MeNavRow(
                        icon = Icons.Rounded.Share,
                        iconTint = Color(0xFF22D3EE),
                        title = "Share GalxPlay",
                        subtitle = "Share this ad-free streaming app with friends",
                        onClick = { GalxMaintenanceManager.shareGalxPlay(context) }
                    )
                    MeRowDivider()
                    MeNavRow(
                        icon = Icons.Rounded.Info,
                        iconTint = Color(0xFF93C5FD),
                        title = "About Developer",
                        subtitle = "Built solo by ${GalxMaintenanceManager.DEVELOPER_NAME}",
                        onClick = { activeSheet = MeActiveSheet.ABOUT_DEV }
                    )
                }
            }
        }

        // Subtle version footer (7-tap opens hidden Owner Analytics)
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp, bottom = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "GalxPlay v${BuildConfig.VERSION_NAME}",
                    fontFamily = PixelFontFamily,
                    fontSize = 11.sp,
                    color = GalxColors.MutedStarText.copy(alpha = 0.65f),
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable {
                            val now = System.currentTimeMillis()
                            if (now - lastVersionTapMs > 4_000L) {
                                versionTapCount = 1
                            } else {
                                versionTapCount += 1
                            }
                            lastVersionTapMs = now
                            val remaining = 7 - versionTapCount
                            when {
                                remaining <= 0 -> {
                                    versionTapCount = 0
                                    versionTapToast?.cancel()
                                    versionTapToast = null
                                    activeSheet = MeActiveSheet.OWNER_STATS
                                }
                                remaining in 1..3 -> {
                                    versionTapToast?.cancel()
                                    val msg = "$remaining more tap${if (remaining == 1) "" else "s"} to open Owner Stats"
                                    versionTapToast = android.widget.Toast
                                        .makeText(context, msg, android.widget.Toast.LENGTH_SHORT)
                                        .also { it.show() }
                                }
                            }
                        }
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun MeSectionHeader(title: String) {
    Text(
        text = title,
        fontFamily = BodyFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        color = GalxColors.MutedStarText,
        modifier = Modifier.padding(start = 4.dp, top = 4.dp)
    )
}

@Composable
private fun MeRowDivider() {
    HorizontalDivider(
        color = Color.White.copy(alpha = 0.07f),
        modifier = Modifier.padding(vertical = 4.dp)
    )
}

@Composable
private fun MeGlassIconBadge(
    icon: ImageVector,
    tint: Color,
    bgTint: Color = tint
) {
    Box(
        modifier = Modifier
            .size(42.dp)
            .clip(RoundedCornerShape(13.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        bgTint.copy(alpha = 0.24f),
                        bgTint.copy(alpha = 0.09f)
                    )
                )
            )
            .border(0.85.dp, tint.copy(alpha = 0.34f), RoundedCornerShape(13.dp)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(21.dp)
        )
    }
}

@Composable
private fun MeNavRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    badgeText: String? = null,
    badgeAccent: Color = GalxColors.NebulaCyan,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .liquidTouch(shape = RoundedCornerShape(14.dp), onClick = onClick)
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(13.dp),
            modifier = Modifier.weight(1f)
        ) {
            MeGlassIconBadge(icon = icon, tint = iconTint)
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    fontFamily = BodyFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.5.sp,
                    color = GalxColors.StarlightText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    fontFamily = BodyFontFamily,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = GalxColors.MutedStarText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (!badgeText.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = badgeAccent.copy(alpha = 0.14f),
                    border = BorderStroke(0.85.dp, badgeAccent.copy(alpha = 0.48f))
                ) {
                    Text(
                        text = badgeText,
                        fontFamily = BodyFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp,
                        color = badgeAccent,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                    )
                }
            }
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = GalxColors.MutedStarText,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun MeToggleRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    extraActionLabel: String? = null,
    onExtraAction: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 7.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(13.dp),
            modifier = Modifier.weight(1f)
        ) {
            MeGlassIconBadge(icon = icon, tint = iconTint)
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = title,
                    fontFamily = BodyFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.5.sp,
                    color = GalxColors.StarlightText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    fontFamily = BodyFontFamily,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = GalxColors.MutedStarText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (!extraActionLabel.isNullOrBlank() && onExtraAction != null) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = iconTint.copy(alpha = 0.14f),
                        border = BorderStroke(0.75.dp, iconTint.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .padding(top = 3.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .clickable(onClick = onExtraAction)
                    ) {
                        Text(
                            text = extraActionLabel,
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.5.sp,
                            color = iconTint,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        CrystalSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

@Composable
private fun MeStatTile(
    label: String,
    value: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier,
        cornerRadius = 16.dp,
        accent = accent,
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                fontFamily = PixelFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = accent
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                fontFamily = PixelFontFamily,
                fontSize = 10.sp,
                color = GalxColors.MutedStarText
            )
        }
    }
}

@Composable
private fun MeSheetHeader(title: String, subtitle: String, onClose: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                fontFamily = BodyFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = GalxColors.StarlightText
            )
            Text(
                text = subtitle,
                fontFamily = BodyFontFamily,
                fontSize = 12.sp,
                color = GalxColors.MutedStarText
            )
        }
        Surface(
            shape = CircleShape,
            color = Color(0xFF161A26),
            border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.12f)),
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .clickable(onClick = onClose)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Close",
                    tint = GalxColors.MutedStarText,
                    modifier = Modifier.size(17.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PlayerSettingsSheetContent(
    settings: PlayerSettings,
    onChange: (PlayerSettings) -> Unit,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        MeSheetHeader(
            title = "Player Settings",
            subtitle = "Customize playback behavior for online & offline viewing",
            onClose = onClose
        )

        // Default Aspect Ratio
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Default Aspect Ratio",
                fontFamily = BodyFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.5.sp,
                color = GalxColors.StarlightText
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(0 to "Fit", 1 to "Zoom", 2 to "Fill").forEach { (mode, label) ->
                    LiquidChip(
                        text = label,
                        selected = settings.defaultResizeMode == mode,
                        accent = GalxColors.NebulaCyan,
                        usePixelFont = false,
                        onClick = { onChange(settings.copy(defaultResizeMode = mode)) }
                    )
                }
            }
        }

        // Double-Tap / Button Seek Duration
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Seek Skip Duration",
                fontFamily = BodyFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.5.sp,
                color = GalxColors.StarlightText
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(5, 10, 15, 30).forEach { sec ->
                    LiquidChip(
                        text = "${sec}s",
                        selected = settings.seekStepSeconds == sec,
                        accent = Color(0xFFA78BFA),
                        usePixelFont = false,
                        onClick = { onChange(settings.copy(seekStepSeconds = sec)) }
                    )
                }
            }
        }

        // Custom Skip Intro Duration (Anime & Web Series)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Skip Intro Button Duration",
                fontFamily = BodyFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.5.sp,
                color = GalxColors.StarlightText
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(30, 45, 60, 85, 90, 120).forEach { sec ->
                    LiquidChip(
                        text = "+${sec}s",
                        selected = settings.skipIntroSeconds == sec,
                        accent = Color(0xFFFBBF24),
                        usePixelFont = false,
                        onClick = { onChange(settings.copy(skipIntroSeconds = sec)) }
                    )
                }
            }
        }

        // Preferred Audio Language
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Preferred Audio Language",
                fontFamily = BodyFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.5.sp,
                color = GalxColors.StarlightText
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Hindi", "English", "Auto", "Original").forEach { lang ->
                    LiquidChip(
                        text = lang,
                        selected = settings.preferredAudioLanguage.equals(lang, ignoreCase = true),
                        accent = GalxColors.SuccessMint,
                        usePixelFont = false,
                        onClick = { onChange(settings.copy(preferredAudioLanguage = lang)) }
                    )
                }
            }
        }

        // Orientation + Auto-Next Toggles
        GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp) {
            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)) {
                MeToggleRow(
                    icon = Icons.Rounded.Tune,
                    iconTint = GalxColors.NebulaCyan,
                    title = "Start in Landscape",
                    subtitle = "Automatically rotate player to fullscreen landscape",
                    checked = settings.defaultLandscape,
                    onCheckedChange = { onChange(settings.copy(defaultLandscape = it)) }
                )
                MeRowDivider()
                MeToggleRow(
                    icon = Icons.Rounded.PlayArrow,
                    iconTint = GalxColors.SuccessMint,
                    title = "Auto-Play Next Episode",
                    subtitle = "Automatically jump to the next episode when finished",
                    checked = settings.autoNextEpisode,
                    onCheckedChange = { onChange(settings.copy(autoNextEpisode = it)) }
                )
                MeRowDivider()
                MeToggleRow(
                    icon = Icons.Rounded.FastForward,
                    iconTint = Color(0xFFFBBF24),
                    title = "Smart Auto-Skip",
                    subtitle = "Show floating Skip Intro / Recap / Outro via AniSkip & TheIntroDB",
                    checked = settings.autoSkipIntro,
                    onCheckedChange = { onChange(settings.copy(autoSkipIntro = it)) }
                )
                MeRowDivider()
                MeToggleRow(
                    icon = Icons.Rounded.VisibilityOff,
                    iconTint = Color(0xFFF472B6),
                    title = "18+ Privacy Guard",
                    subtitle = "Hide 18+ providers from Continue Watching & Ticket Box",
                    checked = settings.hideAdultHistory,
                    onCheckedChange = { onChange(settings.copy(hideAdultHistory = it)) }
                )
            }
        }

        // Video Enhance Preset (Zero-Lag GPU Color Filter)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Video Enhance Effect",
                fontFamily = BodyFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.5.sp,
                color = GalxColors.StarlightText
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val activePreset = VideoEnhancePreset.fromName(settings.videoEnhancePreset)
                VideoEnhancePreset.entries.forEach { preset ->
                    LiquidChip(
                        text = preset.shortLabel,
                        selected = activePreset == preset,
                        accent = Color(0xFFA78BFA),
                        usePixelFont = false,
                        onClick = { onChange(settings.copy(videoEnhancePreset = preset.name)) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun UpdateSheetContent(
    isChecking: Boolean,
    result: UpdateCheckResult?,
    onRetry: () -> Unit,
    onOpenUrl: (String) -> Unit,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp)
            .padding(bottom = 26.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        MeSheetHeader(
            title = "App Updates",
            subtitle = "Installed version: v${BuildConfig.VERSION_NAME}",
            onClose = onClose
        )

        if (isChecking) {
            GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp) {
                Row(
                    modifier = Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    CircularProgressIndicator(
                        color = GalxColors.NebulaCyan,
                        strokeWidth = 2.4.dp,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = "Checking GitHub Releases for latest GalxPlay...",
                        fontFamily = BodyFontFamily,
                        fontSize = 13.5.sp,
                        color = GalxColors.StarlightText
                    )
                }
            }
        } else {
            when (result) {
                is UpdateCheckResult.UpdateAvailable -> {
                    val parsedNotes = androidx.compose.runtime.remember(result.releaseNotes) {
                        parseGalxReleaseNotes(result.releaseNotes)
                    }
                    val cleanLatest = if (result.latestVersion.startsWith("v", ignoreCase = true)) {
                        result.latestVersion
                    } else {
                        "v${result.latestVersion}"
                    }

                    // 1. Hero Version Card
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 18.dp,
                        accent = GalxColors.SuccessMint
                    ) {
                        Column(
                            modifier = Modifier.padding(15.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(GalxColors.SuccessMint.copy(alpha = 0.16f))
                                        .border(
                                            1.dp,
                                            GalxColors.SuccessMint.copy(alpha = 0.4f),
                                            RoundedCornerShape(12.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = GalxColors.SuccessMint,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = parsedNotes.headline.ifBlank { "New Version Available" },
                                        fontFamily = BodyFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = GalxColors.StarlightText
                                    )
                                    Text(
                                        text = "v${BuildConfig.VERSION_NAME}  →  $cleanLatest",
                                        fontFamily = BodyFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.sp,
                                        color = GalxColors.SuccessMint
                                    )
                                }
                            }

                            if (parsedNotes.metaChips.isNotEmpty()) {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    parsedNotes.metaChips.forEach { chip ->
                                        Surface(
                                            shape = RoundedCornerShape(9.dp),
                                            color = Color.White.copy(alpha = 0.06f),
                                            border = BorderStroke(1.dp, GalxColors.GlassBorderMid)
                                        ) {
                                            Text(
                                                text = chip,
                                                fontFamily = BodyFontFamily,
                                                fontWeight = FontWeight.Medium,
                                                fontSize = 10.5.sp,
                                                color = GalxColors.NebulaCyan,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 2. Scrollable Clean Release Notes
                    val notesScroll = rememberScrollState()
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 310.dp),
                        cornerRadius = 18.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .verticalScroll(notesScroll)
                                .padding(15.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            parsedNotes.sections.forEach { section ->
                                if (section.isWarning) {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = GalxColors.WarningAmber.copy(alpha = 0.11f),
                                        border = BorderStroke(1.dp, GalxColors.WarningAmber.copy(alpha = 0.36f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.WarningAmber,
                                                    contentDescription = null,
                                                    tint = GalxColors.WarningAmber,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Text(
                                                    text = section.title.ifBlank { "Upgrade Note" },
                                                    fontFamily = BodyFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 13.sp,
                                                    color = GalxColors.WarningAmber
                                                )
                                            }
                                            section.paragraphs.forEach { para ->
                                                Text(
                                                    text = renderInlineMarkdown(para),
                                                    fontFamily = BodyFontFamily,
                                                    fontSize = 12.sp,
                                                    lineHeight = 17.5.sp,
                                                    color = GalxColors.StarlightText.copy(alpha = 0.92f)
                                                )
                                            }
                                            section.bullets.forEach { bullet ->
                                                ReleaseBulletRow(text = bullet, dotColor = GalxColors.WarningAmber)
                                            }
                                        }
                                    }
                                } else {
                                    if (section.title.isNotBlank()) {
                                        Text(
                                            text = section.title,
                                            fontFamily = BodyFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.5.sp,
                                            color = GalxColors.NebulaCyan
                                        )
                                    }
                                    section.bullets.forEach { bullet ->
                                        ReleaseBulletRow(text = bullet, dotColor = GalxColors.NebulaCyan)
                                    }
                                    section.paragraphs.forEach { para ->
                                        Text(
                                            text = renderInlineMarkdown(para),
                                            fontFamily = BodyFontFamily,
                                            fontSize = 12.sp,
                                            lineHeight = 17.5.sp,
                                            color = GalxColors.MutedStarText
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 3. In-App Download & Install Panel (with Cosmic Rocket progress)
                    com.samir.galxplay.ui.components.InAppUpdateActionPanel(
                        versionLabel = cleanLatest,
                        downloadUrl = result.downloadUrl,
                        onFallbackBrowser = { onOpenUrl(result.downloadUrl) },
                        onLater = null
                    )
                }

                is UpdateCheckResult.UpToDate -> {
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 18.dp,
                        accent = GalxColors.NebulaCyan
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "You're up to date!",
                                fontFamily = BodyFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = GalxColors.NebulaCyan
                            )
                            Text(
                                text = "GalxPlay v${result.currentVersion} is the latest release available.",
                                fontFamily = BodyFontFamily,
                                fontSize = 12.5.sp,
                                color = GalxColors.MutedStarText
                            )
                        }
                    }
                }

                is UpdateCheckResult.Error -> {
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        cornerRadius = 18.dp,
                        accent = Color(0xFFF87171)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ErrorOutline,
                                    contentDescription = null,
                                    tint = Color(0xFFF87171),
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = result.message,
                                    fontFamily = BodyFontFamily,
                                    fontSize = 13.sp,
                                    color = Color(0xFFFCA5A5)
                                )
                            }
                            LiquidButton(
                                text = "Try Again",
                                primary = false,
                                onClick = onRetry
                            )
                        }
                    }
                }

                null -> Unit
            }
        }
    }
}

private data class ReleaseNoteSection(
    val title: String,
    val isWarning: Boolean,
    val bullets: List<String>,
    val paragraphs: List<String>
)

private data class ParsedReleaseNotes(
    val headline: String,
    val metaChips: List<String>,
    val sections: List<ReleaseNoteSection>
)

@Composable
private fun ReleaseBulletRow(text: String, dotColor: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(9.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .padding(top = 6.dp)
                .size(6.dp)
                .clip(CircleShape)
                .background(dotColor)
        )
        Text(
            text = renderInlineMarkdown(text),
            fontFamily = BodyFontFamily,
            fontSize = 12.5.sp,
            lineHeight = 18.sp,
            color = GalxColors.StarlightText.copy(alpha = 0.92f),
            modifier = Modifier.weight(1f)
        )
    }
}

private fun parseGalxReleaseNotes(raw: String): ParsedReleaseNotes {
    var headline = ""
    val metaChips = linkedSetOf<String>()
    val sections = mutableListOf<ReleaseNoteSection>()

    var currentTitle = ""
    var currentWarning = false
    val currentBullets = mutableListOf<String>()
    val currentParagraphs = mutableListOf<String>()

    fun flushSection() {
        if (currentTitle.isNotBlank() || currentBullets.isNotEmpty() || currentParagraphs.isNotEmpty()) {
            sections.add(
                ReleaseNoteSection(
                    title = currentTitle,
                    isWarning = currentWarning,
                    bullets = currentBullets.toList(),
                    paragraphs = currentParagraphs.toList()
                )
            )
            currentTitle = ""
            currentWarning = false
            currentBullets.clear()
            currentParagraphs.clear()
        }
    }

    val lines = raw.replace("\r\n", "\n").split("\n")
    for (rawLine in lines) {
        val line = rawLine.trim()
        if (line.isEmpty() || line == "---" || line == "***") continue

        if (line.startsWith("# ")) {
            if (headline.isBlank()) {
                headline = line.removePrefix("# ").trim()
            }
            continue
        }

        if (line.startsWith("## ") || line.startsWith("### ")) {
            flushSection()
            val title = line.trimStart('#').trim()
            currentTitle = title
            currentWarning = title.contains("upgrade", ignoreCase = true) ||
                title.contains("warning", ignoreCase = true) ||
                title.contains("important", ignoreCase = true) ||
                title.contains("note", ignoreCase = true)
            continue
        }

        // Extract compact APK metadata pills from summary line (ABI / Size / Build)
        if (sections.isEmpty() && currentTitle.isBlank() &&
            (line.contains("arm64", ignoreCase = true) || line.contains("Build", ignoreCase = true) || line.contains("Size:", ignoreCase = true))
        ) {
            Regex("arm64-v8a|armeabi-v7a|universal", RegexOption.IGNORE_CASE).find(line)?.let {
                metaChips.add(it.value)
            }
            Regex("Size:\\s*`?([0-9.]+\\s*[KMG]B?)`?", RegexOption.IGNORE_CASE).find(line)?.let {
                metaChips.add("Size ${it.groupValues[1]}")
            }
            Regex("Build\\s*`?([a-zA-Z0-9]{5,12})`?", RegexOption.IGNORE_CASE).find(line)?.let {
                metaChips.add("Build ${it.groupValues[1]}")
            }
            if (line.contains("Release-Signed", ignoreCase = true)) {
                metaChips.add("Release-Signed")
            }
            if (metaChips.isNotEmpty()) continue
        }

        if (line.startsWith("- ") || line.startsWith("* ") || line.startsWith("• ")) {
            currentBullets.add(line.substring(2).trim())
        } else {
            currentParagraphs.add(line)
        }
    }
    flushSection()

    if (sections.isEmpty() && raw.isNotBlank()) {
        sections.add(
            ReleaseNoteSection(
                title = "Release Notes",
                isWarning = false,
                bullets = emptyList(),
                paragraphs = listOf(raw.trim())
            )
        )
    }

    return ParsedReleaseNotes(
        headline = headline,
        metaChips = metaChips.toList(),
        sections = sections
    )
}

private fun renderInlineMarkdown(input: String): AnnotatedString {
    return buildAnnotatedString {
        var i = 0
        val n = input.length
        while (i < n) {
            when {
                input.startsWith("**", i) -> {
                    val end = input.indexOf("**", i + 2)
                    if (end > i + 2) {
                        withStyle(
                            SpanStyle(
                                fontWeight = FontWeight.Bold,
                                color = GalxColors.StarlightText
                            )
                        ) {
                            append(input.substring(i + 2, end))
                        }
                        i = end + 2
                    } else {
                        append(input[i])
                        i++
                    }
                }
                input[i] == '`' -> {
                    val end = input.indexOf('`', i + 1)
                    if (end > i + 1) {
                        withStyle(
                            SpanStyle(
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.SemiBold,
                                color = GalxColors.NebulaCyan,
                                background = GalxColors.NebulaCyan.copy(alpha = 0.12f)
                            )
                        ) {
                            append(" ${input.substring(i + 1, end)} ")
                        }
                        i = end + 1
                    } else {
                        append(input[i])
                        i++
                    }
                }
                else -> {
                    append(input[i])
                    i++
                }
            }
        }
    }
}

@Composable
private fun StorageSheetContent(
    stats: StorageStats,
    isClearing: Boolean,
    onClearCache: () -> Unit,
    onOpenOffline: () -> Unit,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        MeSheetHeader(
            title = "Storage & Cache",
            subtitle = "Total app media footprint: ${GalxMaintenanceManager.formatBytesReadable(stats.totalBytes)}",
            onClose = onClose
        )

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GlassCard(
                modifier = Modifier.weight(1f),
                cornerRadius = 16.dp,
                accent = Color(0xFFC4B5FD)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Offline Downloads",
                        fontFamily = BodyFontFamily,
                        fontSize = 11.5.sp,
                        color = GalxColors.MutedStarText
                    )
                    Text(
                        text = GalxMaintenanceManager.formatBytesReadable(stats.downloadsBytes),
                        fontFamily = BodyFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = Color(0xFFC4B5FD)
                    )
                }
            }
            GlassCard(
                modifier = Modifier.weight(1f),
                cornerRadius = 16.dp,
                accent = Color(0xFF34D399)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Image Cache",
                        fontFamily = BodyFontFamily,
                        fontSize = 11.5.sp,
                        color = GalxColors.MutedStarText
                    )
                    Text(
                        text = GalxMaintenanceManager.formatBytesReadable(stats.imageCacheBytes),
                        fontFamily = BodyFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = Color(0xFF34D399)
                    )
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            LiquidButton(
                text = if (isClearing) "Clearing..." else "Clear Cache",
                icon = Icons.Rounded.CleaningServices,
                primary = true,
                onClick = { if (!isClearing) onClearCache() },
                modifier = Modifier.weight(1f)
            )
            LiquidButton(
                text = "Manage Offline",
                primary = false,
                onClick = onOpenOffline,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun BackupSheetContent(
    onExport: () -> Unit,
    onImport: () -> Unit,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        MeSheetHeader(
            title = "Backup & Restore",
            subtitle = "Save or restore your Saved list, Watch History, Search History & preferences",
            onClose = onClose
        )
        GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp) {
            Text(
                text = "Export creates a clean .json backup file on your phone storage so you never lose your library if you reinstall or switch devices.",
                fontFamily = BodyFontFamily,
                fontSize = 12.5.sp,
                lineHeight = 18.sp,
                color = GalxColors.MutedStarText,
                modifier = Modifier.padding(14.dp)
            )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            LiquidButton(
                text = "Export Backup",
                icon = Icons.Rounded.Backup,
                primary = true,
                onClick = onExport,
                modifier = Modifier.weight(1f)
            )
            LiquidButton(
                text = "Restore File",
                primary = false,
                onClick = onImport,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SupportUpiSheetContent(
    onCopyUpi: () -> Unit,
    onPayAmount: (Int?) -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val qrResId = remember { GalxMaintenanceManager.resolveDrawableId(context, "upi_qr") }
    val roseAccent = Color(0xFFFB7185)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp)
            .padding(bottom = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        MeSheetHeader(
            title = "Support Developer",
            subtitle = "Buy Samir a coffee & keep GalxPlay 100% free and ad-free",
            onClose = onClose
        )

        // UPI QR Code Showcase
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = if (qrResId != 0) Color.White else Color(0xFF131826),
            border = BorderStroke(1.2.dp, roseAccent.copy(alpha = 0.45f)),
            modifier = Modifier.size(210.dp)
        ) {
            if (qrResId != 0) {
                Image(
                    painter = painterResource(id = qrResId),
                    contentDescription = "UPI QR Code",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(10.dp)
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.QrCode,
                        contentDescription = null,
                        tint = roseAccent,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Scan or Tap UPI Below",
                        fontFamily = BodyFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = GalxColors.StarlightText,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Pay via GPay, PhonePe or Paytm",
                        fontFamily = BodyFontFamily,
                        fontSize = 11.sp,
                        color = GalxColors.MutedStarText,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // Copyable UPI ID pill
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFF131724),
            border = BorderStroke(0.9.dp, Color.White.copy(alpha = 0.14f)),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onCopyUpi)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "UPI ID (Tap to copy)",
                        fontFamily = BodyFontFamily,
                        fontSize = 11.sp,
                        color = GalxColors.MutedStarText
                    )
                    Text(
                        text = GalxMaintenanceManager.SUPPORT_UPI_ID,
                        fontFamily = BodyFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = GalxColors.StarlightText
                    )
                }
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = roseAccent.copy(alpha = 0.16f),
                    border = BorderStroke(0.8.dp, roseAccent.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = "Copy UPI ID",
                            tint = roseAccent,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "Copy",
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = roseAccent
                        )
                    }
                }
            }
        }

        // Quick Coffee Amounts
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Quick Buy a Coffee",
                fontFamily = BodyFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                color = GalxColors.MutedStarText
            )
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(30 to "☕ ₹30", 50 to "☕ ₹50", 100 to "🚀 ₹100").forEach { (amt, label) ->
                    LiquidChip(
                        text = label,
                        selected = false,
                        accent = roseAccent,
                        usePixelFont = false,
                        onClick = { onPayAmount(amt) }
                    )
                }
                LiquidChip(
                    text = "Custom",
                    selected = false,
                    accent = GalxColors.NebulaCyan,
                    usePixelFont = false,
                    onClick = { onPayAmount(null) }
                )
            }
        }

        LiquidButton(
            text = "Pay Direct via UPI App",
            icon = Icons.Rounded.LocalCafe,
            primary = true,
            onClick = { onPayAmount(null) },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun FeedbackEmailSheetContent(
    isBugReport: Boolean,
    onSent: (Boolean) -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    var subjectText by remember { mutableStateOf("") }
    var detailsText by remember { mutableStateOf("") }
    var attachedUri by remember { mutableStateOf<Uri?>(null) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) attachedUri = uri
    }

    val accent = if (isBugReport) Color(0xFFF87171) else Color(0xFFFACC15)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        MeSheetHeader(
            title = if (isBugReport) "Report a Bug" else "Suggest a New Idea",
            subtitle = "Sends directly to ${GalxMaintenanceManager.SUPPORT_EMAIL}",
            onClose = onClose
        )

        OutlinedTextField(
            value = subjectText,
            onValueChange = { subjectText = it },
            label = { Text(if (isBugReport) "Short issue title" else "Feature or idea title") },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = accent,
                unfocusedBorderColor = Color.White.copy(alpha = 0.16f),
                focusedLabelColor = accent,
                unfocusedLabelColor = GalxColors.MutedStarText,
                focusedTextColor = GalxColors.StarlightText,
                unfocusedTextColor = GalxColors.StarlightText
            ),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = detailsText,
            onValueChange = { detailsText = it },
            label = {
                Text(
                    if (isBugReport) "Describe what happened & steps to reproduce"
                    else "Explain your idea in detail"
                )
            },
            minLines = 3,
            maxLines = 6,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = accent,
                unfocusedBorderColor = Color.White.copy(alpha = 0.16f),
                focusedLabelColor = accent,
                unfocusedLabelColor = GalxColors.MutedStarText,
                focusedTextColor = GalxColors.StarlightText,
                unfocusedTextColor = GalxColors.StarlightText
            ),
            modifier = Modifier.fillMaxWidth()
        )

        // Screenshot / Image attachment card
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFF131724),
            border = BorderStroke(0.85.dp, Color.White.copy(alpha = 0.14f)),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .clickable { imagePicker.launch("image/*") }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (attachedUri != null) {
                    AsyncImage(
                        model = attachedUri,
                        contentDescription = "Attached screenshot",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Screenshot attached",
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = GalxColors.SuccessMint
                        )
                        Text(
                            text = "Tap to replace image",
                            fontFamily = BodyFontFamily,
                            fontSize = 11.5.sp,
                            color = GalxColors.MutedStarText
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.08f))
                            .clickable { attachedUri = null },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Remove image",
                            tint = GalxColors.MutedStarText,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                } else {
                    MeGlassIconBadge(icon = Icons.Rounded.AttachFile, tint = GalxColors.NebulaCyan)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Attach Screenshot / Image (Optional)",
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.5.sp,
                            color = GalxColors.StarlightText
                        )
                        Text(
                            text = "Pick an image from gallery to include with your email",
                            fontFamily = BodyFontFamily,
                            fontSize = 11.5.sp,
                            color = GalxColors.MutedStarText
                        )
                    }
                }
            }
        }

        LiquidButton(
            text = "Send via Email",
            icon = Icons.AutoMirrored.Rounded.Send,
            primary = true,
            onClick = {
                val ok = GalxMaintenanceManager.sendFeedbackEmail(
                    context = context,
                    isBugReport = isBugReport,
                    title = subjectText,
                    details = detailsText.ifBlank { subjectText },
                    attachmentUri = attachedUri
                )
                onSent(ok)
            },
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun AboutDeveloperSheetContent(
    onSupportClick: () -> Unit,
    onShareClick: () -> Unit,
    onClose: () -> Unit
) {
    val context = LocalContext.current
    val devPhotoResId = remember { GalxMaintenanceManager.resolveDrawableId(context, "dev_samir") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp)
            .padding(bottom = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        MeSheetHeader(
            title = "About Developer",
            subtitle = "The solo creator behind GalxPlay",
            onClose = onClose
        )

        // Glowing Circular Developer Portrait
        Box(
            modifier = Modifier
                .size(106.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            GalxColors.NebulaCyan.copy(alpha = 0.35f),
                            GalxColors.CosmicViolet.copy(alpha = 0.40f)
                        )
                    )
                )
                .border(
                    width = 2.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(GalxColors.NebulaCyan, Color(0xFFA78BFA))
                    ),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            if (devPhotoResId != 0) {
                Image(
                    painter = painterResource(id = devPhotoResId),
                    contentDescription = GalxMaintenanceManager.DEVELOPER_NAME,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(3.dp)
                        .clip(CircleShape)
                )
            } else {
                Text(
                    text = "SA",
                    fontFamily = BodyFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 32.sp,
                    color = GalxColors.StarlightText
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = GalxMaintenanceManager.DEVELOPER_NAME,
                fontFamily = BodyFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = GalxColors.StarlightText
            )
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = GalxColors.NebulaCyan.copy(alpha = 0.14f),
                border = BorderStroke(0.85.dp, GalxColors.NebulaCyan.copy(alpha = 0.45f))
            ) {
                Text(
                    text = "Solo Indie Android Developer · Creator of GalxPlay",
                    fontFamily = BodyFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                    color = GalxColors.NebulaCyan,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }
        }

        GlassCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Crafted with passion, precision & zero compromise.",
                    fontFamily = BodyFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = GalxColors.StarlightText
                )
                Text(
                    text = "GalxPlay is designed and engineered solo to deliver a cinematic, ultra-smooth, 100% ad-free streaming and offline media experience. Every pixel, gesture, and animation is built with care for movie and series lovers who deserve a clean, reliable player without bloat.",
                    fontFamily = BodyFontFamily,
                    fontSize = 12.5.sp,
                    lineHeight = 19.sp,
                    color = GalxColors.MutedStarText
                )
                HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "GalxPlay v${BuildConfig.VERSION_NAME}",
                        fontFamily = BodyFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                        color = GalxColors.StarlightText
                    )
                    Text(
                        text = "Made with ❤️ in India",
                        fontFamily = BodyFontFamily,
                        fontSize = 12.sp,
                        color = GalxColors.MutedStarText
                    )
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            LiquidButton(
                text = "Buy a Coffee",
                icon = Icons.Rounded.Favorite,
                primary = true,
                onClick = onSupportClick,
                modifier = Modifier.weight(1f)
            )
            LiquidButton(
                text = "Share App",
                icon = Icons.Rounded.Share,
                primary = false,
                onClick = onShareClick,
                modifier = Modifier.weight(1f)
            )
        }
    }
}


@Composable
private fun DohSelectionSheetContent(
    selected: DohMode,
    onSelect: (DohMode) -> Unit,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Private DNS (DoH)",
                    fontFamily = BodyFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp,
                    color = GalxColors.StarlightText
                )
                Text(
                    text = "Encrypt DNS queries & bypass ISP blocks on mobile data",
                    fontFamily = BodyFontFamily,
                    fontSize = 12.5.sp,
                    color = GalxColors.MutedStarText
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

        DohMode.entries.forEach { mode ->
            val isSelected = mode == selected
            val accent = if (mode == DohMode.SYSTEM) Color(0xFF94A3B8) else Color(0xFF34D399)
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (isSelected) accent.copy(alpha = 0.16f) else Color(0xFF111626),
                border = BorderStroke(
                    width = if (isSelected) 1.2.dp else 0.8.dp,
                    color = if (isSelected) accent.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.08f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onSelect(mode) }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 13.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = mode.label,
                                fontFamily = BodyFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.5.sp,
                                color = GalxColors.StarlightText
                            )
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = accent.copy(alpha = 0.14f),
                                border = BorderStroke(0.75.dp, accent.copy(alpha = 0.45f))
                            ) {
                                Text(
                                    text = mode.badge,
                                    fontFamily = BodyFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 10.sp,
                                    color = accent,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = mode.subtitle,
                            fontFamily = BodyFontFamily,
                            fontSize = 12.sp,
                            color = GalxColors.MutedStarText
                        )
                    }
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Selected",
                            tint = accent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StreamQualitySheetContent(
    selected: String,
    onSelect: (String) -> Unit,
    onClose: () -> Unit
) {
    val options = listOf(
        Triple("Auto", "AUTO", "Automatically match your connection speed"),
        Triple("1080p", "FHD", "Crisp Full HD streaming when available"),
        Triple("720p", "HD", "Balanced clarity & mobile data usage"),
        Triple("480p", "SD", "Fast loading on slow or limited networks")
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Default Stream Quality",
                    fontFamily = BodyFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp,
                    color = GalxColors.StarlightText
                )
                Text(
                    text = "Choose preferred target resolution for playback",
                    fontFamily = BodyFontFamily,
                    fontSize = 12.5.sp,
                    color = GalxColors.MutedStarText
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

        options.forEach { (value, badge, desc) ->
            val isSelected = value.equals(selected, ignoreCase = true)
            val accent = GalxColors.NebulaCyan
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (isSelected) accent.copy(alpha = 0.16f) else Color(0xFF111626),
                border = BorderStroke(
                    width = if (isSelected) 1.2.dp else 0.8.dp,
                    color = if (isSelected) accent.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.08f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onSelect(value) }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 13.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = value,
                                fontFamily = BodyFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.5.sp,
                                color = GalxColors.StarlightText
                            )
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = accent.copy(alpha = 0.14f),
                                border = BorderStroke(0.75.dp, accent.copy(alpha = 0.45f))
                            ) {
                                Text(
                                    text = badge,
                                    fontFamily = BodyFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 10.sp,
                                    color = accent,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = desc,
                            fontFamily = BodyFontFamily,
                            fontSize = 12.sp,
                            color = GalxColors.MutedStarText
                        )
                    }
                    if (isSelected) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Selected",
                            tint = accent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
    }
}
