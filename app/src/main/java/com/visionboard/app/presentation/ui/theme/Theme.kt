package com.visionboard.app.presentation.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Gold,
    secondary = GoldLight,
    tertiary = GoldPale,
    background = DeepDark,
    surface = DeepDark2,
    surfaceVariant = Surface,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    onPrimary = DeepDark,
    onSecondary = DeepDark,
    onTertiary = DeepDark,
    error = Color(0xFFFF6B6B),
    errorContainer = Color(0xFF8B0000)
)

@Composable
fun VisionBoardTheme(
    useDarkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = DarkColorScheme
    
    MaterialTheme(
        colorScheme = colorScheme,
        typography = VisionBoardTypography,
        shapes = VisionBoardShapes,
        content = content
    )
}
