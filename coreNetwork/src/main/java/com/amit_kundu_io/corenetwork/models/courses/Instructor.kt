package com.amit_kundu_io.corenetwork.models.courses

import kotlinx.serialization.Serializable

@Serializable
data class Instructor(
    val avatarUrl: String,
    val bio: String,
    val id: String,
    val name: String,
    val title: String
)