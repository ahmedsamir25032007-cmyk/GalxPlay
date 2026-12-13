package com.samir.galxplay

import android.graphics.Color as AndroidColor
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.samir.galxplay.domain.model.MediaItem
import com.samir.galxplay.ui.components.GalaxyBackground
import com.samir.galxplay.ui.components.GalxTab
import com.samir.galxplay.ui.components.GlassBottomBar
import com.samir.galxplay.ui.screens.GalaxyDrawerPanel
import com.samir.galxplay.ui.screens.HomeScreen
import com.samir.galxplay.ui.screens.MeScreen
import com.samir.galxplay.ui.screens.MediaDetailsScreen
import com.samir.galxplay.ui.screens.OfflineScreen
import com.samir.galxplay.ui.screens.PluginsHubScreen
import com.samir.galxplay.ui.screens.ProviderSwitcherSheet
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
    val density = LocalDensity.current

    var selectedTab by remember { mutableStateOf(GalxTab.HOME) }
    var selectedMedia by remember { mutableStateOf<MediaItem?>(null) }
    var showPluginsHub by remember { mutableStateOf(false) }
    var showProviderSheet by remember { mutableStateOf(false) }
    var isDrawerOpen by remember { mutableStateOf(false) }
    var drawerFilter by remember { mutableStateOf<String?>(null) }
    var activeProvider by remember { mutableStateOf(SampleCatalog.providers.first()) }
    var savedIds by remember { mutableStateOf(setOf<String>()) }

    val drawerProgress by animateFloatAsState(
        targetValue = if (isDrawerOpen) 1f else 0f,
        animationSpec = spring(
            dampingRatio = 0.78f,
            stiffness = 320f
        ),
        label = "drawer3dPush"
    )

    val notify: (String) -> Unit = { msg ->
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
    }

    BackHandler(enabled = isDrawerOpen || selectedMedia != null || showPluginsHub) {
        when {
            isDrawerOpen -> isDrawerOpen = false
            selectedMedia != null -> selectedMedia = null
            showPluginsHub -> showPluginsHub = false
        }
    }

    // Root cosmic stage behind the 3D push-over canvas
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF04050B),
                        Color(0xFF0D0A1F),
                        Color(0xFF06101C)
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
                    translationX = -32.dp.toPx() * (1f - drawerProgress)
                    alpha = drawerProgress
                }
            )
        }

        val canvasCorner = 30.dp * drawerProgress
        val canvasShape = RoundedCornerShape(canvasCorner)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationX = drawerProgress * 238.dp.toPx()
                    val scale = 1f - 0.14f * drawerProgress
                    scaleX = scale
                    scaleY = scale
                    rotationY = -11f * drawerProgress
                    cameraDistance = 14f * density.density
                    shape = canvasShape
                    clip = drawerProgress > 0.01f
                }
                .then(
                    if (drawerProgress > 0.01f) {
                        Modifier.border(
                            width = 1.dp,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.45f),
                                    GalxColors.NebulaCyan.copy(alpha = 0.35f),
                                    GalxColors.CosmicViolet.copy(alpha = 0.35f)
                                )
                            ),
                            shape = canvasShape
                        )
                    } else {
                        Modifier
                    }
                )
        ) {
            GalaxyBackground {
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
                            when (selectedTab) {
                                GalxTab.HOME -> HomeScreen(
                                    activeProvider = activeProvider,
                                    drawerFilter = drawerFilter,
                                    onClearDrawerFilter = { drawerFilter = null },
                                    onOpenDrawer = { isDrawerOpen = true },
                                    onOpenProviderSwitcher = { showProviderSheet = true },
                                    onOpenDetails = { selectedMedia = it }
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
                                    onOpenPlugins = { showPluginsHub = true },
                                    onNotify = notify
                                )
                            }

                            GlassBottomBar(
                                selectedTab = selectedTab,
                                onSelect = { selectedTab = it },
                                modifier = Modifier.align(Alignment.BottomCenter)
                            )
                        }
                    }
                }
            }

            if (isDrawerOpen) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { isDrawerOpen = false }
                        )
                )
            }
        }
    }

    if (showProviderSheet) {
        ProviderSwitcherSheet(
            providers = SampleCatalog.providers,
            activeProvider = activeProvider,
            onSelectProvider = {
                activeProvider = it
                notify("Switched to ${it.name}")
            },
            onManagePlugins = {
                selectedTab = GalxTab.ME
                showPluginsHub = true
            },
            onDismiss = { showProviderSheet = false }
        )
    }
}
