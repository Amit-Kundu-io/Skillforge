/**
 * MetaLabels.kt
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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.amit_kundu_io.coretheme.theme.SkillforgeTheme
import com.amit_kundu_io.coretheme.theme.StarRating
import com.amit_kundu_io.coretheme.theme.TextSecondary

@Composable
fun RatingLabel(
    rating: Float,
    modifier: Modifier = Modifier,
    reviewCount: Int? = null,
    textColor: Color = TextSecondary
) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Default.Star, contentDescription = null, tint = StarRating, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(4.dp))
        Text(text = rating.toString(), fontSize = 12.sp, color = textColor, fontWeight = FontWeight.Medium)
        if (reviewCount != null) {
            Text(text = " ($reviewCount)", fontSize = 12.sp, color = textColor)
        }
    }
}



@Composable
fun DurationLabel(
    duration: String,
    modifier: Modifier = Modifier,
    textColor: Color = TextSecondary
) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Default.Schedule, contentDescription = null, tint = textColor, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(4.dp))
        Text(text = duration, fontSize = 12.sp, color = textColor)
    }
}

@Preview(showBackground = true)
@Composable
private fun MetaLabelsPreview() {
    SkillforgeTheme() {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            RatingLabel(rating = 4.7f, reviewCount = 18420)
            DurationLabel(duration = "6.5h")
        }
    }
}

