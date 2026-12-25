package com.ar.music.data.engine

import com.ar.music.data.model.AudioQualityOption
import com.ar.music.data.model.HomeFeedData
import com.ar.music.data.model.LyricsLine
import com.ar.music.data.model.ResolvedAudio
import com.ar.music.data.model.Track
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URI
import java.net.URLEncoder
import java.text.Normalizer
import java.util.Locale
import kotlin.math.abs

/**
 * Internal native streaming engine.
 * Communicates directly over HTTPS with zero external proxy required.
 */
class StudioMusicEngine {

    private companion object {
        const val API_BASE = "https://www.jiosaavn.com/api.php"
        const val UA =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 " +
                "(KHTML, like Gecko) Chrome/134.0.0.0 Safari/537.36"
        val HEADERS = mapOf(
            "User-Agent" to UA,
            "Accept" to "application/json",
            "Accept-Language" to "en-IN,en;q=0.9",
            "X-Requested-With" to "XMLHttpRequest",
            "Referer" to "https://www.jiosaavn.com/",
            "Origin" to "https://www.jiosaavn.com",
            "Cookie" to "explicit_content=1",
        )
        val RENDITION = Regex("_(48|96|160|320)\\.(mp4|aac|mp3)(?=[?#]|$)", RegexOption.IGNORE_CASE)
    }

    private val rawUrls = HashMap<String, Pair<String, String>>()

    suspend fun loadHomeFeed(): HomeFeedData = coroutineScope {
        val trendingDeferred = async { searchTracks("Arijit Singh top hits", limit = 14) }
        val indieDeferred = async { searchTracks("Prateek Kuhad indie chill", limit = 10) }
        val trending = trendingDeferred.await()
        val indie = indieDeferred.await()
        val combined = (trending + indie).distinctBy { it.id }
        HomeFeedData(
            featured = combined.firstOrNull(),
            quickPicks = combined.take(4),
            trending = combined.take(10)
        )
    }

    suspend fun searchTracks(query: String, limit: Int = 25): List<Track> {
        if (query.isBlank()) return emptyList()
        val url = "$API_BASE?__call=search.getResults&_format=json&_marker=0&api_version=4" +
            "&ctx=wap6dot0&q=${enc(query)}&p=1&n=$limit"
        val root = requestJson(url) ?: return emptyList()
        val results = root.optJSONArray("results")
            ?: root.optJSONObject("results")?.optJSONArray("results")
            ?: root.optJSONArray("songs")
            ?: JSONArray()
        return (0 until results.length())
            .mapNotNull { results.optJSONObject(it) }
            .map { parseTrack(it) }
            .filter { it.id.isNotBlank() }
    }

