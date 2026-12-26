package com.nightshot.music.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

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
    val good: Color,
    val glassBg: Color,
    val glassBorder: Color
)

fun buildARPalette(darkTheme: Boolean, glassIntensity: Float = 0.62f): ARPalette {
    val alpha = (0.42f + glassIntensity.coerceIn(0.2f, 1f) * 0.44f).coerceIn(0.42f, 0.90f)
    return if (darkTheme) {
        ARPalette(
            isDark = true,
            sky = Color(0xFF0D0E10),
            bgTop = Color(0xFF141518),
            bgBottom = Color(0xFF0A0B0D),
            ambientA = Color(0x88824E34),
            ambientB = Color(0x7A344A6C),
            ink = Color(0xFFF3F1EC),
            ink2 = Color(0xFFC2BEB5),
            ink3 = Color(0xFF8E8A81),
            line = Color(0x22FFFFFF),
            accent = Color(0xFFFF9569),
            accentSoft = Color(0x28FF9569),
            good = Color(0xFF7FD3A3),
            glassBg = Color(0xFF1A1A1E).copy(alpha = alpha),
            glassBorder = Color(0x2EFFFFFF)
        )
    } else {
        ARPalette(
            isDark = false,
            sky = Color(0xFFF4F2ED),
            bgTop = Color(0xFFF8F7F4),
            bgBottom = Color(0xFFECEBE6),
            ambientA = Color(0x99F6C4A8),
            ambientB = Color(0x88C4D6E8),
            ink = Color(0xFF171613),
            ink2 = Color(0xFF504C45),
            ink3 = Color(0xFF858076),
            line = Color(0x19171613),
            accent = Color(0xFFC7532C),
            accentSoft = Color(0x1FC7532C),
            good = Color(0xFF2F7A54),
            glassBg = Color.White.copy(alpha = alpha),
            glassBorder = Color(0xD8FFFFFF)
        )
    }
}

val LocalARPalette = staticCompositionLocalOf { buildARPalette(false) }

@Composable
fun ARMusicTheme(
    darkTheme: Boolean = false,
    glassIntensity: Float = 0.62f,
    content: @Composable () -> Unit
) {
    val p = buildARPalette(darkTheme, glassIntensity)
    val scheme = if (darkTheme) {
        darkColorScheme(
            primary = p.accent,
            background = p.sky,
            surface = p.glassBg,
            onPrimary = Color.Black,
            onBackground = p.ink,
            onSurface = p.ink
        )
    } else {
        lightColorScheme(
            primary = p.accent,
            background = p.sky,
            surface = p.glassBg,
            onPrimary = Color.White,
            onBackground = p.ink,
            onSurface = p.ink
        )
    }
    CompositionLocalProvider(LocalARPalette provides p) {
        MaterialTheme(colorScheme = scheme, content = content)
    }
}
