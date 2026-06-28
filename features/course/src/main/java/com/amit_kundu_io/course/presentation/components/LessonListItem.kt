/**
 * LessonListItem.kt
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

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.amit_kundu_io.coretheme.components.PillBadge
import com.amit_kundu_io.coretheme.components.clickableNoIndication
import com.amit_kundu_io.coretheme.theme.Locked
import com.amit_kundu_io.coretheme.theme.OnPrimary
import com.amit_kundu_io.coretheme.theme.Outline
import com.amit_kundu_io.coretheme.theme.SkillforgeTheme
import com.amit_kundu_io.coretheme.theme.Surface
import com.amit_kundu_io.coretheme.theme.TealPrimary
import com.amit_kundu_io.coretheme.theme.TealPrimaryContainer
import com.amit_kundu_io.coretheme.theme.TextHint
import com.amit_kundu_io.coretheme.theme.TextPrimary
import com.amit_kundu_io.coretheme.theme.TextSecondary




@Composable
fun LessonListItem(
    title: String,
    duration: String,
    state: LessonState,
    modifier: Modifier = Modifier,
    isFree: Boolean = false,
    onClick: () -> Unit = {}
) {
    val isLocked = state == LessonState.LOCKED

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (state == LessonState.PLAYING) TealPrimaryContainer.copy(alpha = 0.5f) else Surface)
            .border(
                width = 1.dp,
                color = if (state == LessonState.PLAYING)
                    TealPrimary.copy(alpha = 0.3f)
                else
                    Outline,
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick, enabled = !isLocked)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Leading status icon
        val (iconBg, iconTint, icon) = when (state) {
            LessonState.PLAYING -> Triple(TealPrimary, OnPrimary, Icons.Default.Pause)
            LessonState.AVAILABLE -> Triple(TealPrimaryContainer, TealPrimary, Icons.Default.PlayArrow)
            LessonState.LOCKED -> Triple(Locked, TextHint, Icons.Default.Lock)
        }
        Box(
            modifier = Modifier.size(36.dp).clip(CircleShape).background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(16.dp))
        }

        Spacer(Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (isLocked) TextSecondary else TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = if (state == LessonState.PLAYING) "Now playing · $duration" else duration,
                fontSize = 12.sp,
                color = if (state == LessonState.PLAYING) TealPrimary else TextSecondary
            )
        }

        if (isFree && !isLocked) {
            Spacer(Modifier.width(8.dp))
            PillBadge(text = "FREE")
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun LessonListItemPreview() {
    SkillforgeTheme() {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            LessonListItem(title = "Welcome & Setup", duration = "8 min", state = LessonState.PLAYING)
            LessonListItem(title = "Variables & Null Safety", duration = "15 min", state = LessonState.AVAILABLE, isFree = true)
            LessonListItem(title = "Functions & Lambdas", duration = "18 min", state = LessonState.LOCKED)
        }
    }
}