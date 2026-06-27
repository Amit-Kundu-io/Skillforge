/**
 * CourseRepoImpl.kt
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

package com.amit_kundu_io.home.data.repo_impl

import com.amit_kundu_io.corenetwork.NetworkResult
import com.amit_kundu_io.corenetwork.apis.SkillForgeApi
import com.amit_kundu_io.corenetwork.models.courses.Category
import com.amit_kundu_io.home.domain.repo.CourseRepo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import java.io.IOException

class CourseRepoImpl(
    private val api: SkillForgeApi
) : CourseRepo {

    override suspend fun getCategory(): Flow<NetworkResult<List<Category>>> = flow {

        emit(NetworkResult.Loading)

        try {

            val response = api.getData()

            emit(
                NetworkResult.Success(
                    response.categories
                )
            )

        } catch (e: IOException) {

            emit(
                NetworkResult.Error(
                    message = "No Internet Connection"
                )
            )

        } catch (e: Exception) {

            emit(
                NetworkResult.Error(
                    message = e.message ?: "Something went wrong"
                )
            )

        }

    }.flowOn(Dispatchers.IO)
}