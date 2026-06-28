package com.amit_kundu_io.corenetwork.models.courses

import kotlinx.serialization.Serializable

@Serializable
data class Lesson(
    val content: String,
    val durationMinutes: Int,
    val id: String,
    val isFree: Boolean,
    val title: String,
  //  val videoUrl: String
)