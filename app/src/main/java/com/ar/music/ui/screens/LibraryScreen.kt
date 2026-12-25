package com.ar.music.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ar.music.data.model.Track
import com.ar.music.ui.glass.ARGlassPanel
import com.ar.music.ui.theme.LocalARPalette

@Composable
fun LibraryScreen(
    likedTracks: List<Track>,
    onTrackClick: (Track) -> Unit,
    modifier: Modifier = Modifier
) {
    val p = LocalARPalette.current
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(top = 20.dp, bottom = 160.dp)
    ) {
        item {
            Text(
                text = "Your Library",
                color = p.ink,
                fontFamily = FontFamily.Serif,
                fontSize = 36.sp
            )
        }
        if (likedTracks.isEmpty()) {
            item {
                ARGlassPanel(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text("Liked Songs", color = p.ink, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Tap the heart icon in Now Playing to save tracks to your library.", color = p.ink2, fontSize = 14.sp)
                    }
                }
            }
        } else {
            items(likedTracks, key = { it.id }) { track ->
                ARGlassPanel(
                    modifier = Modifier.fillMaxWidth().clickable { onTrackClick(track) },
                    cornerRadius = 20.dp
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(track.title, color = p.ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        Text(track.artist, color = p.ink2, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}
