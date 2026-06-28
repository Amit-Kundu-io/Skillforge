/**
 * InstructorRow.kt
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

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.amit_kundu_io.coretheme.components.InitialsAvatar
import com.amit_kundu_io.coretheme.components.clickableNoIndication
import com.amit_kundu_io.coretheme.theme.GradientNodeEnd
import com.amit_kundu_io.coretheme.theme.SkillforgeTheme
import com.amit_kundu_io.coretheme.theme.TealPrimary
import com.amit_kundu_io.coretheme.theme.TextPrimary
import com.amit_kundu_io.coretheme.theme.TextSecondary

@Composable
fun InstructorRow(
    name: String,
    role: String,
    avatarInitials: String,
    modifier: Modifier = Modifier,
    isFollowing: Boolean = false,
    onFollowClick: () -> Unit = {}
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = TealPrimary.copy(alpha = 0.5f),
                shape = RoundedCornerShape(16.dp)
            )
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        InitialsAvatar(initials = avatarInitials, size = 44.dp)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = name, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            Text(text = role, fontSize = 13.sp, color = TextSecondary)
        }
        Text(
            text = if (isFollowing) "Following" else "Follow",
            color = TealPrimary,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            modifier = Modifier.clickableNoIndication(onFollowClick)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun InstructorRowPreview() {
    SkillforgeTheme {
        InstructorRow(
            name = "Amit Kundu",
            role = "Android Engineer",
            avatarInitials = "AS",
            modifier = Modifier.padding(16.dp)
        )
    }
}
