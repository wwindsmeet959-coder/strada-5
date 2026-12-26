package com.nightshot.music.data

import com.nightshot.music.data.model.HomeFeedData
import com.nightshot.music.data.model.LyricsLine
import com.nightshot.music.data.model.Track

/**
 * Offline-friendly demo catalog for the Linux desktop UI preview.
 * Mirrors the shape of the Android StudioMusicEngine feed without requiring
 * network or Android APIs.
 */
object DemoCatalog {
    private fun art(seed: String) = "https://picsum.photos/seed/$seed/400/400"

    val tracks: List<Track> = listOf(
        Track("d1", "Kesariya", "Arijit Singh", "Brahmastra", "2022", 268, art("kesariya")),
        Track("d2", "Tum Hi Ho", "Arijit Singh", "Aashiqui 2", "2013", 262, art("tumhiho")),
        Track("d3", "Yellow", "Coldplay", "Parachutes", "2000", 266, art("yellow")),
        Track("d4", "Kho Gaye Hum Kahan", "Prateek Kuhad", "Cold/Mess", "2018", 224, art("khogaye")),
        Track("d5", "Kabira", "Shreya Ghoshal", "Yeh Jawaani Hai Deewani", "2013", 248, art("kabira")),
        Track("d6", "Shape of You", "Ed Sheeran", "Divide", "2017", 234, art("shape")),
        Track("d7", "Lover", "Diljit Dosanjh", "MoonChild Era", "2021", 198, art("lover")),
        Track("d8", "Kun Faya Kun", "A. R. Rahman", "Rockstar", "2011", 297, art("kunfaya")),
        Track("d9", "Fix You", "Coldplay", "X&Y", "2005", 295, art("fixyou")),
        Track("d10", "Choo Lo", "The Local Train", "Aalas Ka Pedh", "2015", 243, art("choolo"))
    )

    val homeFeed: HomeFeedData = HomeFeedData(
        featured = tracks[0],
        quickPicks = listOf(tracks[1], tracks[3], tracks[4], tracks[7]),
        trending = tracks
    )

    val defaultRecent: List<Track> = listOf(tracks[1], tracks[2], tracks[5], tracks[8])
    val defaultLiked: List<Track> = listOf(tracks[0], tracks[3], tracks[6])

    val sampleLyrics: List<LyricsLine> = listOf(
        LyricsLine(0, "Sound, held in glass"),
        LyricsLine(1, "Warm light on the studio floor"),
        LyricsLine(2, "Every note drifts softly"),
        LyricsLine(3, "And the night opens up once more"),
        LyricsLine(4, "Let the room fill with music"),
        LyricsLine(5, "Let the quiet find its voice")
    )

    fun search(query: String): List<Track> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return emptyList()
        return tracks.filter { t ->
            t.title.lowercase().contains(q) ||
                t.artist.lowercase().contains(q) ||
                t.album.lowercase().contains(q)
        }
    }
}
