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

import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.work.WorkManager
import com.amit_kundu_io.home.data.repo_impl.CourseRepoImpl
import com.amit_kundu_io.home.domain.repo.CourseRepo
import com.amit_kundu_io.home.presentation.home_screen.HomeScreenViewModel

import com.amit_kundu_io.home.videoUpload.aga.UploadWorker
import com.amit_kundu_io.home.videoUpload.api.AuthTokenProvider
import com.amit_kundu_io.home.videoUpload.api.AuthTokenProviderImpl
import com.amit_kundu_io.home.videoUpload.api.VideoUploadApi
import com.amit_kundu_io.home.videoUpload.api.VideoUploadApiImpl
import com.amit_kundu_io.home.videoUpload.db.ChunkedVideoApiImpl
import com.amit_kundu_io.home.videoUpload.db.UploadSessionStore
import com.amit_kundu_io.home.videoUpload.ui.UploadScreenViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val homeModule = module {
    singleOf(::CourseRepoImpl).bind<CourseRepo>()

    viewModelOf(::HomeScreenViewModel)

   viewModelOf(::UploadScreenViewModel)

    single {
        WorkManager.getInstance(androidContext())
    }



    singleOf(::ChunkedVideoApiImpl)
    singleOf(::UploadSessionStore)
    singleOf(::UploadWorker)

    singleOf(::VideoUploadApiImpl){bind<VideoUploadApi>()}
    singleOf(::AuthTokenProviderImpl){bind<AuthTokenProvider>()}

}