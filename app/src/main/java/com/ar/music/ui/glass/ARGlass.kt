package com.ar.music.ui.glass

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ar.music.ui.theme.LocalARPalette

/**
 * Editorial Studio Backdrop — mirrors body::before in tokens.css
 */
@Composable
fun ARStudioBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val p = LocalARPalette.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(p.bgTop, p.bgBottom)))
            .drawBehind {
                // Top-right warm peach/terracotta glow
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(p.ambientA, Color.Transparent),
                        center = Offset(size.width * 0.88f, size.height * 0.12f),
                        radius = size.maxDimension * 0.55f
                    ),
                    radius = size.maxDimension * 0.55f,
                    center = Offset(size.width * 0.88f, size.height * 0.12f)
                )
                // Bottom-right soft slate glow
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(p.ambientB, Color.Transparent),
                        center = Offset(size.width * 0.78f, size.height * 0.90f),
                        radius = size.maxDimension * 0.52f
                    ),
                    radius = size.maxDimension * 0.52f,
                    center = Offset(size.width * 0.78f, size.height * 0.90f)
                )
            },
        content = content
    )
}

@Composable
fun ARGlassPanel(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 26.dp,
    elevation: Dp = 10.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val p = LocalARPalette.current
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .shadow(
                elevation = elevation,
                shape = shape,
                ambientColor = if (p.isDark) Color.Black else Color(0x281E1912),
                spotColor = if (p.isDark) Color.Black else Color(0x281E1912)
            )
            .clip(shape)
            .background(p.glassBg)
            .border(1.dp, p.glassBorder, shape),
        content = content
    )
}
