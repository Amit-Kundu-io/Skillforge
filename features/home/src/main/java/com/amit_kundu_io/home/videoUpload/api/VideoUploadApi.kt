/**
 * VideoUploadApi.kt
 *
 * Author      : Amit Kundu
 *
 * Contract for the "semi-direct" upload flow:
 *   - Control-plane calls (start / part-url / finish / parts) go to OUR
 *     server, authenticated with a bearer token.
 *   - The actual part BYTES are PUT directly to Backblaze B2, using the
 *     short-lived uploadUrl/authorizationToken the server hands back —
 *     they never pass through our server. That's what keeps a 10GB
 *     upload from doubling bandwidth cost and tying up a server
 *     connection for the whole transfer.
 *
 * readPart() streams directly from the content:// URI the user picked —
 * it never copies the whole file into app storage first. At 3-10GB that
 * copy would (a) require 2x the file's size in free space and (b) delay
 * the upload start by however long the copy itself takes. Only one
 * part's worth of bytes (partSizeBytes) is ever held in memory at a time.
 */

package com.amit_kundu_io.home.videoUpload.api

import android.net.Uri

interface VideoUploadApi {

    /** Starts a new upload session on the backend. Returns the backend's fileId. */
    suspend fun startUpload(fileName: String, contentType: String): String

    /** Asks the backend for a short-lived, scoped URL+token to upload ONE part directly to B2. */
    suspend fun getUploadPartUrl(fileId: String): UploadPartUrlResponse

    /**
     * PUTs one part's bytes DIRECTLY to B2 (uploadUrl came from
     * getUploadPartUrl) — does not go through our server.
     */
    suspend fun uploadPartToB2(
        uploadUrl: String,
        authorizationToken: String,
        partNumber: Int,
        sha1: String,
        bytes: ByteArray
    )

    /** Tells the backend to finalize the large file once every part is confirmed uploaded. */
    suspend fun finishUpload(fileId: String, partSha1sInOrder: List<String>)

    /** partNumber -> sha1 for every part B2 already has for this fileId. Resume source of truth. */
    suspend fun listCompletedPartsWithSha1(fileId: String): Map<Int, String>

    /**
     * Reads exactly one part's bytes from the source content:// URI by
     * byte offset, without copying the whole file first. Requires the
     * caller to already hold a persistable read permission on [uri]
     * (see UploadScreen's takePersistableUriPermission call).
     */
    fun readPart(uri: Uri, partIndex: Int, partSizeBytes: Long, totalSizeBytes: Long): ByteArray

    fun sha1Of(bytes: ByteArray): String
}
