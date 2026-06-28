/**
 * VideoPlayerSurface.kt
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

package com.amit_kundu_io.lesson.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.LinearProgressIndicator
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
import com.amit_kundu_io.coretheme.components.CircleIconButton
import com.amit_kundu_io.coretheme.components.TagChip
import com.amit_kundu_io.coretheme.theme.HeroGradientEnd
import com.amit_kundu_io.coretheme.theme.HeroGradientStart
import com.amit_kundu_io.coretheme.theme.SkillforgeTheme

@Composable
fun VideoPlayerSurface(
    eyebrow: String,
    title: String,
    currentTime: String,
    totalTime: String,
    progress: Float,
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
    onBackClick: () -> Unit = {},
    onFullscreenClick: () -> Unit = {},
    onPlayPauseClick: () -> Unit = {}
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(4f / 3f)
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.verticalGradient(listOf(HeroGradientEnd, HeroGradientStart)))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            CircleIconButton(
                icon = Icons.Default.ArrowBack,
                onClick = onBackClick,
                size = 36.dp,
                containerColor = Color.Black.copy(alpha = 0.3f),
                contentColor = Color.White,
                contentDescription = "Back"
            )
            CircleIconButton(
                icon = Icons.Default.Fullscreen,
                onClick = onFullscreenClick,
                size = 36.dp,
                containerColor = Color.Black.copy(alpha = 0.3f),
                contentColor = Color.White,
                contentDescription = "Fullscreen"
            )
        }

        TagChip(text = eyebrow, modifier = Modifier.align(Alignment.TopStart).padding(top = 52.dp))

        CircleIconButton(
            icon = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
            onClick = onPlayPauseClick,
            size = 64.dp,
            containerColor = Color.White,
            contentColor = HeroGradientStart,
            contentDescription = if (isPlaying) "Pause" else "Play",
            modifier = Modifier.align(Alignment.Center)
        )

        Column(modifier = Modifier.align(Alignment.BottomStart).fillMaxWidth()) {
            Text(
                text = title,
                color = Color.White.copy(alpha = 0.18f),
                fontSize = 38.sp,
                lineHeight = 38.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = currentTime, color = Color.White, fontSize = 12.sp)
                Spacer(Modifier.width(8.dp))
                LinearProgressIndicator(
                    progress = { progress.coerceIn(0f, 1f) },
                    modifier = Modifier.weight(1f).height(4.dp).clip(RoundedCornerShape(2.dp)),
                    color = Color.White,
                    trackColor = Color.White.copy(alpha = 0.3f)
                )
                Spacer(Modifier.width(8.dp))
                Text(text = totalTime, color = Color.White, fontSize = 12.sp)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun VideoPlayerSurfacePreview() {
    SkillforgeTheme() {
        VideoPlayerSurface(
            eyebrow = "// kotlin",
            title = "Kotlin Fundamentals",
            currentTime = "02:14",
            totalTime = "06:00",
            progress = 0.37f,
            isPlaying = true,
            modifier = Modifier.padding(16.dp)
        )
    }
}