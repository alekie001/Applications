package com.visionboard.app.presentation.ui.theme

import android.content.Context
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.visionboard.app.utils.PreferenceManager

enum class Appearance(val label: String) {
    SYSTEM("Same as phone"), LIGHT("Light"), DARK("Dark"), READING("Reading");

    fun colors(phoneIsDark: Boolean): AppColors = when (this) {
        SYSTEM -> if (phoneIsDark) DarkColors else LightColors
        LIGHT -> LightColors
        DARK -> DarkColors
        READING -> ReadingColors
    }

    companion object {
        fun from(name: String?): Appearance = entries.firstOrNull { it.name == name } ?: SYSTEM
    }
}

/** The appearance in use, shared by every window of the app. Load it before drawing anything. */
object CurrentAppearance {
    var value by mutableStateOf(Appearance.SYSTEM)
        private set

    fun load(context: Context) {
        value = Appearance.from(PreferenceManager(context).appearance)
    }

    fun change(context: Context, appearance: Appearance) {
        value = appearance
        PreferenceManager(context).appearance = appearance.name
    }

    val colors: AppColors @Composable get() = value.colors(isSystemInDarkTheme())
}
