/**
 * RootNavigation.kt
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

package com.amit_kundu_io.skillforge.root_navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.amit_kundu_io.course.presentation.navigation.CourseRoutes
import com.amit_kundu_io.course.presentation.navigation.courseNavigation
import com.amit_kundu_io.home.presentation.navigation.HomeRouts
import com.amit_kundu_io.home.presentation.navigation.homeNavigation

@Composable
fun RootNavigation() {
    val navController = rememberNavController()
    NavHost(navController, startDestination = HomeRouts.HomeGraph) {

        homeNavigation(
            navController,
            navigateToCourseScreen = {
                navController.navigate(CourseRoutes.CourseRoute(it))
            })
        courseNavigation(navController)
    }
}