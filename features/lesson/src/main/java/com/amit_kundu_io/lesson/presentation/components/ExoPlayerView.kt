/**
 * ExoPlayerView.kt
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

package com.amit_kundu_io.lesson.presentation.components


import androidx.annotation.OptIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.ui.PlayerView

@OptIn(UnstableApi::class)
@Composable
fun ExoPlayerView(
    player: Player,
    modifier: Modifier = Modifier
) {

    AndroidView(
        modifier = modifier,
        factory = { context ->

            PlayerView(context).apply {

                this.player = player

                useController = true
                controllerAutoShow = true
                controllerHideOnTouch = true

            }

        },
        update = {

            it.player = player

        }
    )

    DisposableEffect(Unit) {

        onDispose {
            // Don't release player here.
            // ViewModel/PlayerController owns it.
        }

    }

}