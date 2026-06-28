package com.amit_kundu_io.skillforge

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.amit_kundu_io.coretheme.theme.SkillforgeTheme
import com.amit_kundu_io.course.presentation.course_screen.CourseRootScreen
import com.amit_kundu_io.home.presentation.home_screen.HomeScreenRootScreen
import com.amit_kundu_io.skillforge.root_navigation.RootNavigation

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SkillforgeTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Box(Modifier
                        .fillMaxSize()
                        .padding(innerPadding)) {
                        //HomeScreenRootScreen()

                        RootNavigation()
                    }
                }
            }
        }
    }
}

