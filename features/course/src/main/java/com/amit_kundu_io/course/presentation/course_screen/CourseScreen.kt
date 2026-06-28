/**
 * CourseScreen.kt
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

package com.amit_kundu_io.course.presentation.course_screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.amit_kundu_io.corenetwork.models.courses.Course
import com.amit_kundu_io.coretheme.components.CourseLevel.Companion.fromLabel
import com.amit_kundu_io.coretheme.theme.Background
import com.amit_kundu_io.coretheme.theme.SkillforgeTheme
import com.amit_kundu_io.coretheme.theme.TealPrimary
import com.amit_kundu_io.course.presentation.components.CourseContentHeader
import com.amit_kundu_io.course.presentation.components.CourseHeroHeader
import com.amit_kundu_io.course.presentation.components.CourseStatsRow
import com.amit_kundu_io.course.presentation.components.EnrollBottomBar
import com.amit_kundu_io.course.presentation.components.InstructorRow
import com.amit_kundu_io.coretheme.components.LessonListItem
import com.amit_kundu_io.coretheme.components.LessonState
import com.amit_kundu_io.utiles.initials
import com.amit_kundu_io.utiles.orDefault
import org.koin.androidx.compose.koinViewModel

@Composable
fun CourseRootScreen(
    viewModel: CourseViewModel = koinViewModel(),
    course: Course?,
    coursePlay: (Course) -> Unit,
    onBackClick: () -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    CourseScreen(
        state = state,
        onAction = viewModel::onAction,
        course = course,
        coursePlay = coursePlay,
        onBackClick = onBackClick
    )
}

@Composable
private fun CourseScreen(
    state: CourseState,
    onAction: (CourseAction) -> Unit,
    course: Course?,
    coursePlay: (Course) -> Unit,
    onBackClick: () -> Unit
    ) {

    val listState = rememberLazyListState()


    Box(modifier = Modifier.fillMaxSize()) {

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .background(Background),
            contentPadding = PaddingValues(
                bottom = 100.dp
            )
        )
        {

            stickyHeader  {
                CourseHeroHeader(
                    listState = listState,
                    eyebrow = "// ${course?.tags?.firstOrNull().orDefault("-")}",
                    title = course?.title.orDefault(),
                    tags = course?.tags ?: emptyList(),
                    onBackClick = onBackClick
                )
            }
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(color = Color.White)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = course?.title.orDefault(),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = Color.Black,
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 36.sp
                        )
                    )
                    Text(
                        text = course?.description.orDefault(),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = Color.Gray,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Normal,
                            lineHeight = 20.sp
                        )
                    )


                    CourseStatsRow(
                        rating = course?.rating?.toFloat() ?: 0.0f,
                        reviewCount = course?.studentsEnrolled ?: 0,
                        duration = "${course?.durationHours ?: 0}h",
                        level = fromLabel(course?.level),
                    )
                }
            }
            item {
                InstructorRow(
                    name = course?.instructor?.name.orDefault("-"),
                    role = course?.instructor?.title.orDefault("-"),
                    avatarInitials = course?.instructor?.name.orDefault("").initials(),
                    modifier = Modifier.padding(16.dp)
                )
            }

            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp)
                ) {
                    Text(
                        text = course?.description.orDefault(),
                        color = TealPrimary,
                        fontSize = 16.sp,
                        lineHeight = 22.sp
                    )
                }
            }

            item {
                CourseContentHeader(
                    lessonCount = course?.lessons?.size ?: 0,
                    totalDuration = "${course?.durationHours ?: 0}h",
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
                        course?.let { coursePlay(it) }
                    }
                )
            }

        }

        EnrollBottomBar(
            price = "Free",
            isFree = true,
            onEnrollClick = {},
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
        )

    }
}

@Preview
@Composable
private fun Preview() {
    SkillforgeTheme {
        CourseScreen(
            state = CourseState(),
            onAction = {},
            course = null,
            coursePlay = {},
            onBackClick = {}
        )
    }
}