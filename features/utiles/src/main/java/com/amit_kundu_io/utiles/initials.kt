/**
 * initials.kt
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

package com.amit_kundu_io.utiles

/**
 * Returns the initials of a full name.
 *
 * Examples:
 * "Amit Kundu" -> "AK"
 * "amit kundu" -> "AK"
 * " Amit   Kundu " -> "AK"
 * "Amit" -> "A"
 * "" -> ""
 * null -> ""
 */
fun String?.initials(): String {
    if (this.isNullOrBlank()) return ""

    return trim()
        .split("\\s+".toRegex())
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercaseChar().toString() }
}