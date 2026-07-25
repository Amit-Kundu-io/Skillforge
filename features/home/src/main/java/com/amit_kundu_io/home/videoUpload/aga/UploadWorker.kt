/**
 * UploadWorker.kt
 *
 * Author      : Amit Kundu
 *
 * Runs the upload as a foreground service so a long (multi-minute to
 * multi-hour, at 3-10GB) transfer survives the user backgrounding the
 * app or the process being reclaimed. Retries on failure with
 * WorkManager's backoff.
 *
 * Changed vs. the previous version:
 *  - Talks to VideoUploadApi (interface), not ChunkedVideoApiImpl.
 *    getUploadPartUrl() + uploadPartToB2() replace the old single
 *    uploadPart() call — bytes now go straight to B2, never through our
 *    server.
 *  - Reads parts from the session's content Uri via api.readPart(uri, ...)
 *    instead of a local copied file — there is no local file anymore, so
 *    the old File(session.localFilePath).exists() guard and file.delete()
 *    cleanup are both gone.
 *  - Parts upload with BOUNDED parallelism (MAX_CONCURRENT_PARTS) instead
 *    of one at a time. At 8MB/part, a 5GB file is ~625 parts — sequential
 *    upload over mobile is painfully slow. Bounded (not unbounded)
 *    concurrency keeps peak memory at MAX_CONCURRENT_PARTS * partSize
 *    (4 * 8MB = 32MB here) regardless of total file size or total part
 *    count.
 *  - doWork() still catches OutOfMemoryError explicitly, in addition to
 *    Exception — Error is not a subclass of Exception, so a bare
 *    catch(Exception) would let an OOM crash the process instead of
 *    failing the work item cleanly. This matters even more now that
 *    several part buffers can be in flight at once.
 */

package com.amit_kundu_io.home.videoUpload.aga

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.net.Uri
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ForegroundInfo
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.amit_kundu_io.home.videoUpload.api.VideoUploadApi
import com.amit_kundu_io.home.videoUpload.api.VideoUploadApiImpl
import com.amit_kundu_io.home.videoUpload.db.UploadSessionStore
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.sync.withPermit
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger

