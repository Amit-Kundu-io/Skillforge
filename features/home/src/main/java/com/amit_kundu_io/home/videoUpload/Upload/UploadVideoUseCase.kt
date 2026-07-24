/**
 * UploadVideoUseCase.kt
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

package com.amit_kundu_io.home.videoUpload.Upload

import com.plugins.storage.upload.model.UploadResult
import java.io.File

class UploadVideoUseCase1(
    private val repository: UploadRepository
) {

    suspend operator fun invoke(
        file: File,
        onProgress: (Float) -> Unit
    ): UploadResult {

        return repository.uploadVideo(
            file,
            onProgress
        )
    }
}