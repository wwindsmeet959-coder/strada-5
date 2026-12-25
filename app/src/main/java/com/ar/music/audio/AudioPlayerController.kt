package com.ar.music.audio

import android.content.Context
import androidx.annotation.OptIn
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import com.ar.music.data.source.ResolvedAudio

class AudioPlayerController(private val context: Context) {
    private var exoPlayer: ExoPlayer? = null

    @OptIn(UnstableApi::class)
    fun play(audio: ResolvedAudio, speed: Float = 1f, onStateChange: (Boolean) -> Unit) {
        release()
        val dataSourceFactory = DefaultHttpDataSource.Factory()
            .setDefaultRequestProperties(audio.headers)
        val player = ExoPlayer.Builder(context)
            .setMediaSourceFactory(DefaultMediaSourceFactory(dataSourceFactory))
            .build()
        player.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                onStateChange(isPlaying)
            }
        })
        player.setMediaItem(MediaItem.fromUri(audio.url))
        player.playbackParameters = PlaybackParameters(speed)
        player.prepare()
        player.playWhenReady = true
        exoPlayer = player
    }

    fun setSpeed(speed: Float) {
        exoPlayer?.playbackParameters = PlaybackParameters(speed)
    }

    fun togglePlayPause(): Boolean {
        val p = exoPlayer ?: return false
        return if (p.isPlaying) {
            p.pause(); false
        } else {
            p.play(); true
        }
    }

    fun seekTo(ms: Long) { exoPlayer?.seekTo(ms) }
    fun currentPositionMs(): Long = exoPlayer?.currentPosition?.coerceAtLeast(0L) ?: 0L
    fun durationMs(): Long = exoPlayer?.duration?.coerceAtLeast(0L) ?: 0L
    fun release() { exoPlayer?.release(); exoPlayer = null }
}
