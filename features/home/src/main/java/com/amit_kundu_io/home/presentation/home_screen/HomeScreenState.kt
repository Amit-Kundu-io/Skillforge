/**
 * HomeScreenState.kt
 *
 * Author      : Amit Kundu
 * Created On  : 27/06/2026
 *
 * Description :
 * Part of the project codebase. This file contributes to the overall
 * functionality and follows standard coding practices and architecture.
 *
 * Notes :
 * Ensure changes are consistent with project guidelines and maintain
 * code readability and quality.
 */

package com.amit_kundu_io.home.presentation.home_screen

import androidx.compose.runtime.Immutable
import com.amit_kundu_io.corenetwork.models.courses.Category
import com.amit_kundu_io.corenetwork.models.courses.Course

@Immutable
data class HomeScreenState(
    val isLoading: Boolean = true,
    val error : String = "",
    val categoryList : List<Category> =  emptyList(),
    val popularCoursesList : List<Course> =  emptyList(),

    val searchQuery: String = "",
    val allCourses: List<Course> = emptyList(),
    val filteredCourses: List<Course> = emptyList()
)