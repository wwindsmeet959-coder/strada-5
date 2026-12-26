package com.nightshot.music.features.library

import com.nightshot.music.core.utils.ObsidianLog
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nightshot.music.core.data.local.PlaylistTrackEntity
import com.nightshot.music.core.data.repository.PlaylistRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

import com.nightshot.music.core.music.MusicService
import com.nightshot.music.core.music.SearchResult
import com.nightshot.music.core.playback.PlaybackController
import com.nightshot.music.core.playback.QueueSourceType
import androidx.media3.common.MediaItem

import com.nightshot.music.core.data.repository.DownloadRepository
import com.nightshot.music.core.download.DownloadManager

@HiltViewModel
class LikedSongsViewModel @Inject constructor(
    private val playlistRepository: PlaylistRepository,
    private val musicService: MusicService,
    private val playbackController: PlaybackController,
    private val downloadRepository: DownloadRepository,
    private val downloadManager: DownloadManager
) : ViewModel() {

    private val _likedTracks = MutableStateFlow<List<PlaylistTrackEntity>>(emptyList())
    val likedTracks: StateFlow<List<PlaylistTrackEntity>> = _likedTracks.asStateFlow()

    val downloads: StateFlow<List<com.nightshot.music.core.data.local.DownloadEntity>> = downloadRepository.getAllDownloads()
        .stateIn(viewModelScope, kotlinx.coroutines.flow.SharingStarted.Lazily, emptyList())

    init {
        viewModelScope.launch {
            val likedPlaylistId = playlistRepository.ensureLikedSongsPlaylist()
            playlistRepository.getTracksForPlaylist(likedPlaylistId).collect { tracks ->
                _likedTracks.value = tracks.filter { track ->
                    val vid = track.videoId.trim()
                    com.nightshot.music.core.data.repository.AudioStreamRepository.isValidYouTubeVideoId(vid) ||
                        com.nightshot.music.core.data.repository.AudioStreamRepository.isLocalMediaId(vid)
                }
            }
        }
    }

    /**
     * Plays [track] within the FULL Liked Songs queue — never a single-track radio
     * session. The LIKED_SONGS context bounds playback to exactly the liked list, so no
     * radio/RecommendationEngine content can ever leak into it.
     */
    fun playTrack(track: SearchResult) {
        val allTracks = _likedTracks.value.map {
            SearchResult(videoId = it.videoId, title = it.title, uploader = it.artist, thumbnailUrl = it.thumbnailUrl, recordingLanguage = it.recordingLanguage)
        }
        val ordered = if (allTracks.none { it.videoId == track.videoId }) {
            listOf(track) + allTracks
        } else {
            allTracks
        }
        playPlaylist(ordered, ordered.indexOfFirst { it.videoId == track.videoId }.coerceAtLeast(0), shuffle = false)
    }

    fun playPlaylist(tracks: List<SearchResult>, startIndex: Int = 0, shuffle: Boolean = false) {
        viewModelScope.launch {
            try {
                val mediaItems = tracks.mapNotNull { musicService.buildMediaItem(it) }
                if (mediaItems.isNotEmpty()) {
                    playbackController.playPlaylist(
                        mediaItems = mediaItems,
                        startIndex = startIndex,
                        sourceType = QueueSourceType.LIKED_SONGS,
                        sourceId = "liked",
                        shuffle = shuffle
                    )
                }
            } catch (e: Exception) {
                if (e is kotlinx.coroutines.CancellationException) throw e
                com.nightshot.music.core.utils.ObsidianLog.w("Obsidian", "Operation failed", e)
            }
        }
    }

    fun removeTrack(videoId: String) {
        viewModelScope.launch {
            val likedPlaylistId = playlistRepository.ensureLikedSongsPlaylist()
            playlistRepository.removeTrackFromPlaylist(likedPlaylistId, videoId)
        }
    }

    fun removeTracks(videoIds: List<String>) {
        viewModelScope.launch {
            val likedPlaylistId = playlistRepository.ensureLikedSongsPlaylist()
            videoIds.forEach { videoId ->
                playlistRepository.removeTrackFromPlaylist(likedPlaylistId, videoId)
            }
        }
    }

    fun startBatchDownload(onMessage: ((String) -> Unit)? = null) {
        viewModelScope.launch {
            downloadRepository.enqueueBatchFolderDownload(
                playlistName = "Liked Songs",
                tracks = _likedTracks.value,
                onMessage = onMessage
            )
        }
    }
}
