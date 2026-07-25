/**
 * UploadWorker.kt
 *
 * Author      : Amit Kundu
 * Created On  : 25/07/2026
 *
 * Description :
 * Part of the project codebase. This file contributes to the overall
 * functionality and follows standard coding practices and architecture.
 *
 * Notes :
 * Ensure changes are consistent with project guidelines and maintain
 * code readability and quality.
 */

package com.amit_kundu_io.home.videoUpload.aga

/**
 * UploadWorker.kt
 *
 * Runs the streamed upload as a foreground service so a long (multi-
 * minute) transfer survives the user backgrounding the app or the app
 * process being reclaimed. Retries on failure with WorkManager's backoff.
 */


import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.ServiceInfo
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.ForegroundInfo
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.amit_kundu_io.home.videoUpload.UploadResponseParseException
import com.amit_kundu_io.home.videoUpload.UploadVideoUseCase
import kotlinx.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException


class UploadWorker(
    appContext: Context,
    params: WorkerParameters,
    private val uploadVideoUseCase: UploadVideoUseCase
) : CoroutineWorker(appContext, params) {

    companion object {
        const val KEY_URI = "key_uri"
        const val KEY_PROGRESS = "key_progress"
        const val KEY_ERROR = "key_error"
        private const val TAG = "UploadWorker"
        private const val CHANNEL_ID = "video_upload_channel"
        private const val NOTIFICATION_ID = 4201
        private const val MAX_RETRIES = 5
        // Only push a new foreground notification every 5% instead of on
        // every single 1% tick — a 5GB file can emit 100+ progress
        // callbacks, and setForeground() is a binder IPC call each time.
        private const val NOTIFICATION_UPDATE_STEP = 5
    }

    override suspend fun doWork(): Result {
        val uriString = inputData.getString(KEY_URI)
            ?: return Result.failure(workDataOf(KEY_ERROR to "Missing URI"))
        val uri = Uri.parse(uriString)

        setForeground(createForegroundInfo(progress = 0))

        var lastNotifiedProgress = -1

        return runCatching {
            uploadVideoUseCase(
                uri = uri,
                onProgress = { pg ->
                    setProgress(workDataOf(KEY_PROGRESS to pg))
                    if (pg - lastNotifiedProgress >= NOTIFICATION_UPDATE_STEP || pg == 100) {
                        lastNotifiedProgress = pg
                        setForeground(createForegroundInfo(progress = pg))
                    }
                }
            )
        }.fold(
            onSuccess = { Result.success() },
            onFailure = { error ->
                Log.e(TAG, "Upload attempt $runAttemptCount failed", error)

                if (isRetryable(error) && runAttemptCount < MAX_RETRIES) {
                    Result.retry()
                } else {
                    // Non-retryable (e.g. the file uploaded fine but the
                    // response couldn't be parsed) OR retries exhausted —
                    // surface it instead of silently looping forever.
                    val message = when (error) {
                        is UploadResponseParseException ->
                            "Upload finished but server response was invalid: ${error.message}"
                        else -> error.message ?: "Upload failed"
                    }
                    Result.failure(workDataOf(KEY_ERROR to message))
                }
            }
        )
    }

    /**
     * Only genuine "we couldn't talk to the server" failures should trigger
     * a full re-upload. A response-parsing failure means the file is
     * ALREADY on the server — retrying would just resend a multi-GB file
     * for no reason, which is what was causing the "stuck at 100%, then
     * 0% again on reopen" behavior.
     */
    private fun isRetryable(error: Throwable): Boolean = when (error) {
        is UploadResponseParseException -> false
        is SocketTimeoutException, is UnknownHostException -> true
        is IOException -> true
        else -> false
    }

    private fun createForegroundInfo(progress: Int): ForegroundInfo {
        val manager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE)
                as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Video Upload",
                NotificationManager.IMPORTANCE_LOW
            )
            manager.createNotificationChannel(channel)
        }

        val notification: Notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setContentTitle("Uploading video")
            .setContentText(if (progress in 0..100) "$progress% complete" else "Uploading…")
            .setSmallIcon(android.R.drawable.stat_sys_upload)
            .setOngoing(true)
            .setProgress(100, progress.coerceIn(0, 100), false)
            .build()

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ForegroundInfo(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
        } else {
            ForegroundInfo(NOTIFICATION_ID, notification)
        }
    }
}