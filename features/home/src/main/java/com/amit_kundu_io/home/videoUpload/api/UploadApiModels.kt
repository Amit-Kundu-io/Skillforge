/**
 * UploadApiModels.kt
 *
 * Author      : Amit Kundu
 *
 * Typed request/response DTOs for the control-plane calls to our own
 * server (never sent to B2 directly from here). Always typed data
 * classes, never mapOf(...) — see VideoUploadApiImpl's file header for
 * why that matters.
 */

package com.amit_kundu_io.home.videoUpload.api

import kotlinx.serialization.Serializable

@Serializable data class StartUploadRequest(val fileName: String, val contentType: String)
@Serializable data class StartUploadResponse(val fileId: String)

@Serializable data class UploadPartUrlRequest(val fileId: String)
@Serializable data class UploadPartUrlResponse(val uploadUrl: String, val authorizationToken: String)

@Serializable data class FinishUploadRequest(val fileId: String, val partSha1Array: List<String>)

@Serializable data class PartsDetailRequest(val fileId: String)
