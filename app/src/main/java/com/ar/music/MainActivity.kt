package com.ar.music

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.*
import com.ar.music.data.model.ThemeModeOption
import com.ar.music.data.storage.StudioLocalStore
import com.ar.music.ui.ARMusicApp
import com.ar.music.ui.theme.ARMusicTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val store = StudioLocalStore(this)
        setContent {
            var prefs by remember { mutableStateOf(store.loadPreferences()) }
            val systemDark = isSystemInDarkTheme()
            val isDark = when (prefs.themeMode) {
                ThemeModeOption.LIGHT -> false
                ThemeModeOption.DARK -> true
                ThemeModeOption.SYSTEM -> systemDark
            }
            SideEffect {
                enableEdgeToEdge(
                    statusBarStyle = if (isDark) SystemBarStyle.dark(AndroidColor.TRANSPARENT) else SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT),
                    navigationBarStyle = if (isDark) SystemBarStyle.dark(AndroidColor.TRANSPARENT) else SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                )
            }
            ARMusicTheme(darkTheme = isDark, glassIntensity = prefs.glassIntensity) {
                ARMusicApp(
                    prefs = prefs,
                    onUpdatePrefs = { prefs = it }
                )
            }
        }
    }
}
