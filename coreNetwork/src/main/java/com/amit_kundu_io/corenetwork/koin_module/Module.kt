/**
 * Module.kt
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

package com.amit_kundu_io.corenetwork.koin_module

import com.amit_kundu_io.corenetwork.apis.SkillForgeApi
import com.amit_kundu_io.corenetwork.client.KtorClient
import io.ktor.client.HttpClient
import org.koin.dsl.module

val networkModule = module {

    single<HttpClient> {
        KtorClient.create()
    }

    single {
        SkillForgeApi(get())
    }

}