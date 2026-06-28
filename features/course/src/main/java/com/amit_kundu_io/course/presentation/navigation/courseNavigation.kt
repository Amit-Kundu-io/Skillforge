/**
 * courseNavigation.kt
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

package com.amit_kundu_io.course.presentation.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.toRoute
import com.amit_kundu_io.corenetwork.models.courses.Course
import com.amit_kundu_io.course.presentation.course_screen.CourseRootScreen
import com.amit_kundu_io.utiles.NavigationUtils.decodeNavArg


fun NavGraphBuilder.courseNavigation(
    navController: NavHostController,
) {

    navigation<CourseRoutes.CourseGraph>(startDestination = CourseRoutes.CourseRoute()) {

        composable<CourseRoutes.CourseRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<CourseRoutes.CourseRoute>()

            val course = route.data?.let { decodeNavArg<Course>(it) }
            CourseRootScreen(
                course = course,
                coursePlay = {},
                onBackClick = {
                    navController.navigateUp()
                }
            )
        }
    }

}