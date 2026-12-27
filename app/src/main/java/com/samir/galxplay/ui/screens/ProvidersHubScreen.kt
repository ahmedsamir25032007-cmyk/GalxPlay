package com.samir.galxplay.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.samir.galxplay.engine.DeepProviderTestReport
import com.samir.galxplay.engine.DeepTestStepState
import com.samir.galxplay.engine.DeepTestStepStatus
import com.samir.galxplay.engine.RepoCatalogProvider
import com.samir.galxplay.engine.SavedRepoSource
import com.samir.galxplay.engine.StoredProviderMeta
import com.samir.galxplay.ui.theme.BodyFontFamily
import com.samir.galxplay.ui.theme.GalxColors
import java.net.URI
import kotlin.math.abs

private val CoralDanger = Color(0xFFF87171)
private val RoseAdultPink = Color(0xFFFF4D8D)
private val RoseAdultGlow = Color(0xFFFF85B3)

private enum class ProviderRegionFilter(val label: String) {
    ALL("All"),
    INDIA("India"),
    ANIME("Anime"),
    GLOBAL("Global")
}

private fun classifyProviderRegion(id: String, name: String, baseUrl: String, isNsfw: Boolean): ProviderRegionFilter {
    if (isNsfw) return ProviderRegionFilter.GLOBAL
    val hay = "$id $name $baseUrl".lowercase()
    return when {
        listOf("hindi", "desire", "moviesdrive", "bollywood", "tamil", "telugu", "vegmovies", "hdhub", "hdplay", "pvrplay", "vegamovies", "katmovie", "filmy").any { it in hay } -> ProviderRegionFilter.INDIA
        listOf("anime", "ani", "nyaa", "kiss", "zoro", "hianime", "9anime", "gogo").any { it in hay } -> ProviderRegionFilter.ANIME
        else -> ProviderRegionFilter.GLOBAL
    }
}

private enum class ProviderFilterTab(val label: String) {
    ALL("All"),
    INSTALLED("Installed"),
    AVAILABLE("Available"),
    ADULT_18("18+")
}

private const val SOURCE_ALL = "__ALL__"
private const val SOURCE_LOCAL = "__LOCAL__"
private const val OFFICIAL_PROVIDER_REPO_URL =
    "https://raw.githubusercontent.com/ahmedsamir25032007-cmyk/galxplay-providers/main/repo.json"

private data class AvailableCatalogEntry(
    val repoUrl: String,
    val repoName: String,
    val catalog: RepoCatalogProvider
) {
    val uniqueKey: String get() = "$repoUrl|${catalog.id}|${catalog.scriptUrl}"
}

