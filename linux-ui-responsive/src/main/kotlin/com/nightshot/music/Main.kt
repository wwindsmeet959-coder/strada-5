package com.nightshot.music

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.nightshot.music.data.model.StudioPreferences
import com.nightshot.music.data.model.ThemeModeOption
import com.nightshot.music.ui.ARMusicApp
import com.nightshot.music.ui.AdaptiveDensityBox
import com.nightshot.music.ui.theme.ARMusicTheme

fun main() = application {
    val windowState = rememberWindowState(width = 560.dp, height = 900.dp)

    Window(
        onCloseRequest = ::exitApplication,
        title = "Night Shot",
        state = windowState
    ) {
        var prefs by remember { mutableStateOf(StudioPreferences()) }
        val systemDark = isSystemInDarkTheme()
        val isDark = when (prefs.themeMode) {
            ThemeModeOption.LIGHT -> false
            ThemeModeOption.DARK -> true
            ThemeModeOption.SYSTEM -> systemDark
        }

        ARMusicTheme(darkTheme = isDark, glassIntensity = prefs.glassIntensity) {
            AdaptiveDensityBox {
                ARMusicApp(
                    prefs = prefs,
                    onUpdatePrefs = { prefs = it }
                )
            }
        }
    }
}
