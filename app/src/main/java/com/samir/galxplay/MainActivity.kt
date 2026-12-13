package com.samir.galxplay

import android.content.Context
import android.graphics.Color as AndroidColor
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.samir.galxplay.domain.model.MediaItem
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
    val prefs = remember { context.getSharedPreferences("galxplay_prefs", Context.MODE_PRIVATE) }

    var selectedTab by remember { mutableStateOf(GalxTab.HOME) }
    var selectedMedia by remember { mutableStateOf<MediaItem?>(null) }
    var showPluginsHub by remember { mutableStateOf(false) }
    var showProviderDropdown by remember { mutableStateOf(false) }
    var isDrawerOpen by remember { mutableStateOf(false) }
    var drawerFilter by remember { mutableStateOf<String?>(null) }
    var activeProvider by remember { mutableStateOf(SampleCatalog.providers.first()) }
    var savedIds by remember { mutableStateOf(setOf<String>()) }
    var liveSpaceEffects by remember {
        mutableStateOf(prefs.getBoolean("live_space_effects", true))
    }
    var dialFeedbackEnabled by remember {
        mutableStateOf(prefs.getBoolean("dial_feedback_enabled", true))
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

    val notify: (String) -> Unit = { msg ->
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
    }

    BackHandler(enabled = showProviderDropdown || isDrawerOpen || selectedMedia != null || showPluginsHub) {
        when {
            showProviderDropdown -> showProviderDropdown = false
            isDrawerOpen -> isDrawerOpen = false
            selectedMedia != null -> selectedMedia = null
            showPluginsHub -> showPluginsHub = false
        }
    }

    // Cosmic stage behind the smooth 2D push-over canvas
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
                            providers = SampleCatalog.providers,
                            onBack = { showPluginsHub = false },
                            onNotify = notify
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
                                        activeProvider = activeProvider,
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
                                        providerCount = SampleCatalog.providers.size,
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
                                providers = SampleCatalog.providers,
                                activeProvider = activeProvider,
                                onSelectProvider = {
                                    activeProvider = it
                                    notify("Switched to ${it.name}")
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
