/**
 * PlayerController.kt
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


import androidx.media3.common.Player
import com.amit_kundu_io.coretheme.components.LessonState
import com.amit_kundu_io.lesson.presentation.lesson_screen.LessonAction
import kotlinx.coroutines.flow.StateFlow

interface PlayerController {

    val state: StateFlow<PlayerState>
    fun onEvent(event: PlayerEvent)
    fun release()
    val player: Player
}