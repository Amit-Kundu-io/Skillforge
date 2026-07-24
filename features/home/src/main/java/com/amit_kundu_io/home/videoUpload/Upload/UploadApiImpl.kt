/**
 * UploadApiImpl.kt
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
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType

class UploadApiImpl(
    private val client: HttpClient
) : UploadApi {

    override suspend fun startUpload(
        request: StartUploadRequest
    ): StartUploadResponse {

        return client.post("/videos/start") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
    }

    override suspend fun uploadChunk(
        uploadId: String,
        chunk: ByteArray
    ): UploadChunkResponse {

        return client.put("/videos/$uploadId/chunk") {
            setBody(chunk)
            contentType(ContentType.Application.OctetStream)
        }.body()
    }

    override suspend fun finishUpload(
        uploadId: String
    ): UploadResult {

        return client.post("/videos/$uploadId/finish")
            .body()
    }
}