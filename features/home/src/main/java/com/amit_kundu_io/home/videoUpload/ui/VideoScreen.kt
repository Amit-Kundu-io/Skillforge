/**
 * VideoScreen.kt
 *
 * Author      : Amit Kundu
 * Created On  : 24/07/2026
 *
 * Description :
 * Part of the project codebase. This file contributes to the overall
 * functionality and follows standard coding practices and architecture.
 *
 * Notes :
 * Ensure changes are consistent with project guidelines and maintain
 * code readability and quality.
 */

package com.amit_kundu_io.home.videoUpload.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.YouTubePlayer
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.listeners.AbstractYouTubePlayerListener
import com.pierfrancescosoffritti.androidyoutubeplayer.core.player.views.YouTubePlayerView

@Composable
fun VideoScreen(
    viewModel: UploadScreenViewModel
) {

    val state by viewModel.state.collectAsStateWithLifecycle()

    if (state.isLoading) {

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }

        return
    }

    YoutubePlayer(
        videoId = state.videoId
    )
}
@Composable
fun YoutubePlayer(
    videoId: String,
    modifier: Modifier = Modifier
) {

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val currentVideoId by rememberUpdatedState(videoId)

    var player by remember {
        mutableStateOf<YouTubePlayer?>(null)
    }

    AndroidView(
        modifier = modifier.fillMaxWidth(),
        factory = {

            YouTubePlayerView(context).apply {

                lifecycleOwner.lifecycle.addObserver(this)

                addYouTubePlayerListener(
                    object : AbstractYouTubePlayerListener() {

                        override fun onReady(
                            youTubePlayer: YouTubePlayer
                        ) {

                            player = youTubePlayer

                            youTubePlayer.loadVideo(
                                currentVideoId,
                                0f
                            )
                        }
                    }
                )
            }
        },
        update = {

            player?.loadVideo(
                currentVideoId,
                0f
            )
        }
    )

    DisposableEffect(Unit) {

        onDispose {
            player = null
        }
    }
}