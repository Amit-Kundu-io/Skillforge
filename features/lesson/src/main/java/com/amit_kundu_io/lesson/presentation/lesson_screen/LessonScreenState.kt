/**
 * LessonState.kt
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

package com.amit_kundu_io.lesson.presentation.lesson_screen

import androidx.compose.runtime.Immutable
import com.amit_kundu_io.corenetwork.models.courses.Lesson
import com.amit_kundu_io.lesson.presentation.player.PlayerState
import com.amit_kundu_io.utiles.formatTime

@Immutable
data class LessonScreenState(
    val isLoading: Boolean = false,

    val selectedLesson: Lesson? = null,
    val selectedTab: Int = 0,
    val playerState: PlayerState = PlayerState()
)