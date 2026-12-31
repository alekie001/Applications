package com.visionboard.app.presentation.ui.events

/** Where circles sit across the width: up to the right, then back, so any number stays on screen. */
private val Fractions = listOf(0.2f, 0.36f, 0.64f, 0.8f, 0.64f, 0.36f)

fun stairFraction(index: Int): Float = Fractions[index % Fractions.size]

/** Empty steps fill the picture until there are enough events. */
fun stairCount(events: Int): Int = maxOf(events, 4)

fun <T> timesFrom(items: List<T>, dayStart: Long, time: (T) -> Long): List<T> =
    items.filter { time(it) >= dayStart }.sortedBy(time)

fun <T> timesBefore(items: List<T>, dayStart: Long, time: (T) -> Long): List<T> =
    items.filter { time(it) < dayStart }.sortedBy(time)
