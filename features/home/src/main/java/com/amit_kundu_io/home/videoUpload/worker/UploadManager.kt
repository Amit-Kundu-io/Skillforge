/**
 * UploadManager.kt
 *
 * Author      : Amit Kundu
 * Created On  : 24/07/2026
 *
 * Description :
 * Part of the project codebase. This file contributes to the overall
 * functionality and follows standard coding practices and architecture.
 *
 * Notes :
 * Ensure changes are consistent with project guidelines and maintain
 * code readability and quality.
 */

package com.amit_kundu_io.home.videoUpload.worker


import android.content.Context
import android.net.Uri
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import java.util.concurrent.TimeUnit

class UploadManager(
    context: Context
) {

    private val workManager = WorkManager.getInstance(context)

    /**
     * Start upload
     */
    fun enqueueUpload(
        uri: Uri
    ): UUID {

        val inputData = Data.Builder()

            .putString(
                UploadWorkerKeys.VIDEO_URI,
                uri.toString()
            )

            .build()

        val constraints = Constraints.Builder()

            .setRequiredNetworkType(
                NetworkType.CONNECTED
            )

            .build()

        val request = OneTimeWorkRequestBuilder<UploadVideoWorker>()

            .setInputData(inputData)

            .setConstraints(constraints)

            .setBackoffCriteria(
                BackoffPolicy.EXPONENTIAL,
                10,
                TimeUnit.SECONDS
            )

            .addTag("VIDEO_UPLOAD")

            .build()

        workManager.enqueueUniqueWork(

            UploadWorkerKeys.WORK_NAME,

            ExistingWorkPolicy.KEEP,

            request

        )

        return request.id
    }

    /**
     * Observe progress
     */
    fun observeUpload(
        id: UUID
    ): Flow<WorkInfo?> {

        return workManager

            .getWorkInfoByIdFlow(id)

    }

    /**
     * Cancel upload
     */
    fun cancelUpload(
        id: UUID
    ) {

        workManager.cancelWorkById(id)

    }

}