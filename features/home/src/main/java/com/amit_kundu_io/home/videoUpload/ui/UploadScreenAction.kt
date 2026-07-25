/**
 * UploadScreenAction.kt
 *
 * Author      : Amit Kundu
 * Created On  : 24/07/2026
 */

package com.amit_kundu_io.home.videoUpload.ui

import android.net.Uri

sealed interface UploadScreenAction {
    data class SelectVideo(val uri: Uri) : UploadScreenAction
    data object RetryUpload : UploadScreenAction
    data object DismissError : UploadScreenAction
}
