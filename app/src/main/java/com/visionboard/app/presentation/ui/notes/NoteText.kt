package com.visionboard.app.presentation.ui.notes

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private fun rows(content: String) = content.lines().map { it.trim() }.filter { it.isNotEmpty() }

/** A note has no separate title: its first line is one. */
fun noteTitle(content: String): String = rows(content).firstOrNull().orEmpty()

fun noteLines(content: String): List<String> {
    val rows = rows(content)
    return if (rows.size > 1) rows.drop(1) else rows
}

fun matches(content: String, query: String): Boolean = content.contains(query.trim(), ignoreCase = true)

fun noteDate(time: Long, now: Long): String {
    fun day(millis: Long) = Calendar.getInstance().apply { timeInMillis = millis }
        .let { it.get(Calendar.YEAR) to it.get(Calendar.DAY_OF_YEAR) }
    val yesterday = Calendar.getInstance().apply { timeInMillis = now; add(Calendar.DAY_OF_MONTH, -1) }
    fun format(pattern: String) = SimpleDateFormat(pattern, Locale.US).format(time)
    return when (day(time)) {
        day(now) -> "Today • ${format("h:mm a")}"
        day(yesterday.timeInMillis) -> "Yesterday"
        else -> format("MMM d")
    }
}
