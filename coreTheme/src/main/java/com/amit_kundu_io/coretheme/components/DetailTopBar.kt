/**
 * DetailTopBar.kt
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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.amit_kundu_io.coretheme.theme.OverlayButtonBg
import com.amit_kundu_io.coretheme.theme.SkillforgeTheme
import com.amit_kundu_io.coretheme.theme.TealPrimary
import com.amit_kundu_io.coretheme.theme.TextPrimary

@Composable
fun DetailTopBar(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    isBookmarked: Boolean = false,
    onBookmarkClick: () -> Unit = {},
    title: String? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        CircleIconButton(
            icon = Icons.Default.ArrowBack,
            onClick = onBackClick,
            containerColor = OverlayButtonBg,
            contentDescription = "Back"
        )

        if (title != null) {
            Text(
                text = title, color = Color.White,
                fontSize = 16.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }


        CircleIconButton(
            icon = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
            onClick = onBookmarkClick,
            containerColor = OverlayButtonBg,
            contentColor = if (isBookmarked) TealPrimary else TextPrimary,
            contentDescription = "Bookmark"
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0C463C)
@Composable
private fun DetailTopBarPreview() {
    SkillforgeTheme() { DetailTopBar(
        title = "Amit Kundu",
        onBackClick = {}, modifier = Modifier.padding(16.dp)) }
}