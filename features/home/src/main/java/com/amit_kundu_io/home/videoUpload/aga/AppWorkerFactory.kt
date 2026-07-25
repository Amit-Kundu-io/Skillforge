/**
 * AppWorkerFactory.kt
 *
 * Author      : Amit Kundu
 *
 * WorkManager's default factory can only instantiate Workers with a plain
 * (Context, WorkerParameters) constructor. UploadWorker needs
 * VideoUploadApi and UploadSessionStore injected, so we supply a custom
 * WorkerFactory.
 *
 * Wire this into WorkManager's Configuration in BaseApplication — and
 * disable the default WorkManagerInitializer in AndroidManifest.xml,
 * otherwise WorkManager will try to auto-init with the default factory
 * before this custom one is set:
 *
 * <provider
 *     android:name="androidx.startup.InitializationProvider"
 *     android:authorities="${applicationId}.androidx-startup"
 *     android:exported="false"
 *     tools:node="merge">
 *     <meta-data
 *         android:name="androidx.work.WorkManagerInitializer"
 *         android:value="androidx.startup"
 *         tools:node="remove" />
 * </provider>
 */

package com.amit_kundu_io.home.videoUpload.aga

import android.content.Context
import androidx.work.ListenableWorker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import com.amit_kundu_io.home.videoUpload.api.VideoUploadApi
import com.amit_kundu_io.home.videoUpload.db.UploadSessionStore

class AppWorkerFactory(
    private val api: VideoUploadApi,
    private val sessionStore: UploadSessionStore
) : WorkerFactory() {

    override fun createWorker(
        appContext: Context,
        workerClassName: String,
        workerParameters: WorkerParameters
    ): ListenableWorker? = when (workerClassName) {
        UploadWorker::class.java.name -> UploadWorker(appContext, workerParameters, api, sessionStore)
        else -> null
    }
}
