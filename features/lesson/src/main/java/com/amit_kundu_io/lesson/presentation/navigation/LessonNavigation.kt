/**
 * LessonNavigation.kt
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

package com.amit_kundu_io.lesson.presentation.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.toRoute
import com.amit_kundu_io.corenetwork.models.courses.Course
import com.amit_kundu_io.lesson.presentation.lesson_screen.LessonRootScreen
import com.amit_kundu_io.utiles.NavigationUtils.decodeNavArg

fun NavGraphBuilder.lessonNavigation(
    navController: NavHostController,
) {

    navigation<LessonRoutes.LessonGraph>(startDestination = LessonRoutes.LessonRoute()) {

        composable<LessonRoutes.LessonRoute> { backStackEntry ->

            val route = backStackEntry.toRoute<LessonRoutes.LessonRoute>()
            val course = route.data?.let { decodeNavArg<Course>(it) }

            LessonRootScreen(
                course = course,
//                onBackClick = {
//                    navController.navigateUp()
//                }
            )
        }
    }

}
