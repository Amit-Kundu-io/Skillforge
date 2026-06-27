/**
 * clickableNoIndication.kt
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

package com.amit_kundu_io.coretheme.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed

/** Clickable without the default ripple — used for "See all", cards, list rows. */

fun Modifier.clickableNoIndication(onClick: () -> Unit, enabled: Boolean = true): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    this.clickable(enabled = enabled, interactionSource = interactionSource, indication = null, onClick = onClick)
}