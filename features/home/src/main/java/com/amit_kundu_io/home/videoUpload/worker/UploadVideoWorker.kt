/**
 * UploadVideoWorker.kt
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


import android.Manifest
import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.annotation.RequiresPermission
import androidx.work.CoroutineWorker
import androidx.work.ForegroundInfo
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.amit_kundu_io.home.videoUpload.VideoRepository
import com.amit_kundu_io.home.videoUpload.notification.UploadNotificationHelper


class UploadVideoWorker(
    appContext: Context,
    workerParams: WorkerParameters,
    private val repository: VideoRepository
) : CoroutineWorker(appContext, workerParams) {

    private val notificationHelper = UploadNotificationHelper(appContext)

    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    override suspend fun doWork(): Result {

        val uriString = inputData.getString(
            UploadConstants.KEY_VIDEO_URI
        ) ?: return Result.failure()

        val uri = Uri.parse(uriString)

        setForeground(createForegroundInfo())

        return try {

            Log.d("Upload", "doWork: Run")

            repository.uploadVideo(
                uri = uri,
                onProgress = { progress ->
                    Log.d("Upload", "doWork: Pregres $progress")

                    setProgress(
                        workDataOf(
                            UploadConstants.KEY_PROGRESS to progress
                        )
                    )

                    notificationHelper.updateProgress(progress)

                }
            )

            notificationHelper.showSuccess()

            Result.success()

        } catch (e: Exception) {

            notificationHelper.showFailure(
                e.message ?: "Upload failed"
            )

            Result.retry()

        }

    }

    private fun createForegroundInfo(): ForegroundInfo {

        return ForegroundInfo(
            UploadNotificationHelper.NOTIFICATION_ID,
            notificationHelper.createForegroundNotification()
        )
    }

}