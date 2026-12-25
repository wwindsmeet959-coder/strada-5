package com.ar.music.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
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
import com.ar.music.data.source.MusicSource
import com.ar.music.ui.glass.ARGlassPanel
import com.ar.music.ui.theme.LocalARPalette
import kotlinx.coroutines.launch

@Composable
fun SearchScreen(
    source: MusicSource,
    onTrackClick: (Track) -> Unit,
    modifier: Modifier = Modifier
) {
    val p = LocalARPalette.current
    var query by rememberSaveable { mutableStateOf("") }
    var results by remember { mutableStateOf<List<Track>>(emptyList()) }
    var isSearching by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Search",
            color = p.ink,
            fontFamily = FontFamily.Serif,
            fontSize = 36.sp
        )
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Songs, artists, albums...", color = p.ink3) },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = p.ink2) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { query = ""; results = emptyList() }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Clear", tint = p.ink2)
                    }
                }
            },
            shape = RoundedCornerShape(22.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = p.ink,
                unfocusedTextColor = p.ink,
                focusedBorderColor = p.accent,
                unfocusedBorderColor = p.glassBorder,
                focusedContainerColor = p.glassBg,
                unfocusedContainerColor = p.glassBg,
                cursorColor = p.accent
            ),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Button(
            onClick = {
                if (query.isNotBlank()) {
                    isSearching = true
                    scope.launch {
                        results = source.searchTracks(query)
                        isSearching = false
                    }
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = p.accent, contentColor = p.sky),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (isSearching) "Searching..." else "Search Catalogue", fontWeight = FontWeight.SemiBold)
        }
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 160.dp)
        ) {
            items(results, key = { it.id }) { track ->
                ARGlassPanel(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onTrackClick(track) },
                    cornerRadius = 20.dp
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(p.accentSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            if (track.artworkUrl != null) {
                                AsyncImage(
                                    model = track.artworkUrl,
                                    contentDescription = track.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = p.accent)
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = track.title,
                                color = p.ink,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = track.artist,
                                color = p.ink2,
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}
