/**
 * UploadScreenViewModel.kt
 *
 * Author      : Amit Kundu
 *
 * Changed vs. the previous version:
 *  - copyToAppStorage() is GONE. We no longer copy the picked video into
 *    app storage before uploading — at 3-10GB that required 2x the
 *    file's size in free space and delayed the upload start by however
 *    long the copy took. UploadWorker now reads parts directly from the
 *    content Uri (see api/VideoUploadApiImpl.readPart).
 *  - cleanupOrphanedUploadFiles() is GONE along with it — there are no
 *    more "upload_*.mp4" temp files to clean up.
 *  - uploadVideo() now measures the file's size via ContentResolver
 *    (OpenableColumns.SIZE, with an AssetFileDescriptor fallback) instead
 *    of File.length(), since there's no local file to check anymore.
 *  - The session now stores the picked Uri itself (sourceUriString)
 *    rather than a local path.
 */

package com.amit_kundu_io.home.videoUpload.ui

import android.content.Context
import android.content.res.AssetFileDescriptor
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.*
import com.amit_kundu_io.home.videoUpload.aga.UploadWorker
import com.amit_kundu_io.home.videoUpload.api.VideoUploadApiImpl
import com.amit_kundu_io.home.videoUpload.db.UploadSession
import com.amit_kundu_io.home.videoUpload.db.UploadSessionStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID
import java.util.concurrent.TimeUnit
import kotlin.math.ceil

private const val UPLOAD_WORK_NAME = "video_upload_work"
private const val DEFAULT_VIDEO_CONTENT_TYPE = "video/mp4"

class UploadScreenViewModel(
    private val context: Context
) : ViewModel() {

    private var hasLoadedInitialData = false
    private val workManager = WorkManager.getInstance(context)
    private val sessionStore = UploadSessionStore(context)

    private var observeJob: Job? = null
    private var lastUploadUri: Uri? = null

    private val _state = MutableStateFlow(UploadScreenState())
    val state = _state
        .onStart {
            if (!hasLoadedInitialData) {
                hasLoadedInitialData = true
                reattachToInFlightWork()
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = UploadScreenState()
        )

    init {
        loadVideo()
    }

    private fun loadVideo() {
        _state.update { it.copy(videoId = "RAGGOjc-qPk", isLoading = false) }
    }

    fun changeVideo(videoId: String) {
        _state.update { it.copy(videoId = videoId) }
    }

    fun uploadVideo(uri: Uri) {
        lastUploadUri = uri
        _state.update { it.copy(isUploading = true, error = "", uploadProgress = 0, uploaded = false) }

        viewModelScope.launch {
            try {
                val totalSize = withContext(Dispatchers.IO) { querySize(context, uri) }
                val fileName = withContext(Dispatchers.IO) { queryDisplayName(context, uri) }
                    ?: "upload_${System.currentTimeMillis()}.mp4"
                val sessionId = UUID.randomUUID().toString()
                val totalParts = ceil(
                    totalSize.toDouble() / VideoUploadApiImpl.DEFAULT_PART_SIZE_BYTES
                ).toInt().coerceAtLeast(1)

                sessionStore.save(
                    UploadSession(
                        sessionId = sessionId,
                        sourceUriString = uri.toString(),
                        fileName = fileName,
                        contentType = resolveContentType(uri),
                        totalSizeBytes = totalSize,
                        totalParts = totalParts,
                        b2FileId = null
                    )
                )

                enqueueUpload(sessionId)
            } catch (e: Exception) {
                _state.update {
                    it.copy(isUploading = false, error = "Couldn't prepare upload: ${e.message}")
                }
            }
        }
    }

    private fun resolveContentType(uri: Uri): String =
        context.contentResolver.getType(uri) ?: DEFAULT_VIDEO_CONTENT_TYPE

    /**
     * Prefers the provider-reported size (OpenableColumns.SIZE — cheap,
     * no file open). Falls back to an AssetFileDescriptor's declared
     * length for providers that don't populate that column.
     */
    private fun querySize(context: Context, uri: Uri): Long {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)?.use { cursor ->
            val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
            if (sizeIndex != -1 && cursor.moveToFirst() && !cursor.isNull(sizeIndex)) {
                return cursor.getLong(sizeIndex)
            }
        }
        context.contentResolver.openAssetFileDescriptor(uri, "r")?.use { afd ->
            if (afd.length != AssetFileDescriptor.UNKNOWN_LENGTH) return afd.length
        }
        throw IllegalStateException("Unable to determine file size for $uri")
    }

    private fun queryDisplayName(context: Context, uri: Uri): String? {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (nameIndex != -1 && cursor.moveToFirst() && !cursor.isNull(nameIndex)) {
                return cursor.getString(nameIndex)
            }
        }
        return null
    }

    private fun enqueueUpload(sessionId: String) {
        val request = OneTimeWorkRequestBuilder<UploadWorker>()
            .setInputData(workDataOf(UploadWorker.KEY_SESSION_ID to sessionId))
            .setConstraints(
                Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()
            )
            .setExpedited(OutOfQuotaPolicy.RUN_AS_NON_EXPEDITED_WORK_REQUEST)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, WorkRequest.MIN_BACKOFF_MILLIS, TimeUnit.MILLISECONDS)
            .build()

        workManager.enqueueUniqueWork(UPLOAD_WORK_NAME, ExistingWorkPolicy.REPLACE, request)
        observeWorkById(request.id)
    }

    private fun reattachToInFlightWork() {
        viewModelScope.launch {
            val infos = workManager.getWorkInfosForUniqueWorkFlow(UPLOAD_WORK_NAME).first()
            val inFlight = infos.firstOrNull {
                it.state == WorkInfo.State.RUNNING || it.state == WorkInfo.State.ENQUEUED
            } ?: return@launch

            _state.update { it.copy(isUploading = true) }
            observeWorkById(inFlight.id)
        }
    }

    private fun observeWorkById(id: UUID) {
        observeJob?.cancel()
        observeJob = workManager.getWorkInfoByIdFlow(id)
            .onEach { info -> if (info != null) applyWorkInfo(info) }
            .launchIn(viewModelScope)
    }

    private fun applyWorkInfo(info: WorkInfo) {
        val progress = info.progress.getInt(UploadWorker.KEY_PROGRESS, -1)
        if (progress >= 0) {
            _state.update { it.copy(uploadProgress = progress) }
        }

        when (info.state) {
            WorkInfo.State.SUCCEEDED -> _state.update { it.copy(isUploading = false, uploaded = true) }
            WorkInfo.State.FAILED -> {
                val error = info.outputData.getString(UploadWorker.KEY_ERROR) ?: "Upload failed"
                _state.update { it.copy(isUploading = false, error = error) }
            }
            WorkInfo.State.CANCELLED -> _state.update { it.copy(isUploading = false) }
            else -> Unit
        }
    }

    fun onAction(action: UploadScreenAction) {
        when (action) {
            is UploadScreenAction.SelectVideo -> uploadVideo(action.uri)
            UploadScreenAction.RetryUpload -> lastUploadUri?.let { uploadVideo(it) }
            UploadScreenAction.DismissError -> _state.update { it.copy(error = "") }
        }
    }
}
