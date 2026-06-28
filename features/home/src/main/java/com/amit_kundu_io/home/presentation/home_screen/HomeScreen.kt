/**
 * HomeScreen.kt
 *
 * Author      : Amit Kundu
 * Created On  : 27/06/2026
 *
 * Description :
 * Part of the project codebase. This file contributes to the overall
 * functionality and follows standard coding practices and architecture.
 *
 * Notes :
 * Ensure changes are consistent with project guidelines and maintain
 * code readability and quality.
 */

package com.amit_kundu_io.home.presentation.home_screen

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.amit_kundu_io.corenetwork.models.courses.Course
import com.amit_kundu_io.coretheme.components.CourseLevel
import com.amit_kundu_io.coretheme.components.ErrorMessage
import com.amit_kundu_io.coretheme.components.LoadingSpinner
import com.amit_kundu_io.coretheme.components.SectionHeader
import com.amit_kundu_io.coretheme.theme.GradientComposeEnd
import com.amit_kundu_io.coretheme.theme.GradientComposeStart
import com.amit_kundu_io.coretheme.theme.GradientKotlinEnd
import com.amit_kundu_io.coretheme.theme.GradientKotlinStart
import com.amit_kundu_io.coretheme.theme.SkillforgeTheme
import com.amit_kundu_io.home.presentation.home_screen.components.CategoryCard
import com.amit_kundu_io.home.presentation.home_screen.components.CourseCard
import com.amit_kundu_io.home.presentation.home_screen.components.HomeTopBar
import org.koin.androidx.compose.koinViewModel

@Composable
fun HomeScreenRootScreen(
    viewModel: HomeScreenViewModel = koinViewModel(),
    navigateToCourseScreen: (Course) -> Unit
) {
    val state by viewModel.state.collectAsStateWithLifecycle()



        if (state.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                SkillforgeTheme() { LoadingSpinner(label = "Loading courses…") }
            }
        } else if (state.error.isNotBlank()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                ErrorMessage(
                    message = state.error,
                    onRetry = {
                        viewModel.onAction(HomeScreenAction.OnDataLoad)
                    }
                )
            }
        } else {
            Box(modifier = Modifier.fillMaxSize()) {
                HomeScreen(
                    state = state,
                    onAction = viewModel::onAction,
                    navigateToCourseScreen = navigateToCourseScreen
                )
            }

    }

}

@Composable
private fun HomeScreen(
    state: HomeScreenState,
    onAction: (HomeScreenAction) -> Unit,
    navigateToCourseScreen: (Course) -> Unit

) {

    val focusManager = LocalFocusManager.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = {
                        focusManager.clearFocus()
                    }
                )
            }
    ) {

        Column {
            HomeTopBar(
                avatarInitials = "AS",
                hasUnreadNotifications = true,
                onValueChange = {
                    onAction(HomeScreenAction.SearchCourse(it))
                },
                value = state.searchQuery
            )

            val isSearching = state.searchQuery.isNotBlank()

            LazyColumn(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .padding(top = 16.dp),
                contentPadding = PaddingValues(bottom = 100.dp)

            ) {

                if (!isSearching) {

                    item {
                        SectionHeader(title = "Categories", onActionClick = {})
                        Spacer(Modifier.height(16.dp))
                    }

                    item {
                        LazyRow {
                            items(
                                items = state.categoryList,
                                key = { it.id }
                            ) { category ->
                                CategoryCard(
                                    title = category.name,
                                    courseCount = category.courseCount,
                                    onClick = {
                                        focusManager.clearFocus()

                                    }
                                )
                                Spacer(Modifier.width(16.dp))
                            }
                        }
                    }

                    item {
                        Spacer(Modifier.height(22.dp))
                        SectionHeader(title = "Popular courses", onActionClick = {})
                    }

                    itemsIndexed(
                        items = state.popularCoursesList,
                        key = { _, it -> it.id }
                    ) { index, course ->

                        Spacer(Modifier.height(16.dp))

                        CourseCard(
                            title = course.title,
                            instructor = course.instructor.name,
                            level = CourseLevel.fromLabel(course.level),
                            rating = course.rating.toFloat(),
                            duration = "${course.durationHours}h",
                            gradientColors = if (index % 2 == 0)
                                listOf(GradientComposeStart, GradientComposeEnd)
                            else
                                listOf(GradientKotlinStart, GradientKotlinEnd),
                            onClick = {
                                focusManager.clearFocus()
                                navigateToCourseScreen(course)

                            },
                            tag = course.tags.firstOrNull()
                        )
                    }

                } else {

                    item {
                        Text(
                            text = "Search Results",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Spacer(Modifier.height(16.dp))
                    }

                    items(
                        items = state.filteredCourses,
                        key = { it.id }
                    ) { course ->

                        CourseCard(
                            title = course.title,
                            instructor = course.instructor.name,
                            level = CourseLevel.fromLabel(course.level),
                            rating = course.rating.toFloat(),
                            duration = "${course.durationHours}h",
                            gradientColors = listOf(
                                GradientComposeStart,
                                GradientComposeEnd
                            ),
                            onClick = {
                                focusManager.clearFocus()

                            }
                        )

                        Spacer(Modifier.height(16.dp))
                    }

                    if (state.filteredCourses.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillParentMaxSize(),
                            ) {
                                Text("No courses found")
                            }
                        }
                    }
                }
            }
        }
    }
}
