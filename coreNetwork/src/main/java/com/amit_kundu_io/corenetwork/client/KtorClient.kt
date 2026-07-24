/**
 * KtorClient.kt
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

package com.amit_kundu_io.corenetwork.client

import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpResponseValidator
import io.ktor.client.plugins.ResponseException
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import okhttp3.ConnectionPool
import java.util.concurrent.TimeUnit

object KtorClient {

    fun create(): HttpClient {

        return HttpClient(OkHttp) {

            expectSuccess = true

            install(ContentNegotiation) {

                val json = Json {
                    ignoreUnknownKeys = true
                    explicitNulls = false
                    isLenient = true
                    prettyPrint = true
                    encodeDefaults = true
                }

                // application/json
                json(json)

                // GitHub Raw returns text/plain
                json(
                    json,
                    contentType = ContentType.Text.Plain
                )
            }

            engine {
                config {

                    retryOnConnectionFailure(true)

                    connectTimeout(30, TimeUnit.SECONDS)

                    readTimeout(10, TimeUnit.MINUTES)

                    writeTimeout(10, TimeUnit.MINUTES)

                    callTimeout(0, TimeUnit.MILLISECONDS)

                    connectionPool(
                        ConnectionPool(
                            10,
                            5,
                            TimeUnit.MINUTES
                        )
                    )
                }
            }

            HttpResponseValidator {
                handleResponseExceptionWithRequest { cause, _ ->
                    if (cause is ResponseException) {
                        println("HTTP ERROR : ${cause.response.status}")
                    }
                }
            }

            defaultRequest {

                url("https://study-backend-oe3f.onrender.com/")

                contentType(ContentType.Application.Json)

            }

        }

    }
}