class UploadWorker(
    appContext: Context,
    params: WorkerParameters,
    private val api: VideoUploadApi,
    private val sessionStore: UploadSessionStore
) : CoroutineWorker(appContext, params) {

    companion object {
        const val KEY_SESSION_ID = "key_session_id"
        const val KEY_PROGRESS = "key_progress"
        const val KEY_ERROR = "key_error"
        private const val TAG = "UploadWorker"
        private const val CHANNEL_ID = "video_upload_channel"
        private const val NOTIFICATION_ID = 4201
        private const val MAX_RETRIES = 5
        private const val PART_MAX_ATTEMPTS = 5

        /**
         * How many parts to read+upload at once. Bounded deliberately —
         * peak memory is roughly MAX_CONCURRENT_PARTS * partSize
         * (4 * 8MB = 32MB), which is safe on essentially any modern
         * device's heap. Raising this trades memory for throughput; don't
         * make it unbounded (one coroutine per part) or peak memory
         * scales with the file's total part count instead of staying flat.
         */
        private const val MAX_CONCURRENT_PARTS = 4
    }

    override suspend fun getForegroundInfo(): ForegroundInfo = createForegroundInfo(progress = 0)

    override suspend fun doWork(): Result {
        val sessionId = inputData.getString(KEY_SESSION_ID)
            ?: return Result.failure(workDataOf(KEY_ERROR to "Missing session id"))

        val ranAsForeground = runCatching {
            setForeground(createForegroundInfo(progress = 0))
        }.isSuccess

        return try {
            runUpload(sessionId, ranAsForeground)
        } catch (oom: OutOfMemoryError) {
            // Not an Exception — must be caught separately or it crashes
            // the process instead of failing this work item.
            Log.e(TAG, "Out of memory during upload part read/send", oom)
            if (ranAsForeground) showCompletionNotification(success = false)
            Result.failure(workDataOf(KEY_ERROR to "Not enough memory to continue the upload"))
        } catch (error: Exception) {
            Log.e(TAG, "Upload attempt $runAttemptCount failed", error)
            if (runAttemptCount < MAX_RETRIES) {
                Result.retry()
            } else {
                if (ranAsForeground) showCompletionNotification(success = false)
                Result.failure(workDataOf(KEY_ERROR to (error.message ?: "Upload failed")))
            }
        }
    }

    private suspend fun runUpload(sessionId: String, ranAsForeground: Boolean): Result {
        val session = sessionStore.load(sessionId)
            ?: return Result.failure(workDataOf(KEY_ERROR to "Session not found"))

        val uri = Uri.parse(session.sourceUriString)
        val partSize = VideoUploadApiImpl.DEFAULT_PART_SIZE_BYTES
        val totalSize = session.totalSizeBytes
        val totalParts = session.totalParts

        // Ensure an upload session exists on the backend (idempotent across resumes).
        val fileId = session.b2FileId ?: run {
            val newFileId = api.startUpload(session.fileName, session.contentType)
            sessionStore.updateB2FileId(sessionId, newFileId)
            newFileId
        }

        // The backend is the source of truth for what's already uploaded —
        // this is what lets a retry/process-kill resume instead of restart.
        val completedParts: Map<Int, String> = runCatching {
            api.listCompletedPartsWithSha1(fileId)
        }.getOrDefault(emptyMap())

        val partSha1s = ConcurrentHashMap(completedParts)
        val remainingParts = (1..totalParts).filterNot { it in completedParts.keys }

        val completedCount = AtomicInteger(completedParts.size)
        val progressMutex = Mutex()
        val semaphore = Semaphore(MAX_CONCURRENT_PARTS)

        coroutineScope {
            remainingParts.map { partIndex ->
                async {
                    semaphore.withPermit {
                        uploadOnePartWithRetry(uri, fileId, partIndex, partSize, totalSize, partSha1s)

                        val done = completedCount.incrementAndGet()
                        val progress = ((done * 100L) / totalParts).toInt()
                        // setProgress/setForeground touch shared WorkManager
                        // state — serialize calls from concurrent parts
                        // rather than racing them.
                        progressMutex.withLock {
                            setProgress(workDataOf(KEY_PROGRESS to progress))
                            if (ranAsForeground) runCatching { setForeground(createForegroundInfo(progress)) }
                        }
                    }
                }
            }.awaitAll()
        }

        val orderedSha1s = (1..totalParts).map { partSha1s.getValue(it) }
        api.finishUpload(fileId, orderedSha1s)

        if (ranAsForeground) showCompletionNotification(success = true)
        runCatching { releasePersistedReadPermission(uri) }
        sessionStore.delete(sessionId)

        return Result.success()
    }

    /**
     * Per-part retry — a single part failing shouldn't necessarily burn a
     * whole WorkManager attempt. Reads the part fresh on each attempt
     * (cheap — it's a local seek, not a network call) in case the first
     * read attempt's bytes were the problem.
     */
    private suspend fun uploadOnePartWithRetry(
        uri: Uri,
        fileId: String,
        partIndex: Int,
        partSize: Long,
        totalSize: Long,
        partSha1s: ConcurrentHashMap<Int, String>
    ) {
        var lastError: Exception? = null
        repeat(PART_MAX_ATTEMPTS) { attempt ->
            try {
                val bytes = api.readPart(uri, partIndex, partSize, totalSize)
                val sha1 = api.sha1Of(bytes)
                val partUrl = api.getUploadPartUrl(fileId)
                api.uploadPartToB2(partUrl.uploadUrl, partUrl.authorizationToken, partIndex, sha1, bytes)
                partSha1s[partIndex] = sha1
                return
            } catch (e: Exception) {
                lastError = e
                delay(1000L * (attempt + 1))
            }
        }
        throw lastError ?: IllegalStateException("Part $partIndex upload failed with no exception recorded")
    }

    private fun releasePersistedReadPermission(uri: Uri) {
        applicationContext.contentResolver.releasePersistableUriPermission(
            uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
        )
    }

    private fun ensureChannel(manager: NotificationManager) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Video Upload",
                NotificationManager.IMPORTANCE_LOW
            )
            manager.createNotificationChannel(channel)
        }
    }

    private fun hasNotificationPermission(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            applicationContext,
            android.Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun createForegroundInfo(progress: Int): ForegroundInfo {
        val manager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE)
                as NotificationManager
        ensureChannel(manager)

        val cancelIntent = WorkManager.getInstance(applicationContext)
            .createCancelPendingIntent(id)

        val notification: Notification =
            if (Build.VERSION.SDK_INT >= 36) { // Android 16
                buildLiveProgressNotification(progress, cancelIntent)
            } else {
                NotificationCompat.Builder(applicationContext, CHANNEL_ID)
                    .setContentTitle("Uploading video")
                    .setContentText(if (progress in 0..100) "$progress% complete" else "Uploading…")
                    .setSmallIcon(android.R.drawable.stat_sys_upload)
                    .setOngoing(true)
                    .setOnlyAlertOnce(true)
                    .setProgress(100, progress.coerceIn(0, 100), false)
                    .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Cancel", cancelIntent)
                    .build()
            }

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            ForegroundInfo(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
        } else {
            ForegroundInfo(NOTIFICATION_ID, notification)
        }
    }

    @RequiresApi(36)
    private fun buildLiveProgressNotification(progress: Int, cancelIntent: PendingIntent): Notification {
        val clamped = progress.coerceIn(0, 100)

        val progressStyle = Notification.ProgressStyle()
            .setProgress(clamped)
            .setProgressIndeterminate(false)

        return Notification.Builder(applicationContext, CHANNEL_ID)
            .setContentTitle("Uploading video")
            .setContentText("$clamped% complete")
            .setShortCriticalText("$clamped%")
            .setSmallIcon(android.R.drawable.stat_sys_upload)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setStyle(progressStyle)
            .addAction(
                Notification.Action.Builder(
                    android.R.drawable.ic_menu_close_clear_cancel,
                    "Cancel",
                    cancelIntent
                ).build()
            )
            .build()
    }

    private fun showCompletionNotification(success: Boolean) {
        if (!hasNotificationPermission()) return

        val manager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE)
                as NotificationManager
        ensureChannel(manager)

        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setContentTitle(if (success) "Upload complete" else "Upload failed")
            .setContentText(if (success) "Your video was uploaded successfully." else "Tap to retry from the app.")
            .setSmallIcon(
                if (success) android.R.drawable.stat_sys_upload_done
                else android.R.drawable.stat_notify_error
            )
            .setAutoCancel(true)
            .setOngoing(false)
            .build()

        manager.notify(NOTIFICATION_ID + 1, notification)
    }
}
