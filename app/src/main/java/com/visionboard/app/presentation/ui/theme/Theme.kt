package com.visionboard.app.presentation.ui.theme

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

private val Colors = lightColorScheme(
    primary = BrandGreen,
    onPrimary = White,
    primaryContainer = GreenTint,
    onPrimaryContainer = Ink,
    secondary = GreenDark,
    onSecondary = White,
    secondaryContainer = GreenTint,
    onSecondaryContainer = Ink,
    tertiary = GreenDeep,
    onTertiary = White,
    background = White,
    onBackground = Ink,
    surface = White,
    onSurface = Ink,
    surfaceVariant = GreenWash,
    onSurfaceVariant = InkMuted,
    surfaceContainer = GreenWash,
    surfaceContainerHigh = GreenWash,
    surfaceContainerHighest = GreenTint,
    outline = GreenSoft,
    error = ErrorRed
)

/** The app is light only. The Surface paints the background and sets the default text colour. */
@Composable
fun VisionBoardTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = Colors,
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