@Composable
fun ProvidersHubScreen(
    providers: List<StoredProviderMeta>,
    savedRepos: List<SavedRepoSource>,
    activeProviderId: String?,
    testingProviderId: String?,
    installingCatalogKey: String?,
    isBusy: Boolean,
    isSyncing: Boolean,
    batchTestProgress: String?,
    activeTestReport: DeepProviderTestReport?,
    onBack: () -> Unit,
    onImportJsClick: () -> Unit,
    onInstallFromUrl: (String) -> Unit,
    onInstallFromCatalog: (repoUrl: String, entry: RepoCatalogProvider) -> Unit,
    onSyncRepos: () -> Unit,
    onRemoveSavedRepo: (String) -> Unit,
    onSelectProvider: (String) -> Unit,
    onTestProvider: (String) -> Unit,
    onTestAllProviders: () -> Unit,
    onDismissTestReport: () -> Unit,
    onSaveDomainOverride: (String, String) -> Unit,
    onUninstallProvider: (String) -> Unit
) {
    val context = LocalContext.current
    val hasOfficialRepo = remember(savedRepos) {
        savedRepos.any { repo ->
            repo.url.contains("galxplay-providers", ignoreCase = true) ||
                repo.name.equals("GalxPlay Official Providers", ignoreCase = true)
        }
    }
    var selectedSourceKey by remember { mutableStateOf(SOURCE_ALL) }
    var activeFilter by remember { mutableStateOf(ProviderFilterTab.ALL) }
    var activeRegionFilter by remember { mutableStateOf(ProviderRegionFilter.ALL) }
    var isAdultUnlocked by remember { mutableStateOf(false) }
    var showAdultGateDialog by remember { mutableStateOf(false) }
    var showSourceMenu by remember { mutableStateOf(false) }
    var showAddRepoDialog by remember { mutableStateOf(false) }
    var repoUrlInput by remember { mutableStateOf("") }
    var settingsProvider by remember { mutableStateOf<StoredProviderMeta?>(null) }
    var domainInput by remember { mutableStateOf("") }

    val effectiveSourceKey = remember(selectedSourceKey, savedRepos) {
        when {
            selectedSourceKey == SOURCE_ALL || selectedSourceKey == SOURCE_LOCAL -> selectedSourceKey
            savedRepos.any { it.url == selectedSourceKey } -> selectedSourceKey
            else -> SOURCE_ALL
        }
    }

    val installedById = remember(providers) { providers.associateBy { it.id } }
    val installedSourceUrls = remember(providers) { providers.mapNotNull { it.sourceUrl }.toSet() }

    val allAvailableEntries = remember(savedRepos, installedById, installedSourceUrls) {
        val seen = linkedSetOf<String>()
        buildList {
            for (repo in savedRepos) {
                for (entry in repo.providers) {
                    if (entry.isManga) continue
                    val alreadyInstalled = entry.id in installedById || entry.scriptUrl in installedSourceUrls
                    if (alreadyInstalled) continue
                    val dedupKey = "${entry.id}|${entry.scriptUrl}"
                    if (seen.add(dedupKey)) {
                        add(
                            AvailableCatalogEntry(
                                repoUrl = repo.url,
                                repoName = repo.name,
                                catalog = entry
                            )
                        )
                    }
                }
            }
        }
    }

    val filteredInstalled = remember(providers, effectiveSourceKey, savedRepos) {
        val videoOnly = providers.filter { !it.isManga }
        val list = when (effectiveSourceKey) {
            SOURCE_ALL -> videoOnly
            SOURCE_LOCAL -> videoOnly.filter { it.repoUrl.isNullOrBlank() }
            else -> {
                val repo = savedRepos.firstOrNull { it.url == effectiveSourceKey }
                val repoIds = repo?.providers?.map { it.id }?.toSet().orEmpty()
                val repoScriptUrls = repo?.providers?.map { it.scriptUrl }?.toSet().orEmpty()
                videoOnly.filter { p ->
                    p.repoUrl == effectiveSourceKey ||
                        p.id in repoIds ||
                        (p.sourceUrl != null && p.sourceUrl in repoScriptUrls)
                }
            }
        }
        list.sortedWith(
            compareByDescending<StoredProviderMeta> { it.id == activeProviderId }
                .thenBy { it.name.lowercase() }
        )
    }

    val filteredAvailable = remember(allAvailableEntries, effectiveSourceKey) {
        when (effectiveSourceKey) {
            SOURCE_ALL -> allAvailableEntries
            SOURCE_LOCAL -> emptyList()
            else -> allAvailableEntries.filter { it.repoUrl == effectiveSourceKey }
        }.sortedBy { it.catalog.name.lowercase() }
    }

    val sfwInstalled = remember(filteredInstalled) { filteredInstalled.filter { !it.effectiveNsfw } }
    val nsfwInstalled = remember(filteredInstalled) { filteredInstalled.filter { it.effectiveNsfw } }
    val sfwAvailable = remember(filteredAvailable) { filteredAvailable.filter { !it.catalog.effectiveNsfw } }
    val nsfwAvailable = remember(filteredAvailable) { filteredAvailable.filter { it.catalog.effectiveNsfw } }

    val shownInstalled = remember(sfwInstalled, nsfwInstalled, activeFilter, activeRegionFilter, isAdultUnlocked) {
        val base = when (activeFilter) {
            ProviderFilterTab.AVAILABLE -> emptyList()
            ProviderFilterTab.ADULT_18 -> if (isAdultUnlocked) nsfwInstalled else emptyList()
            else -> sfwInstalled
        }
        if (activeFilter == ProviderFilterTab.ALL && activeRegionFilter != ProviderRegionFilter.ALL) {
            base.filter { classifyProviderRegion(it.id, it.name, it.effectiveBaseUrl, it.effectiveNsfw) == activeRegionFilter }
        } else {
            base
        }
    }
    val shownAvailable = remember(sfwAvailable, nsfwAvailable, activeFilter, activeRegionFilter, isAdultUnlocked) {
        val base = when (activeFilter) {
            ProviderFilterTab.INSTALLED -> emptyList()
            ProviderFilterTab.ADULT_18 -> if (isAdultUnlocked) nsfwAvailable else emptyList()
            else -> sfwAvailable
        }
        val activeOnly = base.filterNot { it.catalog.disabled }
        if (activeFilter == ProviderFilterTab.ALL && activeRegionFilter != ProviderRegionFilter.ALL) {
            activeOnly.filter { classifyProviderRegion(it.catalog.id, it.catalog.name, it.catalog.scriptUrl, it.catalog.effectiveNsfw) == activeRegionFilter }
        } else {
            activeOnly
        }
    }

    val sfwTotalCount = sfwInstalled.size + sfwAvailable.size
    val nsfwTotalCount = nsfwInstalled.size + nsfwAvailable.size
    val totalCountForSource = if (activeFilter == ProviderFilterTab.ADULT_18 && isAdultUnlocked) nsfwTotalCount else sfwTotalCount
    val activeSourceTitle = remember(effectiveSourceKey, savedRepos) {
        when (effectiveSourceKey) {
            SOURCE_ALL -> if (savedRepos.size == 1) savedRepos.first().name else "All sources"
            SOURCE_LOCAL -> "Built-in & Local"
            else -> savedRepos.firstOrNull { it.url == effectiveSourceKey }?.name ?: "All sources"
        }
    }
    val activeSourceSub = remember(effectiveSourceKey, savedRepos, providers) {
        when (effectiveSourceKey) {
            SOURCE_ALL -> {
                if (savedRepos.isEmpty()) "Built-in & local scripts"
                else "${savedRepos.size} saved repo(s) · auto-sync active"
            }
            SOURCE_LOCAL -> "Bundled & imported .js files"
            else -> {
                val repo = savedRepos.firstOrNull { it.url == effectiveSourceKey }
                val ver = repo?.version?.takeIf { it.isNotBlank() }?.let { "v$it · " }.orEmpty()
                "$ver${repo?.providers?.size ?: 0} catalog sources"
            }
        }
    }

    val syncSpinTransition = rememberInfiniteTransition(label = "sync_spin")
    val syncRotation by syncSpinTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sync_rot"
    )

    // --- 18+ Age Verification Gate Modal ---
    if (showAdultGateDialog) {
        AlertDialog(
            onDismissRequest = { showAdultGateDialog = false },
            containerColor = Color(0xFF120C18),
            shape = RoundedCornerShape(24.dp),
            icon = {
                Surface(
                    shape = CircleShape,
                    color = RoseAdultPink.copy(alpha = 0.18f),
                    border = BorderStroke(1.2.dp, RoseAdultPink.copy(alpha = 0.65f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = RoseAdultPink,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "18+ ONLY",
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = RoseAdultGlow
                        )
                    }
                }
            },
            title = {
                Text(
                    text = "Age Verification Required",
                    fontFamily = BodyFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = GalxColors.StarlightText
                )
            },
            text = {
                Text(
                    text = "The 18+ Adult Vault contains sexually explicit providers (Hentai & Adult Video). They are never auto-installed and remain hidden until you manually install them here.\n\nAre you 18 years of age or older?",
                    fontFamily = BodyFontFamily,
                    fontSize = 13.sp,
                    color = GalxColors.MutedStarText
                )
            },
            dismissButton = {
                TextButton(onClick = { showAdultGateDialog = false }) {
                    Text(
                        text = "Cancel",
                        fontFamily = BodyFontFamily,
                        fontWeight = FontWeight.Medium,
                        color = GalxColors.MutedStarText
                    )
                }
            },
            confirmButton = {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = RoseAdultPink.copy(alpha = 0.22f),
                    border = BorderStroke(1.dp, RoseAdultPink.copy(alpha = 0.75f)),
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            showAdultGateDialog = false
                            isAdultUnlocked = true
                            activeFilter = ProviderFilterTab.ADULT_18
                        }
                ) {
                    Text(
                        text = "I am 18+ · Unlock",
                        fontFamily = BodyFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = RoseAdultGlow,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                    )
                }
            }
        )
    }

    // --- Deep Testing Live Modal ---
    if (activeTestReport != null) {
        ProviderDeepTestDialog(
            report = activeTestReport,
            batchProgress = batchTestProgress,
            onRetest = { onTestProvider(activeTestReport.providerId) },
            onDismiss = onDismissTestReport
        )
    }

    // --- Add Repo / Manage Repos Dialog ---
    if (showAddRepoDialog) {
        AddRepoSourceDialog(
            repoUrlInput = repoUrlInput,
            onUrlChange = { repoUrlInput = it },
            savedRepos = savedRepos,
            isBusy = isBusy || isSyncing,
            onDismiss = { if (!isBusy) showAddRepoDialog = false },
            onConfirmAdd = {
                val trimmed = repoUrlInput.trim()
                if (trimmed.isNotEmpty()) {
                    showAddRepoDialog = false
                    repoUrlInput = ""
                    onInstallFromUrl(trimmed)
                }
            },
            onRemoveSavedRepo = onRemoveSavedRepo
        )
    }

    // --- Provider Settings / Domain Override Dialog ---
    settingsProvider?.let { editing ->
        ProviderSettingsDialog(
            provider = editing,
            domainInput = domainInput,
            onDomainChange = { domainInput = it },
            isBusy = isBusy,
            onDismiss = { if (!isBusy) settingsProvider = null },
            onResetDefault = {
                settingsProvider = null
                onSaveDomainOverride(editing.id, "")
            },
            onSave = {
                settingsProvider = null
                onSaveDomainOverride(editing.id, domainInput.trim())
            }
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF070A12),
                        GalxColors.DeepSpace,
                        Color(0xFF05070E)
                    )
                )
            )
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Top Header Bar
            item(key = "header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlassIconAction(
                        icon = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        onClick = onBack
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Providers",
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            color = GalxColors.StarlightText
                        )
                        Text(
                            text = "${sfwInstalled.size} installed · ${sfwAvailable.size} available" + if (nsfwTotalCount > 0) " · $nsfwTotalCount in 18+" else "",
                            fontFamily = BodyFontFamily,
                            fontSize = 12.sp,
                            color = GalxColors.MutedStarText
                        )
                    }
                    GlassIconAction(
                        icon = Icons.Rounded.FolderOpen,
                        contentDescription = "Import .js",
                        tint = GalxColors.CosmicViolet,
                        enabled = !isBusy,
                        onClick = onImportJsClick
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    GlassIconAction(
                        icon = Icons.Rounded.Refresh,
                        contentDescription = "Sync repos",
                        tint = GalxColors.NebulaCyan,
                        enabled = !isBusy && !isSyncing,
                        iconModifier = if (isSyncing) Modifier.rotate(syncRotation) else Modifier,
                        onClick = onSyncRepos
                    )
                }
            }

            // 1b. Highlighted Official Providers Setup Banner (shown until official repo is added)
            if (!hasOfficialRepo) {
                
                item(key = "official_repo_guide") {
                    OfficialRepoGuideBanner(
                        isBusy = isBusy || isSyncing,
                        onQuickAdd = { onInstallFromUrl(OFFICIAL_PROVIDER_REPO_URL) },
                        onCopyLink = {
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                            cm?.setPrimaryClip(ClipData.newPlainText("GalxPlay Official Repo", OFFICIAL_PROVIDER_REPO_URL))
                            Toast.makeText(context, "Official repo link copied", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }

            // 2. Provider Source Switcher + Add Repo Button
            item(key = "source_switcher") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Provider source",
                        fontFamily = BodyFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                        color = GalxColors.MutedStarText,
                        modifier = Modifier.padding(start = 2.dp)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = GalxColors.GlassFill,
                                border = BorderStroke(1.dp, GalxColors.GlassBorderTop),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable { showSourceMenu = true }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(RoundedCornerShape(11.dp))
                                            .background(GalxColors.NebulaCyan.copy(alpha = 0.14f))
                                            .border(
                                                1.dp,
                                                GalxColors.NebulaCyan.copy(alpha = 0.35f),
                                                RoundedCornerShape(11.dp)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.AccountTree,
                                            contentDescription = null,
                                            tint = GalxColors.NebulaCyan,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = activeSourceTitle,
                                            fontFamily = BodyFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 14.sp,
                                            color = GalxColors.StarlightText,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = activeSourceSub,
                                            fontFamily = BodyFontFamily,
                                            fontSize = 11.sp,
                                            color = GalxColors.MutedStarText,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Rounded.KeyboardArrowDown,
                                        contentDescription = "Switch source",
                                        tint = GalxColors.MutedStarText,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            DropdownMenu(
                                expanded = showSourceMenu,
                                onDismissRequest = { showSourceMenu = false },
                                containerColor = Color(0xFF121622)
                            ) {
                                DropdownMenuItem(
                                    text = {
                                        Column {
                                            Text(
                                                text = "All sources",
                                                fontFamily = BodyFontFamily,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 14.sp,
                                                color = if (effectiveSourceKey == SOURCE_ALL) GalxColors.NebulaCyan else GalxColors.StarlightText
                                            )
                                            Text(
                                                text = "${providers.size + allAvailableEntries.size} total providers",
                                                fontFamily = BodyFontFamily,
                                                fontSize = 11.sp,
                                                color = GalxColors.MutedStarText
                                            )
                                        }
                                    },
                                    onClick = {
                                        selectedSourceKey = SOURCE_ALL
                                        showSourceMenu = false
                                    }
                                )
                                savedRepos.forEach { repo ->
                                    DropdownMenuItem(
                                        text = {
                                            Column {
                                                Text(
                                                    text = repo.name,
                                                    fontFamily = BodyFontFamily,
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 14.sp,
                                                    color = if (effectiveSourceKey == repo.url) GalxColors.NebulaCyan else GalxColors.StarlightText
                                                )
                                                Text(
                                                    text = buildString {
                                                        if (repo.version.isNotBlank()) append("v${repo.version} · ")
                                                        append("${repo.providers.size} providers")
                                                    },
                                                    fontFamily = BodyFontFamily,
                                                    fontSize = 11.sp,
                                                    color = GalxColors.MutedStarText
                                                )
                                            }
                                        },
                                        onClick = {
                                            selectedSourceKey = repo.url
                                            showSourceMenu = false
                                        }
                                    )
                                }
                                DropdownMenuItem(
                                    text = {
                                        Column {
                                            Text(
                                                text = "Built-in & Local",
                                                fontFamily = BodyFontFamily,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 14.sp,
                                                color = if (effectiveSourceKey == SOURCE_LOCAL) GalxColors.NebulaCyan else GalxColors.StarlightText
                                            )
                                            Text(
                                                text = "Bundled or manually imported .js",
                                                fontFamily = BodyFontFamily,
                                                fontSize = 11.sp,
                                                color = GalxColors.MutedStarText
                                            )
                                        }
                                    },
                                    onClick = {
                                        selectedSourceKey = SOURCE_LOCAL
                                        showSourceMenu = false
                                    }
                                )
                            }
                        }

                        // Add Repo '+' square glass button
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = GalxColors.NebulaCyan.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, GalxColors.NebulaCyan.copy(alpha = 0.42f)),
                            modifier = Modifier
                                .size(58.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .clickable(enabled = !isBusy) { showAddRepoDialog = true }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = "Add Repo",
                                    tint = GalxColors.NebulaCyan,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 3. Section Heading + Filter Chips + Test All
            item(key = "filter_bar") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Providers",
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 18.sp,
                            color = GalxColors.StarlightText
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = CircleShape,
                            color = GalxColors.NebulaCyan.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, GalxColors.NebulaCyan.copy(alpha = 0.30f))
                        ) {
                            Text(
                                text = totalCountForSource.toString(),
                                fontFamily = BodyFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp,
                                color = GalxColors.NebulaCyan,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                            )
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        if (providers.isNotEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = GalxColors.GlassFillStrong,
                                border = BorderStroke(1.dp, GalxColors.CosmicViolet.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable(enabled = !isBusy && testingProviderId == null) {
                                        onTestAllProviders()
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Science,
                                        contentDescription = null,
                                        tint = GalxColors.CosmicViolet,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = batchTestProgress ?: "Test All",
                                        fontFamily = BodyFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 12.sp,
                                        color = GalxColors.StarlightText
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val counts = mapOf(
                            ProviderFilterTab.ALL to sfwTotalCount,
                            ProviderFilterTab.INSTALLED to sfwInstalled.size,
                            ProviderFilterTab.AVAILABLE to sfwAvailable.size,
                            ProviderFilterTab.ADULT_18 to nsfwTotalCount
                        )
                        ProviderFilterTab.entries.forEach { tab ->
                            val selected = activeFilter == tab
                            val isAdultTab = tab == ProviderFilterTab.ADULT_18
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = when {
                                    isAdultTab && selected -> RoseAdultPink.copy(alpha = 0.26f)
                                    isAdultTab -> RoseAdultPink.copy(alpha = 0.13f)
                                    selected -> GalxColors.NebulaCyan.copy(alpha = 0.16f)
                                    else -> GalxColors.GlassFill
                                },
                                border = BorderStroke(
                                    width = if (isAdultTab && selected) 1.3.dp else 1.dp,
                                    color = when {
                                        isAdultTab && selected -> RoseAdultPink.copy(alpha = 0.90f)
                                        isAdultTab -> RoseAdultPink.copy(alpha = 0.52f)
                                        selected -> GalxColors.NebulaCyan.copy(alpha = 0.55f)
                                        else -> GalxColors.GlassBorderMid
                                    }
                                ),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        if (isAdultTab && !isAdultUnlocked) {
                                            showAdultGateDialog = true
                                        } else {
                                            activeFilter = tab
                                        }
                                    }
                            ) {
                                if (isAdultTab) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isAdultUnlocked) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                                            contentDescription = "18+ Vault",
                                            tint = if (selected) RoseAdultGlow else RoseAdultPink,
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = if (isAdultUnlocked) "18+ ($nsfwTotalCount)" else "18+",
                                            fontFamily = BodyFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp,
                                            color = if (selected) RoseAdultGlow else RoseAdultPink
                                        )
                                    }
                                } else {
                                    Text(
                                        text = "${tab.label} (${counts[tab] ?: 0})",
                                        fontFamily = BodyFontFamily,
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                        fontSize = 12.sp,
                                        color = if (selected) GalxColors.NebulaCyan else GalxColors.MutedStarText,
                                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3a. Quick Region / Category Filter Chips (always visible on All tab)
            if (activeFilter == ProviderFilterTab.ALL) {
                item(key = "region_filter_chips") {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(ProviderRegionFilter.entries) { region ->
                            val selected = activeRegionFilter == region
                            val chipAccent = when (region) {
                                ProviderRegionFilter.INDIA -> Color(0xFFF59E0B)
                                ProviderRegionFilter.ANIME -> Color(0xFFC084FC)
                                ProviderRegionFilter.GLOBAL -> GalxColors.NebulaCyan
                                ProviderRegionFilter.ALL -> GalxColors.SuccessMint
                            }
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = if (selected) chipAccent.copy(alpha = 0.20f) else Color(0xFF101628),
                                border = BorderStroke(
                                    width = if (selected) 1.1.dp else 0.75.dp,
                                    color = if (selected) chipAccent.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.08f)
                                ),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .clickable { activeRegionFilter = region }
                            ) {
                                Text(
                                    text = region.label,
                                    fontFamily = BodyFontFamily,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 12.sp,
                                    color = if (selected) chipAccent else GalxColors.MutedStarText,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 3b. Unlocked 18+ Vault Banner
            if (activeFilter == ProviderFilterTab.ADULT_18 && isAdultUnlocked) {
                item(key = "adult_vault_banner") {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = RoseAdultPink.copy(alpha = 0.11f),
                        border = BorderStroke(1.dp, RoseAdultPink.copy(alpha = 0.38f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = RoseAdultPink,
                                modifier = Modifier.size(18.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "18+ Adult Vault Unlocked",
                                    fontFamily = BodyFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    color = RoseAdultGlow
                                )
                                Text(
                                    text = "Manual install only · Installed 18+ sources appear at the bottom of Home switcher",
                                    fontFamily = BodyFontFamily,
                                    fontSize = 11.sp,
                                    color = GalxColors.MutedStarText
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color(0x44000000),
                                border = BorderStroke(1.dp, RoseAdultPink.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        isAdultUnlocked = false
                                        activeFilter = ProviderFilterTab.ALL
                                    }
                            ) {
                                Text(
                                    text = "Lock",
                                    fontFamily = BodyFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.sp,
                                    color = RoseAdultGlow,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 4. Empty state if nothing matches
            if (shownInstalled.isEmpty() && shownAvailable.isEmpty()) {
                item(key = "empty_state") {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = GalxColors.GlassFill,
                        border = BorderStroke(1.dp, GalxColors.GlassBorderMid),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Extension,
                                contentDescription = null,
                                tint = GalxColors.MutedStarText,
                                modifier = Modifier.size(34.dp)
                            )
                            Text(
                                text = when (activeFilter) {
                                    ProviderFilterTab.AVAILABLE -> "All providers from this source are installed"
                                    ProviderFilterTab.INSTALLED -> "No installed providers in this source"
                                    ProviderFilterTab.ADULT_18 -> "No 18+ providers in this source yet — sync repo to refresh"
                                    ProviderFilterTab.ALL -> "No providers added yet"
                                },
                                fontFamily = BodyFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp,
                                color = GalxColors.StarlightText
                            )
                            Text(
                                text = "Tap + to add a repository URL (all providers install automatically) or import a local .js script.",
                                fontFamily = BodyFontFamily,
                                fontSize = 12.sp,
                                color = GalxColors.MutedStarText
                            )
                        }
                    }
                }
            }

            // 5. Installed Provider Cards
            items(
                items = shownInstalled,
                key = { "inst_${it.id}" }
            ) { meta ->
                InstalledProviderCard(
                    meta = meta,
                    isActive = meta.id == activeProviderId,
                    isTesting = testingProviderId == meta.id,
                    isBusy = isBusy,
                    onSelect = { onSelectProvider(meta.id) },
                    onTest = { onTestProvider(meta.id) },
                    onSettings = {
                        settingsProvider = meta
                        domainInput = meta.baseUrlOverride.orEmpty()
                    },
                    onUninstall = { onUninstallProvider(meta.id) }
                )
            }

            // 6. Available (Uninstalled) Provider Cards
            if (shownAvailable.isNotEmpty()) {
                if (shownInstalled.isNotEmpty() && (activeFilter == ProviderFilterTab.ALL || activeFilter == ProviderFilterTab.ADULT_18)) {
                    item(key = "available_divider") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Available to install (${shownAvailable.size})",
                                fontFamily = BodyFontFamily,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp,
                                color = GalxColors.MutedStarText
                            )
                            HorizontalDivider(
                                modifier = Modifier.weight(1f),
                                color = GalxColors.GlassBorderMid
                            )
                        }
                    }
                }

                items(
                    items = shownAvailable,
                    key = { "avail_${it.uniqueKey}" }
                ) { item ->
                    val installKey = "${item.repoUrl}|${item.catalog.id}"
                    AvailableProviderCard(
                        entry = item,
                        isInstalling = installingCatalogKey == installKey,
                        isBusy = isBusy,
                        onInstall = { onInstallFromCatalog(item.repoUrl, item.catalog) }
                    )
                }
            }
        }
    }
}

@Composable
private fun InstalledProviderCard(
    meta: StoredProviderMeta,
    isActive: Boolean,
    isTesting: Boolean,
    isBusy: Boolean,
    onSelect: () -> Unit,
    onTest: () -> Unit,
    onSettings: () -> Unit,
    onUninstall: () -> Unit
) {
    val borderBrush = if (isActive) {
        Brush.linearGradient(
            colors = listOf(
                GalxColors.NebulaCyan.copy(alpha = 0.75f),
                GalxColors.CosmicViolet.copy(alpha = 0.45f)
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                GalxColors.GlassBorderTop,
                GalxColors.GlassBorderBottom
            )
        )
    }

    val cardBg = if (isActive) {
        Color(0xF0121926)
    } else {
        GalxColors.GlassFill
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = cardBg,
        border = BorderStroke(if (isActive) 1.3.dp else 1.dp, borderBrush),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable { onSelect() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Row: Avatar + Title/Meta + Health Status Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                ProviderAvatar(
                    id = meta.id,
                    name = meta.name,
                    iconUrl = meta.iconUrl,
                    baseUrl = meta.effectiveBaseUrl
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Text(
                            text = meta.name,
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = GalxColors.StarlightText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Text(
                            text = "v${meta.version}",
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 11.sp,
                            color = GalxColors.MutedStarText
                        )
                        if (isActive) {
                            Surface(
                                shape = CircleShape,
                                color = GalxColors.NebulaCyan.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, GalxColors.NebulaCyan.copy(alpha = 0.45f))
                            ) {
                                Text(
                                    text = "ACTIVE",
                                    fontFamily = BodyFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.sp,
                                    color = GalxColors.NebulaCyan,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                        if (meta.deprecatedByRepo) {
                            Surface(
                                shape = CircleShape,
                                color = CoralDanger.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, CoralDanger.copy(alpha = 0.55f))
                            ) {
                                Text(
                                    text = "DEPRECATED",
                                    fontFamily = BodyFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 9.sp,
                                    color = CoralDanger,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MetaTagPill(
                            icon = Icons.Rounded.Public,
                            text = extractHostLabel(meta.effectiveBaseUrl),
                            accent = if (!meta.baseUrlOverride.isNullOrBlank()) GalxColors.WarningAmber else GalxColors.MutedStarText,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        val sourceTag = when {
                            !meta.repoName.isNullOrBlank() -> if (meta.repoName.contains("GalxPlay Official", ignoreCase = true)) "Official" else meta.repoName
                            meta.isBuiltIn -> "Built-in"
                            else -> "Local"
                        }
                        MetaTagPill(
                            icon = Icons.Rounded.AccountTree,
                            text = sourceTag,
                            accent = GalxColors.MutedStarText
                        )
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                HealthStatusPill(
                    isTesting = isTesting,
                    passed = meta.lastTestPassed,
                    elapsedMs = meta.lastTestElapsedMs
                )
            }

            // Optional compact last test summary
            if (!meta.lastTestSummary.isNullOrBlank() && !isTesting) {
                Text(
                    text = meta.lastTestSummary,
                    fontFamily = BodyFontFamily,
                    fontSize = 11.sp,
                    color = if (meta.lastTestPassed == true) {
                        GalxColors.SuccessMint.copy(alpha = 0.85f)
                    } else if (meta.lastTestPassed == false) {
                        CoralDanger.copy(alpha = 0.85f)
                    } else {
                        GalxColors.MutedStarText
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(start = 2.dp)
                )
            }

            if (meta.deprecatedByRepo) {
                Text(
                    text = "Disabled by repository — tap Uninstall to remove this source.",
                    fontFamily = BodyFontFamily,
                    fontSize = 11.sp,
                    color = CoralDanger.copy(alpha = 0.92f),
                    modifier = Modifier.padding(start = 2.dp)
                )
            }

            // Bottom 3 Action Buttons: Test | Settings | Uninstall
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CardActionPill(
                    icon = Icons.Rounded.Science,
                    label = if (isTesting) "Testing..." else "Test",
                    tint = GalxColors.NebulaCyan,
                    enabled = !isBusy && !isTesting,
                    modifier = Modifier.weight(1f),
                    onClick = onTest
                )
                CardActionPill(
                    icon = Icons.Rounded.Settings,
                    label = "Settings",
                    tint = GalxColors.StarlightText,
                    enabled = !isBusy,
                    modifier = Modifier.weight(1f),
                    onClick = onSettings
                )
                CardActionPill(
                    icon = Icons.Rounded.DeleteOutline,
                    label = "Uninstall",
                    tint = CoralDanger,
                    enabled = !isBusy && !isTesting,
                    modifier = Modifier.weight(1f),
                    onClick = onUninstall
                )
            }
        }
    }
}

@Composable
private fun AvailableProviderCard(
    entry: AvailableCatalogEntry,
    isInstalling: Boolean,
    isBusy: Boolean,
    onInstall: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = GalxColors.GlassFill.copy(alpha = 0.80f),
        border = BorderStroke(1.dp, GalxColors.GlassBorderMid),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ProviderAvatar(
                    id = entry.catalog.id,
                    name = entry.catalog.name,
                    iconUrl = entry.catalog.iconUrl
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Text(
                            text = entry.catalog.name,
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = GalxColors.StarlightText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (entry.catalog.version.isNotBlank()) {
                            Text(
                                text = "v${entry.catalog.version}",
                                fontFamily = BodyFontFamily,
                                fontSize = 11.sp,
                                color = GalxColors.MutedStarText
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        MetaTagPill(
                            icon = Icons.Rounded.Public,
                            text = entry.catalog.region.ifBlank { "Global" },
                            accent = GalxColors.MutedStarText
                        )
                        MetaTagPill(
                            icon = Icons.Rounded.AccountTree,
                            text = entry.repoName,
                            accent = GalxColors.MutedStarText
                        )
                    }
                }
            }

            // Full-width Liquid Glass Install Button
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = GalxColors.NebulaCyan.copy(alpha = 0.16f),
                border = BorderStroke(1.dp, GalxColors.NebulaCyan.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable(enabled = !isBusy && !isInstalling) { onInstall() }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 11.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isInstalling) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = GalxColors.NebulaCyan
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Download,
                            contentDescription = null,
                            tint = GalxColors.NebulaCyan,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isInstalling) "Installing..." else "Install",
                        fontFamily = BodyFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = GalxColors.NebulaCyan
                    )
                }
            }
        }
    }
}

@Composable
private fun ProviderDeepTestDialog(
    report: DeepProviderTestReport,
    batchProgress: String?,
    onRetest: () -> Unit,
    onDismiss: () -> Unit
) {
    val isRunning = report.steps.any { it.status == DeepTestStepStatus.RUNNING }

    Dialog(
        onDismissRequest = { if (!isRunning) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = Color(0xF5101420),
            border = BorderStroke(
                1.dp,
                Brush.verticalGradient(
                    colors = listOf(
                        GalxColors.GlassBorderTop,
                        GalxColors.GlassBorderBottom
                    )
                )
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = when {
                                isRunning -> "Testing provider"
                                report.passed -> "Provider test passed"
                                else -> "Provider test failed"
                            },
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = when {
                                isRunning -> GalxColors.StarlightText
                                report.passed -> GalxColors.SuccessMint
                                else -> CoralDanger
                            }
                        )
                        val sub = buildString {
                            append(report.providerName)
                            if (!batchProgress.isNullOrBlank()) {
                                append(" · ")
                                append(batchProgress)
                            }
                        }
                        Text(
                            text = sub,
                            fontFamily = BodyFontFamily,
                            fontSize = 13.sp,
                            color = GalxColors.MutedStarText
                        )
                    }

                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.08f),
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .clickable(enabled = !isRunning) { onDismiss() }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close",
                                tint = if (isRunning) GalxColors.MutedStarText.copy(alpha = 0.4f) else GalxColors.StarlightText,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                // 5 Live Steps
                report.steps.forEach { step ->
                    DeepTestStepRow(step = step)
                }

                // Diagnostic Summary Box (once finished)
                if (!isRunning) {
                    val summaryBg = if (report.passed) {
                        GalxColors.SuccessMint.copy(alpha = 0.11f)
                    } else {
                        CoralDanger.copy(alpha = 0.11f)
                    }
                    val summaryBorder = if (report.passed) {
                        GalxColors.SuccessMint.copy(alpha = 0.35f)
                    } else {
                        CoralDanger.copy(alpha = 0.35f)
                    }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = summaryBg,
                        border = BorderStroke(1.dp, summaryBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            SummaryLine("Provider", report.providerName)
                            if (report.sectionCount > 0 || !report.catalogLabel.isNullOrBlank()) {
                                val catVal = report.catalogLabel?.let { "$it (${report.itemCount} items)" }
                                    ?: "${report.sectionCount} sections (${report.itemCount} items)"
                                SummaryLine("Catalog", catVal)
                            }
                            report.testedTitle?.takeIf { it.isNotBlank() }?.let {
                                SummaryLine("Metadata", it)
                            }
                            report.episodeLabel?.takeIf { it.isNotBlank() }?.let {
                                SummaryLine("Episode", it)
                            }
                            SummaryLine("Streams", report.streamCount.toString())
                            report.playbackSummary?.takeIf { it.isNotBlank() }?.let {
                                SummaryLine("Playback", it)
                            }
                            SummaryLine("Time", formatDurationMs(report.totalElapsedMs))
                            report.error?.takeIf { it.isNotBlank() && !report.passed }?.let {
                                SummaryLine("Reason", it, valueColor = CoralDanger)
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White.copy(alpha = 0.06f),
                            border = BorderStroke(1.dp, GalxColors.GlassBorderMid),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onRetest() }
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Retest",
                                    fontFamily = BodyFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 14.sp,
                                    color = GalxColors.StarlightText
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (report.passed) {
                                GalxColors.NebulaCyan.copy(alpha = 0.22f)
                            } else {
                                GalxColors.CosmicViolet.copy(alpha = 0.22f)
                            },
                            border = BorderStroke(
                                1.dp,
                                if (report.passed) GalxColors.NebulaCyan.copy(alpha = 0.6f)
                                else GalxColors.CosmicViolet.copy(alpha = 0.6f)
                            ),
                            modifier = Modifier
                                .weight(1.4f)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { onDismiss() }
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Done",
                                    fontFamily = BodyFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = GalxColors.StarlightText
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DeepTestStepRow(step: DeepTestStepState) {
    val statusColor = when (step.status) {
        DeepTestStepStatus.PASSED -> GalxColors.SuccessMint
        DeepTestStepStatus.FAILED -> CoralDanger
        DeepTestStepStatus.RUNNING -> GalxColors.NebulaCyan
        DeepTestStepStatus.PENDING, DeepTestStepStatus.SKIPPED -> GalxColors.MutedStarText
    }
    val statusText = when (step.status) {
        DeepTestStepStatus.PASSED -> if (step.elapsedMs > 0L) "Completed · ${formatDurationMs(step.elapsedMs)}" else "Completed"
        DeepTestStepStatus.FAILED -> "Failed"
        DeepTestStepStatus.RUNNING -> "Running"
        DeepTestStepStatus.PENDING -> "Waiting"
        DeepTestStepStatus.SKIPPED -> "Skipped"
    }

    Surface(
        shape = RoundedCornerShape(15.dp),
        color = Color(0xFF171B27),
        border = BorderStroke(
            1.dp,
            if (step.status == DeepTestStepStatus.RUNNING) GalxColors.NebulaCyan.copy(alpha = 0.45f)
            else Color.White.copy(alpha = 0.06f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 13.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(22.dp),
                contentAlignment = Alignment.Center
            ) {
                when (step.status) {
                    DeepTestStepStatus.PASSED -> Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "Passed",
                        tint = GalxColors.SuccessMint,
                        modifier = Modifier.size(20.dp)
                    )
                    DeepTestStepStatus.FAILED -> Icon(
                        imageVector = Icons.Rounded.ErrorOutline,
                        contentDescription = "Failed",
                        tint = CoralDanger,
                        modifier = Modifier.size(20.dp)
                    )
                    DeepTestStepStatus.RUNNING -> CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = GalxColors.NebulaCyan
                    )
                    DeepTestStepStatus.PENDING, DeepTestStepStatus.SKIPPED -> Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(GalxColors.MutedStarText.copy(alpha = 0.45f))
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = step.id.label,
                    fontFamily = BodyFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = GalxColors.StarlightText
                )
                if (step.detail.isNotBlank()) {
                    Text(
                        text = step.detail,
                        fontFamily = BodyFontFamily,
                        fontSize = 11.sp,
                        color = if (step.status == DeepTestStepStatus.FAILED) CoralDanger.copy(alpha = 0.9f) else GalxColors.MutedStarText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = statusText,
                fontFamily = BodyFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 11.sp,
                color = statusColor
            )
        }
    }
}

@Composable
private fun SummaryLine(
    label: String,
    value: String,
    valueColor: Color = GalxColors.StarlightText
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = "$label:",
            fontFamily = BodyFontFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            color = GalxColors.MutedStarText
        )
        Text(
            text = value,
            fontFamily = BodyFontFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            color = valueColor,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun AddRepoSourceDialog(
    repoUrlInput: String,
    onUrlChange: (String) -> Unit,
    savedRepos: List<SavedRepoSource>,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onConfirmAdd: () -> Unit,
    onRemoveSavedRepo: (String) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF101420),
        titleContentColor = GalxColors.StarlightText,
        textContentColor = GalxColors.MutedStarText,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Link,
                    contentDescription = null,
                    tint = GalxColors.NebulaCyan,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Add Repository or .JS",
                    fontFamily = BodyFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = GalxColors.StarlightText
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Paste a repo.json URL or direct .js link. Adding a repository automatically installs all its providers and keeps them auto-updated.",
                    fontFamily = BodyFontFamily,
                    fontSize = 12.sp,
                    color = GalxColors.MutedStarText
                )
                OutlinedTextField(
                    value = repoUrlInput,
                    onValueChange = onUrlChange,
                    placeholder = {
                        Text(
                            text = "https://.../repo.json or provider.js",
                            fontFamily = BodyFontFamily,
                            fontSize = 12.sp,
                            color = GalxColors.MutedStarText.copy(alpha = 0.65f)
                        )
                    },
                    singleLine = true,
                    enabled = !isBusy,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GalxColors.NebulaCyan,
                        unfocusedBorderColor = GalxColors.GlassBorderTop,
                        focusedTextColor = GalxColors.StarlightText,
                        unfocusedTextColor = GalxColors.StarlightText
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                if (savedRepos.isNotEmpty()) {
                    HorizontalDivider(color = GalxColors.GlassBorderMid)
                    Text(
                        text = "Saved repositories (${savedRepos.size})",
                        fontFamily = BodyFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = GalxColors.StarlightText
                    )
                    savedRepos.forEach { repo ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFF171B27),
                            border = BorderStroke(1.dp, GalxColors.GlassBorderMid),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = repo.name,
                                        fontFamily = BodyFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.sp,
                                        color = GalxColors.StarlightText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${repo.providers.size} providers · ${extractHostLabel(repo.url)}",
                                        fontFamily = BodyFontFamily,
                                        fontSize = 11.sp,
                                        color = GalxColors.MutedStarText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = "Remove repo",
                                    tint = CoralDanger,
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clickable(enabled = !isBusy) { onRemoveSavedRepo(repo.url) }
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = !isBusy && repoUrlInput.trim().isNotEmpty(),
                onClick = onConfirmAdd
            ) {
                Text(
                    text = "Install",
                    fontFamily = BodyFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = GalxColors.NebulaCyan
                )
            }
        },
        dismissButton = {
            TextButton(enabled = !isBusy, onClick = onDismiss) {
                Text(
                    text = "Cancel",
                    fontFamily = BodyFontFamily,
                    color = GalxColors.MutedStarText
                )
            }
        }
    )
}

@Composable
private fun ProviderSettingsDialog(
    provider: StoredProviderMeta,
    domainInput: String,
    onDomainChange: (String) -> Unit,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onResetDefault: () -> Unit,
    onSave: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF101420),
        titleContentColor = GalxColors.StarlightText,
        textContentColor = GalxColors.MutedStarText,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "${provider.name} Settings",
                    fontFamily = BodyFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = GalxColors.StarlightText
                )
                Text(
                    text = "v${provider.version} · ${provider.repoName ?: if (provider.isBuiltIn) "Built-in" else "Local"}",
                    fontFamily = BodyFontFamily,
                    fontSize = 12.sp,
                    color = GalxColors.MutedStarText
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Default domain:\n${provider.defaultBaseUrl}",
                    fontFamily = BodyFontFamily,
                    fontSize = 12.sp,
                    color = GalxColors.MutedStarText
                )
                OutlinedTextField(
                    value = domainInput,
                    onValueChange = onDomainChange,
                    label = {
                        Text(
                            text = "Custom mirror domain (optional)",
                            fontFamily = BodyFontFamily,
                            fontSize = 12.sp
                        )
                    },
                    placeholder = {
                        Text(
                            text = provider.defaultBaseUrl,
                            fontFamily = BodyFontFamily,
                            fontSize = 12.sp,
                            color = GalxColors.MutedStarText.copy(alpha = 0.6f)
                        )
                    },
                    singleLine = true,
                    enabled = !isBusy,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GalxColors.NebulaCyan,
                        unfocusedBorderColor = GalxColors.GlassBorderTop,
                        focusedLabelColor = GalxColors.NebulaCyan,
                        unfocusedLabelColor = GalxColors.MutedStarText,
                        focusedTextColor = GalxColors.StarlightText,
                        unfocusedTextColor = GalxColors.StarlightText
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                if (!provider.baseUrlOverride.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = GalxColors.WarningAmber.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, GalxColors.WarningAmber.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(enabled = !isBusy) { onResetDefault() }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.RestartAlt,
                                contentDescription = null,
                                tint = GalxColors.WarningAmber,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Reset to Default Domain",
                                fontFamily = BodyFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp,
                                color = GalxColors.WarningAmber
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(enabled = !isBusy, onClick = onSave) {
                Text(
                    text = "Save",
                    fontFamily = BodyFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = GalxColors.NebulaCyan
                )
            }
        },
        dismissButton = {
            TextButton(enabled = !isBusy, onClick = onDismiss) {
                Text(
                    text = "Cancel",
                    fontFamily = BodyFontFamily,
                    color = GalxColors.MutedStarText
                )
            }
        }
    )
}

@Composable
private fun GlassIconAction(
    icon: ImageVector,
    contentDescription: String,
    tint: Color = GalxColors.StarlightText,
    enabled: Boolean = true,
    iconModifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = GalxColors.GlassFill,
        border = BorderStroke(1.dp, GalxColors.GlassBorderTop),
        modifier = Modifier
            .size(42.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(enabled = enabled) { onClick() }
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (enabled) tint else tint.copy(alpha = 0.45f),
                modifier = iconModifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun ProviderAvatar(
    id: String,
    name: String,
    iconUrl: String?,
    baseUrl: String? = null
) {
    val palette = remember(id) {
        val pairs = listOf(
            Color(0xFF0EA5E9) to Color(0xFF6366F1),
            Color(0xFF8B5CF6) to Color(0xFFEC4899),
            Color(0xFF10B981) to Color(0xFF06B6D4),
            Color(0xFFF59E0B) to Color(0xFFEF4444),
            Color(0xFF38BDF8) to Color(0xFF818CF8)
        )
        pairs[abs(id.hashCode()) % pairs.size]
    }
    val initials = remember(name) {
        val clean = name.trim()
        if (clean.length >= 2) clean.take(2).uppercase() else clean.uppercase().ifBlank { "GP" }
    }
    val resolvedIconUrl = remember(iconUrl, baseUrl) {
        com.samir.galxplay.domain.model.UrlNormalizer.resolveProviderIconUrl(iconUrl, baseUrl)
    }
    var iconLoaded by remember(resolvedIconUrl) { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (iconLoaded) Brush.linearGradient(listOf(Color(0xFF10172A), Color(0xFF161F38)))
                else Brush.linearGradient(listOf(palette.first, palette.second))
            )
            .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(14.dp)),
        contentAlignment = Alignment.Center
    ) {
        if (!iconLoaded) {
            Text(
                text = initials,
                fontFamily = BodyFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = Color.White
            )
        }
        if (!resolvedIconUrl.isNullOrBlank()) {
            AsyncImage(
                model = resolvedIconUrl,
                contentDescription = name,
                contentScale = ContentScale.Crop,
                onSuccess = { s ->
                    val d = s.result.drawable
                    iconLoaded = d.intrinsicWidth >= 24 && d.intrinsicHeight >= 24
                },
                onError = { iconLoaded = false },
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(if (iconLoaded) 1f else 0f)
            )
        }
    }
}

@Composable
private fun MetaTagPill(
    icon: ImageVector,
    text: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(9.dp),
        color = Color.White.copy(alpha = 0.05f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(11.dp)
            )
            Text(
                text = text,
                fontFamily = BodyFontFamily,
                fontSize = 10.sp,
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun HealthStatusPill(
    isTesting: Boolean,
    passed: Boolean?,
    elapsedMs: Long
) {
    val dotColor = when {
        isTesting -> GalxColors.NebulaCyan
        passed == true -> GalxColors.SuccessMint
        passed == false -> CoralDanger
        else -> GalxColors.MutedStarText
    }
    val label = when {
        isTesting -> "Testing"
        passed == true -> if (elapsedMs > 0L) "OK · ${formatDurationMs(elapsedMs)}" else "Passed"
        passed == false -> "Failed"
        else -> "Not tested"
    }

    Surface(
        shape = CircleShape,
        color = dotColor.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, dotColor.copy(alpha = 0.30f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (isTesting) {
                CircularProgressIndicator(
                    modifier = Modifier.size(9.dp),
                    strokeWidth = 1.5.dp,
                    color = GalxColors.NebulaCyan
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(dotColor)
                )
            }
            Text(
                text = label,
                fontFamily = BodyFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 10.sp,
                color = dotColor
            )
        }
    }
}

@Composable
private fun CardActionPill(
    icon: ImageVector,
    label: String,
    tint: Color,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(13.dp),
        color = Color(0xFF171C28),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
        modifier = modifier
            .clip(RoundedCornerShape(13.dp))
            .clickable(enabled = enabled) { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (enabled) tint else tint.copy(alpha = 0.4f),
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                fontFamily = BodyFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                color = if (enabled) GalxColors.StarlightText else GalxColors.MutedStarText.copy(alpha = 0.5f),
                maxLines = 1
            )
        }
    }
}

private fun extractHostLabel(rawUrl: String): String {
    return try {
        URI(rawUrl.trim()).host?.removePrefix("www.") ?: rawUrl.take(24)
    } catch (_: Exception) {
        rawUrl.removePrefix("https://").removePrefix("http://").substringBefore("/").take(24)
    }
}

private fun formatDurationMs(ms: Long): String {
    if (ms <= 0L) return "0 ms"
    return if (ms < 1000L) "$ms ms" else String.format(java.util.Locale.US, "%.1fs", ms / 1000.0)
}

@Composable
private fun OfficialRepoGuideBanner(
    isBusy: Boolean,
    onQuickAdd: () -> Unit,
    onCopyLink: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = GalxColors.GlassFill,
        border = BorderStroke(1.dp, GalxColors.NebulaCyan.copy(alpha = 0.42f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            GalxColors.NebulaCyan.copy(alpha = 0.13f),
                            GalxColors.CosmicViolet.copy(alpha = 0.08f)
                        )
                    )
                )
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(GalxColors.NebulaCyan.copy(alpha = 0.18f))
                        .border(1.dp, GalxColors.NebulaCyan.copy(alpha = 0.45f), RoundedCornerShape(11.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Extension,
                        contentDescription = null,
                        tint = GalxColors.NebulaCyan,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Unlock Full Catalog",
                        fontFamily = BodyFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.5.sp,
                        color = GalxColors.StarlightText
                    )
                    Text(
                        text = "Official Providers Repository",
                        fontFamily = BodyFontFamily,
                        fontSize = 11.5.sp,
                        color = GalxColors.NebulaCyan
                    )
                }
            }

            Text(
                text = "Built-in sources are limited. Add the official repo to unlock PvrPlay, MovieBox, MoviesDrive, 4KHDHub & automatic updates.",
                fontFamily = BodyFontFamily,
                fontSize = 12.sp,
                lineHeight = 17.sp,
                color = GalxColors.MutedStarText
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(13.dp),
                    color = GalxColors.NebulaCyan,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(13.dp))
                        .clickable(enabled = !isBusy, onClick = onQuickAdd)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (isBusy) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(15.dp),
                                strokeWidth = 2.dp,
                                color = Color(0xFF041019)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                tint = Color(0xFF041019),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isBusy) "Adding Repo..." else "1-Tap Add Repo",
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp,
                            color = Color(0xFF041019),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(13.dp),
                    color = Color.White.copy(alpha = 0.06f),
                    border = BorderStroke(1.dp, GalxColors.GlassBorderTop),
                    modifier = Modifier
                        .clip(RoundedCornerShape(13.dp))
                        .clickable(onClick = onCopyLink)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Link,
                            contentDescription = "Copy Repo Link",
                            tint = GalxColors.StarlightText,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "Copy Link",
                            fontFamily = BodyFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = GalxColors.StarlightText
                        )
                    }
                }
            }
        }
    }
}

