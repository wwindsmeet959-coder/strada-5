package com.nightshot.music.ui.glass

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nightshot.music.data.model.Track
import com.nightshot.music.data.model.formatTimeSec
import com.nightshot.music.ui.theme.LocalARPalette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.skia.Image as SkiaImage

private suspend fun loadRemoteBitmap(url: String): ImageBitmap? = withContext(Dispatchers.IO) {
    runCatching {
        val bytes = java.net.URL(url).openStream().use { it.readBytes() }
        SkiaImage.makeFromEncoded(bytes).toComposeImageBitmap()
    }.getOrNull()
}

@Composable
fun DesktopCoverImage(
    url: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    if (url.isNullOrBlank()) return
    var bitmap by remember(url) { mutableStateOf<ImageBitmap?>(null) }
    LaunchedEffect(url) {
        bitmap = loadRemoteBitmap(url)
    }
    bitmap?.let { bmp ->
        Image(
            bitmap = bmp,
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier
        )
    }
}

@Composable
fun ARStudioBackdrop(
    ambientGlow: Float = 0.85f,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val p = LocalARPalette.current
    val glow = ambientGlow.coerceIn(0f, 1f)
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(p.bgTop, p.bgBottom)))
            .drawBehind {
                if (glow > 0.02f) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(p.ambientA.copy(alpha = (p.ambientA.alpha * glow).coerceIn(0f, 1f)), Color.Transparent),
                            Offset(size.width * 0.90f, size.height * 0.12f),
                            size.maxDimension * 0.56f
                        ),
                        radius = size.maxDimension * 0.56f,
                        center = Offset(size.width * 0.90f, size.height * 0.12f)
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(p.ambientB.copy(alpha = (p.ambientB.alpha * glow).coerceIn(0f, 1f)), Color.Transparent),
                            Offset(size.width * 0.16f, size.height * 0.90f),
                            size.maxDimension * 0.54f
                        ),
                        radius = size.maxDimension * 0.54f,
                        center = Offset(size.width * 0.16f, size.height * 0.90f)
                    )
                }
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
                elevation,
                shape,
                ambientColor = if (p.isDark) Color.Black else Color(0x241E1912),
                spotColor = if (p.isDark) Color.Black else Color(0x241E1912)
            )
            .clip(shape)
            .background(p.glassBg)
            .border(1.dp, p.glassBorder, shape),
        content = content
    )
}

@Composable
fun SectionHeader(
    eyebrow: String,
    title: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val p = LocalARPalette.current
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        Column(modifier = Modifier.weight(1f)) {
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
                fontSize = 25.sp
            )
        }
        if (actionLabel != null && onAction != null) {
            Text(
                text = actionLabel,
                color = p.accent,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onAction() }
                    .padding(horizontal = 6.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
fun CoverArtBox(
    url: String?,
    title: String,
    size: Dp,
    cornerRadius: Dp = 14.dp,
    modifier: Modifier = Modifier
) {
    val p = LocalARPalette.current
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
            .background(p.accentSoft),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.MusicNote,
            contentDescription = null,
            tint = p.accent,
            modifier = Modifier.size(size * 0.44f)
        )
        if (!url.isNullOrBlank()) {
            DesktopCoverImage(
                url = url,
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
fun StudioTrackTable(
    tracks: List<Track>,
    currentTrackId: String?,
    likedIds: Set<String>,
    emptyMessage: String,
    onTrackClick: (Track) -> Unit,
    onToggleLike: (Track) -> Unit,
    onAddToQueue: (Track) -> Unit
) {
    val p = LocalARPalette.current
    ARGlassPanel(modifier = Modifier.fillMaxWidth(), cornerRadius = 26.dp) {
        if (tracks.isEmpty()) {
            Text(
                text = emptyMessage,
                color = p.ink3,
                fontSize = 13.5.sp,
                modifier = Modifier.padding(18.dp)
            )
        } else {
            Column(modifier = Modifier.fillMaxWidth()) {
                tracks.forEachIndexed { idx, track ->
                    val isPlayingTrack = track.id == currentTrackId
                    val isLiked = likedIds.contains(track.id)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (isPlayingTrack) p.accentSoft else Color.Transparent)
                            .clickable { onTrackClick(track) }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "%02d".format(idx + 1),
                            color = if (isPlayingTrack) p.accent else p.ink3,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 11.sp,
                            modifier = Modifier.width(24.dp)
                        )
                        CoverArtBox(url = track.artworkUrl, title = track.title, size = 42.dp, cornerRadius = 11.dp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = track.title,
                                color = if (isPlayingTrack) p.accent else p.ink,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val sub = buildString {
                                append(track.artist.ifBlank { "Studio Artist" })
                                if (track.supports320) append(" · 320 kbps")
                            }
                            Text(
                                text = sub,
                                color = p.ink2,
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (track.durationSec > 0) {
                            Text(
                                text = formatTimeSec(track.durationSec),
                                color = p.ink3,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(end = 4.dp)
                            )
                        }
                        IconButton(
                            onClick = { onToggleLike(track) },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = if (isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = "Like",
                                tint = if (isLiked) p.accent else p.ink3,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(
                            onClick = { onAddToQueue(track) },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Queue",
                                tint = p.ink3,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    if (idx < tracks.lastIndex) {
                        HorizontalDivider(color = p.line, thickness = 0.8.dp)
                    }
                }
            }
        }
    }
}

@Composable
fun StudioIconPill(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val p = LocalARPalette.current
    Box(
        modifier = modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(p.glassBg)
            .border(1.dp, p.glassBorder, CircleShape)
            .clickable { onClick() },
        contentAlignment = Alignment.Center,
        content = content
    )
}
