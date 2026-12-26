package com.nightshot.music.ui

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nightshot.music.data.DemoCatalog
import com.nightshot.music.data.model.*
import com.nightshot.music.ui.components.MiniPlayer
import com.nightshot.music.ui.glass.ARGlassPanel
import com.nightshot.music.ui.glass.ARStudioBackdrop
import com.nightshot.music.ui.glass.StudioIconPill
import com.nightshot.music.ui.screens.*
import com.nightshot.music.ui.theme.LocalARPalette
import kotlinx.coroutines.delay
import kotlin.math.abs

private enum class ARTab(val label: String) {
    Home("Home"),
    Search("Search"),
    Library("Library"),
    Profile("Profile")
}

@Composable
fun ARMusicApp(
    prefs: StudioPreferences,
    onUpdatePrefs: (StudioPreferences) -> Unit
) {
    val p = LocalARPalette.current

    var currentTab by rememberSaveable { mutableStateOf(ARTab.Home) }
    val homeFeed = remember { DemoCatalog.homeFeed }

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var searchHeading by rememberSaveable { mutableStateOf<String?>(null) }
    var searchResults by remember { mutableStateOf<List<Track>>(emptyList()) }
    var isSearching by remember { mutableStateOf(false) }

    var profile by remember { mutableStateOf(ListenerProfile()) }
    var likedTracks by remember { mutableStateOf(DemoCatalog.defaultLiked) }
    var recentTracks by remember { mutableStateOf(DemoCatalog.defaultRecent) }
    var recentSearches by remember { mutableStateOf(listOf("Arijit Singh", "Coldplay")) }
    var playlists by remember { mutableStateOf(listOf(UserPlaylist("pl-1", "Late Night Glass", DemoCatalog.defaultRecent.take(2)))) }

    var queue by remember { mutableStateOf(DemoCatalog.homeFeed.trending) }
    var currentIndex by remember { mutableIntStateOf(-1) }
    var currentTrack by remember { mutableStateOf<Track?>(DemoCatalog.homeFeed.featured) }
    var bitrateLabel by remember { mutableStateOf("320 kbps · Studio Audio") }
    var isPlaying by remember { mutableStateOf(false) }
    var shuffleEnabled by rememberSaveable { mutableStateOf(false) }
    var repeatEnabled by rememberSaveable { mutableStateOf(false) }
    var positionMs by remember { mutableLongStateOf(0L) }
    var durationMs by remember { mutableLongStateOf(DemoCatalog.homeFeed.featured?.durationMs ?: 0L) }

    var playerOpen by rememberSaveable { mutableStateOf(false) }
    var settingsOpen by rememberSaveable { mutableStateOf(false) }
    var aboutCreatorOpen by rememberSaveable { mutableStateOf(false) }

    val lyrics = remember(currentTrack?.id) { DemoCatalog.sampleLyrics }
    val isLoadingLyrics = false
    var toastMessage by remember { mutableStateOf<String?>(null) }

    fun showToast(msg: String) {
        toastMessage = msg
    }

    LaunchedEffect(toastMessage) {
        if (toastMessage != null) {
            delay(2400)
            toastMessage = null
        }
    }

    // Simulated playback clock (desktop preview has no real audio engine).
    LaunchedEffect(isPlaying, currentTrack) {
        while (isPlaying && currentTrack != null) {
            delay(450)
            positionMs += 450
            val dur = currentTrack?.durationMs ?: 0L
            if (dur > 0 && positionMs >= dur) {
                if (repeatEnabled) {
                    positionMs = 0L
                } else {
                    positionMs = 0L
                    val idx = queue.indexOfFirst { it.id == currentTrack?.id }
                    if (idx >= 0 && queue.isNotEmpty()) {
                        val next = if (shuffleEnabled && queue.size > 1) {
                            queue.indices.filter { it != idx }.random()
                        } else {
                            (idx + 1) % queue.size
                        }
                        currentTrack = queue[next]
                        currentIndex = next
                        durationMs = queue[next].durationMs
                    }
                }
            }
        }
    }

    val likedIds = remember(likedTracks) { likedTracks.map { it.id }.toSet() }

    val toggleLike: (Track) -> Unit = { target ->
        val updated = if (likedTracks.any { it.id == target.id }) {
            showToast("Removed from Liked Songs")
            likedTracks.filterNot { it.id == target.id }
        } else {
            showToast("Added to Liked Songs")
            listOf(target) + likedTracks
        }
        likedTracks = updated
    }

    val addToQueue: (Track) -> Unit = { target ->
        queue = queue + target
        showToast("Added \"${target.title}\" to queue")
    }

    fun playTrack(track: Track, newQueue: List<Track>? = null) {
        if (!newQueue.isNullOrEmpty()) {
            val idx = newQueue.indexOfFirst { it.id == track.id }
            if (idx >= 0) {
                queue = newQueue
                currentIndex = idx
            } else {
                queue = listOf(track) + newQueue
                currentIndex = 0
            }
        } else {
            val idx = queue.indexOfFirst { it.id == track.id }
            if (idx >= 0) {
                currentIndex = idx
            } else {
                queue = queue + track
                currentIndex = queue.lastIndex
            }
        }
        currentTrack = track
        bitrateLabel = "320 kbps · Studio Audio"
        durationMs = track.durationMs
        positionMs = 0L
        isPlaying = true
        val updatedRecent = (listOf(track) + recentTracks.filterNot { it.id == track.id }).take(30)
        recentTracks = updatedRecent
    }

    val playNextTrack: () -> Unit = {
        if (queue.isNotEmpty()) {
            val cur = currentIndex
            val next = if (shuffleEnabled && queue.size > 1) {
                queue.indices.filter { it != cur }.random()
            } else {
                (cur + 1).coerceAtLeast(0) % queue.size
            }
            playTrack(queue[next], null)
        }
    }

    val playPrevTrack: () -> Unit = {
        if (positionMs > 3000L) {
            positionMs = 0L
        } else if (queue.isNotEmpty()) {
            val prevIdx = if (currentIndex <= 0) queue.lastIndex else currentIndex - 1
            playTrack(queue[prevIdx], null)
        }
    }

    val runSearch: (String, String?) -> Unit = { rawQuery, heading ->
        val q = rawQuery.trim()
        searchQuery = q
        searchHeading = heading
        if (q.isNotBlank()) {
            recentSearches = (listOf(q) + recentSearches.filterNot { it.equals(q, ignoreCase = true) }).take(8)
            isSearching = true
            searchResults = DemoCatalog.search(q).ifEmpty {
                // Mood/playlist style queries fall back to the full demo catalog
                if (heading != null) DemoCatalog.tracks else emptyList()
            }
            isSearching = false
        }
    }

    ARStudioBackdrop(ambientGlow = prefs.ambientGlow) {
        when {
            aboutCreatorOpen -> AboutCreatorScreen(
                onClose = { aboutCreatorOpen = false }
            )
            settingsOpen -> SettingsScreen(
                prefs = prefs,
                onUpdatePrefs = { onUpdatePrefs(it) },
                onClose = { settingsOpen = false }
            )
            playerOpen && currentTrack != null -> {
                val active = currentTrack!!
                PlayerOverlayScreen(
                    track = active,
                    queue = queue,
                    bitrateLabel = bitrateLabel,
                    isPlaying = isPlaying,
                    isLiked = likedIds.contains(active.id),
                    shuffleEnabled = shuffleEnabled,
                    repeatEnabled = repeatEnabled,
                    playbackSpeed = prefs.playbackSpeed,
                    volume = prefs.volume,
                    lyricStyle = prefs.lyricStyle,
                    positionMs = positionMs,
                    durationMs = durationMs,
                    lyrics = lyrics,
                    isLoadingLyrics = isLoadingLyrics,
                    onClose = { playerOpen = false },
                    onTogglePlay = { isPlaying = !isPlaying },
                    onToggleLike = { toggleLike(active) },
                    onToggleShuffle = {
                        shuffleEnabled = !shuffleEnabled
                        showToast(if (shuffleEnabled) "Shuffle on" else "Shuffle off")
                    },
                    onToggleRepeat = {
                        repeatEnabled = !repeatEnabled
                        showToast(if (repeatEnabled) "Repeat track on" else "Repeat off")
                    },
                    onCycleSpeed = {
                        val speeds = StudioCatalog.playbackSpeeds
                        val idx = speeds.indexOfFirst { abs(it - prefs.playbackSpeed) < 0.05f }
                        val nextSpeed = speeds[(idx + 1).coerceAtLeast(0) % speeds.size]
                        onUpdatePrefs(prefs.copy(playbackSpeed = nextSpeed))
                    },
                    onVolumeChange = { vol -> onUpdatePrefs(prefs.copy(volume = vol)) },
                    onSelectLyricStyle = { st -> onUpdatePrefs(prefs.copy(lyricStyle = st)) },
                    onSelectQueueTrack = { playTrack(it, null) },
                    onPrev = playPrevTrack,
                    onNext = playNextTrack,
                    onSeek = { ms -> positionMs = ms }
                )
            }
            else -> Box(modifier = Modifier.fillMaxSize()) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Compact Top Editorial Studio Header Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(p.ink)
                                .clickable { currentTab = ARTab.Home },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("NS", color = p.sky, fontFamily = FontFamily.Serif, fontSize = 16.sp)
                        }
                        ARGlassPanel(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { currentTab = ARTab.Search },
                            cornerRadius = 999.dp,
                            elevation = 4.dp
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.Search, contentDescription = null, tint = p.ink3, modifier = Modifier.size(16.dp))
                                Text("Search songs, artists…", color = p.ink3, fontSize = 13.sp, maxLines = 1)
                            }
                        }
                        StudioIconPill(
                            onClick = {
                                val nextMode = if (p.isDark) ThemeModeOption.LIGHT else ThemeModeOption.DARK
                                onUpdatePrefs(prefs.copy(themeMode = nextMode))
                            }
                        ) {
                            Icon(
                                imageVector = if (p.isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                contentDescription = "Toggle theme",
                                tint = p.ink,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                        StudioIconPill(onClick = { settingsOpen = true }) {
                            Icon(Icons.Rounded.Settings, contentDescription = "Settings", tint = p.ink, modifier = Modifier.size(17.dp))
                        }
                    }

                    Crossfade(
                        targetState = currentTab,
                        modifier = Modifier.weight(1f),
                        label = "ar_main_tab"
                    ) { tab ->
                        when (tab) {
                            ARTab.Home -> HomeScreen(
                                listenerFirstName = profile.firstName,
                                feed = homeFeed,
                                isLoading = false,
                                currentTrackId = currentTrack?.id,
                                recentTracks = recentTracks,
                                likedIds = likedIds,
                                onPlayTrack = { t, list -> playTrack(t, list) },
                                onToggleLike = toggleLike,
                                onAddToQueue = addToQueue,
                                onRefreshFeed = { showToast("Feed refreshed") },
                                onOpenSearchWithQuery = { q, label ->
                                    currentTab = ARTab.Search
                                    runSearch(q, label)
                                },
                                onJumpToLibrary = { currentTab = ARTab.Library }
                            )
                            ARTab.Search -> SearchScreen(
                                query = searchQuery,
                                headingLabel = searchHeading,
                                recentSearches = recentSearches,
                                results = searchResults,
                                isSearching = isSearching,
                                currentTrackId = currentTrack?.id,
                                likedIds = likedIds,
                                onQueryChange = { searchQuery = it },
                                onRunSearch = runSearch,
                                onClearSearch = {
                                    searchQuery = ""
                                    searchHeading = null
                                    searchResults = emptyList()
                                },
                                onClearRecentSearches = { recentSearches = emptyList() },
                                onPlayTrack = { t, list -> playTrack(t, list) },
                                onToggleLike = toggleLike,
                                onAddToQueue = addToQueue
                            )
                            ARTab.Library -> LibraryScreen(
                                likedTracks = likedTracks,
                                recentTracks = recentTracks,
                                playlists = playlists,
                                currentTrackId = currentTrack?.id,
                                likedIds = likedIds,
                                onPlayTrack = { t, list -> playTrack(t, list) },
                                onToggleLike = toggleLike,
                                onAddToQueue = addToQueue,
                                onCreatePlaylist = { name ->
                                    playlists = playlists + UserPlaylist("pl-${System.currentTimeMillis()}", name, emptyList())
                                    showToast("Created \"$name\"")
                                },
                                onOpenArtistSearch = { artist ->
                                    currentTab = ARTab.Search
                                    runSearch(artist, artist)
                                }
                            )
                            ARTab.Profile -> ProfileScreen(
                                profile = profile,
                                preferences = prefs,
                                likedTracks = likedTracks,
                                recentTracks = recentTracks,
                                playlistCount = playlists.size,
                                onUpdateProfile = { updated ->
                                    profile = updated
                                    showToast("Profile updated")
                                },
                                onOpenSettings = { settingsOpen = true },
                                onOpenAboutCreator = { aboutCreatorOpen = true }
                            )
                        }
                    }
                }

                // Floating MiniPlayer + 4-Tab Pill Dock
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    currentTrack?.let { track ->
                        val frac = if (durationMs > 0) positionMs.toFloat() / durationMs.toFloat() else 0f
                        MiniPlayer(
                            track = track,
                            isPlaying = isPlaying,
                            isLiked = likedIds.contains(track.id),
                            progressFraction = frac,
                            onOpenPlayer = { playerOpen = true },
                            onToggleLike = { toggleLike(track) },
                            onTogglePlay = { isPlaying = !isPlaying },
                            onNext = playNextTrack
                        )
                    }
                    ARGlassPanel(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp),
                        cornerRadius = 30.dp,
                        elevation = 14.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 7.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ARTab.entries.forEach { tab ->
                                val selected = currentTab == tab
                                val icon = when (tab) {
                                    ARTab.Home -> Icons.Rounded.Home
                                    ARTab.Search -> Icons.Rounded.Search
                                    ARTab.Library -> Icons.Rounded.LibraryMusic
                                    ARTab.Profile -> Icons.Rounded.Person
                                }
                                Column(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(if (selected) p.accentSoft else Color.Transparent)
                                        .clickable { currentTab = tab }
                                        .padding(horizontal = 16.dp, vertical = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(icon, contentDescription = tab.label, tint = if (selected) p.accent else p.ink3, modifier = Modifier.size(21.dp))
                                    Text(tab.label, color = if (selected) p.accent else p.ink3, fontSize = 11.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Floating Toast
        toastMessage?.let { msg ->
            ARGlassPanel(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 62.dp),
                cornerRadius = 999.dp,
                elevation = 12.dp
            ) {
                Text(
                    text = msg,
                    color = p.ink,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }
    }
}
