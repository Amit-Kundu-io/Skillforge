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
import com.amit_kundu_io.home.videoUpload.Upload.UploadApi
import com.amit_kundu_io.home.videoUpload.Upload.UploadApiImpl
import com.amit_kundu_io.home.videoUpload.Upload.UploadRepository
import com.amit_kundu_io.home.videoUpload.Upload.UploadRepositoryImpl
import com.amit_kundu_io.home.videoUpload.Upload.UploadVideoUseCase1
import com.amit_kundu_io.home.videoUpload.UploadVideoUseCase
import com.amit_kundu_io.home.videoUpload.UploadVideoUseCaseImpl
import com.amit_kundu_io.home.videoUpload.VideoApi
import com.amit_kundu_io.home.videoUpload.VideoApiImpl
import com.amit_kundu_io.home.videoUpload.VideoRepository
import com.amit_kundu_io.home.videoUpload.VideoRepositoryImpl
import com.amit_kundu_io.home.videoUpload.ui.UploadScreenViewModel
import com.amit_kundu_io.home.videoUpload.worker.UploadManager
import com.amit_kundu_io.home.videoUpload.worker.UploadVideoWorker
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.workmanager.dsl.workerOf
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val homeModule = module {
    singleOf(::CourseRepoImpl).bind<CourseRepo>()

    viewModelOf(::HomeScreenViewModel)


    // API
    single<VideoApi> {
        VideoApiImpl(
            client = get(),
            context = get()
        )
    }

    // Repository
    single<VideoRepository> {
        VideoRepositoryImpl(get())
    }

    // UseCase
    factory {
        UploadVideoUseCase(get())
    }

    // ViewModel
   viewModelOf(::UploadScreenViewModel)

    workerOf(::UploadVideoWorker)


    // -----------------------------------------
    // WorkManager
    // -----------------------------------------

    single {
        WorkManager.getInstance(androidContext())
    }

    // -----------------------------------------
    // API
    // -----------------------------------------

    single<VideoApi> {
        VideoApiImpl(
            client = get(),
            context = androidContext()
        )
    }

    // -----------------------------------------
    // Repository
    // -----------------------------------------

    single<VideoRepository> {
        VideoRepositoryImpl(
            api = get()
        )
    }

    // -----------------------------------------
    // Upload Manager
    // -----------------------------------------

    singleOf(::UploadManager)

    single<UploadApi> {
        UploadApiImpl(get())
    }

    single<UploadRepository> {
        UploadRepositoryImpl(get())
    }

    factoryOf(::UploadVideoUseCase1)


    single<VideoApi> { VideoApiImpl(client = get(), context = get()) }

    single<UploadVideoUseCase> { UploadVideoUseCaseImpl(api = get()) }

}