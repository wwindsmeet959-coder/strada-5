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

fun formatTime(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val min = totalSec / 60
    val sec = totalSec % 60
    return "%d:%02d".format(min, sec)
}
