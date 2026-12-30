package com.visionboard.app.presentation.ui.theme

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Gold,
    secondary = GoldLight,
    tertiary = GoldPale,
    background = DeepDark,
    surface = DeepDark2,
    surfaceVariant = SurfaceBlue,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    onPrimary = DeepDark,
    onSecondary = DeepDark,
    onTertiary = DeepDark,
    error = Color(0xFFFF6B6B),
    errorContainer = Color(0xFF8B0000)
)

/** The app is dark only. The Surface paints the background and sets the default text colour. */
@Composable
fun VisionBoardTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = VisionBoardTypography,
        shapes = VisionBoardShapes
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
            content = content
        )
    }
}
