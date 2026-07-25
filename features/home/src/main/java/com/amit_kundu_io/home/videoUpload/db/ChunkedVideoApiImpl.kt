/**
 * ChunkedVideoApiImpl.kt
 *
 * Author      : Amit Kundu
 * Created On  : 25/07/2026
 *
 * Description :
 * Thin HTTP client for the chunked/resumable video upload backend.
 * Reads the source file one part at a time and streams each part to the
 * server, so memory usage stays bounded by PART_SIZE_BYTES regardless of
 * total file size.
 *
 * Notes :
 * PART_SIZE_BYTES intentionally kept small (8MB). A single ByteArray
 * allocation anywhere near 250MB will exceed the per-app heap limit on
 * most Android devices (typically 192-512MB via
 * ActivityManager.getMemoryClass()) and throw OutOfMemoryError, which is
 * NOT a subclass of Exception and will not be caught by ordinary
 * try/catch(Exception) blocks in the calling Worker. Keep this value
 * small. 8MB also matches typical/minimum part sizes for large-file
 * upload APIs (e.g. Backblaze B2's 5MB minimum part size), so it stays
 * compatible with that style of backend.
 */

package com.amit_kundu_io.home.videoUpload.db

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.post
import io.ktor.client.request.header
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.serialization.Serializable
import java.io.RandomAccessFile
import java.security.MessageDigest

class ChunkedVideoApiImpl(private val client: HttpClient) {

    companion object {
        const val UPLOAD_URL = "https://study-backend-oe3f.onrender.com"

        /**
         * 8MB per part. Keep this small and deliberate — see file header
         * comment. Do not raise this without confirming the target
         * device's heap headroom and the backend/host's max request body
         * size and timeout.
         */
        const val PART_SIZE_BYTES = 8 * 1024 * 1024
    }

    suspend fun startUpload(fileName: String, contentType: String): String {
        val response = client.post("$UPLOAD_URL/videos/upload/start") {
            contentType(ContentType.Application.Json)
            setBody(mapOf("fileName" to fileName, "contentType" to contentType))
        }
        return response.body<Map<String, String>>().getValue("fileId")
    }

    /**
     * Reads exactly one part's bytes from the local file by byte offset.
     * Never loads the whole file into memory — only one part
     * (PART_SIZE_BYTES, currently 8MB) at a time.
     */
    fun readPart(filePath: String, partIndex: Int, partSize: Long, totalSize: Long): ByteArray {
        val offset = (partIndex - 1) * partSize
        val length = minOf(partSize, totalSize - offset).toInt()
        RandomAccessFile(filePath, "r").use { raf ->
            raf.seek(offset)
            val buffer = ByteArray(length)
            raf.readFully(buffer)
            return buffer
        }
    }

    fun sha1Of(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-1").digest(bytes).joinToString("") { "%02x".format(it) }

    suspend fun uploadPart(fileId: String, partIndex: Int, bytes: ByteArray, sha1: String) {
        client.post("$UPLOAD_URL/videos/upload/part") {
            header("X-File-Id", fileId)
            header("X-Part-Number", partIndex.toString())
            header("X-Content-Sha1", sha1)
            contentType(ContentType.Application.OctetStream)
            setBody(bytes)
        }
    }

    suspend fun finishUpload(fileId: String, partSha1sInOrder: List<String>) {
        client.post("$UPLOAD_URL/videos/upload/finish") {
            contentType(ContentType.Application.Json)
            setBody(mapOf("fileId" to fileId, "partSha1Array" to partSha1sInOrder))
        }
    }

    /**
     * Returns partNumber -> contentSha1 for everything the backend already
     * has. This is the resume source of truth — no local database needed.
     */
     suspend fun listCompletedPartsWithSha1(
        fileId: String
    ): Map<Int, String> {

        return client.post("$UPLOAD_URL/videos/upload/parts_detail") {
            contentType(ContentType.Application.Json)
            setBody(PartsDetailRequest(fileId))
        }.body()
    }
}

@Serializable
data class PartsDetailRequest(val fileId: String)
