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
import com.ar.music.data.model.ResolvedAudio

class AudioPlayerController(private val context: Context) {
    private var exoPlayer: ExoPlayer? = null

    @OptIn(UnstableApi::class)
    fun play(
        audio: ResolvedAudio,
        speed: Float = 1f,
        volume: Float = 1f,
        onIsPlayingChanged: (Boolean) -> Unit,
        onEnded: () -> Unit
    ) {
        release()
        val dataSourceFactory = DefaultHttpDataSource.Factory()
            .setDefaultRequestProperties(audio.headers)
        val player = ExoPlayer.Builder(context)
            .setMediaSourceFactory(DefaultMediaSourceFactory(dataSourceFactory))
            .build()
        player.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                onIsPlayingChanged(isPlaying)
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_ENDED) {
                    onEnded()
                }
            }
        })
        player.setMediaItem(MediaItem.fromUri(audio.url))
        player.playbackParameters = PlaybackParameters(speed)
        player.volume = volume.coerceIn(0f, 1f)
        player.prepare()
        player.playWhenReady = true
        exoPlayer = player
    }

    fun setSpeed(speed: Float) {
        exoPlayer?.playbackParameters = PlaybackParameters(speed)
    }

    fun setVolume(vol: Float) {
        exoPlayer?.volume = vol.coerceIn(0f, 1f)
    }

    fun replay() {
        exoPlayer?.let {
            it.seekTo(0L)
            it.playWhenReady = true
            it.play()
        }
    }

    fun togglePlayPause(): Boolean {
        val p = exoPlayer ?: return false
        return if (p.isPlaying) {
            p.pause()
            false
        } else {
            p.play()
            true
        }
    }

    fun seekTo(ms: Long) {
        exoPlayer?.seekTo(ms.coerceAtLeast(0L))
    }

    fun currentPositionMs(): Long = exoPlayer?.currentPosition?.coerceAtLeast(0L) ?: 0L
    fun durationMs(): Long = exoPlayer?.duration?.coerceAtLeast(0L) ?: 0L

    fun release() {
        exoPlayer?.release()
        exoPlayer = null
    }
}
