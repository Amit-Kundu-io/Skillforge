/**
 * UploadScreenViewModel.kt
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

package com.amit_kundu_io.home.videoUpload.ui

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.amit_kundu_io.home.videoUpload.Upload.UploadVideoUseCase1
import com.amit_kundu_io.home.videoUpload.UploadVideoUseCase
import com.amit_kundu_io.home.videoUpload.worker.UploadManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

/**
 * UploadScreenViewModel.kt
 *
 * Delegates the actual upload to WorkManager (UploadWorker) instead of
 * running it inside viewModelScope. This is what lets a 3-5GB upload
 * survive the user backgrounding the app or the ViewModel being cleared.
 */


import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.amit_kundu_io.home.videoUpload.aga.UploadWorker
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

/**
 * UploadScreenViewModel.kt
 *
 * Delegates the actual upload to WorkManager (UploadWorker) instead of
 * running it inside viewModelScope. This is what lets a 3-5GB upload
 * survive the user backgrounding the app or the ViewModel being cleared.
 */

import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.first
import java.util.UUID

private const val UPLOAD_WORK_NAME = "video_upload_work"

class UploadScreenViewModel(
    context: Context
) : ViewModel() {

    private var hasLoadedInitialData = false
    private val workManager = WorkManager.getInstance(context)

    // Tracks whichever upload is the "current" one so we always observe
    // the right WorkInfo instead of an ambiguous name-based query that can
    // return stale, already-finished entries from a previous upload.
    private var observeJob: Job? = null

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
        _state.update {
            it.copy(
                videoId = "RAGGOjc-qPk",
                isLoading = false
            )
        }
    }

    fun changeVideo(videoId: String) {
        _state.update { it.copy(videoId = videoId) }
    }

    fun uploadVideo(uri: Uri) {
        _state.update { it.copy(isUploading = true, error = "", uploadProgress = 0, uploaded = false) }

        val request = OneTimeWorkRequestBuilder<UploadWorker>()
            .setInputData(workDataOf(UploadWorker.KEY_URI to uri.toString()))
            .setConstraints(
                Constraints.Builder()
                    // Use NetworkType.UNMETERED here instead if you want to
                    // force Wi-Fi only for multi-GB uploads.
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()
            )
            .build()

        // REPLACE: a brand-new upload should always supersede whatever was
        // previously tracked under this name — KEEP was fine for avoiding
        // duplicate concurrent taps, but combined with a stale WorkInfo it
        // masked the second upload entirely. We now observe by request.id
        // directly, so REPLACE is safe and unambiguous.
        workManager.enqueueUniqueWork(UPLOAD_WORK_NAME, ExistingWorkPolicy.REPLACE, request)

        observeWorkById(request.id)
    }

    /** After process death / config change, reattach to whatever upload is still actually running (not finished). */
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
            .onEach { info ->
                if (info != null) applyWorkInfo(info)
            }
            .launchIn(viewModelScope)
    }

    private fun applyWorkInfo(info: WorkInfo) {
        val progress = info.progress.getInt(UploadWorker.KEY_PROGRESS, -1)
        if (progress >= 0) {
            _state.update { it.copy(uploadProgress = progress) }
        }

        when (info.state) {
            WorkInfo.State.SUCCEEDED -> {
                _state.update { it.copy(isUploading = false, uploaded = true) }
            }
            WorkInfo.State.FAILED -> {
                val error = info.outputData.getString(UploadWorker.KEY_ERROR) ?: "Upload failed"
                _state.update { it.copy(isUploading = false, error = error) }
            }
            WorkInfo.State.CANCELLED -> {
                _state.update { it.copy(isUploading = false) }
            }
            else -> Unit
        }
    }

    fun onAction(action: UploadScreenAction) {
        when (action) {
            is UploadScreenAction.SelectVideo -> uploadVideo(action.uri)
            UploadScreenAction.RetryUpload -> _state.value.let { /* re-trigger with last known uri if you store it */ }
            UploadScreenAction.DismissError -> _state.update { it.copy(error = "") }
        }
    }
}