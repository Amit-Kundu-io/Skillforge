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
import com.amit_kundu_io.home.videoUpload.worker.UploadManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

class UploadScreenViewModel(
    private val uploadVideoUseCase: UploadVideoUseCase1,
    private val uploadManager: UploadManager,
    private val context: Context

) : ViewModel() {

    private var hasLoadedInitialData = false

    private val _state = MutableStateFlow(UploadScreenState())
    val state = _state
        .onStart {
            if (!hasLoadedInitialData) {
                /** Load initial data here **/
                hasLoadedInitialData = true
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = UploadScreenState()
        )


    fun uploadVideo(uri: Uri) {

        viewModelScope.launch {

            _state.update {
                it.copy(isUploading = true)
            }

            runCatching {

                viewModelScope.launch {

                    uploadVideoUseCase(
                        file = uri.toFile(context),
                        onProgress = {
                            _state.update {
                                it.copy(uploadProgress = it.uploadProgress)
                            }
                        }
                    )
                }

            }.onSuccess {

                _state.update {

                    it.copy(
                        isUploading = false,
                        uploaded = true
                    )
                }

            }.onFailure { error ->

                _state.update {

                    it.copy(
                        isUploading = false,
                        error = error.message ?: ""
                    )
                }
            }
        }
    }

    fun onAction(action: UploadScreenAction) {
        when (action) {
            else -> TODO("Handle actions")
        }
    }

}

fun Uri.toFile(context: Context): File {

    val fileName = "upload_${System.currentTimeMillis()}"

    val tempFile = File.createTempFile(
        fileName,
        null,
        context.cacheDir
    )

    context.contentResolver.openInputStream(this)?.use { input ->
        tempFile.outputStream().use { output ->
            input.copyTo(output)
        }
    } ?: throw IllegalArgumentException("Cannot open Uri")

    return tempFile
}
