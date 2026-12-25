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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.ar.music.data.model.HomeFeedData
import com.ar.music.data.model.StudioCatalog
import com.ar.music.data.model.Track
import com.ar.music.data.model.formatTimeSec
import com.ar.music.ui.glass.ARGlassPanel
import com.ar.music.ui.glass.CoverArtBox
import com.ar.music.ui.glass.SectionHeader
import com.ar.music.ui.glass.StudioTrackTable
import com.ar.music.ui.theme.LocalARPalette
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private fun greetingWord(): String {
    val h = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when {
        h < 5 -> "GOOD NIGHT"
        h < 12 -> "GOOD MORNING"
        h < 18 -> "GOOD AFTERNOON"
        else -> "GOOD EVENING"
    }
}

private fun todayLabel(): String =
    SimpleDateFormat("EEEE, d MMM", Locale.ENGLISH).format(Date()).uppercase(Locale.ENGLISH)

@Composable
fun HomeScreen(
    listenerFirstName: String,
    feed: HomeFeedData,
    isLoading: Boolean,
    currentTrackId: String?,
    recentTracks: List<Track>,
    likedIds: Set<String>,
    onPlayTrack: (Track, List<Track>) -> Unit,
    onToggleLike: (Track) -> Unit,
    onAddToQueue: (Track) -> Unit,
    onRefreshFeed: () -> Unit,
    onOpenSearchWithQuery: (String, String) -> Unit,
    onJumpToLibrary: () -> Unit,
    modifier: Modifier = Modifier
) {
    val p = LocalARPalette.current

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 185.dp)
    ) {
        // Greeting + "Sound, held in glass."
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        text = "${greetingWord()}, ${listenerFirstName.uppercase()}",
                        color = p.ink3,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        letterSpacing = 1.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Sound, held ", color = p.ink, fontFamily = FontFamily.Serif, fontSize = 36.sp)
                        Text("in", color = p.accent, fontFamily = FontFamily.Serif, fontStyle = FontStyle.Italic, fontSize = 36.sp)
                        Text(" glass.", color = p.ink, fontFamily = FontFamily.Serif, fontSize = 36.sp)
                    }
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = todayLabel(),
                color = p.ink3,
                fontFamily = FontFamily.Monospace,
                fontSize = 10.sp,
                letterSpacing = 1.1.sp
            )
        }

        // Featured Editor's Pick Hero Card
        item {
            val hero = feed.featured
            ARGlassPanel(modifier = Modifier.fillMaxWidth(), cornerRadius = 30.dp) {
                if (isLoading && hero == null) {
                    Row(
                        modifier = Modifier.padding(24.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(color = p.accent, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        Text("Tuning AR Studio feed…", color = p.ink2, fontSize = 14.sp)
                    }
                } else if (hero != null) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "EDITOR'S PICK · STUDIO LIVE",
                            color = p.accent,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            letterSpacing = 1.4.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = hero.title,
                                    color = p.ink,
                                    fontFamily = FontFamily.Serif,
                                    fontSize = 30.sp,
                                    lineHeight = 33.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                val sub = buildString {
                                    append(hero.artist)
                                    if (hero.album.isNotBlank()) append(" · ${hero.album}")
                                    if (!hero.year.isNullOrBlank()) append(" · ${hero.year}")
                                }
                                Text(sub, color = p.ink2, fontSize = 13.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                            CoverArtBox(
                                url = hero.artworkUrl,
                                title = hero.title,
                                size = 98.dp,
                                cornerRadius = 22.dp,
                                modifier = Modifier.clickable { onPlayTrack(hero, feed.trending) }
                            )
                        }
                        Text(
                            text = "Warm editorial glass playback with high-bitrate studio audio and synced lyrics.",
                            color = p.ink2,
                            fontSize = 13.sp,
                            lineHeight = 19.sp
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Button(
                                onClick = { onPlayTrack(hero, feed.trending) },
                                colors = ButtonDefaults.buttonColors(containerColor = p.accent, contentColor = p.sky),
                                shape = RoundedCornerShape(999.dp),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Play now", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            }
                            OutlinedButton(
                                onClick = { onAddToQueue(hero) },
                                shape = RoundedCornerShape(999.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, tint = p.ink, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Queue", color = p.ink, fontSize = 13.sp)
                            }
                            val liked = likedIds.contains(hero.id)
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(p.accentSoft)
                                    .clickable { onToggleLike(hero) },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (liked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                    contentDescription = "Like",
                                    tint = p.accent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        val spec = "${formatTimeSec(hero.durationSec)} · ${if (hero.supports320) "320 KBPS" else "160 KBPS"} · STUDIO AUDIO · WARM / FOCUS"
                        Text(
                            text = spec,
                            color = p.ink3,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 10.sp,
                            letterSpacing = 0.8.sp
                        )
                    }
                } else {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Unable to load live feed", color = p.ink, fontFamily = FontFamily.Serif, fontSize = 24.sp)
                        Text("Check your internet connection and tap Refresh.", color = p.ink2, fontSize = 13.sp)
                        Button(
                            onClick = onRefreshFeed,
                            colors = ButtonDefaults.buttonColors(containerColor = p.accent, contentColor = p.sky),
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Text("Refresh feed")
                        }
                    }
                }
            }
        }

        // Continue listening
        if (recentTracks.isNotEmpty()) {
            item {
                SectionHeader(
                    eyebrow = "Jump back in",
                    title = "Continue listening",
                    actionLabel = "Your library ->",
                    onAction = onJumpToLibrary
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(recentTracks.take(8), key = { "rec_${it.id}" }) { track ->
                        ARGlassPanel(
                            modifier = Modifier
                                .width(205.dp)
                                .clickable { onPlayTrack(track, recentTracks) },
                            cornerRadius = 20.dp
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CoverArtBox(url = track.artworkUrl, title = track.title, size = 44.dp, cornerRadius = 12.dp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(track.title, color = p.ink, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(track.artist, color = p.ink2, fontSize = 11.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Quick picks 01-04
        if (feed.quickPicks.isNotEmpty()) {
            item {
                SectionHeader(
                    eyebrow = "One tap away",
                    title = "Quick picks",
                    actionLabel = "Refresh",
                    onAction = onRefreshFeed
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    itemsIndexed(feed.quickPicks, key = { _, t -> "qp_${t.id}" }) { idx, track ->
                        ARGlassPanel(
                            modifier = Modifier
                                .width(172.dp)
                                .clickable { onPlayTrack(track, feed.trending) },
                            cornerRadius = 24.dp
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("%02d".format(idx + 1), color = p.ink3, fontFamily = FontFamily.Serif, fontSize = 26.sp)
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(999.dp))
                                            .background(p.accentSoft)
                                            .padding(horizontal = 8.dp, vertical = 3.dp)
                                    ) {
                                        Text(
                                            text = if (track.supports320) "320 KBPS" else "HI-FI",
                                            color = p.accent,
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(p.accentSoft)
                                ) {
                                    if (!track.artworkUrl.isNullOrBlank()) {
                                        AsyncImage(
                                            model = track.artworkUrl,
                                            contentDescription = track.title,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                }
                                Column {
                                    Text(track.title, color = p.ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(track.artist, color = p.ink2, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Trending now track table
        item {
            SectionHeader(eyebrow = "What the room is playing", title = "Trending now")
            Spacer(modifier = Modifier.height(10.dp))
            StudioTrackTable(
                tracks = feed.trending,
                currentTrackId = currentTrackId,
                likedIds = likedIds,
                emptyMessage = if (isLoading) "Loading trending tracks…" else "No trending tracks loaded yet.",
                onTrackClick = { onPlayTrack(it, feed.trending) },
                onToggleLike = onToggleLike,
                onAddToQueue = onAddToQueue
            )
        }

        // Browse by mood and genre
        item {
            SectionHeader(eyebrow = "Tune by atmosphere", title = "Browse by mood and genre")
            Spacer(modifier = Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                StudioCatalog.moods.chunked(2).forEach { pair ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        pair.forEach { mood ->
                            ARGlassPanel(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { onOpenSearchWithQuery(mood.query, mood.label) },
                                cornerRadius = 20.dp
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(mood.label, color = p.ink, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("STUDIO MIX", color = p.ink3, fontFamily = FontFamily.Monospace, fontSize = 9.sp)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(p.accentSoft),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = p.accent, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Curated Playlists to explore
        item {
            SectionHeader(eyebrow = "Curated for the room you're in", title = "Playlists to explore")
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(StudioCatalog.editorialPlaylists, key = { it.tag }) { pl ->
                    ARGlassPanel(
                        modifier = Modifier
                            .width(205.dp)
                            .clickable { onOpenSearchWithQuery(pl.query, pl.title) },
                        cornerRadius = 24.dp
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(pl.tag, color = p.accent, fontFamily = FontFamily.Monospace, fontSize = 9.5.sp, letterSpacing = 1.2.sp, fontWeight = FontWeight.Bold)
                            Text(pl.title, color = p.ink, fontFamily = FontFamily.Serif, fontSize = 23.sp)
                            Text(pl.subtitle, color = p.ink2, fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }

        // Artists to know
        item {
            SectionHeader(eyebrow = "Voices shaping the catalog", title = "Artists to know")
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(StudioCatalog.artists, key = { it.name }) { artist ->
                    ARGlassPanel(
                        modifier = Modifier
                            .width(156.dp)
                            .clickable { onOpenSearchWithQuery(artist.name, artist.name) },
                        cornerRadius = 24.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(p.accentSoft),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(artist.name.take(1), color = p.accent, fontFamily = FontFamily.Serif, fontSize = 28.sp)
                            }
                            Text(artist.name, color = p.ink, fontFamily = FontFamily.Serif, fontSize = 19.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(artist.subtitle, color = p.ink2, fontSize = 11.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
    }
}
