package com.ar.music.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.ar.music.data.model.*
import com.ar.music.ui.glass.ARGlassPanel
import com.ar.music.ui.glass.StudioIconPill
import com.ar.music.ui.theme.LocalARPalette

@Composable
fun PlayerOverlayScreen(
    track: Track,
    queue: List<Track>,
    bitrateLabel: String,
    isPlaying: Boolean,
    isLiked: Boolean,
    shuffleEnabled: Boolean,
    repeatEnabled: Boolean,
    playbackSpeed: Float,
    volume: Float,
    lyricStyle: LyricStyleOption,
    positionMs: Long,
    durationMs: Long,
    lyrics: List<LyricsLine>,
    isLoadingLyrics: Boolean,
    onClose: () -> Unit,
    onTogglePlay: () -> Unit,
    onToggleLike: () -> Unit,
    onToggleShuffle: () -> Unit,
    onToggleRepeat: () -> Unit,
    onCycleSpeed: () -> Unit,
    onVolumeChange: (Float) -> Unit,
    onSelectLyricStyle: (LyricStyleOption) -> Unit,
    onSelectQueueTrack: (Track) -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onSeek: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val p = LocalARPalette.current
    var activePane by remember { mutableStateOf("cover") } // cover | lyrics | queue

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top header bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            StudioIconPill(onClick = onClose) {
                Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Minimize", tint = p.ink, modifier = Modifier.size(24.dp))
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("NOW PLAYING · AR STUDIO", color = p.ink3, fontFamily = FontFamily.Monospace, fontSize = 10.sp, letterSpacing = 1.4.sp, fontWeight = FontWeight.SemiBold)
                Text(bitrateLabel, color = p.ink2, fontSize = 11.5.sp)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (activePane == "lyrics") p.ink else p.glassBg)
                        .clickable { activePane = if (activePane == "lyrics") "cover" else "lyrics" }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text("Lyrics", color = if (activePane == "lyrics") p.sky else p.ink2, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (activePane == "queue") p.ink else p.glassBg)
                        .clickable { activePane = if (activePane == "queue") "cover" else "queue" }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text("Queue", color = if (activePane == "queue") p.sky else p.ink2, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Main stage (Cover / Lyrics / Queue)
        when (activePane) {
            "queue" -> {
                ARGlassPanel(modifier = Modifier.fillMaxWidth().weight(1f), cornerRadius = 28.dp) {
                    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            Text("IN THE QUEUE (${queue.size} TRACKS)", color = p.ink3, fontFamily = FontFamily.Monospace, fontSize = 10.sp, letterSpacing = 1.2.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                        }
                        items(queue, key = { "q_${it.id}" }) { qTrack ->
                            val current = qTrack.id == track.id
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (current) p.accentSoft else p.glassBg.copy(alpha = 0.25f))
                                    .clickable {
                                        activePane = "cover"
                                        onSelectQueueTrack(qTrack)
                                    }
                                    .padding(10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(qTrack.title, color = if (current) p.accent else p.ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(qTrack.artist, color = p.ink3, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Text(formatTimeSec(qTrack.durationSec), color = p.ink3, fontFamily = FontFamily.Monospace, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
            "lyrics" -> {
                ARGlassPanel(modifier = Modifier.fillMaxWidth().weight(1f), cornerRadius = 28.dp) {
                    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(LyricStyleOption.entries) { st ->
                                val active = st == lyricStyle
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(if (active) p.ink else p.accentSoft)
                                        .clickable { onSelectLyricStyle(st) }
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                ) {
                                    Text(st.label, color = if (active) p.sky else p.ink, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        when {
                            isLoadingLyrics -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = p.accent)
                            }
                            lyrics.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text("No lyrics available for this track.", color = p.ink2, fontSize = 14.5.sp)
                            }
                            else -> {
                                val safeDur = durationMs.coerceAtLeast(1L)
                                val activeLineIdx = ((positionMs.toFloat() / safeDur.toFloat()) * lyrics.size)
                                    .toInt()
                                    .coerceIn(0, lyrics.lastIndex)
                                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    itemsIndexed(lyrics) { idx, line ->
                                        val isCurrent = idx == activeLineIdx
                                        val lineFont = when (lyricStyle) {
                                            LyricStyleOption.MINIMAL -> FontFamily.Monospace
                                            LyricStyleOption.APPLE -> FontFamily.SansSerif
                                            else -> FontFamily.Serif
                                        }
                                        val lineSize = when {
                                            lyricStyle == LyricStyleOption.MINIMAL -> if (isCurrent) 14.sp else 12.5.sp
                                            isCurrent -> 25.sp
                                            else -> 20.sp
                                        }
                                        val lineColor = when {
                                            lyricStyle == LyricStyleOption.CLASSIC -> p.ink
                                            isCurrent -> p.accent
                                            else -> p.ink2
                                        }
                                        Text(
                                            text = line.text,
                                            color = lineColor,
                                            fontFamily = lineFont,
                                            fontSize = lineSize,
                                            fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Normal,
                                            textAlign = if (lyricStyle == LyricStyleOption.MINIMAL) TextAlign.Center else TextAlign.Start,
                                            lineHeight = 30.sp,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            else -> {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.84f)
                            .aspectRatio(1f)
                            .shadow(24.dp, RoundedCornerShape(30.dp))
                            .clip(RoundedCornerShape(30.dp))
                            .background(p.accentSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        if (!track.artworkUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = track.artworkUrl,
                                contentDescription = track.title,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = p.accent, modifier = Modifier.size(64.dp))
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Track Title + Speed + Like
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(track.title, color = p.ink, fontFamily = FontFamily.Serif, fontSize = 28.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                val sub = buildString {
                    append(track.artist)
                    if (track.album.isNotBlank()) append(" · ${track.album}")
                }
                Text(sub, color = p.ink2, fontSize = 13.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(p.accentSoft)
                    .clickable { onCycleSpeed() }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text("${playbackSpeed}x", color = p.accent, fontFamily = FontFamily.Monospace, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.width(6.dp))
            StudioIconPill(onClick = onToggleLike) {
                Icon(
                    imageVector = if (isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = "Like",
                    tint = if (isLiked) p.accent else p.ink,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Scrubber
        val safeDur = durationMs.coerceAtLeast(1L)
        Slider(
            value = (positionMs.toFloat() / safeDur.toFloat()).coerceIn(0f, 1f),
            onValueChange = { onSeek((it * safeDur).toLong()) },
            colors = SliderDefaults.colors(thumbColor = p.accent, activeTrackColor = p.accent, inactiveTrackColor = p.line),
            modifier = Modifier.fillMaxWidth()
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(formatTimeMs(positionMs), color = p.ink3, fontFamily = FontFamily.Monospace, fontSize = 11.sp)
            Text(formatTimeMs(durationMs), color = p.ink3, fontFamily = FontFamily.Monospace, fontSize = 11.sp)
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Transport controls (Shuffle, Prev, Play/Pause, Next, Repeat)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onToggleShuffle) {
                Icon(Icons.Rounded.Shuffle, contentDescription = "Shuffle", tint = if (shuffleEnabled) p.accent else p.ink3)
            }
            IconButton(onClick = onPrev) {
                Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous", tint = p.ink, modifier = Modifier.size(34.dp))
            }
            Box(
                modifier = Modifier
                    .size(66.dp)
                    .clip(CircleShape)
                    .background(p.ink)
                    .clickable { onTogglePlay() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = "Play or pause",
                    tint = p.sky,
                    modifier = Modifier.size(34.dp)
                )
            }
            IconButton(onClick = onNext) {
                Icon(Icons.Rounded.SkipNext, contentDescription = "Next", tint = p.ink, modifier = Modifier.size(34.dp))
            }
            IconButton(onClick = onToggleRepeat) {
                Icon(Icons.Rounded.Repeat, contentDescription = "Repeat", tint = if (repeatEnabled) p.accent else p.ink3)
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Volume slider
        Row(
            modifier = Modifier.fillMaxWidth(0.84f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(Icons.Rounded.VolumeDown, contentDescription = null, tint = p.ink3, modifier = Modifier.size(18.dp))
            Slider(
                value = volume.coerceIn(0f, 1f),
                onValueChange = onVolumeChange,
                colors = SliderDefaults.colors(thumbColor = p.accent, activeTrackColor = p.accent, inactiveTrackColor = p.line),
                modifier = Modifier.weight(1f)
            )
            Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = p.ink3, modifier = Modifier.size(18.dp))
        }
    }
}
