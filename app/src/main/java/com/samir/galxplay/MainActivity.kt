package com.samir.galxplay

import android.content.Context
import android.graphics.Color as AndroidColor
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.samir.galxplay.domain.model.MediaItem
import com.samir.galxplay.domain.model.ProviderInfo
import com.samir.galxplay.domain.model.ProviderStatus
import com.samir.galxplay.engine.ProviderHealthReport
import com.samir.galxplay.engine.ProviderRepository
import com.samir.galxplay.ui.components.GalaxyBackground
import com.samir.galxplay.ui.components.GalxTab
import com.samir.galxplay.ui.components.GlassBottomBar
import com.samir.galxplay.ui.components.ProviderDropdownOverlay
import com.samir.galxplay.ui.screens.GalaxyDrawerPanel
import com.samir.galxplay.ui.screens.HomeScreen
import com.samir.galxplay.ui.screens.MeScreen
import com.samir.galxplay.ui.screens.MediaDetailsScreen
import com.samir.galxplay.ui.screens.OfflineScreen
import com.samir.galxplay.ui.screens.PluginsHubScreen
import com.samir.galxplay.ui.screens.SampleCatalog
import com.samir.galxplay.ui.screens.SavedScreen
import com.samir.galxplay.ui.screens.SearchScreen
import com.samir.galxplay.ui.theme.GalxColors
import com.samir.galxplay.ui.theme.GalxPlayTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        setContent {
            GalxPlayTheme {
                GalxPlayRoot()
            }
        }
    }
}

