/**
 * HomeNavigation.kt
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

package com.amit_kundu_io.home.presentation.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import com.amit_kundu_io.home.presentation.home_screen.HomeScreenRootScreen
import com.amit_kundu_io.home.videoUpload.ui.UploadScreenRootScreen
import com.amit_kundu_io.utiles.NavigationUtils.encodeNavArg


fun NavGraphBuilder.homeNavigation(
    navController: NavHostController,
    navigateToCourseScreen: (String) -> Unit
) {

    navigation<HomeRouts.HomeGraph>(startDestination = HomeRouts.HomeRoute) {

        composable<HomeRouts.HomeRoute> {

            UploadScreenRootScreen()
//            HomeScreenRootScreen(
//                navigateToCourseScreen = {
//                    navigateToCourseScreen(it.encodeNavArg())
//                }
//            )
        }
    }

}