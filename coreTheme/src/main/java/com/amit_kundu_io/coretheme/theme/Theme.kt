package com.amit_kundu_io.coretheme.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val AppLightColorScheme = lightColorScheme(
    primary = TealPrimary,
    onPrimary = OnPrimary,
    primaryContainer = TealPrimaryContainer,
    onPrimaryContainer = TealPrimaryDark,
    background = Background,
    onBackground = TextPrimary,
    surface = Surface,
    onSurface = TextPrimary,
    surfaceVariant = Locked,
    onSurfaceVariant = TextSecondary,
    outline = Divider,
    error = ErrorRed
)

/**
 * Wrap any screen/preview in this. Dark theme currently falls back to the
 * same light palette — swap in a real dark ColorScheme here when needed.
 */
@Composable
fun SkillforgeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    AndroidSystemBars()
    val colorScheme = AppLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}


@Composable
fun AndroidSystemBars() {
    val view = LocalView.current
    val isDark = false// isSystemInDarkTheme()

    SideEffect {
        val window = (view.context as Activity).window

        window.statusBarColor =
            if (isDark) Color.Black.toArgb() else Color.White.toArgb()

        WindowCompat.getInsetsController(window, view)
            .isAppearanceLightStatusBars = !isDark
    }
}

