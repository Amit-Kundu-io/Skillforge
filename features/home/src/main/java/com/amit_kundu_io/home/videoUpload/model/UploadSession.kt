package com.plugins.storage.upload.model


import java.io.File

data class UploadSession(
    val uploadId: String,
    val fileName: String,
    val contentType: String,
    val fileSize: Long,
    val tempFile: File,
    val createdAt: Long = System.currentTimeMillis(),
    var uploadedBytes: Long = 0L,
    var status: UploadStatus = UploadStatus.CREATED
)