package com.plugins.storage.upload.model


import kotlinx.serialization.Serializable

@Serializable
data class StartUploadResponse(
    val uploadId: String,
    val chunkSize: Int
)