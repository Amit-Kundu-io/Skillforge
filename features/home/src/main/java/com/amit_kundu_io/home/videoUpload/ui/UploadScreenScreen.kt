/**
 * UploadScreenScreen.kt
 *
 * Author      : Amit Kundu
 * Created On  : 24/07/2026
 *
 * Description :
 * Root entry point for the upload feature. Delegates to UploadScreen.
 *
 * Notes :
 * The original file also carried a second, unused private composable
 * (UploadScreenScreen) plus several commented-out call sites — dead code
 * that duplicated UploadScreen's picker/progress logic and wasn't wired
 * to anything. Removed for a single source of truth; UploadScreen is the
 * real implementation.
 */

package com.amit_kundu_io.home.videoUpload.ui

import androidx.compose.runtime.Composable
import org.koin.androidx.compose.koinViewModel

@Composable
fun UploadScreenRootScreen(
    viewModel: UploadScreenViewModel = koinViewModel()
) {
    UploadScreen(viewModel)
}
