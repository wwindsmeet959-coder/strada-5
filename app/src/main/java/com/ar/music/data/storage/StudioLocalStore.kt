package com.ar.music.data.storage

import android.content.Context
import com.ar.music.data.model.*
import org.json.JSONArray
import org.json.JSONObject

class StudioLocalStore(context: Context) {
    private val prefs = context.getSharedPreferences("ar_music_studio_prefs", Context.MODE_PRIVATE)

    fun loadPreferences(): StudioPreferences {
        return StudioPreferences(
            themeMode = runCatching { ThemeModeOption.valueOf(prefs.getString("theme_mode", "LIGHT")!!) }
                .getOrDefault(ThemeModeOption.LIGHT),
            audioQuality = runCatching { AudioQualityOption.valueOf(prefs.getString("audio_quality", "AUTO")!!) }
                .getOrDefault(AudioQualityOption.AUTO),
            glassIntensity = prefs.getFloat("glass_intensity", 0.62f),
            frosting = prefs.getFloat("frosting", 0.55f),
            ambientGlow = prefs.getFloat("ambient_glow", 0.85f),
            lyricStyle = runCatching { LyricStyleOption.valueOf(prefs.getString("lyric_style", "KARAOKE")!!) }
                .getOrDefault(LyricStyleOption.KARAOKE),
            eqPreset = prefs.getString("eq_preset", "Flat") ?: "Flat",
            playbackSpeed = prefs.getFloat("playback_speed", 1.0f),
            volume = prefs.getFloat("volume", 1.0f)
        )
    }

    fun savePreferences(p: StudioPreferences) {
        prefs.edit()
            .putString("theme_mode", p.themeMode.name)
            .putString("audio_quality", p.audioQuality.name)
            .putFloat("glass_intensity", p.glassIntensity)
            .putFloat("frosting", p.frosting)
            .putFloat("ambient_glow", p.ambientGlow)
            .putString("lyric_style", p.lyricStyle.name)
            .putString("eq_preset", p.eqPreset)
            .putFloat("playback_speed", p.playbackSpeed)
            .putFloat("volume", p.volume)
            .apply()
    }

    fun loadProfile(): ListenerProfile {
        return ListenerProfile(
            displayName = prefs.getString("profile_name", "Alex Mercer") ?: "Alex Mercer",
            bio = prefs.getString("profile_bio", "Collecting quiet records and bright mornings since 2024.")
                ?: "Collecting quiet records and bright mornings since 2024.",
            location = prefs.getString("profile_location", "Himachal Pradesh, IN") ?: "Himachal Pradesh, IN"
        )
    }

    fun saveProfile(profile: ListenerProfile) {
        prefs.edit()
            .putString("profile_name", profile.displayName)
            .putString("profile_bio", profile.bio)
            .putString("profile_location", profile.location)
            .apply()
    }

    fun loadTracks(key: String): List<Track> {
        val raw = prefs.getString(key, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                Track(
                    id = o.optString("id"),
                    title = o.optString("title"),
                    artist = o.optString("artist"),
                    album = o.optString("album"),
                    year = o.optString("year").ifBlank { null },
                    durationSec = o.optInt("durationSec", 0),
                    artworkUrl = o.optString("artworkUrl").ifBlank { null },
                    supports320 = o.optBoolean("supports320", true)
                )
            }.filter { it.id.isNotBlank() }
        }.getOrDefault(emptyList())
    }

    fun saveTracks(key: String, tracks: List<Track>) {
        val arr = JSONArray()
        tracks.take(120).forEach { t ->
            arr.put(JSONObject().apply {
                put("id", t.id)
                put("title", t.title)
                put("artist", t.artist)
                put("album", t.album)
                put("year", t.year ?: "")
                put("durationSec", t.durationSec)
                put("artworkUrl", t.artworkUrl ?: "")
                put("supports320", t.supports320)
            })
        }
        prefs.edit().putString(key, arr.toString()).apply()
    }

    fun loadRecentSearches(): List<String> {
        val raw = prefs.getString("recent_searches", null)
            ?: return listOf("Kesariya", "Prateek Kuhad", "Coldplay")
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { arr.optString(it) }.filter { it.isNotBlank() }
        }.getOrDefault(emptyList())
    }

    fun saveRecentSearches(items: List<String>) {
        val arr = JSONArray()
        items.take(10).forEach { arr.put(it) }
        prefs.edit().putString("recent_searches", arr.toString()).apply()
    }

    fun loadPlaylists(): List<UserPlaylist> {
        val raw = prefs.getString("user_playlists", null)
            ?: return listOf(UserPlaylist("pl-1", "Studio Favorites", emptyList()))
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val o = arr.optJSONObject(i) ?: return@mapNotNull null
                val tracksArr = o.optJSONArray("tracks") ?: JSONArray()
                val tracks = (0 until tracksArr.length()).mapNotNull { j ->
                    val to = tracksArr.optJSONObject(j) ?: return@mapNotNull null
                    Track(
                        id = to.optString("id"),
                        title = to.optString("title"),
                        artist = to.optString("artist"),
                        album = to.optString("album"),
                        year = to.optString("year").ifBlank { null },
                        durationSec = to.optInt("durationSec", 0),
                        artworkUrl = to.optString("artworkUrl").ifBlank { null },
                        supports320 = to.optBoolean("supports320", true)
                    )
                }
                UserPlaylist(
                    id = o.optString("id", "pl-$i"),
                    name = o.optString("name", "Playlist"),
                    tracks = tracks
                )
            }
        }.getOrDefault(listOf(UserPlaylist("pl-1", "Studio Favorites", emptyList())))
    }

    fun savePlaylists(playlists: List<UserPlaylist>) {
        val arr = JSONArray()
        playlists.forEach { pl ->
            val tArr = JSONArray()
            pl.tracks.forEach { t ->
                tArr.put(JSONObject().apply {
                    put("id", t.id)
                    put("title", t.title)
                    put("artist", t.artist)
                    put("album", t.album)
                    put("year", t.year ?: "")
                    put("durationSec", t.durationSec)
                    put("artworkUrl", t.artworkUrl ?: "")
                    put("supports320", t.supports320)
                })
            }
            arr.put(JSONObject().apply {
                put("id", pl.id)
                put("name", pl.name)
                put("tracks", tArr)
            })
        }
        prefs.edit().putString("user_playlists", arr.toString()).apply()
    }
}
