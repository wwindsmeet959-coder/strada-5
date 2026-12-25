package com.ar.music.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowOutward
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ar.music.data.model.*
import com.ar.music.ui.glass.ARGlassPanel
import com.ar.music.ui.glass.SectionHeader
import com.ar.music.ui.theme.LocalARPalette
import kotlin.math.max
import kotlin.math.roundToInt

@Composable
fun ProfileScreen(
    profile: ListenerProfile,
    preferences: StudioPreferences,
    likedTracks: List<Track>,
    recentTracks: List<Track>,
    playlistCount: Int,
    onUpdateProfile: (ListenerProfile) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAboutCreator: () -> Unit,
    modifier: Modifier = Modifier
) {
    val p = LocalARPalette.current
    var showEditDialog by remember { mutableStateOf(false) }
    var draftName by remember(profile) { mutableStateOf(profile.displayName) }
    var draftBio by remember(profile) { mutableStateOf(profile.bio) }
    var draftLoc by remember(profile) { mutableStateOf(profile.location) }

    if (showEditDialog) {
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Edit profile", fontFamily = FontFamily.Serif, fontSize = 24.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(value = draftName, onValueChange = { draftName = it }, label = { Text("Display name") }, singleLine = true)
                    OutlinedTextField(value = draftBio, onValueChange = { draftBio = it }, label = { Text("Bio") })
                    OutlinedTextField(value = draftLoc, onValueChange = { draftLoc = it }, label = { Text("Location") }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onUpdateProfile(
                            profile.copy(
                                displayName = draftName.trim().ifBlank { profile.displayName },
                                bio = draftBio.trim(),
                                location = draftLoc.trim().ifBlank { profile.location }
                            )
                        )
                        showEditDialog = false
                    }
                ) { Text("Save", color = p.accent, fontWeight = FontWeight.SemiBold) }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) { Text("Cancel") }
            }
        )
    }

    val totalMinutes = max(1, ((likedTracks + recentTracks).sumOf { it.durationSec.coerceAtLeast(180) } / 60.0).roundToInt())
    val topArtists = remember(likedTracks, recentTracks) {
        val counts = LinkedHashMap<String, Int>()
        (recentTracks + likedTracks).forEach { t ->
            val artist = t.artist.substringBefore(",").trim().ifBlank { "Studio Artist" }
            counts[artist] = (counts[artist] ?: 0) + t.durationSec.coerceAtLeast(180)
        }
        counts.entries.sortedByDescending { it.value }.take(5)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 185.dp)
    ) {
        // Header + Open settings pill
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text("PROFILE", color = p.ink3, fontFamily = FontFamily.Monospace, fontSize = 10.sp, letterSpacing = 1.4.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(3.dp))
                    Row {
                        Text("Your listening ", color = p.ink, fontFamily = FontFamily.Serif, fontSize = 34.sp)
                        Text("glass.", color = p.accent, fontFamily = FontFamily.Serif, fontStyle = FontStyle.Italic, fontSize = 34.sp)
                    }
                }
                ARGlassPanel(modifier = Modifier.clickable { onOpenSettings() }, cornerRadius = 999.dp, elevation = 6.dp) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.Settings, contentDescription = null, tint = p.ink, modifier = Modifier.size(16.dp))
                        Text("Settings", color = p.ink, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }

        // Profile Hero Card
        item {
            ARGlassPanel(modifier = Modifier.fillMaxWidth(), cornerRadius = 30.dp) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(p.accentSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(profile.monogram, color = p.accent, fontFamily = FontFamily.Serif, fontSize = 26.sp)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("GLASS MEMBER · LOCAL-FIRST PROFILE", color = p.accent, fontFamily = FontFamily.Monospace, fontSize = 9.5.sp, letterSpacing = 1.2.sp, fontWeight = FontWeight.SemiBold)
                            Text(profile.displayName, color = p.ink, fontFamily = FontFamily.Serif, fontSize = 28.sp)
                            Text(profile.bio, color = p.ink2, fontSize = 13.sp, lineHeight = 18.sp)
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        MetaPill(profile.location)
                        MetaPill(preferences.audioQuality.shortLabel)
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(p.glassBg)
                                .clickable { showEditDialog = true }
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = null, tint = p.ink2, modifier = Modifier.size(13.dp))
                            Text("Edit", color = p.ink2, fontSize = 11.5.sp, fontWeight = FontWeight.Medium)
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatTile("LIKED", "${likedTracks.size}", Modifier.weight(1f))
                        StatTile("PLAYLISTS", "$playlistCount", Modifier.weight(1f))
                        StatTile("RECENT", "${recentTracks.size}", Modifier.weight(1f))
                        StatTile("STUDIO", "${totalMinutes}m", Modifier.weight(1f))
                    }
                }
            }
        }

        // Most played artists
        item {
            SectionHeader(eyebrow = "From your library & plays", title = "Most played artists")
            Spacer(modifier = Modifier.height(10.dp))
            ARGlassPanel(modifier = Modifier.fillMaxWidth(), cornerRadius = 26.dp) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (topArtists.isEmpty()) {
                        Text("Play a few tracks to build your listening breakdown.", color = p.ink3, fontSize = 13.sp)
                    } else {
                        topArtists.forEachIndexed { idx, (name, sec) ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("${idx + 1}.  $name", color = p.ink, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                Text("${max(1, sec / 60)}m", color = p.ink3, fontFamily = FontFamily.Monospace, fontSize = 12.sp)
                            }
                            if (idx < topArtists.lastIndex) HorizontalDivider(color = p.line, thickness = 0.7.dp)
                        }
                    }
                }
            }
        }

        // Your studio data (zero external provider branding)
        item {
            SectionHeader(eyebrow = "Local-first · Streaming", title = "Your studio data")
            Spacer(modifier = Modifier.height(10.dp))
            ARGlassPanel(modifier = Modifier.fillMaxWidth(), cornerRadius = 26.dp) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    DataRow("Audio Engine", "AR Studio Native")
                    HorizontalDivider(color = p.line, thickness = 0.7.dp)
                    DataRow("Preferred Bitrate", preferences.audioQuality.label)
                    HorizontalDivider(color = p.line, thickness = 0.7.dp)
                    DataRow("Library Storage", "On this device only")
                    HorizontalDivider(color = p.line, thickness = 0.7.dp)
                    DataRow("Active Theme", if (p.isDark) "Dark Studio" else "Light Studio")
                    HorizontalDivider(color = p.line, thickness = 0.7.dp)
                    DataRow("Lyric Style", preferences.lyricStyle.label)
                }
            }
        }

        // About the Creator & Signature
        item {
            ARGlassPanel(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenAboutCreator() },
                cornerRadius = 26.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(p.accentSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("N", color = p.accent, fontFamily = FontFamily.Serif, fontSize = 24.sp)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("ABOUT THE CREATOR & SIGNATURE", color = p.accent, fontFamily = FontFamily.Monospace, fontSize = 9.5.sp, letterSpacing = 1.2.sp, fontWeight = FontWeight.SemiBold)
                        Text("${CreatorCopy.NAME} · ${CreatorCopy.ROLE}", color = p.ink, fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold)
                        Text("Read the full story, vision, message & signature (v${CreatorCopy.VERSION})", color = p.ink2, fontSize = 12.sp)
                    }
                    Icon(Icons.Rounded.ArrowOutward, contentDescription = "Open", tint = p.accent)
                }
            }
        }
    }
}

@Composable
private fun MetaPill(text: String) {
    val p = LocalARPalette.current
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(p.accentSoft)
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(text, color = p.accent, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun StatTile(label: String, value: String, modifier: Modifier = Modifier) {
    val p = LocalARPalette.current
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(p.accentSoft)
            .padding(10.dp)
    ) {
        Column {
            Text(value, color = p.ink, fontFamily = FontFamily.Serif, fontSize = 22.sp)
            Text(label, color = p.ink3, fontFamily = FontFamily.Monospace, fontSize = 8.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun DataRow(label: String, value: String) {
    val p = LocalARPalette.current
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = p.ink2, fontSize = 13.5.sp)
        Text(value, color = p.ink, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
    }
}
