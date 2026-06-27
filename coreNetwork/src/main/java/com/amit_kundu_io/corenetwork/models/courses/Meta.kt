package com.amit_kundu_io.corenetwork.models.courses

import kotlinx.serialization.Serializable

@Serializable
data class Meta(
    val app: String,
    val generatedAt: String,
    val version: String
)