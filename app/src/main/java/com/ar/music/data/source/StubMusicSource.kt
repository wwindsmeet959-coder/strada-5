package com.ar.music.data.source

import com.ar.music.data.model.LyricsLine
import com.ar.music.data.model.Track

/**
 * Default placeholder source with zero external streaming APIs.
 * Replace this implementation when you connect your chosen source.
 */
class StubMusicSource : MusicSource {
    override suspend fun getHomeFeed(): List<Track> = emptyList()

    override suspend fun searchTracks(query: String): List<Track> = emptyList()

    override suspend fun getStreamUrl(trackId: String): String? = null

    override suspend fun getLyrics(trackId: String): List<LyricsLine> = emptyList()
}
