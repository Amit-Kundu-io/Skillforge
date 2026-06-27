/**
 * HomeTopBar.kt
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

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.amit_kundu_io.coretheme.components.AppSearchBar
import com.amit_kundu_io.coretheme.components.InitialsAvatar
import com.amit_kundu_io.coretheme.components.NotificationBellButton
import com.amit_kundu_io.coretheme.theme.SkillforgeTheme
import com.amit_kundu_io.coretheme.theme.TextPrimary
import com.amit_kundu_io.coretheme.theme.TextSecondary

@Composable
fun HomeTopBar(
    greeting: String = "Welcome back",
    title: String = "Find your next skill",
    avatarInitials: String,
    modifier: Modifier = Modifier,
    hasUnreadNotifications: Boolean = false,
    onBellClick: () -> Unit = {},
    onAvatarClick: () -> Unit = {},
    value: String,
    onValueChange: (String) -> Unit,
) {
    Column() {
        Row(
            modifier = modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        )
        {
            Column {
                Text(text = greeting, fontSize = 14.sp, color = TextSecondary)
                Spacer(Modifier.height(2.dp))
                Text(
                    text = title,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                NotificationBellButton(onClick = onBellClick, hasUnread = hasUnreadNotifications)
                Spacer(Modifier.width(10.dp))
                InitialsAvatar(
                    initials = avatarInitials,
                    modifier = Modifier.clip(androidx.compose.foundation.shape.CircleShape)
                )
            }


        }
        AppSearchBar(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

    }
}

@Preview(showBackground = true)
@Composable
private fun HomeTopBarPreview() {
    SkillforgeTheme() {
        HomeTopBar(
            avatarInitials = "AS",
            hasUnreadNotifications = true,
            modifier = Modifier.padding(16.dp),
            value = "",
            onValueChange = {}
        )
    }
}