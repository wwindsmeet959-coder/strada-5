package com.nightshot.music.ui

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Linux / desktop stretch wrapper.
 *
 * Keeps the original phone-tuned dp/sp layout untouched, and simply upscales the
 * Compose density so the same UI fills and stretches across a Linux desktop
 * window. The scaling is uniform (aspect-preserving) and clamped so it never
 * becomes absurd on very large monitors.
 */
@Composable
fun AdaptiveDensityBox(
    referenceShortSide: Dp = 520.dp,
    minScale: Float = 1f,
    maxScale: Float = 2.6f,
    content: @Composable () -> Unit
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val shortSide = minOf(maxWidth.value, maxHeight.value)
        val scale = (shortSide / referenceShortSide.value)
            .coerceIn(minScale, maxScale)
        val base = LocalDensity.current
        val scaled = remember(scale, base.density, base.fontScale) {
            Density(density = base.density * scale, fontScale = base.fontScale)
        }
        CompositionLocalProvider(LocalDensity provides scaled) {
            content()
        }
    }
}
