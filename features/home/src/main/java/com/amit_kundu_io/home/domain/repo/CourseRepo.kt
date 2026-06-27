/**
 * CourseRepo.kt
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

package com.amit_kundu_io.home.domain.repo

import com.amit_kundu_io.corenetwork.NetworkResult
import com.amit_kundu_io.corenetwork.models.courses.Category
import kotlinx.coroutines.flow.Flow

interface CourseRepo {
    suspend fun getCategory() : Flow<NetworkResult<List<Category>>>
}