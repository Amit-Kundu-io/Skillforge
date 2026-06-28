/**
 * LevelBadge.kt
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.amit_kundu_io.coretheme.theme.LevelAdvanced
import com.amit_kundu_io.coretheme.theme.LevelBeginner
import com.amit_kundu_io.coretheme.theme.LevelIntermediate
import com.amit_kundu_io.coretheme.theme.SkillforgeTheme

enum class CourseLevel(val label: String, val color: Color) {
    BEGINNER("Beginner", LevelBeginner),
    INTERMEDIATE("Intermediate", LevelIntermediate),
    ADVANCED("Advanced", LevelAdvanced);

    companion object {
        fun fromLabel(label: String?): CourseLevel {
            return entries.firstOrNull {
                it.label.equals(label, ignoreCase = true)
            } ?: BEGINNER
        }
    }
}
@Composable
fun LevelBadge(level: CourseLevel, modifier: Modifier = Modifier) {
    Text(
        text = level.label,
        color = level.color,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        letterSpacing = 0.5.sp,
        modifier = modifier
    )
}


@Preview(showBackground = true)
@Composable
private fun LevelBadgePreview() {
    SkillforgeTheme() {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            LevelBadge(CourseLevel.BEGINNER)
            LevelBadge(CourseLevel.INTERMEDIATE)
            LevelBadge(CourseLevel.ADVANCED)
        }
    }
}