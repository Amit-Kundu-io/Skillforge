/**
 * EnrollBottomBar.kt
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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.amit_kundu_io.coretheme.theme.OnPrimary
import com.amit_kundu_io.coretheme.theme.Outline
import com.amit_kundu_io.coretheme.theme.SkillforgeTheme
import com.amit_kundu_io.coretheme.theme.Surface
import com.amit_kundu_io.coretheme.theme.TealPrimary
import com.amit_kundu_io.coretheme.theme.TextHint
import com.amit_kundu_io.coretheme.theme.TextPrimary

@Composable
fun EnrollBottomBar(
    price: String,
    onEnrollClick: () -> Unit,
    modifier: Modifier = Modifier,
    isFree: Boolean = false
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(Surface)
            .drawBehind {
                drawLine(
                    color = Outline,
                    start = Offset(0f, 0f),
                    end = Offset(size.width, 0f),
                    strokeWidth = 1.dp.toPx()
                )
            }
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column (
            modifier = Modifier.weight(1f)
        ){
            Text(text = "PRICE", fontSize = 11.sp, color = TextHint, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
            Text(
                text = if (isFree) "Free" else price,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = if (isFree) TealPrimary else TextPrimary
            )
        }
        Spacer(Modifier.width(20.dp))
        Button(
            onClick = onEnrollClick,
            modifier = Modifier.weight(1f).height(52.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = TealPrimary, contentColor = OnPrimary)
        ) {
            Text(text = "Enroll now", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun EnrollBottomBarPreview() {
    SkillforgeTheme() { EnrollBottomBar(price = "Free", isFree = true, onEnrollClick = {}) }
}