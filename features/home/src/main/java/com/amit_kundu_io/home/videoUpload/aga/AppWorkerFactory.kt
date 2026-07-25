/**
 * AppWorkerFactory.kt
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
 * AppWorkerFactory.kt
 *
 * WorkManager's default factory can only instantiate Workers with a plain
 * (Context, WorkerParameters) constructor. UploadWorker needs
 * UploadVideoUseCase injected, so we supply a custom WorkerFactory.
 *
 * Wire this into WorkManager's Configuration in your Application class
 * (see App.kt) — and disable the default WorkManagerInitializer in your
 * AndroidManifest.xml, otherwise WorkManager will try to auto-init with
 * the default factory before your custom one is set:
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


import android.content.Context
import androidx.work.ListenableWorker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import com.amit_kundu_io.home.videoUpload.UploadVideoUseCase

class AppWorkerFactory(
    private val uploadVideoUseCase: UploadVideoUseCase
) : WorkerFactory() {

    override fun createWorker(
        appContext: Context,
        workerClassName: String,
        workerParameters: WorkerParameters
    ): ListenableWorker? = when (workerClassName) {
        UploadWorker::class.java.name -> UploadWorker(appContext, workerParameters, uploadVideoUseCase)
        else -> null // fall back to default factory for any other Worker
    }
}