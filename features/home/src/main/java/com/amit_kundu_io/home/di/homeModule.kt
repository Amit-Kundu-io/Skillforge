/**
 * homeModule.kt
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

package com.amit_kundu_io.home.di

import com.amit_kundu_io.home.data.repo_impl.CourseRepoImpl
import com.amit_kundu_io.home.domain.repo.CourseRepo
import com.amit_kundu_io.home.presentation.home_screen.HomeScreenViewModel
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val homeModule = module {
    singleOf(::CourseRepoImpl).bind<CourseRepo>()

    viewModelOf(::HomeScreenViewModel)
}