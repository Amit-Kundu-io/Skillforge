package com.plugins.storage.upload.model


import kotlinx.serialization.Serializable

@Serializable
data class UploadChunkResponse(
    val uploadedBytes: Long,
    val completed: Boolean
)