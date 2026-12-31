package com.visionboard.app.data.local

import android.content.Context

/** What is painted behind the vision board. */
sealed class BoardBackground {
    /** A gradient of two ARGB colours; the same colour twice is a solid fill. */
    data class Colors(val top: Long, val bottom: Long) : BoardBackground()

    data class Image(val path: String) : BoardBackground()

    fun encode(): String = when (this) {
        is Colors -> "colors|${top.toString(16)}|${bottom.toString(16)}"
        is Image -> "image|$path"
    }

    companion object {
        val Default = Colors(0xFF43B02A, 0xFF1E6B12)

        fun decode(text: String?): BoardBackground {
            val (kind, value) = text?.split('|', limit = 2)?.takeIf { it.size == 2 } ?: return Default
            return when (kind) {
                "image" -> if (value.isEmpty()) Default else Image(value)
                "colors" -> {
                    val colors = value.split('|').mapNotNull { it.toLongOrNull(16) }
                    if (colors.size == 2) Colors(colors[0], colors[1]) else Default
                }
                else -> Default
            }
        }
    }
}

class BoardBackgroundStore(context: Context) {
    private val preferences = context.getSharedPreferences("vision_board", Context.MODE_PRIVATE)

    fun load(): BoardBackground = BoardBackground.decode(preferences.getString("background", null))

    fun save(background: BoardBackground) {
        preferences.edit().putString("background", background.encode()).apply()
    }
}
