package com.nightshot.music.data.model

data class Track(
    val id: String,
    val title: String,
    val artist: String,
    val album: String = "",
    val year: String? = null,
    val durationSec: Int = 0,
    val artworkUrl: String? = null,
    val supports320: Boolean = true
) {
    val durationMs: Long get() = durationSec * 1000L
}

data class ResolvedAudio(
    val url: String,
    val bitrateKbps: Int? = null,
    val headers: Map<String, String> = emptyMap()
)

data class HomeFeedData(
    val featured: Track? = null,
    val quickPicks: List<Track> = emptyList(),
    val trending: List<Track> = emptyList()
)

data class LyricsLine(
    val timestampMs: Long,
    val text: String
)

data class UserPlaylist(
    val id: String,
    val name: String,
    val tracks: List<Track> = emptyList()
)

data class MoodCategory(
    val label: String,
    val query: String
)

data class EditorialPlaylist(
    val tag: String,
    val title: String,
    val subtitle: String,
    val query: String
)

data class ArtistSpotlight(
    val name: String,
    val subtitle: String
)

enum class ThemeModeOption(val label: String) {
    LIGHT("Light"),
    DARK("Dark"),
    SYSTEM("System")
}

enum class AudioQualityOption(val label: String, val shortLabel: String) {
    AUTO("Auto (Up to 320 kbps)", "320 kbps"),
    KBPS_320("320 kbps", "320 kbps"),
    KBPS_160("160 kbps", "160 kbps"),
    KBPS_96("96 kbps", "96 kbps")
}

enum class LyricStyleOption(val label: String) {
    KARAOKE("Karaoke"),
    APPLE("Apple"),
    HOLO("Holo"),
    CLASSIC("Classic"),
    MINIMAL("Minimal")
}

data class StudioPreferences(
    val themeMode: ThemeModeOption = ThemeModeOption.LIGHT,
    val audioQuality: AudioQualityOption = AudioQualityOption.AUTO,
    val glassIntensity: Float = 0.62f,
    val frosting: Float = 0.55f,
    val ambientGlow: Float = 0.85f,
    val lyricStyle: LyricStyleOption = LyricStyleOption.KARAOKE,
    val eqPreset: String = "Flat",
    val playbackSpeed: Float = 1.0f,
    val volume: Float = 1.0f
)

data class ListenerProfile(
    val displayName: String = "Alex Mercer",
    val bio: String = "Collecting quiet records and bright mornings since 2024.",
    val location: String = "Himachal Pradesh, IN"
) {
    val monogram: String
        get() = displayName
            .split(" ")
            .filter { it.isNotBlank() }
            .map { it.first().uppercaseChar() }
            .joinToString("")
            .take(2)
            .ifBlank { "NS" }

    val firstName: String
        get() = displayName.substringBefore(" ").ifBlank { "Listener" }
}

object CreatorCopy {
    const val NAME = "Nishant"
    const val ROLE = "Founder & Creator of NIGHT SHOT"
    const val VERSION = "1.0.0"
    val STORY = listOf(
        "NIGHT SHOT was created by Nishant, an independent young developer who started building this project at just 17 years old.",
        "Driven by a passion for music, technology and beautiful user experiences, Nishant set out to create a music platform that combines immersive Liquid Glass design, smooth animations and a powerful music-listening experience.",
        "NIGHT SHOT represents his vision of making music feel more personal, beautiful and enjoyable.",
        "What started as an idea became a project built through experimentation, learning, creativity and continuous improvement."
    )
    const val VISION = "To build a premium music experience that brings beautiful design, powerful technology and the joy of music together."
    const val MESSAGE = "Thank you for being part of the NIGHT SHOT journey. Every listener and every bit of feedback helps this project grow."
}

object StudioCatalog {
    val trendingQueries = listOf(
        "Arijit Singh", "Coldplay", "Taylor Swift", "Prateek Kuhad",
        "Shreya Ghoshal", "Ed Sheeran", "Diljit Dosanjh", "A. R. Rahman"
    )

    val moods = listOf(
        MoodCategory("Lo-Fi Chill", "hindi lofi chill"),
        MoodCategory("Bollywood Romance", "arijit singh romantic"),
        MoodCategory("Indie Acoustic", "prateek kuhad anuv jain"),
        MoodCategory("Punjabi Hits", "diljit dosanjh hits"),
        MoodCategory("Focus Ambient", "instrumental ambient focus"),
        MoodCategory("Late Night Drive", "late night hindi chill"),
        MoodCategory("Retro Classics", "a r rahman 90s hits"),
        MoodCategory("Pop Anthems", "coldplay ed sheeran pop")
    )

    val editorialPlaylists = listOf(
        EditorialPlaylist("PLAYLIST · 01", "Liquid Mornings", "Slow light, soft acoustic edges", "prateek kuhad anuv jain acoustic"),
        EditorialPlaylist("PLAYLIST · 02", "After Hours, Softly", "Late-night city pop & mellow vocals", "arijit singh slow romantic"),
        EditorialPlaylist("PLAYLIST · 03", "Focus Field", "Deep work, instrumental calm", "a r rahman instrumental theme"),
        EditorialPlaylist("PLAYLIST · 04", "Sun Room", "Bright weekend indie & pop", "coldplay upbeat hits")
    )

    val artists = listOf(
        ArtistSpotlight("Arijit Singh", "Bollywood · Soul"),
        ArtistSpotlight("Prateek Kuhad", "Indie · Acoustic"),
        ArtistSpotlight("A. R. Rahman", "Maestro · Film Score"),
        ArtistSpotlight("Shreya Ghoshal", "Melodic · Classics"),
        ArtistSpotlight("Diljit Dosanjh", "Punjabi · Global"),
        ArtistSpotlight("Coldplay", "Alt Rock · Stadium")
    )

    val eqPresets = listOf("Flat", "Warm", "Bright", "Bass boost")
    val playbackSpeeds = listOf(0.75f, 1f, 1.25f, 1.5f, 2f)
}

fun formatTimeMs(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    return "%d:%02d".format(totalSec / 60, totalSec % 60)
}

fun formatTimeSec(sec: Int): String = formatTimeMs(sec.coerceAtLeast(0) * 1000L)
