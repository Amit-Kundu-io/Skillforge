/**
 * LessonAction.kt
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

import com.amit_kundu_io.corenetwork.models.courses.Lesson

sealed interface LessonAction {
    data class SelectLesson(
        val lesson: Lesson
    ) : LessonAction

    data object Play : LessonAction

    data object Pause : LessonAction

    data object Back : LessonAction

    data class ChangeTab(
        val index: Int
    ) : LessonAction

}