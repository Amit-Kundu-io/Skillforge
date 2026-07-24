package com.plugins.storage.upload.model

import kotlinx.serialization.Serializable


@Serializable
data class UploadResult(
    val success: Boolean,
    val fileId: String? = null,
    val message: String? = null
)