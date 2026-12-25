package com.ar.music.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val ARDarkColorScheme = darkColorScheme(
    primary = ARAccent,
    secondary = ARAccentSoft,
    background = ARBackground,
    surface = ARSurface,
    surfaceVariant = ARSurface,
    onPrimary = ARTextPrimary,
    onSecondary = ARBackground,
    onBackground = ARTextPrimary,
    onSurface = ARTextPrimary,
    onSurfaceVariant = ARTextSecondary,
    outline = ARGlassBorder
)

@Composable
fun ARMusicTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = ARDarkColorScheme,
        content = content
    )
}
