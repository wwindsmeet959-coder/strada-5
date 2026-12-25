package com.ar.music.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.ar.music.data.model.Track
import com.ar.music.ui.glass.ARGlassPanel
import com.ar.music.ui.glass.SectionHeader
import com.ar.music.ui.theme.LocalARPalette
import java.util.Calendar

private fun greeting(): String {
    val h = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when {
        h < 5 -> "Good night"
        h < 12 -> "Good morning"
        h < 18 -> "Good afternoon"
        else -> "Good evening"
    }
}

@Composable
fun HomeScreen(
    tracks: List<Track>,
    isLoading: Boolean,
    onTrackClick: (Track) -> Unit,
    modifier: Modifier = Modifier
) {
    val p = LocalARPalette.current

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
        contentPadding = PaddingValues(top = 20.dp, bottom = 165.dp)
    ) {
        item {
            Column {
                Text("AR MUSIC · EDITORIAL STUDIO", color = p.accent, fontFamily = FontFamily.Monospace, fontSize = 10.sp, letterSpacing = 1.6.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(greeting(), color = p.ink, fontFamily = FontFamily.Serif, fontSize = 38.sp)
            }
        }

        if (isLoading) {
            item {
                ARGlassPanel(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(22.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        CircularProgressIndicator(color = p.accent, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        Text("Loading studio feed...", color = p.ink2, fontSize = 14.sp)
                    }
                }
            }
        } else if (tracks.isNotEmpty()) {
            val hero = tracks.first()
            item {
                ARGlassPanel(
                    modifier = Modifier.fillMaxWidth().clickable { onTrackClick(hero) },
                    cornerRadius = 30.dp
                ) {
                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(88.dp).clip(RoundedCornerShape(20.dp)).background(p.accentSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            if (hero.artworkUrl != null) {
                                AsyncImage(model = hero.artworkUrl, contentDescription = hero.title, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                            } else {
                                Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = p.accent)
                            }
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("NOW TRENDING", color = p.accent, fontFamily = FontFamily.Monospace, fontSize = 10.sp, letterSpacing = 1.4.sp)
                            Text(hero.title, color = p.ink, fontFamily = FontFamily.Serif, fontSize = 24.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(hero.artist, color = p.ink2, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Icon(Icons.Rounded.PlayArrow, contentDescription = "Play", tint = p.accent, modifier = Modifier.size(28.dp))
                    }
                }
            }

            item {
                SectionHeader(eyebrow = "Live catalogue", title = "Latest & Trending")
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(tracks.drop(1).take(10), key = { it.id }) { track ->
                        ARGlassPanel(
                            modifier = Modifier.width(148.dp).clickable { onTrackClick(track) },
                            cornerRadius = 22.dp
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Box(
                                    modifier = Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(16.dp)).background(p.accentSoft),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (track.artworkUrl != null) {
                                        AsyncImage(model = track.artworkUrl, contentDescription = track.title, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                                    } else {
                                        Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = p.accent)
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(track.title, color = p.ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(track.artist, color = p.ink2, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }
    }
}
