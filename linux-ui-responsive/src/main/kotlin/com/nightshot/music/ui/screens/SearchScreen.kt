package com.nightshot.music.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nightshot.music.data.model.StudioCatalog
import com.nightshot.music.data.model.Track
import com.nightshot.music.ui.glass.SectionHeader
import com.nightshot.music.ui.glass.StudioTrackTable
import com.nightshot.music.ui.theme.LocalARPalette

@Composable
fun SearchScreen(
    query: String,
    headingLabel: String?,
    recentSearches: List<String>,
    results: List<Track>,
    isSearching: Boolean,
    currentTrackId: String?,
    likedIds: Set<String>,
    onQueryChange: (String) -> Unit,
    onRunSearch: (String, String?) -> Unit,
    onClearSearch: () -> Unit,
    onClearRecentSearches: () -> Unit,
    onPlayTrack: (Track, List<Track>) -> Unit,
    onToggleLike: (Track) -> Unit,
    onAddToQueue: (Track) -> Unit,
    modifier: Modifier = Modifier
) {
    val p = LocalARPalette.current

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 185.dp)
    ) {
        item {
            Column {
                Text(
                    text = "SEARCH · AR STUDIO CATALOG",
                    color = p.ink3,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    letterSpacing = 1.4.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(3.dp))
                Row {
                    Text("Find your next ", color = p.ink, fontFamily = FontFamily.Serif, fontSize = 36.sp)
                    Text("listen.", color = p.accent, fontFamily = FontFamily.Serif, fontStyle = FontStyle.Italic, fontSize = 36.sp)
                }
            }
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    placeholder = { Text("Search songs, artists, albums…", color = p.ink3, fontSize = 14.sp) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = p.ink2) },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = onClearSearch) {
                                Icon(Icons.Rounded.Close, contentDescription = "Clear", tint = p.ink2)
                            }
                        }
                    },
                    shape = RoundedCornerShape(999.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onRunSearch(query, null) }),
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
                    onClick = { onRunSearch(query, null) },
                    colors = ButtonDefaults.buttonColors(containerColor = p.accent, contentColor = p.sky),
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (isSearching) "Searching…" else "Search", fontWeight = FontWeight.SemiBold)
                }
            }
        }

        if (recentSearches.isNotEmpty()) {
            item {
                SectionHeader(
                    eyebrow = "Pick up where you left off",
                    title = "Recent searches",
                    actionLabel = "Clear all",
                    onAction = onClearRecentSearches
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(recentSearches, key = { "rec_q_$it" }) { term ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(p.glassBg)
                                .clickable { onRunSearch(term, null) }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(term, color = p.ink2, fontSize = 12.5.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        }

        item {
            SectionHeader(eyebrow = "What people are looking for", title = "Trending searches")
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(StudioCatalog.trendingQueries, key = { "tr_q_$it" }) { term ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(p.accentSoft)
                            .clickable { onRunSearch(term, null) }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(term, color = p.accent, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        item {
            val eyebrow = when {
                isSearching -> "SEARCHING CATALOG…"
                results.isNotEmpty() -> "${results.size} TRACKS FOUND"
                else -> "RESULTS"
            }
            val title = when {
                isSearching -> headingLabel ?: "Searching \"$query\"…"
                !headingLabel.isNullOrBlank() -> headingLabel
                query.isNotBlank() && results.isNotEmpty() -> "Results for \"$query\""
                else -> "Tap a chip or search above"
            }
            SectionHeader(eyebrow = eyebrow, title = title)
            Spacer(modifier = Modifier.height(10.dp))
            StudioTrackTable(
                tracks = results,
                currentTrackId = currentTrackId,
                likedIds = likedIds,
                emptyMessage = if (isSearching) "Searching studio catalog…" else "Search any song, artist, or album to play instantly.",
                onTrackClick = { onPlayTrack(it, results) },
                onToggleLike = onToggleLike,
                onAddToQueue = onAddToQueue
            )
        }
    }
}
