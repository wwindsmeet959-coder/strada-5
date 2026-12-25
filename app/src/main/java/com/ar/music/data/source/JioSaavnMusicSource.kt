package com.ar.music.data.source

import com.ar.music.data.model.LyricsLine
import com.ar.music.data.model.Track
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

class JioSaavnMusicSource(
    private val client: JioSaavnClient = JioSaavnClient()
) : MusicSource {

    override suspend fun getHomeFeed(): List<Track> {
        val songs = client.searchSongs("Arijit Singh top hits", limit = 15)
        return songs.map { it.toTrack() }
    }

    override suspend fun searchTracks(query: String): List<Track> {
        if (query.isBlank()) return emptyList()
        return client.searchSongs(query, limit = 20).map { it.toTrack() }
    }

    override suspend fun getStream(track: Track): ResolvedAudio? {
        val stream = client.resolveStream(
            title = track.title,
            artist = track.artist,
            durationSec = track.durationSec.takeIf { it > 0 },
            quality = JioSaavnClient.Quality.KBPS_320
        ) ?: return null
        return ResolvedAudio(url = stream.url, headers = stream.requestHeaders)
    }

    override suspend fun getLyrics(trackId: String): List<LyricsLine> = withContext(Dispatchers.IO) {
        if (trackId.isBlank()) return@withContext emptyList()
        val encodedId = URLEncoder.encode(trackId, "UTF-8")
        val endpoint = "https://www.jiosaavn.com/api.php?__call=lyrics.getLyrics&ctx=web6dot0&api_version=4&_format=json&_marker=0&lyrics_id=$encodedId"
        runCatching {
            val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8000
                readTimeout = 8000
                setRequestProperty("User-Agent", "Mozilla/5.0")
                setRequestProperty("Referer", "https://www.jiosaavn.com/")
            }
            val body = try {
                conn.inputStream.bufferedReader().use { it.readText() }
            } finally {
                conn.disconnect()
            }
            val rawLyrics = JSONObject(body).optString("lyrics")
            if (rawLyrics.isBlank()) return@runCatching emptyList()
            val cleaned = rawLyrics
                .replace(Regex("<br\s*/?>", RegexOption.IGNORE_CASE), "
")
                .replace(Regex("<[^>]+>"), "")
            cleaned.lines()
                .map { decodeHtml(it).trim() }
                .filter { it.isNotEmpty() }
                .mapIndexed { index, line -> LyricsLine(index * 3000L, line) }
        }.getOrDefault(emptyList())
    }

    private fun JioSaavnTrack.toTrack() = Track(
        id = id,
        title = title,
        artist = artist,
        album = album,
        durationSec = durationSec ?: 0,
        artworkUrl = imageUrl
    )

    private fun decodeHtml(input: String): String =
        input
            .replace("&quot;", """)
            .replace("&#039;", "'")
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
}
