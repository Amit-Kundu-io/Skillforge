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
import android.util.Log
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.onUpload
import io.ktor.client.request.forms.InputProvider
import io.ktor.client.request.forms.formData
import io.ktor.client.request.forms.submitFormWithBinaryData
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.utils.io.streams.asInput

class VideoApiImpl(
    private val client: HttpClient,
    private val context: Context
) : VideoApi {

    private companion object {
        const val TAG = "VideoUpload"
        const val UPLOAD_URL = "https://study-backend-oe3f.onrender.com/videos/upload"
    }

    override suspend fun uploadVideo(
        uri: Uri,
        onProgress: suspend (Int) -> Unit
    ): ApiResponse<UploadVideoResponse> {

        val startTime = System.currentTimeMillis()

        val fileName = getFileName(uri)
        val fileSize = getFileSize(uri)
        val mimeType = context.contentResolver.getType(uri)
            ?: "application/octet-stream"

        Log.d(TAG, "========== Upload Started ==========")
        Log.d(TAG, "File Name : $fileName")
        Log.d(TAG, "Mime Type : $mimeType")
        Log.d(TAG, "File Size : $fileSize bytes")

        return context.contentResolver.openInputStream(uri)?.use { inputStream ->

            var lastProgress = -1

            try {

                val response = client.submitFormWithBinaryData(
                    url = UPLOAD_URL,
                    formData = formData {

                        append(
                            key = "file",
                            value = InputProvider {
                                inputStream.asInput()
                            },
                            headers = Headers.build {
                                append(
                                    HttpHeaders.ContentDisposition,
                                    "filename=\"$fileName\""
                                )
                                append(
                                    HttpHeaders.ContentType,
                                    mimeType
                                )
                            }
                        )
                    }
                ) {

                    onUpload { bytesSentTotal, _ ->

                        if (fileSize <= 0L) return@onUpload

                        val progress = (
                                (bytesSentTotal * 100L) / fileSize
                                )
                            .coerceIn(0L, 100L)
                            .toInt()

                        if (progress != lastProgress) {

                            lastProgress = progress

                            Log.d(
                                TAG,
                                "Progress : $progress% ($bytesSentTotal/$fileSize)"
                            )

                            onProgress(progress)
                        }
                    }
                }

                Log.d(TAG, "Response Code : ${response.status}")

                val body =
                    response.body<ApiResponse<UploadVideoResponse>>()

                Log.d(TAG, "Upload Success")
                Log.d(
                    TAG,
                    "Time : ${System.currentTimeMillis() - startTime} ms"
                )

                body

            } catch (e: Exception) {

                Log.e(TAG, "Upload Failed", e)
                Log.e(TAG, "Exception : ${e::class.java.simpleName}")
                Log.e(TAG, "Message : ${e.message}")

                throw e
            }

        } ?: throw IllegalStateException("Unable to open InputStream")
    }



    private fun getFileName(uri: Uri): String {

        val cursor = context.contentResolver.query(
            uri,
            null,
            null,
            null,
            null
        )

        cursor?.use {

            val index =
                it.getColumnIndex(OpenableColumns.DISPLAY_NAME)

            if (it.moveToFirst()) {
                return it.getString(index)
            }
        }

        return "video.mp4"
    }

    private fun getFileSize(uri: Uri): Long {
        context.contentResolver.query(
            uri,
            arrayOf(OpenableColumns.SIZE),
            null,
            null,
            null
        )?.use { cursor ->

            val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)

            if (cursor.moveToFirst() && sizeIndex != -1) {
                return cursor.getLong(sizeIndex)
            }
        }

        return -1L
    }
}