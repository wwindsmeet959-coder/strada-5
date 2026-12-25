package com.ar.music.ui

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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ar.music.audio.AudioPlayerController
import com.ar.music.data.engine.StudioMusicEngine
import com.ar.music.data.model.*
import com.ar.music.data.storage.StudioLocalStore
import com.ar.music.ui.components.MiniPlayer
import com.ar.music.ui.glass.ARGlassPanel
import com.ar.music.ui.glass.ARStudioBackdrop
import com.ar.music.ui.glass.StudioIconPill
import com.ar.music.ui.screens.*
import com.ar.music.ui.theme.LocalARPalette
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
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
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val engine = remember { StudioMusicEngine() }
    val store = remember { StudioLocalStore(context) }
    val player = remember { AudioPlayerController(context) }

    DisposableEffect(Unit) { onDispose { player.release() } }

    var currentTab by rememberSaveable { mutableStateOf(ARTab.Home) }
    var homeFeed by remember { mutableStateOf(HomeFeedData()) }
    var isLoadingHome by remember { mutableStateOf(true) }

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var searchHeading by rememberSaveable { mutableStateOf<String?>(null) }
    var searchResults by remember { mutableStateOf<List<Track>>(emptyList()) }
    var isSearching by remember { mutableStateOf(false) }

    var profile by remember { mutableStateOf(store.loadProfile()) }
    var likedTracks by remember { mutableStateOf(store.loadTracks("liked_tracks")) }
    var recentTracks by remember { mutableStateOf(store.loadTracks("recent_tracks")) }
    var recentSearches by remember { mutableStateOf(store.loadRecentSearches()) }
    var playlists by remember { mutableStateOf(store.loadPlaylists()) }

    var queue by remember { mutableStateOf<List<Track>>(emptyList()) }
    var currentIndex by remember { mutableIntStateOf(-1) }
    var currentTrack by remember { mutableStateOf<Track?>(null) }
    var bitrateLabel by remember { mutableStateOf("Studio Audio") }
    var isPlaying by remember { mutableStateOf(false) }
    var shuffleEnabled by rememberSaveable { mutableStateOf(false) }
    var repeatEnabled by rememberSaveable { mutableStateOf(false) }
    var positionMs by remember { mutableLongStateOf(0L) }
    var durationMs by remember { mutableLongStateOf(0L) }

    var playerOpen by rememberSaveable { mutableStateOf(false) }
    var settingsOpen by rememberSaveable { mutableStateOf(false) }
    var aboutCreatorOpen by rememberSaveable { mutableStateOf(false) }

    var lyrics by remember { mutableStateOf<List<LyricsLine>>(emptyList()) }
    var isLoadingLyrics by remember { mutableStateOf(false) }
    var toastMessage by remember { mutableStateOf<String?>(null) }

    val latestRepeat by rememberUpdatedState(repeatEnabled)
    val latestShuffle by rememberUpdatedState(shuffleEnabled)
    val latestQueue by rememberUpdatedState(queue)
    val latestIndex by rememberUpdatedState(currentIndex)
    val latestPrefs by rememberUpdatedState(prefs)

    fun showToast(msg: String) {
        toastMessage = msg
    }

    LaunchedEffect(toastMessage) {
        if (toastMessage != null) {
            delay(2400)
            toastMessage = null
        }
    }

    fun loadHome() {
        isLoadingHome = true
        scope.launch {
            homeFeed = engine.loadHomeFeed()
            isLoadingHome = false
        }
    }

    LaunchedEffect(Unit) { loadHome() }

    LaunchedEffect(isPlaying, currentTrack) {
        while (isPlaying) {
            positionMs = player.currentPositionMs()
            durationMs = player.durationMs().takeIf { it > 0 } ?: (currentTrack?.durationMs ?: 0L)
            delay(450)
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
        store.saveTracks("liked_tracks", updated)
    }

    val addToQueue: (Track) -> Unit = { target ->
        queue = queue + target
        showToast("Added \"${target.title}\" to queue")
    }

    val nextActionHolder = remember { object { var invoke: () -> Unit = {} } }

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
        bitrateLabel = "Loading stream…"
        durationMs = track.durationMs
        positionMs = 0L
        lyrics = emptyList()
        isLoadingLyrics = true

        val updatedRecent = (listOf(track) + recentTracks.filterNot { it.id == track.id }).take(30)
        recentTracks = updatedRecent
        store.saveTracks("recent_tracks", updatedRecent)

        scope.launch {
            val resolved = engine.resolveAudio(track, latestPrefs.audioQuality)
            if (resolved != null) {
                bitrateLabel = resolved.bitrateKbps?.let { "$it kbps · Studio Audio" } ?: "Studio Audio"
                player.play(
                    audio = resolved,
                    speed = latestPrefs.playbackSpeed,
                    volume = latestPrefs.volume,
                    onIsPlayingChanged = { playing -> isPlaying = playing },
                    onEnded = {
                        if (latestRepeat) {
                            player.replay()
                        } else {
                            nextActionHolder.invoke()
                        }
                    }
                )
            } else {
                bitrateLabel = "Stream unavailable"
                showToast("Couldn't stream \"${track.title}\" right now")
            }
            lyrics = engine.getLyrics(track.id)
            isLoadingLyrics = false
        }
    }

    val playNextTrack: () -> Unit = {
        val q = latestQueue
        if (q.isNotEmpty()) {
            val cur = latestIndex
            val nextIdx = if (latestShuffle && q.size > 1) {
                var candidate = cur
                while (candidate == cur) {
                    candidate = q.indices.random()
                }
                candidate
            } else {
                (cur + 1).coerceAtLeast(0) % q.size
            }
            playTrack(q[nextIdx], null)
        }
    }

    nextActionHolder.invoke = playNextTrack

    val playPrevTrack: () -> Unit = {
        val q = latestQueue
        if (positionMs > 3000L) {
            player.seekTo(0L)
            positionMs = 0L
        } else if (q.isNotEmpty()) {
            val prevIdx = if (latestIndex <= 0) q.lastIndex else latestIndex - 1
            playTrack(q[prevIdx], null)
        }
    }

    val runSearch: (String, String?) -> Unit = { rawQuery, heading ->
        val q = rawQuery.trim()
        searchQuery = q
        searchHeading = heading
        if (q.isNotBlank()) {
            val updatedQueries = (listOf(q) + recentSearches.filterNot { it.equals(q, ignoreCase = true) }).take(8)
            recentSearches = updatedQueries
            store.saveRecentSearches(updatedQueries)
            isSearching = true
            scope.launch {
                searchResults = engine.searchTracks(q, limit = 25)
                isSearching = false
            }
        }
    }

    ARStudioBackdrop(ambientGlow = prefs.ambientGlow) {
        when {
            aboutCreatorOpen -> AboutCreatorScreen(
                onClose = { aboutCreatorOpen = false },
                modifier = Modifier.statusBarsPadding().navigationBarsPadding()
            )
            settingsOpen -> SettingsScreen(
                prefs = prefs,
                onUpdatePrefs = { next ->
                    onUpdatePrefs(next)
                    store.savePreferences(next)
                },
                onClose = { settingsOpen = false },
                modifier = Modifier.statusBarsPadding().navigationBarsPadding()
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
                    onTogglePlay = { isPlaying = player.togglePlayPause() },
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
                        val nextPrefs = prefs.copy(playbackSpeed = nextSpeed)
                        onUpdatePrefs(nextPrefs)
                        store.savePreferences(nextPrefs)
                        player.setSpeed(nextSpeed)
                    },
                    onVolumeChange = { vol ->
                        val nextPrefs = prefs.copy(volume = vol)
                        onUpdatePrefs(nextPrefs)
                        player.setVolume(vol)
                    },
                    onSelectLyricStyle = { st ->
                        val nextPrefs = prefs.copy(lyricStyle = st)
                        onUpdatePrefs(nextPrefs)
                        store.savePreferences(nextPrefs)
                    },
                    onSelectQueueTrack = { playTrack(it, null) },
                    onPrev = playPrevTrack,
                    onNext = playNextTrack,
                    onSeek = { ms ->
                        player.seekTo(ms)
                        positionMs = ms
                    },
                    modifier = Modifier.statusBarsPadding().navigationBarsPadding()
                )
            }
            else -> Box(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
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
                            Text("AR", color = p.sky, fontFamily = FontFamily.Serif, fontSize = 16.sp)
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
                                val nextPrefs = prefs.copy(themeMode = nextMode)
                                onUpdatePrefs(nextPrefs)
                                store.savePreferences(nextPrefs)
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
                                isLoading = isLoadingHome,
                                currentTrackId = currentTrack?.id,
                                recentTracks = recentTracks,
                                likedIds = likedIds,
                                onPlayTrack = { t, list -> playTrack(t, list) },
                                onToggleLike = toggleLike,
                                onAddToQueue = addToQueue,
                                onRefreshFeed = { loadHome() },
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
                                onClearRecentSearches = {
                                    recentSearches = emptyList()
                                    store.saveRecentSearches(emptyList())
                                },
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
                                    val updated = playlists + UserPlaylist("pl-${System.currentTimeMillis()}", name, emptyList())
                                    playlists = updated
                                    store.savePlaylists(updated)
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
                                    store.saveProfile(updated)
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
                        .navigationBarsPadding()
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
                            onTogglePlay = { isPlaying = player.togglePlayPause() },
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
                    .statusBarsPadding()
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
