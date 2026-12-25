package com.ar.music.data.source

import com.ar.music.data.model.LyricsLine
import com.ar.music.data.model.Track

/**
 * Pluggable interface for any future music streaming backend/source.
 * No streaming platform is implemented yet.
 */
interface MusicSource {
    suspend fun getHomeFeed(): List<Track>
    suspend fun searchTracks(query: String): List<Track>
    suspend fun getStreamUrl(trackId: String): String?
    suspend fun getLyrics(trackId: String): List<LyricsLine>
}
