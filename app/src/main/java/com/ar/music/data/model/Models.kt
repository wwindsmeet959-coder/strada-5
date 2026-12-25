package com.ar.music.data.model

data class Track(
    val id: String,
    val title: String,
    val artist: String,
    val album: String = "",
    val durationSec: Int = 0,
    val artworkUrl: String? = null
) {
    val durationMs: Long get() = durationSec * 1000L
}

data class LyricsLine(
    val timestampMs: Long,
    val text: String
)

data class UserProfile(
    val username: String = "listener",
    val displayName: String = "AR Listener",
    val bio: String = "Independent music & Liquid Glass studio",
    val location: String = "India",
    val isPrivate: Boolean = false,
    val showRecentlyPlayed: Boolean = true,
    val genres: List<String> = listOf("Indie", "Bollywood", "Lo-Fi", "Ambient"),
    val favoriteArtists: List<String> = listOf("Arijit Singh", "Coldplay", "Prateek Kuhad")
)

/** Verbatim creator copy from AR-music-main/src/components/overlays/AboutGuide.tsx */
object CreatorCopy {
    const val NAME = "Nishant"
    const val ROLE = "Founder & Creator of AR MUSIC"
    const val VERSION = "1.0.0"
    val STORY = listOf(
        "AR MUSIC was created by Nishant, an independent young developer who started building this project at just 17 years old.",
        "Driven by a passion for music, technology and beautiful user experiences, Nishant set out to create a music platform that combines immersive Liquid Glass design, smooth animations and a powerful music-listening experience.",
        "AR MUSIC represents his vision of making music feel more personal, beautiful and enjoyable.",
        "What started as an idea became a project built through experimentation, learning, creativity and continuous improvement."
    )
    const val VISION = "To build a premium music experience that brings beautiful design, powerful technology and the joy of music together."
    const val MESSAGE = "Thank you for being part of the AR MUSIC journey. Every listener and every bit of feedback helps this project grow."
}

fun formatTime(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    return "%d:%02d".format(totalSec / 60, totalSec % 60)
}
