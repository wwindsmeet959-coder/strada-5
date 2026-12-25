package com.ar.music.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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

/** Exact TRENDING_QUERIES from AR-music-main/src/pages/SearchPage.tsx */
private val TRENDING_QUERIES = listOf(
    "Arijit Singh", "Coldplay", "Taylor Swift", "Prateek Kuhad",
    "Shreya Ghoshal", "Ed Sheeran", "Diljit Dosanjh", "A. R. Rahman"
)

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

    val runSearch: (String) -> Unit = { q ->
        query = q
        if (q.isNotBlank()) {
            isSearching = true
            scope.launch {
                results = source.searchTracks(q)
                isSearching = false
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Search", color = p.ink, fontFamily = FontFamily.Serif, fontSize = 36.sp)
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
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(TRENDING_QUERIES) { term ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(p.accentSoft)
                        .clickable { runSearch(term) }
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                ) {
                    Text(term, color = p.accent, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
        Button(
            onClick = { runSearch(query) },
            colors = ButtonDefaults.buttonColors(containerColor = p.accent, contentColor = p.sky),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (isSearching) "Searching..." else "Search JioSaavn", fontWeight = FontWeight.SemiBold)
        }
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 165.dp)
        ) {
            items(results, key = { it.id }) { track ->
                ARGlassPanel(
                    modifier = Modifier.fillMaxWidth().clickable { onTrackClick(track) },
                    cornerRadius = 20.dp
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).background(p.accentSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            if (track.artworkUrl != null) {
                                AsyncImage(model = track.artworkUrl, contentDescription = track.title, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                            } else {
                                Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = p.accent)
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(track.title, color = p.ink, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(track.artist, color = p.ink2, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
    }
}
