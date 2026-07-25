/**
 * UploadScreen.kt
 *
 * Author      : Amit Kundu
 * Created On  : 25/07/2026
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

/**
 * UploadScreen.kt
 *
 * The missing UI layer — video picker + progress/error display, wired to
 * UploadScreenViewModel via UploadScreenState / UploadScreenAction.
 */

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.koin.androidx.compose.koinViewModel


@Composable
fun UploadScreen(
    viewModel: UploadScreenViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    val pickVideoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { viewModel.onAction(UploadScreenAction.SelectVideo(it)) }
    }

    // Surface errors as a snackbar and clear them once shown, so the same
    // error doesn't reappear on recomposition/rotation.
    LaunchedEffect(state.error) {
        if (state.error.isNotBlank()) {
            snackbarHostState.showSnackbar(state.error)
            viewModel.onAction(UploadScreenAction.DismissError)
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            when {
                state.isLoading -> {
                    CircularProgressIndicator()
                }

                state.isUploading -> {
                    Text(
                        text = "Uploading… ${state.uploadProgress}%",
                        style = MaterialTheme.typography.titleMedium
                    )
                    LinearProgressIndicator(
                        progress = { state.uploadProgress / 100f },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp)
                    )
                }

                state.uploaded -> {
                    Text(
                        text = "Upload complete",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Button(
                        onClick = { pickVideoLauncher.launch("video/*") },
                        modifier = Modifier.padding(top = 16.dp)
                    ) {
                        Text("Upload another video")
                    }
                }

                // Falls through here on error too (isUploading is set back
                // to false on failure), so the select button is always
                // reachable — never stuck with no way forward.
                else -> {
                    Text(
                        text = "No video uploaded yet",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Button(
                        onClick = { pickVideoLauncher.launch("video/*") },
                        modifier = Modifier.padding(top = 16.dp)
                    ) {
                        Text("Select video to upload")
                    }
                }
            }
        }
    }
}