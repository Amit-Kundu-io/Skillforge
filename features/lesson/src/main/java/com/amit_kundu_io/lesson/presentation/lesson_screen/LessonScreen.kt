/**
 * LessonScreen.kt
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

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.Player
import com.amit_kundu_io.corenetwork.models.courses.Course
import com.amit_kundu_io.coretheme.components.LessonListItem
import com.amit_kundu_io.coretheme.components.LessonState
import com.amit_kundu_io.lesson.presentation.components.ExoPlayerView
import com.amit_kundu_io.lesson.presentation.components.LessonHeaderInfo
import com.amit_kundu_io.lesson.presentation.components.LessonTabsRow
import com.amit_kundu_io.lesson.presentation.components.VideoPlayerSurface
import com.amit_kundu_io.utiles.orDefault
import com.amit_kundu_io.utiles.toPlayerTime
import org.koin.androidx.compose.koinViewModel

@Composable
fun LessonRootScreen(
    viewModel: LessonViewModel = koinViewModel(),
    course: Course?
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(course?.id) {
        if (state.selectedLesson == null) {
            course?.let(viewModel::loadCourse)
        }
    }

    LessonScreen(
        state = state,
        onAction = viewModel::onAction,
        course = course,
        player = viewModel.player
    )
}

@Composable
private fun LessonScreen(
    state: LessonScreenState,
    onAction: (LessonAction) -> Unit,
    course: Course? = null,
    player: Player,
) {

    val lesson by remember { mutableStateOf(0) }
    val lessonTitle by remember { mutableStateOf("") }
    val lessonDescription by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize()) {

        if (state.playerState.showVideo) {

            ExoPlayerView(
                player = player,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
                    .clip(RoundedCornerShape(24.dp))
            )

        } else {

            VideoPlayerSurface(
                eyebrow = "// ${course?.tags?.firstOrNull().orDefault("-")}",
                title = course?.title.orDefault(),
                currentTime = state.playerState.currentPosition.toPlayerTime(),
                totalTime = state.playerState.duration.toPlayerTime(),
                progress = state.playerState.progress,
                isPlaying = false,
                onPlayPauseClick = {
                    onAction(LessonAction.Play)
                }
            )
        }


        LazyColumn() {
            item {
                LessonHeaderInfo(
                    eyebrow = "LESSON ${state.selectedLesson?.id} · ${course?.title ?: ""}",
                    title = state.selectedLesson?.title.orDefault(),
                    subtitle = state.selectedLesson?.content.orDefault(),
                    modifier = Modifier.padding(16.dp)
                )
            }

            stickyHeader {
                LessonTabsRow(
                    tabs = listOf("Lessons", "Notes", "Resources"),
                    selectedIndex = 0,
                    onTabSelected = {},
                    modifier = Modifier.padding(16.dp)
                )
            }

            items(course?.lessons ?: emptyList()) { lesson ->


                Spacer(modifier = Modifier.height(5.dp))
                LessonListItem(
                    title = lesson.title,
                    duration = "${lesson.durationMinutes} min",
                    state = if (lesson.isFree) LessonState.AVAILABLE else LessonState.LOCKED,
                    isFree = lesson.isFree,
                    modifier = Modifier.padding(horizontal = 16.dp),
                    onClick = {
                        onAction(
                            LessonAction.SelectLesson(lesson)
                        )
                    }
                )
            }
        }
    }

}
