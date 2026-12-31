package com.visionboard.app.presentation.util

private fun words(name: String) = name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }

/** "Good morning, Amina", or without the name when there is none. [hour] is 0 to 23. */
fun greeting(hour: Int, name: String): String {
    val time = when {
        hour < 12 -> "Good morning"
        hour < 17 -> "Good afternoon"
        else -> "Good evening"
    }
    return words(name).firstOrNull()?.let { "$time, $it" } ?: time
}

fun initials(name: String): String =
    words(name).take(2).joinToString("") { it.take(1).uppercase() }
