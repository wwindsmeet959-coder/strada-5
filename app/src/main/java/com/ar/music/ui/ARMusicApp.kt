package com.ar.music.ui

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.ar.music.ui.components.MiniPlayer
import com.ar.music.ui.screens.HomeScreen
import com.ar.music.ui.screens.LibraryScreen
import com.ar.music.ui.screens.SearchScreen
import com.ar.music.ui.theme.ARAccent
import com.ar.music.ui.theme.ARBackground
import com.ar.music.ui.theme.ARTextPrimary
import com.ar.music.ui.theme.ARTextSecondary

private enum class ARTab(val label: String) {
    Home("Home"),
    Search("Search"),
    Library("Library")
}

@Composable
fun ARMusicApp() {
    var currentTab by rememberSaveable { mutableStateOf(ARTab.Home) }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF1A1432), ARBackground)
                )
            ),
        containerColor = Color.Transparent,
        bottomBar = {
            Column {
                MiniPlayer()
                NavigationBar(containerColor = Color(0xD90E0E16)) {
                    ARTab.entries.forEach { tab ->
                        val icon = when (tab) {
                            ARTab.Home -> Icons.Rounded.Home
                            ARTab.Search -> Icons.Rounded.Search
                            ARTab.Library -> Icons.Rounded.LibraryMusic
                        }
                        NavigationBarItem(
                            selected = currentTab == tab,
                            onClick = { currentTab = tab },
                            icon = { Icon(icon, contentDescription = tab.label) },
                            label = { Text(tab.label) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = ARTextPrimary,
                                selectedTextColor = ARTextPrimary,
                                indicatorColor = ARAccent.copy(alpha = 0.28f),
                                unselectedIconColor = ARTextSecondary,
                                unselectedTextColor = ARTextSecondary
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Crossfade(
            targetState = currentTab,
            modifier = Modifier.padding(innerPadding),
            label = "tab_crossfade"
        ) { tab ->
            when (tab) {
                ARTab.Home -> HomeScreen()
                ARTab.Search -> SearchScreen()
                ARTab.Library -> LibraryScreen()
            }
        }
    }
}
