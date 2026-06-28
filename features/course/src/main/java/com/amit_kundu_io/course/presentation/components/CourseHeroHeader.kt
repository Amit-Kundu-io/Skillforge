/**
 * CourseHeroHeader.kt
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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.amit_kundu_io.coretheme.components.CourseLevel
import com.amit_kundu_io.coretheme.components.DetailTopBar
import com.amit_kundu_io.coretheme.components.TagChip
import com.amit_kundu_io.coretheme.theme.HeroGlow
import com.amit_kundu_io.coretheme.theme.HeroGradientEnd
import com.amit_kundu_io.coretheme.theme.HeroGradientStart
import com.amit_kundu_io.coretheme.theme.SkillforgeTheme

@Composable
fun CourseHeroHeader(
    eyebrow: String,
    title: String,
    tags: List<String>,
    modifier: Modifier = Modifier,
    listState: LazyListState
) {
        Box {
            Column() {
                Box(
                    modifier = modifier
                        .fillMaxWidth()
                        // .height(240.dp) // or your desired height
                        .background(
                            Brush.verticalGradient(
                                colorStops = arrayOf(
                                    0.0f to HeroGradientEnd,
                                    0.7f to HeroGradientStart,
                                    1.0f to Color.White
                                )
                            )
                        )

                ) {
                    // Glow
                    Box(
                        modifier = Modifier
                            .size(150.dp)
                            .align(Alignment.TopEnd)
                            .offset(x = 40.dp, y = (-40).dp)
                            .clip(CircleShape)
                            .background(HeroGlow)
                    )

                    Box(
                        modifier = Modifier
                            .size(150.dp)
                            .align(Alignment.BottomStart)
                            .offset(x = (-50).dp, y = 50.dp)
                            .clip(CircleShape)
                            .background(HeroGlow)
                    )



                    Column(
                        modifier = Modifier
                            //.fillMaxSize()
                            .wrapContentHeight()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.Bottom,
                        horizontalAlignment = Alignment.Start
                    ) {

                        Spacer(modifier = Modifier.height(100.dp))
                        TagChip(text = eyebrow)

                        Spacer(Modifier.height(14.dp))

                        Text(
                            text = title,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = Color.White,
                                fontSize = 30.sp,
                                fontWeight = FontWeight.Bold,
                                lineHeight = 36.sp
                            )
                        )

                        if (tags.isNotEmpty()) {
                            Spacer(Modifier.height(2.dp))

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                tags.forEach {
                                    TagChip(
                                        text = it,
                                        contentColor = HeroGradientStart
                                    )
                                }
                            }
                        }

                    }
                }

            }
            DetailTopBar(
                title = null,
                onBackClick = {},
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 16.dp)
            )
        }
    }


@Preview(showBackground = true)
@Composable
private fun CourseHeroHeaderPreview() {
    SkillforgeTheme() {
        val listState = rememberLazyListState()
            CourseHeroHeader(
                eyebrow = "// kotlin",
                title = "Kotlin Fundamentals",
                tags = listOf("Kotlin", "Basics", "JVM"),
                listState = listState
            )


    }
}