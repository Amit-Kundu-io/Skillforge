/**
 * SkillForgeApi.kt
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

package com.amit_kundu_io.corenetwork.apis

import com.amit_kundu_io.corenetwork.models.courses.CourseResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get

class SkillForgeApi(
    private val client: HttpClient
) {

    suspend fun getData(): CourseResponse {
        return client.get("data.json").body()
    }

}