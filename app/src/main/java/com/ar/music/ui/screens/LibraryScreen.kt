package com.ar.music.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ar.music.data.model.Track
import com.ar.music.ui.glass.ARGlassPanel
import com.ar.music.ui.theme.LocalARPalette

/** Exact tabs from AR-music-main/src/pages/LibraryPage.tsx */
private val LIBRARY_TABS = listOf("Liked Songs", "Playlists", "Albums", "Artists", "Downloads")

@Composable
fun LibraryScreen(
    likedTracks: List<Track>,
    onTrackClick: (Track) -> Unit,
    modifier: Modifier = Modifier
) {
    val p = LocalARPalette.current
    var selectedTab by rememberSaveable { mutableStateOf("Liked Songs") }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(top = 20.dp, bottom = 165.dp)
    ) {
        item {
            Text("Your Library", color = p.ink, fontFamily = FontFamily.Serif, fontSize = 36.sp)
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(LIBRARY_TABS) { tab ->
                    val active = tab == selectedTab
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .background(if (active) p.ink else p.glassBg)
                            .clickable { selectedTab = tab }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(tab, color = if (active) p.sky else p.ink2, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
        if (selectedTab == "Liked Songs" && likedTracks.isNotEmpty()) {
            items(likedTracks, key = { it.id }) { track ->
                ARGlassPanel(modifier = Modifier.fillMaxWidth().clickable { onTrackClick(track) }, cornerRadius = 20.dp) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(track.title, color = p.ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        Text(track.artist, color = p.ink2, fontSize = 13.sp)
                    }
                }
            }
        } else {
            item {
                ARGlassPanel(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(selectedTab, color = p.ink, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (selectedTab == "Liked Songs") "Tap the heart in Now Playing to save tracks here." else "No saved items in $selectedTab yet.",
                            color = p.ink2,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
    }
}
