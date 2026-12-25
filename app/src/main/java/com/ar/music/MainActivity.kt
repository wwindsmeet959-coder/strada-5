package com.ar.music

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.ar.music.ui.ARMusicApp
import com.ar.music.ui.theme.ARMusicTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
        )
        setContent {
            var isDark by rememberSaveable { mutableStateOf(false) }
            ARMusicTheme(darkTheme = isDark) {
                ARMusicApp(
                    isDark = isDark,
                    onToggleTheme = {
                        isDark = !isDark
                        enableEdgeToEdge(
                            statusBarStyle = if (isDark) {
                                SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                            } else {
                                SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                            },
                            navigationBarStyle = if (isDark) {
                                SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                            } else {
                                SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                            }
                        )
                    }
                )
            }
        }
    }
}