@Composable
private fun GalxPlayRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs = remember { context.getSharedPreferences("galxplay_prefs", Context.MODE_PRIVATE) }
    val repository = remember {
        ProviderRepository(storageDir = File(context.filesDir, "galxplay_providers"))
    }

    var storedProviders by remember { mutableStateOf(repository.listProviders()) }
    var activeProviderId by remember { mutableStateOf(repository.getActiveProvider()?.id) }
    var testingProviderId by remember { mutableStateOf<String?>(null) }
    var isPluginBusy by remember { mutableStateOf(false) }
    var lastHealthReport by remember { mutableStateOf<ProviderHealthReport?>(null) }

    var selectedTab by remember { mutableStateOf(GalxTab.HOME) }
    var selectedMedia by remember { mutableStateOf<MediaItem?>(null) }
    var showPluginsHub by remember { mutableStateOf(false) }
    var showProviderDropdown by remember { mutableStateOf(false) }
    var isDrawerOpen by remember { mutableStateOf(false) }
    var drawerFilter by remember { mutableStateOf<String?>(null) }
    var savedIds by remember { mutableStateOf(setOf<String>()) }
    var liveSpaceEffects by remember {
        mutableStateOf(prefs.getBoolean("live_space_effects", true))
    }
    var dialFeedbackEnabled by remember {
        mutableStateOf(prefs.getBoolean("dial_feedback_enabled", true))
    }

    val refreshProviders: () -> Unit = {
        storedProviders = repository.listProviders()
        activeProviderId = repository.getActiveProvider()?.id
    }

    val notify: (String) -> Unit = { msg ->
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
    }

    val jsFilePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            isPluginBusy = true
            try {
                val scriptText = withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.use { stream ->
                        val bytes = stream.readBytes()
                        if (bytes.size > ProviderRepository.MAX_SCRIPT_BYTES) {
                            throw IllegalArgumentException("Script file exceeds 512 KB limit.")
                        }
                        String(bytes, Charsets.UTF_8)
                    } ?: throw IllegalStateException("Could not read selected file.")
                }
                val installed = repository.importFromScript(scriptText, sourceUrl = uri.toString())
                refreshProviders()
                notify("Imported ${installed.name} (${installed.version})")
            } catch (e: Exception) {
                notify(e.message ?: "Import failed")
            } finally {
                isPluginBusy = false
            }
        }
    }

    val dropdownProviders: List<ProviderInfo> = remember(storedProviders) {
        if (storedProviders.isNotEmpty()) {
            storedProviders.map { it.toProviderInfo() }
        } else {
            listOf(
                ProviderInfo(
                    id = "none",
                    name = "No Plugin",
                    version = "v0",
                    baseUrl = "Import a .js provider in Me",
                    status = ProviderStatus.DISABLED,
                    isBuiltIn = false
                )
            )
        }
    }

    val activeProviderInfo: ProviderInfo = remember(dropdownProviders, activeProviderId) {
        dropdownProviders.firstOrNull { it.id == activeProviderId } ?: dropdownProviders.first()
    }

    val rawDrawerProgress by animateFloatAsState(
        targetValue = if (isDrawerOpen) 1f else 0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = 380f
        ),
        label = "drawerPush"
    )
    val drawerProgress = rawDrawerProgress.coerceIn(0f, 1f)

    BackHandler(enabled = showProviderDropdown || isDrawerOpen || selectedMedia != null || showPluginsHub) {
        when {
            showProviderDropdown -> showProviderDropdown = false
            isDrawerOpen -> isDrawerOpen = false
            selectedMedia != null -> selectedMedia = null
            showPluginsHub -> showPluginsHub = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF03040A),
                        Color(0xFF0B081C),
                        Color(0xFF050E1A)
                    )
                )
            )
    ) {
        if (drawerProgress > 0.01f) {
            GalaxyDrawerPanel(
                selectedFilter = drawerFilter,
                onSelectFilter = { drawerFilter = it },
                onClose = { isDrawerOpen = false },
                modifier = Modifier.graphicsLayer {
                    translationX = -28.dp.toPx() * (1f - drawerProgress)
                    alpha = drawerProgress
                }
            )
        }

        val safeCorner = (28f * drawerProgress).coerceAtLeast(0f).dp
        val canvasShape = RoundedCornerShape(safeCorner)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationX = drawerProgress * 246.dp.toPx()
                    val scale = 1f - 0.12f * drawerProgress
                    scaleX = scale
                    scaleY = scale
                    shape = canvasShape
                    clip = drawerProgress > 0.005f
                }
                .then(
                    if (drawerProgress > 0.01f) {
                        Modifier.border(
                            width = 1.dp,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.42f * drawerProgress),
                                    GalxColors.NebulaCyan.copy(alpha = 0.34f * drawerProgress),
                                    GalxColors.CosmicViolet.copy(alpha = 0.34f * drawerProgress)
                                )
                            ),
                            shape = canvasShape
                        )
                    } else {
                        Modifier
                    }
                )
        ) {
            GalaxyBackground(liveEffectsEnabled = liveSpaceEffects) {
                val currentMedia = selectedMedia
                when {
                    currentMedia != null -> {
                        val isSaved = currentMedia.id in savedIds
                        MediaDetailsScreen(
                            item = currentMedia,
                            isSaved = isSaved,
                            onToggleSave = {
                                savedIds = if (isSaved) {
                                    notify("Removed from Saved")
                                    savedIds - currentMedia.id
                                } else {
                                    notify("Added to Saved")
                                    savedIds + currentMedia.id
                                }
                            },
                            onBack = { selectedMedia = null },
                            onNotify = notify
                        )
                    }

                    showPluginsHub -> {
                        PluginsHubScreen(
                            providers = storedProviders,
                            activeProviderId = activeProviderId,
                            testingProviderId = testingProviderId,
                            isBusy = isPluginBusy,
                            lastReport = lastHealthReport,
                            onBack = { showPluginsHub = false },
                            onImportJsClick = {
                                jsFilePicker.launch(arrayOf("*/*"))
                            },
                            onInstallFromUrl = { url ->
                                scope.launch {
                                    isPluginBusy = true
                                    try {
                                        val res = repository.installFromUrl(url)
                                        refreshProviders()
                                        if (res.failed.isEmpty()) {
                                            notify("Installed ${res.installed.size} provider(s)")
                                        } else {
                                            notify("Installed ${res.installed.size}, failed ${res.failed.size}")
                                        }
                                    } catch (e: Exception) {
                                        notify(e.message ?: "Install failed")
                                    } finally {
                                        isPluginBusy = false
                                    }
                                }
                            },
                            onSelectProvider = { id ->
                                if (repository.setActiveProviderId(id)) {
                                    refreshProviders()
                                    val chosen = storedProviders.firstOrNull { it.id == id }
                                    if (chosen != null) notify("Active: ${chosen.name}")
                                }
                            },
                            onTestProvider = { id ->
                                scope.launch {
                                    isPluginBusy = true
                                    testingProviderId = id
                                    try {
                                        val report = repository.testProvider(id)
                                        lastHealthReport = report
                                    } finally {
                                        testingProviderId = null
                                        isPluginBusy = false
                                    }
                                }
                            },
                            onSaveDomainOverride = { id, newDomain ->
                                scope.launch {
                                    isPluginBusy = true
                                    try {
                                        repository.updateBaseUrlOverride(id, newDomain)
                                        refreshProviders()
                                        notify(
                                            if (newDomain.isBlank()) "Reset to default domain"
                                            else "Updated domain"
                                        )
                                    } catch (e: Exception) {
                                        notify(e.message ?: "Invalid domain")
                                    } finally {
                                        isPluginBusy = false
                                    }
                                }
                            },
                            onRemoveProvider = { id ->
                                if (repository.removeProvider(id)) {
                                    if (lastHealthReport != null) lastHealthReport = null
                                    refreshProviders()
                                    notify("Provider removed")
                                }
                            }
                        )
                    }

                    else -> {
                        Box(modifier = Modifier.fillMaxSize()) {
                            Crossfade(
                                targetState = selectedTab,
                                animationSpec = tween(durationMillis = 160),
                                label = "tabCrossfade"
                            ) { tab ->
                                when (tab) {
                                    GalxTab.HOME -> HomeScreen(
                                        activeProvider = activeProviderInfo,
                                        isProviderDropdownOpen = showProviderDropdown,
                                        dialFeedbackEnabled = dialFeedbackEnabled,
                                        drawerFilter = drawerFilter,
                                        onClearDrawerFilter = { drawerFilter = null },
                                        onOpenDrawer = {
                                            showProviderDropdown = false
                                            isDrawerOpen = true
                                        },
                                        onOpenProviderSwitcher = {
                                            showProviderDropdown = !showProviderDropdown
                                        },
                                        onOpenDetails = {
                                            showProviderDropdown = false
                                            selectedMedia = it
                                        }
                                    )

                                    GalxTab.SEARCH -> SearchScreen(
                                        onOpenDetails = { selectedMedia = it }
                                    )

                                    GalxTab.OFFLINE -> OfflineScreen()

                                    GalxTab.SAVED -> SavedScreen(
                                        savedItems = SampleCatalog.items.filter { it.id in savedIds },
                                        onOpenDetails = { selectedMedia = it }
                                    )

                                    GalxTab.ME -> MeScreen(
                                        savedCount = savedIds.size,
                                        offlineCount = 0,
                                        providerCount = storedProviders.size,
                                        liveSpaceEffects = liveSpaceEffects,
                                        onToggleLiveSpaceEffects = { enabled ->
                                            liveSpaceEffects = enabled
                                            prefs.edit().putBoolean("live_space_effects", enabled).apply()
                                        },
                                        dialFeedbackEnabled = dialFeedbackEnabled,
                                        onToggleDialFeedback = { enabled ->
                                            dialFeedbackEnabled = enabled
                                            prefs.edit().putBoolean("dial_feedback_enabled", enabled).apply()
                                        },
                                        onOpenPlugins = { showPluginsHub = true },
                                        onNotify = notify
                                    )
                                }
                            }

                            GlassBottomBar(
                                selectedTab = selectedTab,
                                dialFeedbackEnabled = dialFeedbackEnabled,
                                onSelect = {
                                    showProviderDropdown = false
                                    selectedTab = it
                                },
                                modifier = Modifier.align(Alignment.BottomCenter)
                            )

                            ProviderDropdownOverlay(
                                visible = showProviderDropdown,
                                providers = dropdownProviders,
                                activeProvider = activeProviderInfo,
                                onSelectProvider = { chosen ->
                                    if (repository.setActiveProviderId(chosen.id)) {
                                        refreshProviders()
                                        notify("Switched to ${chosen.name}")
                                    }
                                },
                                onManagePlugins = {
                                    showProviderDropdown = false
                                    selectedTab = GalxTab.ME
                                    showPluginsHub = true
                                },
                                onDismiss = { showProviderDropdown = false }
                            )
                        }
                    }
                }
            }

            if (drawerProgress > 0.01f) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF03040A).copy(alpha = 0.32f * drawerProgress))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { isDrawerOpen = false }
                        )
                )
            }
        }
    }
}
