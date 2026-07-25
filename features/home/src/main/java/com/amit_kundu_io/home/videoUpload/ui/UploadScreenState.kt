/**
 * UploadScreenState.kt
 *
 * Author      : Amit Kundu
 * Created On  : 24/07/2026
 */

package com.amit_kundu_io.home.videoUpload.ui

import androidx.compose.runtime.Immutable

/**
 * Marked @Immutable (was imported but never applied in the original) so
 * Compose can skip stability checks on this type and short-circuit
 * unnecessary recompositions of UploadScreen.
 */
@Immutable
data class UploadScreenState(
    val videoId: String = "",
    val isLoading: Boolean = true,
    val isUploading: Boolean = false,
    val uploadProgress: Int = 0,
    val uploaded: Boolean = false,
    val error: String = ""
)
