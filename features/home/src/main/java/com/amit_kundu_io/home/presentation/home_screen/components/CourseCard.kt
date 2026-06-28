/**
 * CourseCard.kt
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

package com.amit_kundu_io.home.presentation.home_screen.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.amit_kundu_io.coretheme.components.CourseLevel
import com.amit_kundu_io.coretheme.components.DurationLabel
import com.amit_kundu_io.coretheme.components.LevelBadge
import com.amit_kundu_io.coretheme.components.RatingLabel
import com.amit_kundu_io.coretheme.components.TagChip
import com.amit_kundu_io.coretheme.theme.GradientComposeEnd
import com.amit_kundu_io.coretheme.theme.GradientComposeStart
import com.amit_kundu_io.coretheme.theme.GradientKotlinEnd
import com.amit_kundu_io.coretheme.theme.GradientKotlinStart
import com.amit_kundu_io.coretheme.theme.GradientNodeStart
import com.amit_kundu_io.coretheme.theme.HeroGradientEnd
import com.amit_kundu_io.coretheme.theme.Outline
import com.amit_kundu_io.coretheme.theme.SkillforgeTheme
import com.amit_kundu_io.coretheme.theme.Surface
import com.amit_kundu_io.coretheme.theme.TextHint
import com.amit_kundu_io.coretheme.theme.TextPrimary
import com.amit_kundu_io.coretheme.theme.TextSecondary

@Composable
fun CourseCard(
    tag: String? = null,
    title: String,
    instructor: String,
    level: CourseLevel,
    rating: Float,
    duration: String,
    modifier: Modifier = Modifier,
    imageUrl: String? = null,
    gradientColors: List<Color> = listOf(GradientKotlinStart, GradientKotlinEnd),
    onClick: () -> Unit = {}
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Surface)
            .border(
                width = 1.dp,
                color = Outline,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(140.dp)
                .height(90.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Brush.linearGradient(gradientColors)),
            contentAlignment = Alignment.Center
        ) {

            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Bottom,
                horizontalAlignment = Alignment.Start
            ) {
                if (tag != null) {
                    TagChip(
                        text = "//$tag",
                        fontSize = 8,
                        lineHeight = 8,
                        cornerSize = 3,
                        contentColor = Color.Black,
                        containerColor = GradientNodeStart,
                        modifier = Modifier.padding(0.dp)
                    )
                }

                Text(
                    text = title,
                    modifier = Modifier.padding(5.dp),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 14.sp,
                        lineHeight = 16.sp,
                        color = Color.White
                    )
                )
            }
        }
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            LevelBadge(level = level)
            Spacer(Modifier.height(2.dp))
            Text(
                text = title,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(text = instructor, fontSize = 13.sp, color = TextSecondary)
            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                RatingLabel(rating = rating)
                DurationLabel(duration = duration)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CourseCardPreview() {
    SkillforgeTheme() {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CourseCard(
                tag = "Kotlin",
                title = "Kotlin Fundamentals",
                instructor = "Aarav Sharma",
                level = CourseLevel.BEGINNER,
                rating = 4.7f,
                duration = "6.5h",
                gradientColors = listOf(GradientKotlinStart, GradientKotlinEnd)
            )
            CourseCard(
                title = "Jetpack Compose Essentials",
                instructor = "Meera Nair",
                level = CourseLevel.INTERMEDIATE,
                rating = 4.8f,
                duration = "9h",
                gradientColors = listOf(GradientComposeStart, GradientComposeEnd)
            )
        }
    }
}