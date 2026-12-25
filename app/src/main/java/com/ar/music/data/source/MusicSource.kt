package com.ar.music.data.source

import com.ar.music.data.model.LyricsLine
import com.ar.music.data.model.Track

data class ResolvedAudio(
    val url: String,
    val headers: Map<String, String> = emptyMap()
)

interface MusicSource {
    suspend fun getHomeFeed(): List<Track>
    suspend fun searchTracks(query: String): List<Track>
    suspend fun getStream(track: Track): ResolvedAudio?
    suspend fun getLyrics(trackId: String): List<LyricsLine>
}
