/**
 * PlayerControllerImpl.kt
 *
 * Author      : Amit Kundu
 * Created On  : 28/06/2026
 *
 * Description :
 * Part of the project codebase. This file contributes to the overall
 * functionality and follows standard coding practices and architecture.
 *
 * Notes :
 * Ensure changes are consistent with project guidelines and maintain
 * code readability and quality.
 */

package com.amit_kundu_io.lesson.presentation.player


import android.content.Context
import android.util.Log
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PlayerControllerImpl(
    context: Context
) : PlayerController {

    private val exoPlayer = ExoPlayer.Builder(context).build()

    private val scope = CoroutineScope(
        SupervisorJob() + Dispatchers.Main
    )

    private val _state = MutableStateFlow(
        PlayerState()
    )

    override val state = _state.asStateFlow()

    init {

        exoPlayer.addListener(

            object : Player.Listener {
                override fun onIsPlayingChanged(
                    isPlaying: Boolean
                ) {
                    _state.value = _state.value.copy(
                        isPlaying = isPlaying
                    )
                }
                override fun onPlaybackStateChanged(
                    playbackState: Int
                ) {
                    _state.value = _state.value.copy(
                        isBuffering =
                            playbackState == Player.STATE_BUFFERING,

                        isEnded =
                            playbackState == Player.STATE_ENDED

                    )
                }
                override fun onPlayerError(error: PlaybackException) {
                    Log.e("ExoPlayer", "Playback Error", error)
                }
            }
        )

        startProgressUpdates()

    }

    override val player: Player
        get() = exoPlayer

    override fun onEvent(
        event: PlayerEvent
    ) {

        when (event) {

            is PlayerEvent.LoadVideo -> {
                exoPlayer.setMediaItem(
                    MediaItem.fromUri(event.url)
                )
                Log.d("VideoUri", event.url.toString())
                exoPlayer.prepare()
                _state.value = _state.value.copy(
                    videoUrl = event.url,
                    showVideo = false
                )
            }
            PlayerEvent.Play -> {
                exoPlayer.play()
                _state.value = _state.value.copy(
                    showVideo = true,
                    isPlaying = true

                )

            }

            PlayerEvent.Pause -> {

                exoPlayer.pause()

                _state.value = _state.value.copy(

                    showVideo = false,
                    isPlaying = false,
                    currentPosition = exoPlayer.currentPosition,
                    duration = exoPlayer.duration

                )

            }

            PlayerEvent.Stop -> {

                exoPlayer.stop()
            }

            is PlayerEvent.SeekTo -> {

                exoPlayer.seekTo(
                    event.position
                )
            }
        }
    }

    private fun startProgressUpdates() {

        scope.launch {

            while (true) {

                val duration =
                    exoPlayer.duration.takeIf { it > 0 } ?: 0L

                val current =
                    exoPlayer.currentPosition

                val buffered =
                    exoPlayer.bufferedPosition

                _state.value = _state.value.copy(

                    currentPosition = current,

                    duration = duration,

                    bufferedPosition = buffered,

                    progress =
                        if (duration == 0L)
                            0f
                        else
                            current.toFloat() /
                                    duration

                )

                delay(500)

            }

        }

    }

    override fun release() {

        exoPlayer.release()

    }

    fun getPlayer() = exoPlayer

}