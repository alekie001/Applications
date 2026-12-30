package com.visionboard.app.presentation.ui.vision

import kotlin.math.abs
import kotlin.math.min
import kotlin.math.roundToInt

/** A diamond position: [column] is in diamond widths from the middle of the screen. */
data class Slot(val row: Int, val column: Float)

private const val MAX_TILT = 8f

/**
 * Rows alternate between [narrow] and narrow + 1 diamonds. Only whole rows are returned,
 * with room for every item and at least one empty "add" diamond.
 */
fun collageSlots(itemCount: Int, narrow: Int, minRows: Int = 5): List<Slot> {
    val slots = mutableListOf<Slot>()
    var row = 0
    while (row < minRows || slots.size <= itemCount) {
        val count = if (row % 2 == 0) narrow else narrow + 1
        repeat(count) { slots += Slot(row, it - (count - 1) / 2f) }
        row++
    }
    return slots
}

/** Diagonal of a diamond: fits the widest row, and never outgrows a short screen. */
fun diamondSize(width: Float, height: Float, narrow: Int): Float =
    min(width / (narrow + 1), height * 0.6f)

/** Where scrolling should settle: the nearest row, or the very end if that is closer. */
fun snapTarget(value: Int, step: Float, max: Int): Int {
    if (step <= 0f) return value
    val row = ((value / step).roundToInt() * step).roundToInt().coerceIn(0, max)
    return if (abs(max - value) < abs(row - value)) max else row
}

fun tiltDegrees(offsetFromCentre: Float, halfViewport: Float): Float =
    if (halfViewport <= 0f) 0f else (offsetFromCentre / halfViewport).coerceIn(-1f, 1f) * MAX_TILT
