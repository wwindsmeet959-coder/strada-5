package com.ar.music.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Exact design tokens ported from AR-music-main/src/styles/tokens.css
 * Editorial studio aesthetic: warm off-white neutrals, terracotta accent, subtle frosted glass.
 */
@Immutable
data class ARPalette(
    val isDark: Boolean,
    val sky: Color,
    val bgTop: Color,
    val bgBottom: Color,
    val ambientA: Color,
    val ambientB: Color,
    val ink: Color,
    val ink2: Color,
    val ink3: Color,
    val line: Color,
    val accent: Color,
    val accentSoft: Color,
    val glassBg: Color,
    val glassBorder: Color,
    val navBg: Color
)

val LightARPalette = ARPalette(
    isDark = false,
    sky = Color(0xFFF4F2ED),
    bgTop = Color(0xFFF8F7F4),
    bgBottom = Color(0xFFECEBE6),
    ambientA = Color(0x8CF6C4A8),
    ambientB = Color(0x80C4D6E8),
    ink = Color(0xFF171613),
    ink2 = Color(0xFF504C45),
    ink3 = Color(0xFF858076),
    line = Color(0x17171613),
    accent = Color(0xFFC7532C),
    accentSoft = Color(0x1AC7532C),
    glassBg = Color(0xB8FFFFFF),
    glassBorder = Color(0xCCFFFFFF),
    navBg = Color(0xD9FFFFFF)
)

val DarkARPalette = ARPalette(
    isDark = true,
    sky = Color(0xFF0D0E10),
    bgTop = Color(0xFF141518),
    bgBottom = Color(0xFF0A0B0D),
    ambientA = Color(0x8060483A),
    ambientB = Color(0x73344052),
    ink = Color(0xFFF3F1EC),
    ink2 = Color(0xFFC2BEB5),
    ink3 = Color(0xFF8E8A81),
    line = Color(0x1CFFFFFF),
    accent = Color(0xFFFF9569),
    accentSoft = Color(0x24FF9569),
    glassBg = Color(0xA61A1A1D),
    glassBorder = Color(0x24FFFFFF),
    navBg = Color(0xCC161619)
)

val LocalARPalette = staticCompositionLocalOf { LightARPalette }

@Composable
fun ARMusicTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val palette = if (darkTheme) DarkARPalette else LightARPalette
    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = palette.accent,
            background = palette.sky,
            surface = palette.glassBg,
            onPrimary = Color.Black,
            onBackground = palette.ink,
            onSurface = palette.ink
        )
    } else {
        lightColorScheme(
            primary = palette.accent,
            background = palette.sky,
            surface = palette.glassBg,
            onPrimary = Color.White,
            onBackground = palette.ink,
            onSurface = palette.ink
        )
    }

    CompositionLocalProvider(LocalARPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            content = content
        )
    }
}
