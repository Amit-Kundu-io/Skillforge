package com.amit_kundu_io.home.videoUpload.worker

data class AResponse(
    val contentLength: Int,
    val contentType: String,
    val fileId: String,
    val fileName: String
)