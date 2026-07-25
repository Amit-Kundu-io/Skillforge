/**
 * UploadSessionStore.kt
 *
 * Author      : Amit Kundu
 *
 * File-backed session store — one JSON file per upload under
 * filesDir/upload_sessions/. No database. B2's list-parts endpoint is
 * still the real source of truth for "which parts are done"; this file
 * only needs to remember the source Uri, size, part count, and the
 * backend's fileId across a process restart.
 *
 * Changed from the previous version: there is no more `localFilePath`.
 * We no longer copy the picked video into app storage before uploading —
 * readPart() streams straight from the content:// Uri (see the api/
 * package) — so the session only needs to remember that Uri plus the
 * size we measured once up front (needed for part-count math and for
 * readPart's "how many bytes are left in the final part" calculation).
 */

package com.amit_kundu_io.home.videoUpload.db

import android.content.Context
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File

@Serializable
data class UploadSession(
    val sessionId: String,
    val sourceUriString: String,
    val fileName: String,
    val contentType: String,
    val totalSizeBytes: Long,
    val totalParts: Int,
    val b2FileId: String? = null
)

class UploadSessionStore(context: Context) {

    // Hold the application context only — this store can outlive any
    // single Activity/ViewModel (it's read from a background Worker).
    private val appContext = context.applicationContext

    private val json = Json { ignoreUnknownKeys = true }

    private fun sessionDir(): File =
        File(appContext.filesDir, "upload_sessions").apply { mkdirs() }

    private fun sessionFile(sessionId: String): File =
        File(sessionDir(), "$sessionId.json")

    fun save(session: UploadSession) {
        try {
            sessionFile(session.sessionId).writeText(json.encodeToString(session))
        } catch (_: Exception) {
            // Non-fatal — worst case a resume starts a fresh upload session.
        }
    }

    fun load(sessionId: String): UploadSession? {
        return try {
            val file = sessionFile(sessionId)
            if (!file.exists()) return null
            json.decodeFromString<UploadSession>(file.readText())
        } catch (_: Exception) {
            null
        }
    }

    fun updateB2FileId(sessionId: String, fileId: String) {
        load(sessionId)?.let { save(it.copy(b2FileId = fileId)) }
    }

    fun delete(sessionId: String) {
        try {
            sessionFile(sessionId).delete()
        } catch (_: Exception) {
            // Harmless leftover file, ignore.
        }
    }
}
