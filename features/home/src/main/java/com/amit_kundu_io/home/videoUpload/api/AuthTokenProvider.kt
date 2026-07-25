/**
 * AuthTokenProvider.kt
 *
 * Author      : Amit Kundu
 *
 * Kept separate from VideoUploadApiImpl so the token source (BuildConfig
 * constant during development, a real signed-in user's session token in
 * production) is swappable without touching upload logic. Bind the real
 * implementation in your Koin module, e.g.:
 *
 *   single<AuthTokenProvider> { UserSessionAuthTokenProvider(get()) }
 */

package com.amit_kundu_io.home.videoUpload.api

fun interface AuthTokenProvider {
    /** Bearer token sent as `Authorization: Bearer <token>` on every control-plane call. */
    suspend fun currentToken(): String
}


class AuthTokenProviderImpl : AuthTokenProvider{
    override suspend fun currentToken(): String {
        return  "Amit"
    }

}