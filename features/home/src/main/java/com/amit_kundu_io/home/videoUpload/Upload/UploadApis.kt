/**
 * UploadApis.kt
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

import com.plugins.storage.upload.model.StartUploadRequest
import com.plugins.storage.upload.model.StartUploadResponse
import com.plugins.storage.upload.model.UploadChunkResponse
import com.plugins.storage.upload.model.UploadResult

interface UploadApi {

    suspend fun startUpload(
        request: StartUploadRequest
    ): StartUploadResponse

    suspend fun uploadChunk(
        uploadId: String,
        chunk: ByteArray
    ): UploadChunkResponse

    suspend fun finishUpload(
        uploadId: String
    ): UploadResult
}