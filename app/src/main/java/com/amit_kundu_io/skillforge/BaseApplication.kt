/**
 * BaseApplication.kt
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

package com.amit_kundu_io.skillforge

import android.app.Application
import androidx.work.Configuration
import com.amit_kundu_io.corenetwork.koin_module.networkModule
import com.amit_kundu_io.course.di.courseDI
import com.amit_kundu_io.home.di.homeModule
import com.amit_kundu_io.lesson.di.lessonModule
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.GlobalContext.startKoin

class BaseApplication : Application(), Configuration.Provider {
    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidLogger()
            androidContext(applicationContext)
            modules(
                networkModule,
                homeModule,
                courseDI,
                lessonModule
            )
        }
    }

    //Tell WorkManager to use Koin
    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .build()
}