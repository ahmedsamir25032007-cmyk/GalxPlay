package com.samir.galxplay

import android.graphics.Color
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.samir.galxplay.domain.model.MediaItem
import com.samir.galxplay.ui.components.GalaxyBackground
import com.samir.galxplay.ui.components.GalxTab
import com.samir.galxplay.ui.components.GlassBottomBar
import com.samir.galxplay.ui.screens.GalaxyDrawerSheet
import com.samir.galxplay.ui.screens.HomeScreen
import com.samir.galxplay.ui.screens.MeScreen
import com.samir.galxplay.ui.screens.MediaDetailsScreen
import com.samir.galxplay.ui.screens.OfflineScreen
import com.samir.galxplay.ui.screens.PluginsHubScreen
import com.samir.galxplay.ui.screens.ProviderSwitcherSheet
import com.samir.galxplay.ui.screens.SampleCatalog
import com.samir.galxplay.ui.screens.SavedScreen
import com.samir.galxplay.ui.screens.SearchScreen
import com.samir.galxplay.ui.theme.GalxPlayTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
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
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    var selectedTab by remember { mutableStateOf(GalxTab.HOME) }
    var selectedMedia by remember { mutableStateOf<MediaItem?>(null) }
    var showPluginsHub by remember { mutableStateOf(false) }
    var showProviderSheet by remember { mutableStateOf(false) }
    var drawerFilter by remember { mutableStateOf<String?>(null) }
    var activeProvider by remember { mutableStateOf(SampleCatalog.providers.first()) }
    var savedIds by remember { mutableStateOf(setOf<String>()) }

    val notify: (String) -> Unit = { msg ->
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
    }

    BackHandler(enabled = drawerState.isOpen || selectedMedia != null || showPluginsHub) {
        when {
            drawerState.isOpen -> scope.launch { drawerState.close() }
            selectedMedia != null -> selectedMedia = null
            showPluginsHub -> showPluginsHub = false
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = selectedMedia == null && !showPluginsHub && selectedTab == GalxTab.HOME,
        drawerContent = {
            GalaxyDrawerSheet(
                selectedFilter = drawerFilter,
                onSelectFilter = { drawerFilter = it },
                onClose = { scope.launch { drawerState.close() } }
            )
        }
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
                                onOpenDrawer = { scope.launch { drawerState.open() } },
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
