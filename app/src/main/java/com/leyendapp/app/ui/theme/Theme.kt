package com.leyendapp.app.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LeyendAppColorScheme = lightColorScheme(
    primary = PurpleMid,
    onPrimary = White,
    primaryContainer = PurpleSurface,
    onPrimaryContainer = PurpleDark,
    secondary = Gold,
    onSecondary = PurpleDark,
    secondaryContainer = GoldLight,
    onSecondaryContainer = PurpleDark,
    background = White,
    onBackground = TextDark,
    surface = White,
    onSurface = TextDark,
    surfaceVariant = SurfaceLight,
    onSurfaceVariant = TextMuted,
    outline = BorderLight,
)

@Composable
fun LeyendAppTheme(content: @Composable () -> Unit) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = PurpleDark.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }
    MaterialTheme(
        colorScheme = LeyendAppColorScheme,
        typography = Typography,
        content = content
    )
}