/**
 * CourseStatsRow.kt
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
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.amit_kundu_io.coretheme.components.CourseLevel
import com.amit_kundu_io.coretheme.components.DurationLabel
import com.amit_kundu_io.coretheme.components.LevelBadge
import com.amit_kundu_io.coretheme.components.RatingLabel
import com.amit_kundu_io.coretheme.theme.SkillforgeTheme
import com.amit_kundu_io.coretheme.theme.TextPrimary

@Composable
fun CourseStatsRow(
    rating: Float,
    reviewCount: Int,
    duration: String,
    level: CourseLevel,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RatingLabel(rating = rating, reviewCount = reviewCount, textColor = TextPrimary)
        DurationLabel(duration = duration)
        LevelBadge(level = level)
    }
}

@Preview(showBackground = true)
@Composable
private fun CourseStatsRowPreview() {
    SkillforgeTheme {
        CourseStatsRow(
            rating = 4.7f,
            reviewCount = 18420,
            duration = "6.5h",
            level = CourseLevel.BEGINNER,
            modifier = Modifier.padding(16.dp)
        )
    }
}