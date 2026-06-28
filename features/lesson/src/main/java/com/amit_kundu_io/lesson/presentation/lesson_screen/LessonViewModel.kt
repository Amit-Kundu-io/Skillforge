/**
 * LessonViewModel.kt
 *
 * Author      : Amit Kundu
 * Created On  : 28/06/2026
 *
 * Description :
 * Part of the project codebase. This file contributes to the overall
 * functionality and follows standard coding practices and architecture.
 *
 * Notes :
 * Ensure changes are consistent with project guidelines and maintain
 * code readability and quality.
 */

package com.amit_kundu_io.lesson.presentation.lesson_screen

import androidx.annotation.OptIn
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.RawResourceDataSource
import com.amit_kundu_io.corenetwork.models.courses.Course
import com.amit_kundu_io.lesson.R
import com.amit_kundu_io.lesson.presentation.player.PlayerController
import com.amit_kundu_io.lesson.presentation.player.PlayerEvent
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LessonViewModel(
    private val playerController: PlayerController
) : ViewModel() {

    private var hasLoadedInitialData = false

    private val _state = MutableStateFlow(LessonScreenState())
    val state = _state
        .onStart {
            if (!hasLoadedInitialData) {
                /** Load initial data here **/
                hasLoadedInitialData = true
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = LessonScreenState()
        )

    val player = playerController.player

    init {

        observePlayer()

    }

    private fun observePlayer() {

        viewModelScope.launch {

            playerController.state.collect { playerState ->

                _state.update {
                    it.copy(
                        playerState = playerState
                    )
                }
            }
        }
    }

    @OptIn(UnstableApi::class)
    fun loadCourse(course: Course) {

        val firstLesson = course.lessons.firstOrNull() ?: return

        _state.update {
            it.copy(
                selectedLesson = firstLesson
            )
        }

        val uri = RawResourceDataSource
            .buildRawResourceUri(R.raw.v1)
            .toString()

        playerController.onEvent(
            PlayerEvent.LoadVideo(uri)
        )
    }

    @OptIn(UnstableApi::class)
    fun onAction(
        action: LessonAction
    ) {

        when (action) {
            is LessonAction.SelectLesson -> {
                _state.update {
                    it.copy(
                        selectedLesson = action.lesson
                    )
                }
                val uri = RawResourceDataSource
                    .buildRawResourceUri(R.raw.v1)
                    .toString()
                playerController.onEvent(
                    PlayerEvent.LoadVideo(uri)
                )
            }

            LessonAction.Play -> {
                playerController.onEvent(
                    PlayerEvent.Play
                )
            }

            LessonAction.Pause -> {
                playerController.onEvent(
                    PlayerEvent.Pause
                )
            }

            is LessonAction.ChangeTab -> {
                _state.update {
                    it.copy(
                        selectedTab = action.index
                    )
                }
            }

            LessonAction.Back -> {}

        }
    }

    override fun onCleared() {
        playerController.release()
        super.onCleared()
    }

}