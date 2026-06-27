/**
 * LoadingSpinner.kt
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

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.amit_kundu_io.coretheme.theme.SkillforgeTheme
import com.amit_kundu_io.coretheme.theme.TealPrimary
import com.amit_kundu_io.coretheme.theme.TextSecondary

@Composable
fun LoadingSpinner(
    modifier: Modifier = Modifier,
    label: String? = null
) {
    Column(
        modifier = modifier.fillMaxWidth().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator(color = TealPrimary, strokeWidth = 3.dp, modifier = Modifier.size(28.dp))
        if (label != null) {
            Spacer(Modifier.height(8.dp))
            Text(text = label, fontSize = 13.sp, color = TextSecondary)
        }
    }
}



@Preview(showBackground = true)
@Composable
private fun LoadingSpinnerPreview() {
    SkillforgeTheme() { LoadingSpinner(label = "Loading courses…") }
}

