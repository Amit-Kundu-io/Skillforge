/**
 * VideoUploadApiImpl.kt
 *
 * Author      : Amit Kundu
 *
 * Fixes vs. the previous ChunkedVideoApiImpl:
 *
 *  1. mapOf(...) mixed-type bug: the old finishUpload() did
 *     `mapOf("fileId" to fileId, "partSha1Array" to partSha1sInOrder)`.
 *     fileId is String, partSha1sInOrder is List<String> — Kotlin widens
 *     that to Map<String, Any>, and kotlinx serialization has no
 *     serializer for Any. That threw at runtime on the very first real
 *     finish call. Fixed here by using the typed FinishUploadRequest data
 *     class (same fix already applied on the server side).
 *
 *  2. No more full-file local copy. readPart() opens the picked
 *     content:// URI directly via ParcelFileDescriptor and seeks to the
 *     part's byte offset — it never copies the whole video into app
 *     storage first. For a 3-10GB file that copy used to require 2x the
 *     file's size in free space and delayed the upload start by however
 *     long the copy took. Only one part (partSizeBytes) is ever held in
 *     memory.
 *
 *  3. Part bytes go DIRECTLY to B2's uploadUrl, not through our server —
 *     see VideoUploadApi's file header for why.
 *
 *  4. Every server call attaches the caller's bearer token via
 *     AuthTokenProvider — the previous client called an unauthenticated
 *     server.
 */

package com.amit_kundu_io.home.videoUpload.api

import android.content.Context
import android.net.Uri
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType
import java.io.FileInputStream
import java.security.MessageDigest

class VideoUploadApiImpl(
    private val context: Context,
    private val client: HttpClient,
    private val authTokenProvider: AuthTokenProvider,
) : VideoUploadApi {

    companion object {
        /**
         * 8MB per part by default. Keep this deliberate: a single
         * ByteArray allocation near 250MB will exceed the per-app heap
         * limit on most Android devices and throw OutOfMemoryError
         * (which is NOT a subclass of Exception — callers must catch it
         * separately, see UploadWorker). 8MB also comfortably clears B2's
         * 5MB minimum part size.
         *
         * For very large files (multi-GB), a bigger part size (e.g.
         * 16-32MB) roughly halves/quarters the number of
         * getUploadPartUrl round-trips at only a modest memory cost —
         * tune per your min supported device's heap headroom.
         */
        const val DEFAULT_PART_SIZE_BYTES: Long = 8L * 1024 * 1024
         val serverBaseUrl: String = "https://study-backend-oe3f.onrender.com"

    }

    private suspend fun authorizedHeader(): Pair<String, String> = HttpHeaders.Authorization to "Bearer ${authTokenProvider.currentToken()}"

    override suspend fun startUpload(fileName: String, contentType: String): String {
        val (headerName, headerValue) = authorizedHeader()
        val response = client.post("$serverBaseUrl/videos/upload/start") {
            header(headerName, headerValue)
            contentType(ContentType.Application.Json)
            setBody(StartUploadRequest(fileName, contentType))
        }
        return response.body<StartUploadResponse>().fileId
    }

    override suspend fun getUploadPartUrl(fileId: String): UploadPartUrlResponse {
        val (headerName, headerValue) = authorizedHeader()
        val response = client.post("$serverBaseUrl/videos/upload/part-url") {
            header(headerName, headerValue)
            contentType(ContentType.Application.Json)
            setBody(UploadPartUrlRequest(fileId))
        }
        return response.body()
    }

    override suspend fun uploadPartToB2(
        uploadUrl: String,
        authorizationToken: String,
        partNumber: Int,
        sha1: String,
        bytes: ByteArray
    ) {
        // Straight to B2 — NOT $serverBaseUrl. authorizationToken here is
        // the per-part token B2 issued, sent as-is (no "Bearer " prefix —
        // that's a B2 API convention, different from our own server's
        // bearer scheme above).
        client.post(uploadUrl) {
            header(HttpHeaders.Authorization, authorizationToken)
            header("X-Bz-Part-Number", partNumber.toString())
            header("X-Bz-Content-Sha1", sha1)
            header(HttpHeaders.ContentLength, bytes.size.toString())
            contentType(ContentType.Application.OctetStream)
            setBody(bytes)
        }
    }

    override suspend fun finishUpload(fileId: String, partSha1sInOrder: List<String>) {
        val (headerName, headerValue) = authorizedHeader()
        client.post("$serverBaseUrl/videos/upload/finish") {
            header(headerName, headerValue)
            contentType(ContentType.Application.Json)
            setBody(FinishUploadRequest(fileId, partSha1sInOrder))
        }
    }

    override suspend fun listCompletedPartsWithSha1(fileId: String): Map<Int, String> {
        val (headerName, headerValue) = authorizedHeader()
        return client.post("$serverBaseUrl/videos/upload/parts") {
            header(headerName, headerValue)
            contentType(ContentType.Application.Json)
            setBody(PartsDetailRequest(fileId))
        }.body()
    }

    override fun readPart(uri: Uri, partIndex: Int, partSizeBytes: Long, totalSizeBytes: Long): ByteArray {
        val offset = (partIndex - 1) * partSizeBytes
        val length = minOf(partSizeBytes, totalSizeBytes - offset).toInt()

        // "r" mode gives a real, seekable file descriptor for local and
        // most document-provider URIs (MediaStore, Downloads, SAF file
        // pickers) without ever materializing a second copy of the file.
        context.contentResolver.openFileDescriptor(uri, "r")?.use { pfd ->
            FileInputStream(pfd.fileDescriptor).use { input ->
                val channel = input.channel
                channel.position(offset)
                val buffer = ByteArray(length)
                var totalRead = 0
                while (totalRead < length) {
                    val read = input.read(buffer, totalRead, length - totalRead)
                    if (read == -1) break
                    totalRead += read
                }
                check(totalRead == length) {
                    "Expected to read $length bytes for part $partIndex, got $totalRead — source file may have changed"
                }
                return buffer
            }
        } ?: throw IllegalStateException("Unable to open a seekable file descriptor for $uri")
    }

    override fun sha1Of(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-1").digest(bytes).joinToString("") { "%02x".format(it) }
}
