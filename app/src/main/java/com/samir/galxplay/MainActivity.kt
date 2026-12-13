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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.samir.galxplay.domain.model.MediaItem
import com.samir.galxplay.ui.components.GalaxyBackground
import com.samir.galxplay.ui.components.GalxTab
import com.samir.galxplay.ui.components.GlassBottomBar
import com.samir.galxplay.ui.screens.DownloadsScreen
import com.samir.galxplay.ui.screens.ExtensionsScreen
import com.samir.galxplay.ui.screens.HomeScreen
import com.samir.galxplay.ui.screens.MediaDetailsScreen
import com.samir.galxplay.ui.screens.PreviewData
import com.samir.galxplay.ui.screens.SearchScreen
import com.samir.galxplay.ui.theme.GalxPlayTheme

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
    var selectedTab by remember { mutableStateOf(GalxTab.HOME) }
    var selectedMedia by remember { mutableStateOf<MediaItem?>(null) }
    val activeProvider = remember { PreviewData.providers.first() }

    val notify: (String) -> Unit = { msg ->
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
    }

    BackHandler(enabled = selectedMedia != null) {
        selectedMedia = null
    }

    GalaxyBackground {
        val currentMedia = selectedMedia
        if (currentMedia != null) {
            MediaDetailsScreen(
                item = currentMedia,
                onBack = { selectedMedia = null },
                onNotify = notify
            )
        } else {
            Box(modifier = Modifier.fillMaxSize()) {
                when (selectedTab) {
                    GalxTab.HOME -> HomeScreen(
                        activeProvider = activeProvider,
                        onOpenDetails = { selectedMedia = it },
                        onOpenExtensions = { selectedTab = GalxTab.EXTENSIONS }
                    )
                    GalxTab.SEARCH -> SearchScreen(
                        onOpenDetails = { selectedMedia = it }
                    )
                    GalxTab.DOWNLOADS -> DownloadsScreen()
                    GalxTab.EXTENSIONS -> ExtensionsScreen(
                        providers = PreviewData.providers,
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
