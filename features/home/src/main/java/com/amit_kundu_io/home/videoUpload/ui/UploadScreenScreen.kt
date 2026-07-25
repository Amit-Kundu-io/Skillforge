/**
 * UploadScreenScreen.kt
 *
 * Author      : Amit Kundu
 * Created On  : 24/07/2026
 *
 * Description :
 * Part of the project codebase. This file contributes to the overall
 * functionality and follows standard coding practices and architecture.
 *
 * Notes :
 * Ensure changes are consistent with project guidelines and maintain
 * code readability and quality.
 */

package com.amit_kundu_io.home.videoUpload.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.androidx.compose.koinViewModel

@Composable
fun UploadScreenRootScreen(
    viewModel: UploadScreenViewModel = koinViewModel()
) {
   // val state by viewModel.state.collectAsStateWithLifecycle()

    UploadScreen(viewModel)

 //   VideoScreen(viewModel)

//    UploadScreenScreen(
//        state = state,
//        onAction = viewModel::onAction,
//        onUpload = {
//            viewModel.uploadVideo(it)
//        }
//    )
}

@Composable
private fun UploadScreenScreen(
    state: UploadScreenState,
    onAction: (UploadScreenAction) -> Unit,
    onUpload: (Uri) -> Unit
) {

    val launcher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.GetContent()
        ) { uri ->

            uri?.let {
                onUpload.invoke(it)
            }
        }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Button(

            onClick = {

                launcher.launch("video/*")

            }

        ) {

            Text("Upload Video")
        }

        if (state.error.isNotEmpty()) {
            Text(state.error)
        }


        Text("Uploading... ${state.uploadProgress}%")


        if (state.isUploading) {
            Text("Uploading... ${state.uploadProgress}%")
        } else if (state.uploaded) {
            Text("Uploaded")
        }
    }


}

