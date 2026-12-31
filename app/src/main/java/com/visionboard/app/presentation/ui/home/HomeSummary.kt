package com.visionboard.app.presentation.ui.home

/* The one-line previews on Home, written from what each page actually holds. */

fun visionSummary(titles: List<String>): String = when (titles.size) {
    0 -> "Add your first dream and watch your board come alive."
    1 -> "1 dream on your board: ${titles[0]}."
    else -> "${titles.size} dreams on your board, including ${titles[0]}."
}

fun eventSummary(nextTitle: String?, nextDay: String?): String =
    if (nextTitle == null) "Nothing planned yet. Add your next step."
    else "Next up: $nextTitle, $nextDay."

/** [titles] are newest first. */
fun noteSummary(titles: List<String>): String = when (titles.size) {
    0 -> "No notes yet. Jot down your first thought."
    1 -> "1 note. Latest: ${titles[0]}."
    else -> "${titles.size} notes. Latest: ${titles[0]}."
}
