/**
 * VideoApiImpl.kt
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

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.content.OutgoingContent
import io.ktor.utils.io.ByteWriteChannel
import io.ktor.utils.io.writeFully
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import java.io.InputStream
import java.util.UUID

import android.util.Log

import io.ktor.client.statement.bodyAsText

import io.ktor.http.isSuccess

import kotlinx.serialization.json.Json


/** Thrown when the upload's bytes were sent successfully but the server's
 *  response couldn't be parsed as ApiResponse<UploadVideoResponse>. This is
 *  NOT a network error — the file is already on the server — so it must
 *  never be treated the same as a connection failure at the retry layer,
 *  or you end up silently re-uploading a multi-GB file because of a JSON
 *  schema mismatch. */
class UploadResponseParseException(
    message: String,
    val rawBody: String
) : Exception(message)

class VideoApiImpl(
    private val client: HttpClient,
    private val context: Context
) : VideoApi {

    private companion object {
        const val TAG = "VideoUpload"
        const val UPLOAD_URL = "https://study-backend-oe3f.onrender.com"
        private const val CLIENT_BUFFER_SIZE = 256 * 1024
    }

    override suspend fun uploadVideo(
        uri: Uri,
        onProgress: suspend (Int) -> Unit
    ): ApiResponse<UploadVideoResponse> = withContext(Dispatchers.IO) {

        val fileName = getFileName(uri)
        val mimeType = context.contentResolver.getType(uri) ?: "application/octet-stream"
        val totalBytes = getFileSize(uri)
        require(totalBytes > 0) { "Unable to resolve file size for $uri" }

        val uploadId = UUID.randomUUID().toString()

        val response = client.post("$UPLOAD_URL/videos/upload_stream") {
            header("X-File-Name", fileName)
            header("X-Content-Type", mimeType)
            header("X-Upload-Id", uploadId)
            header(HttpHeaders.ContentLength, totalBytes)

            setBody(object : OutgoingContent.WriteChannelContent() {
                override val contentLength: Long = totalBytes
                override val contentType: ContentType = ContentType.parse(mimeType)

                override suspend fun writeTo(channel: ByteWriteChannel) {
                    val input: InputStream = context.contentResolver.openInputStream(uri)
                        ?: throw IllegalStateException("Unable to open InputStream for $uri")

                    input.use { stream ->
                        val buffer = ByteArray(CLIENT_BUFFER_SIZE)
                        var sentSoFar = 0L
                        var lastProgress = -1

                        while (true) {
                            val n = stream.read(buffer)
                            if (n == -1) break

                            channel.writeFully(buffer, 0, n)
                            sentSoFar += n

                            val progress = ((sentSoFar * 100L) / totalBytes)
                                .toInt()
                                .coerceIn(0, 100)

                            if (progress != lastProgress) {
                                lastProgress = progress
                                onProgress(progress)
                            }
                        }
                    }
                }
            })
        }

        // All bytes are already sent by this point — from here on, ANY
        // failure is a "server responded weirdly" problem, never a "resend
        // the file" problem. We read the raw text first (instead of
        // letting ContentNegotiation parse-and-throw blind) so a schema
        // mismatch is visible in Logcat with the actual payload.
        val rawBody = response.bodyAsText()
        Log.d(TAG, "upload_stream response [${response.status}]: $rawBody")

        if (!response.status.isSuccess()) {
            throw UploadResponseParseException(
                "Server returned ${response.status} after upload finished",
                rawBody
            )
        }

        runCatching {
            Json { ignoreUnknownKeys = true }
                .decodeFromString(ApiResponse.serializer(UploadVideoResponse.serializer()), rawBody)
        }.getOrElse { parseError ->
            Log.e(TAG, "Failed to parse upload response. Raw body was:\n$rawBody", parseError)
            throw UploadResponseParseException(
                "Upload succeeded but response parsing failed: ${parseError.message}",
                rawBody
            )
        }
    }

    /**
     * Optional: poll server-side progress on a separate connection while
     * the upload above is still streaming.
     */
    suspend fun pollServerProgress(
        uploadId: String,
        scope: CoroutineScope,
        onUpdate: (bytesUploaded: Long, totalBytes: Long) -> Unit
    ) {
        while (scope.isActive) {
            runCatching {
                val response: Map<String, Long> = withContext(Dispatchers.IO) {
                    client.get("$UPLOAD_URL/videos/upload_status/$uploadId") {}.body()
                }
                onUpdate(response.getValue("bytesUploaded"), response.getValue("totalBytes"))
            }
            delay(1000)
        }
    }

    private fun getFileName(uri: Uri): String {
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (index != -1 && cursor.moveToFirst()) {
                return cursor.getString(index) ?: "video.mp4"
            }
        }
        return "video.mp4"
    }

    /**
     * Resolves file size WITHOUT copying the file.
     */
    private fun getFileSize(uri: Uri): Long {
        context.contentResolver.query(
            uri,
            arrayOf(OpenableColumns.SIZE),
            null,
            null,
            null
        )?.use { cursor ->
            val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
            if (cursor.moveToFirst() && sizeIndex != -1 && !cursor.isNull(sizeIndex)) {
                val size = cursor.getLong(sizeIndex)
                if (size > 0) return size
            }
        }

        context.contentResolver.openFileDescriptor(uri, "r")?.use { pfd ->
            return pfd.statSize
        }

        return -1L
    }
}