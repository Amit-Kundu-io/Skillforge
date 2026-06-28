/**
 * lessonModule.kt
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

package com.amit_kundu_io.lesson.di

import com.amit_kundu_io.lesson.presentation.lesson_screen.LessonViewModel
import com.amit_kundu_io.lesson.presentation.player.PlayerController
import com.amit_kundu_io.lesson.presentation.player.PlayerControllerImpl
import org.koin.android.ext.koin.androidApplication
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module


val lessonModule = module {

    factory<PlayerController> {

        PlayerControllerImpl(
            androidApplication()
        )

    }

    viewModelOf(::LessonViewModel)

}