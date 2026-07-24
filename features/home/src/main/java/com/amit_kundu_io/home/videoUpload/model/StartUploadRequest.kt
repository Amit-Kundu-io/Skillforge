package com.plugins.storage.upload.model


import kotlinx.serialization.Serializable

@Serializable
data class StartUploadRequest(
    val fileName: String,
    val fileSize: Long,
    val contentType: String
)