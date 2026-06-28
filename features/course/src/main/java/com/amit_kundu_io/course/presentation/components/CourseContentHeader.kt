/**
 * CourseContentHeader.kt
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

package com.amit_kundu_io.course.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.amit_kundu_io.coretheme.theme.SkillforgeTheme
import com.amit_kundu_io.coretheme.theme.TextPrimary
import com.amit_kundu_io.coretheme.theme.TextSecondary

@Composable
fun CourseContentHeader(
    lessonCount: Int,
    totalDuration: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = "Course content", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
        Text(text = "$lessonCount lessons · $totalDuration", fontSize = 13.sp, color = TextSecondary)
    }
}

@Preview(showBackground = true)
@Composable
private fun CourseContentHeaderPreview() {
    SkillforgeTheme {
        CourseContentHeader(lessonCount = 3, totalDuration = "41 min", modifier = Modifier.padding(16.dp))
    }
}
