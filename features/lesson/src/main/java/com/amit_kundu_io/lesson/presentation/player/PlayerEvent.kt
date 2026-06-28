/**
 * PlayerEvent.kt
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


sealed interface PlayerEvent {

    data class LoadVideo(
        val url: String
    ) : PlayerEvent

    data object Play : PlayerEvent
    data object Pause : PlayerEvent
    data object Stop : PlayerEvent
    data class SeekTo(
        val position: Long
    ) : PlayerEvent

}