    suspend fun resolveAudio(track: Track, quality: AudioQualityOption): ResolvedAudio? =
        withTimeoutOrNull(12_000L) {
            withContext(Dispatchers.IO) {
                try {
                    // 1) Fast direct lookup by track id
                    val detailed = fetchTrackById(track.id)
                    val target = detailed?.copy(
                        artist = detailed.artist.ifBlank { track.artist },
                        title = detailed.title.ifBlank { track.title },
                        durationSec = if (detailed.durationSec > 0) detailed.durationSec else track.durationSec,
                        artworkUrl = detailed.artworkUrl ?: track.artworkUrl
                    ) ?: track

                    val rawUrl = mediaUrlOf(target.id).ifBlank { mediaUrlOf(track.id) }
                    val direct = selectRendition(target, rawUrl, quality)
                    if (direct != null) {
                        return@withContext ResolvedAudio(
                            url = direct.first,
                            bitrateKbps = direct.second,
                            headers = HEADERS
                        )
                    }

                    // 2) Fallback strict match by title + artist
                    val matched = matchTrack(track) ?: return@withContext null
                    val matchDetail = fetchTrackById(matched.id) ?: matched
                    val matchUrl = mediaUrlOf(matchDetail.id).ifBlank { mediaUrlOf(matched.id) }
                    selectRendition(matchDetail, matchUrl, quality)?.let { (u, kbps) ->
                        ResolvedAudio(url = u, bitrateKbps = kbps, headers = HEADERS)
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    null
                }
            }
        }

    suspend fun getLyrics(trackId: String): List<LyricsLine> = withContext(Dispatchers.IO) {
        if (trackId.isBlank()) return@withContext emptyList()
        val url = "$API_BASE?__call=lyrics.getLyrics&ctx=web6dot0&api_version=4" +
            "&_format=json&_marker=0&lyrics_id=${enc(trackId)}"
        val root = requestJson(url) ?: return@withContext emptyList()
        val raw = root.optString("lyrics")
        if (raw.isBlank()) return@withContext emptyList()
        val cleaned = raw
            .replace(Regex("<br\\s*/?>", RegexOption.IGNORE_CASE), "\n")
            .replace(Regex("<[^>]+>"), "")
        cleaned.lines()
            .map { decodeHtml(it).trim() }
            .filter { it.isNotEmpty() }
            .mapIndexed { idx, line -> LyricsLine(idx * 3000L, line) }
    }

    private suspend fun fetchTrackById(songId: String): Track? {
        if (songId.isBlank()) return null
        val url = "$API_BASE?__call=song.getDetails&_format=json&_marker=0&api_version=4" +
            "&ctx=android&pids=${enc(songId)}"
        val root = requestJson(url) ?: return null
        val song = root.optJSONArray("songs")?.optJSONObject(0)
            ?: root.optJSONObject("songs")?.let { songs ->
                songs.optJSONObject(songId)
                    ?: if (songs.length() == 1) songs.optJSONObject(songs.keys().next()) else null
            }
            ?: root.optJSONObject(songId)
            ?: root.takeIf { it.has("more_info") }
            ?: return null
        return parseTrack(song)
    }

    private suspend fun matchTrack(want: Track): Track? {
        val seen = LinkedHashMap<String, Track>()
        for (t in searchTracks("${want.title} ${want.artist}", limit = 20)) {
            seen.putIfAbsent(t.id, t)
        }
        var best = seen.values.mapNotNull { t -> scoreMatch(want, t)?.let { t to it } }
            .maxByOrNull { it.second }
        if (best == null || best.second < 55.0) {
            for (t in searchTracks(want.title, limit = 20)) {
                seen.putIfAbsent(t.id, t)
            }
            best = seen.values.mapNotNull { t -> scoreMatch(want, t)?.let { t to it } }
                .maxByOrNull { it.second }
        }
        return best?.first
    }

    private fun parseTrack(song: JSONObject): Track {
        val mi = song.optJSONObject("more_info") ?: JSONObject()
        val id = song.optString("id")
        val encrypted = mi.optString("encrypted_media_url").ifBlank { song.optString("encrypted_media_url") }
        val direct = mi.optString("media_url").ifBlank { song.optString("media_url") }
        if (id.isNotBlank() && (encrypted.isNotBlank() || direct.isNotBlank())) {
            synchronized(rawUrls) { rawUrls[id] = encrypted to direct }
        }
        val image = song.optString("image")
            .replace("150x150", "500x500")
            .replace("50x50", "500x500")
            .ifBlank { null }
        val dur = mi.optString("duration").toIntOrNull()
            ?: song.optString("duration").toIntOrNull()
            ?: 0
        return Track(
            id = id,
            title = decodeHtml(song.optString("title")),
            artist = decodeHtml(
                mi.optString("singers")
                    .ifBlank { mi.optString("primary_artists") }
                    .ifBlank { song.optString("subtitle") }
            ),
            album = decodeHtml(mi.optString("album")),
            year = song.optString("year").ifBlank { null },
            durationSec = dur,
            artworkUrl = image,
            supports320 = mi.optString("320kbps").equals("true", ignoreCase = true)
        )
    }

    private fun mediaUrlOf(id: String): String {
        val (encrypted, direct) = synchronized(rawUrls) { rawUrls[id] } ?: return ""
        return if (encrypted.isNotBlank()) StudioUrlCrypto.decrypt(encrypted) else direct
    }

    private fun selectRendition(track: Track, rawUrl: String, quality: AudioQualityOption): Pair<String, Int?>? {
        if (rawUrl.isBlank()) return null
        val parsed = runCatching { URI.create(rawUrl).toURL() }.getOrNull() ?: return null
        if (!parsed.protocol.equals("https", true) ||
            !parsed.host.lowercase(Locale.ROOT).endsWith(".saavncdn.com")
        ) return null
        val m = RENDITION.find(rawUrl) ?: return rawUrl to null
        val original = m.groupValues[1].toInt()
        val ext = m.groupValues[2]
        val ceiling = if (track.supports320) 320 else if (original == 320) 160 else original
        val target = when (quality) {
            AudioQualityOption.AUTO -> if (track.supports320) 320 else original
            AudioQualityOption.KBPS_320 -> minOf(320, ceiling)
            AudioQualityOption.KBPS_160 -> minOf(160, ceiling)
            AudioQualityOption.KBPS_96 -> minOf(96, ceiling)
        }
        return if (target != original) {
            rawUrl.replaceRange(m.range, "_$target.$ext") to target
        } else {
            rawUrl to original
        }
    }

    private suspend fun requestJson(url: String): JSONObject? = withContext(Dispatchers.IO) {
        var attempt = 0
        while (attempt < 2) {
            try {
                val conn = (URI.create(url).toURL().openConnection() as HttpURLConnection).apply {
                    connectTimeout = 8_000
                    readTimeout = 10_000
                    instanceFollowRedirects = true
                    HEADERS.forEach { (k, v) -> setRequestProperty(k, v) }
                }
                val code = conn.responseCode
                if (code !in 200..299) {
                    conn.disconnect()
                    if (attempt == 0 && (code == 408 || code == 429 || code >= 500)) {
                        delay(300)
                        attempt++
                        continue
                    }
                    return@withContext null
                }
                val body = conn.inputStream.use { it.readBytes().toString(Charsets.UTF_8) }
                conn.disconnect()
                return@withContext runCatching { JSONObject(body) }.getOrNull()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                if (attempt == 0) {
                    delay(300)
                    attempt++
                    continue
                }
                return@withContext null
            }
        }
        null
    }

    private fun enc(s: String): String = URLEncoder.encode(s, "UTF-8")

    private fun decodeHtml(s: String): String = s
        .replace("&amp;", "&", ignoreCase = true)
        .replace(Regex("&#0*39;|&apos;", RegexOption.IGNORE_CASE), "'")
        .replace("&quot;", "\"", ignoreCase = true)
        .replace("&lt;", "<", ignoreCase = true)
        .replace("&gt;", ">", ignoreCase = true)

    private fun norm(raw: String): String =
        Normalizer.normalize(decodeHtml(raw), Normalizer.Form.NFKD)
            .replace(Regex("[\\u0300-\\u036f]"), "")
            .lowercase(Locale.ROOT)
            .replace("&", " and ")
            .replace(Regex("[^\\p{L}\\p{N}]+"), " ")
            .trim()
            .replace(Regex("\\s+"), " ")

    private fun coreTitle(raw: String): String = norm(
        raw.replace(Regex("\\([^)]*\\)|\\[[^]]*]"), " ")
            .substringBefore(" - ")
            .replace(Regex("\\s(?:feat|ft)\\.?\\s.*$", RegexOption.IGNORE_CASE), "")
    )

    private val versionTerms = listOf(
        "live", "remix", "cover", "karaoke", "instrumental", "slowed", "reverb",
        "sped", "nightcore", "8d", "lofi", "lo fi", "tribute", "version",
        "female", "male", "mashup", "acoustic", "radio edit", "extended"
    )

    private fun hasTerm(text: String, term: String): Boolean =
        Regex("(?:^|\\s)${Regex.escape(norm(term))}(?:\\s|$)").containsMatchIn(text)

    private fun scoreMatch(want: Track, cand: Track): Double? {
        val title = norm(cand.title)
        val artist = norm(cand.artist)
        if (title.isBlank() || artist.isBlank()) return null

        val sameTitle = (coreTitle(want.title).isNotBlank() && coreTitle(want.title) == coreTitle(cand.title)) ||
            norm(want.title) == title
        if (!sameTitle) return null

        val artistWords = artist.split(" ").toSet()
        val sameArtist = want.artist
            .split(Regex("\\s*(?:,|&|/|\\bx\\b|\\band\\b|feat\\.?|ft\\.?|with)\\s*", RegexOption.IGNORE_CASE))
            .map { norm(it) }
            .filter { it.isNotBlank() }
            .any { name -> name.split(" ").all { w -> w.length < 2 || w in artistWords } }
        if (!sameArtist) return null

        val wantIdentity = norm("${want.title} ${want.album}")
        val candIdentity = norm("${cand.title} ${cand.album}")
        if (versionTerms.any { t -> !hasTerm(wantIdentity, t) && hasTerm(candIdentity, t) }) return null
        if (versionTerms.any { t -> hasTerm(norm(want.title), t) && !hasTerm(candIdentity, t) }) return null

        var score = 50.0
        if (want.durationSec > 0 && cand.durationSec > 0) {
            val delta = abs(want.durationSec - cand.durationSec)
            if (delta > 15) return null
            score += when {
                delta <= 5 -> 10.0
                delta <= 12 -> 4.0
                else -> -5.0
            }
        }
        if (want.album.isNotBlank() && norm(want.album) == norm(cand.album)) score += 12.0
        return score
    }
}
