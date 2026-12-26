package com.nightshot.music.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nightshot.music.data.model.StudioCatalog
import com.nightshot.music.data.model.Track
import com.nightshot.music.data.model.UserPlaylist
import com.nightshot.music.ui.glass.ARGlassPanel
import com.nightshot.music.ui.glass.StudioTrackTable
import com.nightshot.music.ui.theme.LocalARPalette

private val LIB_TABS = listOf("Liked Songs", "Playlists", "Albums", "Artists", "Downloads")

@Composable
fun LibraryScreen(
    likedTracks: List<Track>,
    recentTracks: List<Track>,
    playlists: List<UserPlaylist>,
    currentTrackId: String?,
    likedIds: Set<String>,
    onPlayTrack: (Track, List<Track>) -> Unit,
    onToggleLike: (Track) -> Unit,
    onAddToQueue: (Track) -> Unit,
    onCreatePlaylist: (String) -> Unit,
    onOpenArtistSearch: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val p = LocalARPalette.current
    var selectedTab by rememberSaveable { mutableStateOf("Liked Songs") }
    var showNewPlaylistDialog by remember { mutableStateOf(false) }
    var newPlaylistName by remember { mutableStateOf("") }

    if (showNewPlaylistDialog) {
        AlertDialog(
            onDismissRequest = { showNewPlaylistDialog = false },
            title = { Text("New playlist", fontFamily = FontFamily.Serif, fontSize = 24.sp) },
            text = {
                OutlinedTextField(
                    value = newPlaylistName,
                    onValueChange = { newPlaylistName = it },
                    placeholder = { Text("Playlist name") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (newPlaylistName.isNotBlank()) {
                            onCreatePlaylist(newPlaylistName.trim())
                            newPlaylistName = ""
                            showNewPlaylistDialog = false
                        }
                    }
                ) { Text("Create", color = p.accent, fontWeight = FontWeight.SemiBold) }
            },
            dismissButton = {
                TextButton(onClick = { showNewPlaylistDialog = false }) { Text("Cancel") }
            }
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 185.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text("YOUR COLLECTION", color = p.ink3, fontFamily = FontFamily.Monospace, fontSize = 10.sp, letterSpacing = 1.4.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(3.dp))
                    Row {
                        Text("Your ", color = p.ink, fontFamily = FontFamily.Serif, fontSize = 36.sp)
                        Text("Library.", color = p.accent, fontFamily = FontFamily.Serif, fontStyle = FontStyle.Italic, fontSize = 36.sp)
                    }
                }
                Button(
                    onClick = { showNewPlaylistDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = p.ink, contentColor = p.sky),
                    shape = RoundedCornerShape(999.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("New playlist", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(LIB_TABS) { tab ->
                    val active = tab == selectedTab
                    val label = if (tab == "Liked Songs") "$tab (${likedTracks.size})" else tab
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (active) p.ink else p.glassBg)
                            .clickable { selectedTab = tab }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(label, color = if (active) p.sky else p.ink2, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }

        item {
            val activeList = when (selectedTab) {
                "Liked Songs" -> likedTracks
                else -> recentTracks
            }
            val eyebrow = when (selectedTab) {
                "Liked Songs" -> "PLAYLIST · AUTO-UPDATED"
                "Playlists" -> "PERSONAL COLLECTIONS"
                "Artists" -> "FROM YOUR LISTENING"
                else -> "COLLECTION · ON THIS DEVICE"
            }
            val subtitle = when (selectedTab) {
                "Liked Songs" -> "${likedTracks.size} hearted tracks saved on this device."
                "Playlists" -> "${playlists.size} local playlists created."
                "Artists" -> "Tap any artist to browse their full studio catalog."
                else -> "Recently played records and listening sessions."
            }
            ARGlassPanel(modifier = Modifier.fillMaxWidth(), cornerRadius = 28.dp) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(eyebrow, color = p.accent, fontFamily = FontFamily.Monospace, fontSize = 10.sp, letterSpacing = 1.3.sp, fontWeight = FontWeight.SemiBold)
                    Text(selectedTab, color = p.ink, fontFamily = FontFamily.Serif, fontSize = 30.sp)
                    Text(subtitle, color = p.ink2, fontSize = 13.sp)
                    if (activeList.isNotEmpty() && selectedTab != "Playlists" && selectedTab != "Artists") {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { onPlayTrack(activeList.first(), activeList) },
                                colors = ButtonDefaults.buttonColors(containerColor = p.accent, contentColor = p.sky),
                                shape = RoundedCornerShape(999.dp)
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Play", fontWeight = FontWeight.SemiBold)
                            }
                            OutlinedButton(
                                onClick = {
                                    val shuffled = activeList.shuffled()
                                    onPlayTrack(shuffled.first(), shuffled)
                                },
                                shape = RoundedCornerShape(999.dp)
                            ) {
                                Icon(Icons.Rounded.Shuffle, contentDescription = null, tint = p.ink, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Shuffle", color = p.ink)
                            }
                        }
                    }
                }
            }
        }

        when (selectedTab) {
            "Liked Songs" -> item {
                StudioTrackTable(
                    tracks = likedTracks,
                    currentTrackId = currentTrackId,
                    likedIds = likedIds,
                    emptyMessage = "Tap the heart on any song to save it to Liked Songs.",
                    onTrackClick = { onPlayTrack(it, likedTracks) },
                    onToggleLike = onToggleLike,
                    onAddToQueue = onAddToQueue
                )
            }
            "Playlists" -> items(playlists, key = { it.id }) { pl ->
                ARGlassPanel(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("PLAYLIST", color = p.accent, fontFamily = FontFamily.Monospace, fontSize = 9.5.sp, letterSpacing = 1.2.sp)
                            Text(pl.name, color = p.ink, fontFamily = FontFamily.Serif, fontSize = 23.sp)
                            Text("${pl.tracks.size} tracks", color = p.ink2, fontSize = 12.5.sp)
                        }
                    }
                }
            }
            "Artists" -> item {
                val names = (likedTracks + recentTracks)
                    .map { it.artist.substringBefore(",").trim() }
                    .filter { it.isNotBlank() }
                    .distinct()
                    .ifEmpty { StudioCatalog.artists.map { it.name } }
                ARGlassPanel(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        names.chunked(2).forEach { pair ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                pair.forEach { artistName ->
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(p.accentSoft)
                                            .clickable { onOpenArtistSearch(artistName) }
                                            .padding(horizontal = 12.dp, vertical = 10.dp)
                                    ) {
                                        Text(artistName, color = p.accent, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            else -> item {
                StudioTrackTable(
                    tracks = recentTracks,
                    currentTrackId = currentTrackId,
                    likedIds = likedIds,
                    emptyMessage = "Play tracks from Home or Search to populate $selectedTab.",
                    onTrackClick = { onPlayTrack(it, recentTracks) },
                    onToggleLike = onToggleLike,
                    onAddToQueue = onAddToQueue
                )
            }
        }
    }
}
