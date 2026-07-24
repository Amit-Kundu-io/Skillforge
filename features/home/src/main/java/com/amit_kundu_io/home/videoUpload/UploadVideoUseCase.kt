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

package com.amit_kundu_io.home.videoUpload

import android.net.Uri

class UploadVideoUseCase(
    private val repository: VideoRepository
) {

    suspend operator fun invoke(
        uri: Uri,
        onProgress: (Int) -> Unit
    ) = repository.uploadVideo(uri, onProgress)
}