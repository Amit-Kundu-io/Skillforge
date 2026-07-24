/**
 * UploadRepositoryImpl.kt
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

import com.amit_kundu_io.home.videoUpload.ChunkReader.ChunkReader
import com.plugins.storage.upload.model.StartUploadRequest
import com.plugins.storage.upload.model.UploadResult
import java.io.File

class UploadRepositoryImpl(
    private val api: UploadApi
) : UploadRepository {

    override suspend fun uploadVideo(
        file: File,
        onProgress: (Float) -> Unit
    ): UploadResult {

        val startResponse = api.startUpload(
            StartUploadRequest(
                fileName = file.name,
                fileSize = file.length(),
                contentType = "video/mp4"
            )
        )

        var uploaded = 0L

        ChunkReader.read(file).forEach { chunk ->

            api.uploadChunk(
                uploadId = startResponse.uploadId,
                chunk = chunk
            )

            uploaded += chunk.size

            onProgress(
                uploaded.toFloat() / file.length()
            )
        }

        return api.finishUpload(
            startResponse.uploadId
        )
    }
}