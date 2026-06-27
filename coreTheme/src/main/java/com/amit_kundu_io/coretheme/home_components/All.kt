/**
 * All.kt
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

package com.amit_kundu_io.coretheme.home_components

import com.amit_kundu_io.coretheme.components.CourseLevel
import com.amit_kundu_io.coretheme.components.DurationLabel
import com.amit_kundu_io.coretheme.components.LevelBadge
import com.amit_kundu_io.coretheme.components.RatingLabel
import com.amit_kundu_io.coretheme.theme.GradientComposeEnd
import com.amit_kundu_io.coretheme.theme.GradientComposeStart
import com.amit_kundu_io.coretheme.theme.GradientKotlinEnd
import com.amit_kundu_io.coretheme.theme.GradientKotlinStart
import com.amit_kundu_io.coretheme.theme.Surface
import com.amit_kundu_io.coretheme.theme.TextPrimary
import com.amit_kundu_io.coretheme.theme.TextSecondary


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Code
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.amit_kundu_io.coretheme.components.InitialsAvatar
import com.amit_kundu_io.coretheme.components.NotificationBellButton
import com.amit_kundu_io.coretheme.components.clickableNoIndication
import com.amit_kundu_io.coretheme.theme.SkillforgeTheme
import com.amit_kundu_io.coretheme.theme.TealPrimary
import com.amit_kundu_io.coretheme.theme.TealPrimaryContainer

/* ----------------------------------------------------------------------- */
/*  Home top bar — "Welcome back / Find your next skill" + bell + avatar  */
/* ----------------------------------------------------------------------- */

@Composable
fun HomeTopBar(
    greeting: String = "Welcome back",
    title: String = "Find your next skill",
    avatarInitials: String,
    modifier: Modifier = Modifier,
    hasUnreadNotifications: Boolean = false,
    onBellClick: () -> Unit = {},
    onAvatarClick: () -> Unit = {}
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(text = greeting, fontSize = 14.sp, color = TextSecondary)
            Spacer(Modifier.height(2.dp))
            Text(text = title, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            NotificationBellButton(onClick = onBellClick, hasUnread = hasUnreadNotifications)
            Spacer(Modifier.width(10.dp))
            InitialsAvatar(initials = avatarInitials, modifier = Modifier.clip(androidx.compose.foundation.shape.CircleShape))
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeTopBarPreview() {
    SkillforgeTheme() {
        HomeTopBar(avatarInitials = "AS", hasUnreadNotifications = true, modifier = Modifier.padding(16.dp))
    }
}

/* ----------------------------------------------------------------------- */
/*  Category card — icon, name, course count                              */
/* ----------------------------------------------------------------------- */

@Composable
fun CategoryCard(
    title: String,
    courseCount: Int,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Default.Code,
    onClick: () -> Unit = {}
) {
    Column(
        modifier = modifier
            .width(160.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Surface)
            .clickableNoIndication(onClick)
            .padding(16.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(TealPrimaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = TealPrimary, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.height(14.dp))
        Text(
            text = title,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextPrimary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(4.dp))
        Text(text = "$courseCount courses", fontSize = 12.sp, color = TextSecondary)
    }
}

@Preview(showBackground = true)
@Composable
private fun CategoryCardPreview() {
    SkillforgeTheme() {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(16.dp)) {
            CategoryCard(title = "Android Development", courseCount = 2)
            CategoryCard(title = "Backend & APIs", courseCount = 2)
        }
    }
}

/* ----------------------------------------------------------------------- */
/*  Popular course card — thumbnail, level, title, instructor, meta        */
/* ----------------------------------------------------------------------- */

/**
 * Thumbnail loads [imageUrl] with Coil. While it loads, or if it fails,
 * [gradientColors] is shown underneath so the layout never collapses.
 */
@Composable
fun CourseCard(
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
            .clickableNoIndication(onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Brush.linearGradient(gradientColors)),
            contentAlignment = Alignment.Center
        ) {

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