package com.amit_kundu_io.corenetwork.models.courses

import kotlinx.serialization.Serializable

@Serializable
data class CourseResponse(
    val categories: List<Category>,
    val meta: Meta
)