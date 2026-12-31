package com.visionboard.app.presentation.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

// Safaricom green and white. These stay the same in every appearance.
val BrandGreen = Color(0xFF43B02A)
val GreenDark = Color(0xFF2A7A1A)
val GreenDeep = Color(0xFF1E6B12)
val GreenSoft = Color(0xFF8FD17C)
val GreenPale = Color(0xFFDDF2D6)
val GreenLeaf = Color(0xFF6CC255)
val GreenForest = Color(0xFF3C8D5A)
val White = Color(0xFFFFFFFF)
/** Dark text for anything that is always light, such as a note's coloured tab. */
val InkOnLight = Color(0xFF14301A)

/** The colours that change with the appearance chosen in Settings. */
data class AppColors(
    val isDark: Boolean,
    val page: Color,
    val card: Color,
    val popup: Color,
    val highlight: Color,
    val line: Color,
    val ink: Color,
    val inkMuted: Color,
    val accent: Color,
    val onAccent: Color,
    val error: Color,
    val loginText: Color,
    val loginField: Color
)

val LightColors = AppColors(
    isDark = false,
    page = White,
    card = Color(0xFFF2FAEF),
    popup = White,
    highlight = GreenPale,
    line = Color(0xFFC4E5BA),
    ink = InkOnLight,
    inkMuted = Color(0xFF5B7060),
    accent = GreenDark,
    onAccent = White,
    error = Color(0xFFC62828),
    loginText = Color(0xFF2E5E3B),
    loginField = Color(0xFFDAE5DF)
)

val DarkColors = AppColors(
    isDark = true,
    page = Color(0xFF0F1A12),
    card = Color(0xFF1A281D),
    // Lighter than the page, which shadows can't set apart in the dark.
    popup = Color(0xFF223227),
    highlight = Color(0xFF2A4630),
    line = Color(0xFF3A5A40),
    ink = Color(0xFFE6F0E6),
    inkMuted = Color(0xFFA9BBAB),
    accent = GreenSoft,
    onAccent = Color(0xFF0D2A10),
    error = Color(0xFFFF9A90),
    loginText = Color(0xFFB4DBBF),
    loginField = Color(0xFF223227)
)

/** A warm cream page with softer contrast, for reading. */
val ReadingColors = AppColors(
    isDark = false,
    page = Color(0xFFFAF3E3),
    card = Color(0xFFF1E7CF),
    popup = Color(0xFFFAF3E3),
    highlight = Color(0xFFDFE3C2),
    line = Color(0xFFCDD0A4),
    ink = Color(0xFF3B3428),
    inkMuted = Color(0xFF675C49),
    accent = Color(0xFF3F6B2E),
    onAccent = Color(0xFFFFFDF5),
    error = Color(0xFFA32E26),
    loginText = Color(0xFF3D5A34),
    loginField = Color(0xFFEBE0C6)
)

val LocalAppColors = staticCompositionLocalOf { LightColors }

val Page: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.page
val Popup: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.popup
val GreenWash: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.card
val GreenTint: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.highlight
val GreenLine: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.line
val Ink: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.ink
val InkMuted: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.inkMuted
/** Text and icons that can be tapped, and the fill of chosen items with [OnAccent] on top. */
val Accent: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.accent
val OnAccent: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.onAccent
val ErrorRed: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.error

/** Dark or white, whichever is easier to read on [background]. */
fun readableOn(background: Color): Color = if (background.luminance() > 0.23f) InkOnLight else White
