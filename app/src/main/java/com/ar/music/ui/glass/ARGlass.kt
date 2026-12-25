package com.ar.music.ui.glass

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ar.music.ui.theme.LocalARPalette

@Composable
fun ARStudioBackdrop(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    val p = LocalARPalette.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(p.bgTop, p.bgBottom)))
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(listOf(p.ambientA, Color.Transparent), Offset(size.width * 0.88f, size.height * 0.12f), size.maxDimension * 0.55f),
                    radius = size.maxDimension * 0.55f,
                    center = Offset(size.width * 0.88f, size.height * 0.12f)
                )
                drawCircle(
                    brush = Brush.radialGradient(listOf(p.ambientB, Color.Transparent), Offset(size.width * 0.78f, size.height * 0.92f), size.maxDimension * 0.52f),
                    radius = size.maxDimension * 0.52f,
                    center = Offset(size.width * 0.78f, size.height * 0.92f)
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
            .shadow(elevation, shape, ambientColor = if (p.isDark) Color.Black else Color(0x221E1912), spotColor = if (p.isDark) Color.Black else Color(0x221E1912))
            .clip(shape)
            .background(p.glassBg)
            .border(1.dp, p.glassBorder, shape),
        content = content
    )
}

@Composable
fun SectionHeader(eyebrow: String, title: String, modifier: Modifier = Modifier) {
    val p = LocalARPalette.current
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = eyebrow.uppercase(),
            color = p.ink3,
            fontFamily = FontFamily.Monospace,
            fontSize = 10.sp,
            letterSpacing = 1.4.sp,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = title,
            color = p.ink,
            fontFamily = FontFamily.Serif,
            fontSize = 24.sp
        )
    }
}
