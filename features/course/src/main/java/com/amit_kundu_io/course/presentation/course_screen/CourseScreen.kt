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

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.amit_kundu_io.coretheme.components.CourseLevel
import com.amit_kundu_io.coretheme.theme.Background
import com.amit_kundu_io.coretheme.theme.SkillforgeTheme
import com.amit_kundu_io.coretheme.theme.TealPrimary
import com.amit_kundu_io.course.presentation.components.CourseContentHeader
import com.amit_kundu_io.course.presentation.components.CourseHeroHeader
import com.amit_kundu_io.course.presentation.components.CourseStatsRow
import com.amit_kundu_io.course.presentation.components.EnrollBottomBar
import com.amit_kundu_io.course.presentation.components.InstructorRow
import com.amit_kundu_io.course.presentation.components.LessonListItem
import com.amit_kundu_io.course.presentation.components.LessonState
import org.koin.androidx.compose.koinViewModel

@Composable
fun CourseRootScreen(
    viewModel: CourseViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    CourseScreen(
        state = state,
        onAction = viewModel::onAction
    )
}

@Composable
private fun CourseScreen(
    state: CourseState,
    onAction: (CourseAction) -> Unit,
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

                    eyebrow = "// kotlin",
                    title = "Kotlin Fundamentals",
                    tags = listOf("Kotlin", "Basics", "JVM")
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
                        text = "Kotlin Fundamentals",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = Color.Black,
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 36.sp
                        )
                    )
                    Text(
                        text = "Everything you need to start writing Kotlin",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = Color.Gray,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Normal,
                            lineHeight = 20.sp
                        )
                    )


                    CourseStatsRow(
                        rating = 4.7f,
                        reviewCount = 18420,
                        duration = "6.5h",
                        level = CourseLevel.BEGINNER,
                    )
                }
            }
            item {
                InstructorRow(
                    name = "Amit Kundu",
                    role = "Android Engineer",
                    avatarInitials = "AS",
                    modifier = Modifier.padding(16.dp)
                )
            }

            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp)
                ) {
                    Text(
                        text = "Start from zero and learn Kotlin's syntax, null safety, collections, and functions. By the end you'll be comfortable reading and writing idiomatic Kotlin.",
                        color = TealPrimary,
                        fontSize = 16.sp,
                        lineHeight = 22.sp
                    )
                }
            }

            item {
                CourseContentHeader(
                    lessonCount = 3,
                    totalDuration = "41 min",
                    modifier = Modifier.padding(16.dp)
                )

            }

            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(16.dp)
                ) {
                    LessonListItem(
                        title = "Welcome & Setup",
                        duration = "8 min",
                        state = LessonState.PLAYING
                    )
                    LessonListItem(
                        title = "Variables & Null Safety",
                        duration = "15 min",
                        state = LessonState.AVAILABLE,
                        isFree = true
                    )
                    LessonListItem(
                        title = "Functions & Lambdas",
                        duration = "18 min",
                        state = LessonState.LOCKED
                    )

                    LessonListItem(
                        title = "Welcome & Setup",
                        duration = "8 min",
                        state = LessonState.LOCKED
                    )
                    LessonListItem(
                        title = "Variables & Null Safety",
                        duration = "15 min",
                        state = LessonState.LOCKED,
                        isFree = true
                    )
                    LessonListItem(
                        title = "Functions & Lambdas",
                        duration = "18 min",
                        state = LessonState.LOCKED
                    )
                }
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
            onAction = {}
        )
    }
}