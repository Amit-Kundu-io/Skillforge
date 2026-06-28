/**
 * LessonRoutes.kt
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

package com.amit_kundu_io.lesson.presentation.navigation

import kotlinx.serialization.Serializable

    @Serializable
    object LessonRoutes {
        @Serializable
        object LessonGraph

        @Serializable
        data class LessonRoute(val data: String? = null)
    }