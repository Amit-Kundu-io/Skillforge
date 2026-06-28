/**
 * TagChip.kt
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

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.amit_kundu_io.coretheme.theme.SkillforgeTheme

@Composable
fun TagChip(
    text: String,
    modifier: Modifier = Modifier,
    containerColor: Color = Color.White.copy(alpha = 0.18f),
    contentColor: Color = Color.White,
    fontSize: Int = 12,
    lineHeight: Int = 18,
    cornerSize: Int = 8
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerSize.dp))
            .background(containerColor)
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = contentColor, fontSize = fontSize.sp, lineHeight = lineHeight.sp, fontWeight = FontWeight.Medium
            )

        )
    }
}


@Preview(showBackground = true, backgroundColor = 0xFF0C463C)
@Composable
private fun TagChipPreview() {
    SkillforgeTheme() {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TagChip(text = "kotlin")
            TagChip(text = "Basics")
        }
    }
}

