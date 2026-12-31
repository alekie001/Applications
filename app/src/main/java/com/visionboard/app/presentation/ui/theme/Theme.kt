package com.visionboard.app.presentation.ui.theme

import android.view.Window
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.view.WindowCompat

private fun AppColors.toScheme(): ColorScheme = (if (isDark) darkColorScheme() else lightColorScheme()).copy(
    primary = accent,
    onPrimary = onAccent,
    primaryContainer = highlight,
    onPrimaryContainer = ink,
    secondary = accent,
    onSecondary = onAccent,
    secondaryContainer = highlight,
    onSecondaryContainer = ink,
    tertiary = accent,
    onTertiary = onAccent,
    background = page,
    onBackground = ink,
    surface = page,
    onSurface = ink,
    surfaceVariant = card,
    onSurfaceVariant = inkMuted,
    surfaceContainerLowest = page,
    surfaceContainerLow = card,
    surfaceContainer = card,
    surfaceContainerHigh = popup,
    surfaceContainerHighest = highlight,
    outline = if (isDark) inkMuted else GreenSoft,
    outlineVariant = line,
    error = error,
    onError = page
)

/** The Surface paints the background and sets the default text colour. */
@Composable
fun VisionBoardTheme(content: @Composable () -> Unit) {
    val colors = CurrentAppearance.colors
    SystemBarIcons(dark = !colors.isDark)
    CompositionLocalProvider(LocalAppColors provides colors) {
        MaterialTheme(
            colorScheme = colors.toScheme(),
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
}

/** Keeps the clock and battery readable, in the app's window or the dialog this is drawn in. */
@Composable
private fun SystemBarIcons(dark: Boolean) {
    val view = LocalView.current
    val activity = LocalActivity.current
    SideEffect {
        val window: Window = (view.parent as? DialogWindowProvider)?.window ?: activity?.window ?: return@SideEffect
        WindowCompat.getInsetsController(window, view).apply {
            isAppearanceLightStatusBars = dark
            isAppearanceLightNavigationBars = dark
        }
    }
}
