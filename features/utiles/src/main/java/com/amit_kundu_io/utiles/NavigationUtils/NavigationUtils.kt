/**
 * NavigationUtils.kt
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

package com.amit_kundu_io.utiles.NavigationUtils
/**
 * NavigationUtils.kt
 *
 * Utility functions for encoding and decoding Kotlin objects when
 * passing them through Jetpack Compose Navigation routes.
 *
 * These functions:
 * 1. Convert any @Serializable object to JSON.
 * 2. URL encode the JSON so it is safe to use in navigation routes.
 * 3. Decode the navigation argument back into the original object.
 */


import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

/**
 * Encodes any @Serializable object into a navigation-safe String.
 *
 * Example:
 * val route = CourseRoute(course.encodeNavArg())
 */
inline fun <reified T> T.encodeNavArg(): String {
    val json = Json.encodeToString(this)
    return URLEncoder.encode(
        json,
        StandardCharsets.UTF_8.toString()
    )
}

/**
 * Decodes a navigation argument back into its original object.
 *
 * Example:
 * val course = decodeNavArg<Course>(route.course)
 */
inline fun <reified T> decodeNavArg(encoded: String): T {
    val json = URLDecoder.decode(
        encoded,
        StandardCharsets.UTF_8.toString()
    )
    return Json.decodeFromString(json)
}