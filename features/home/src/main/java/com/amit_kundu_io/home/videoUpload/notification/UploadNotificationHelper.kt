/**
 * UploadNotificationHelper.kt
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

package com.amit_kundu_io.home.videoUpload.notification


import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.annotation.RequiresPermission
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.amit_kundu_io.home.R

class UploadNotificationHelper(
    private val context: Context
) {

    companion object {
        const val CHANNEL_ID = "video_upload_channel"
        const val CHANNEL_NAME = "Video Uploads"
        const val CHANNEL_DESCRIPTION = "Shows video upload progress"

        const val NOTIFICATION_ID = 1001
    }

    private val notificationManager by lazy {
        NotificationManagerCompat.from(context)
    }

    init {
        createNotificationChannel()
    }

    /**
     * Creates the notification channel (Android 8.0+)
     */
    private fun createNotificationChannel() {

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return

        val channel = NotificationChannel(
            CHANNEL_ID,
            CHANNEL_NAME,
            NotificationManager.IMPORTANCE_LOW
        ).apply {

            description = CHANNEL_DESCRIPTION

            setShowBadge(false)

        }

        val manager = context.getSystemService(
            NotificationManager::class.java
        )

        manager.createNotificationChannel(channel)
    }

    /**
     * Initial foreground notification.
     */
    fun createForegroundNotification(): Notification {

        return NotificationCompat.Builder(context, CHANNEL_ID)
            .setContentTitle("Uploading Video")
            .setContentText("Preparing upload...")
            .setOnlyAlertOnce(true)
            .setOngoing(true)
            .setProgress(100, 0, true)
            .build()
    }

    /**
     * Update progress.
     */
    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    fun updateProgress(progress: Int) {

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)

            .setContentTitle("Uploading Video")
            .setContentText("$progress% completed")
            .setOnlyAlertOnce(true)
            .setOngoing(true)
            .setProgress(100, progress, false)

            .build()

        notificationManager.notify(
            NOTIFICATION_ID,
            notification
        )
    }

    /**
     * Upload finished successfully.
     */
    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    fun showSuccess() {

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)


            .setContentTitle("Upload Complete")
            .setContentText("Your video has been uploaded successfully.")
            .setAutoCancel(true)
            .build()

        notificationManager.notify(
            NOTIFICATION_ID,
            notification
        )
    }

    /**
     * Upload failed.
     */
    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    fun showFailure(message: String) {

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)

            .setContentTitle("Upload Failed")
            .setContentText(message)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(
            NOTIFICATION_ID,
            notification
        )
    }

    /**
     * Remove notification.
     */
    fun cancel() {

        notificationManager.cancel(
            NOTIFICATION_ID
        )
    }
}