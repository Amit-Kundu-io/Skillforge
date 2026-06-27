package com.amit_kundu_io.corenetwork.models.courses

import kotlinx.serialization.Serializable

@Serializable
data class Category(
    val courseCount: Int,
    val courses: List<Course>,
    val description: String,
    val iconColor: String,
    val id: String,
    val name: String
)