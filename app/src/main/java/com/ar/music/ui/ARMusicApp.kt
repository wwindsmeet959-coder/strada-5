package com.ar.music.ui

import androidx.compose.animation.Crossfade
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ar.music.audio.AudioPlayerController
import com.ar.music.data.model.LyricsLine
import com.ar.music.data.model.Track
import com.ar.music.data.model.UserProfile
import com.ar.music.data.source.JioSaavnMusicSource
import com.ar.music.ui.components.MiniPlayer
import com.ar.music.ui.glass.ARGlassPanel
import com.ar.music.ui.glass.ARStudioBackdrop
import com.ar.music.ui.screens.*
import com.ar.music.ui.theme.LocalARPalette
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class ARTab(val label: String) {
    Home("Home"), Search("Search"), Library("Library"), Profile("Profile")
}

private val PLAYBACK_SPEEDS = listOf(0.75f, 1f, 1.25f, 1.5f, 2f)

@Composable
fun ARMusicApp(isDark: Boolean, onToggleTheme: () -> Unit) {
    val p = LocalARPalette.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val source = remember { JioSaavnMusicSource() }
    val player = remember { AudioPlayerController(context) }

    DisposableEffect(Unit) { onDispose { player.release() } }

    var currentTab by rememberSaveable { mutableStateOf(ARTab.Home) }
    var homeTracks by remember { mutableStateOf<List<Track>>(emptyList()) }
    var isLoadingHome by remember { mutableStateOf(true) }
    var likedTracks by remember { mutableStateOf<List<Track>>(emptyList()) }
    var recentTracks by remember { mutableStateOf<List<Track>>(emptyList()) }
    var profile by remember { mutableStateOf(UserProfile()) }

    var currentTrack by remember { mutableStateOf<Track?>(null) }
    var isPlaying by remember { mutableStateOf(false) }
    var speedIndex by remember { mutableIntStateOf(1) }
    var positionMs by remember { mutableLongStateOf(0L) }
    var durationMs by remember { mutableLongStateOf(0L) }
    var playerOpen by rememberSaveable { mutableStateOf(false) }
    var aboutCreatorOpen by rememberSaveable { mutableStateOf(false) }
    var lyrics by remember { mutableStateOf<List<LyricsLine>>(emptyList()) }
    var isLoadingLyrics by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        homeTracks = source.getHomeFeed()
        isLoadingHome = false
    }

    LaunchedEffect(isPlaying, currentTrack) {
        while (isPlaying) {
            positionMs = player.currentPositionMs()
            durationMs = player.durationMs().takeIf { it > 0 } ?: (currentTrack?.durationMs ?: 0L)
            delay(500)
        }
    }

    val playTrack: (Track) -> Unit = { track ->
        currentTrack = track
        recentTracks = (listOf(track) + recentTracks.filterNot { it.id == track.id }).take(20)
        durationMs = track.durationMs
        positionMs = 0L
        lyrics = emptyList()
        isLoadingLyrics = true
        scope.launch {
            val stream = source.getStream(track)
            if (stream != null) {
                player.play(stream, PLAYBACK_SPEEDS[speedIndex]) { playing -> isPlaying = playing }
            }
            lyrics = source.getLyrics(track.id)
            isLoadingLyrics = false
        }
    }

    ARStudioBackdrop {
        when {
            aboutCreatorOpen -> AboutCreatorScreen(
                onClose = { aboutCreatorOpen = false },
                modifier = Modifier.statusBarsPadding().navigationBarsPadding()
            )
            playerOpen && currentTrack != null -> {
                val active = currentTrack!!
                PlayerOverlayScreen(
                    track = active,
                    isPlaying = isPlaying,
                    isLiked = likedTracks.any { it.id == active.id },
                    playbackSpeed = PLAYBACK_SPEEDS[speedIndex],
                    positionMs = positionMs,
                    durationMs = durationMs,
                    lyrics = lyrics,
                    isLoadingLyrics = isLoadingLyrics,
                    onClose = { playerOpen = false },
                    onTogglePlay = { isPlaying = player.togglePlayPause() },
                    onToggleLike = {
                        likedTracks = if (likedTracks.any { it.id == active.id }) likedTracks.filterNot { it.id == active.id } else listOf(active) + likedTracks
                    },
                    onCycleSpeed = {
                        speedIndex = (speedIndex + 1) % PLAYBACK_SPEEDS.size
                        player.setSpeed(PLAYBACK_SPEEDS[speedIndex])
                    },
                    onPrev = { player.seekTo(0L) },
                    onNext = {
                        if (homeTracks.isNotEmpty()) {
                            val idx = homeTracks.indexOfFirst { it.id == active.id }
                            playTrack(homeTracks[(idx + 1) % homeTracks.size])
                        }
                    },
                    onSeek = { ms -> player.seekTo(ms); positionMs = ms },
                    modifier = Modifier.statusBarsPadding().navigationBarsPadding()
                )
            }
            else -> Box(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
                Crossfade(targetState = currentTab, label = "ar_tab") { tab ->
                    when (tab) {
                        ARTab.Home -> HomeScreen(tracks = homeTracks, isLoading = isLoadingHome, onTrackClick = playTrack)
                        ARTab.Search -> SearchScreen(source = source, onTrackClick = playTrack)
                        ARTab.Library -> LibraryScreen(likedTracks = likedTracks, onTrackClick = playTrack)
                        ARTab.Profile -> ProfileScreen(
                            profile = profile,
                            likedCount = likedTracks.size,
                            recentCount = recentTracks.size,
                            isDark = isDark,
                            onToggleTheme = onToggleTheme,
                            onTogglePrivate = { profile = profile.copy(isPrivate = !profile.isPrivate) },
                            onOpenAboutCreator = { aboutCreatorOpen = true }
                        )
                    }
                }

                Column(
                    modifier = Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    currentTrack?.let { track ->
                        val frac = if (durationMs > 0) positionMs.toFloat() / durationMs.toFloat() else 0f
                        MiniPlayer(
                            track = track,
                            isPlaying = isPlaying,
                            progressFraction = frac,
                            onOpenPlayer = { playerOpen = true },
                            onTogglePlay = { isPlaying = player.togglePlayPause() },
                            onNext = {
                                if (homeTracks.isNotEmpty()) {
                                    val idx = homeTracks.indexOfFirst { it.id == track.id }
                                    playTrack(homeTracks[(idx + 1) % homeTracks.size])
                                }
                            }
                        )
                    }
                    ARGlassPanel(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                        cornerRadius = 30.dp,
                        elevation = 14.dp
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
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
                                    modifier = Modifier.clip(RoundedCornerShape(20.dp)).clickable { currentTab = tab }.padding(horizontal = 16.dp, vertical = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(icon, contentDescription = tab.label, tint = if (selected) p.accent else p.ink3, modifier = Modifier.size(22.dp))
                                    Text(tab.label, color = if (selected) p.accent else p.ink3, fontSize = 11.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
