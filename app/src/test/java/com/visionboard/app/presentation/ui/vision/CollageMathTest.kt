package com.visionboard.app.presentation.ui.vision

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CollageMathTest {

    private fun rowSizes(slots: List<Slot>) = slots.groupBy { it.row }.map { it.value.size }

    @Test
    fun emptyBoardShowsTheFullPattern() {
        assertEquals(listOf(1, 2, 1, 2, 1), rowSizes(collageSlots(0, narrow = 1)))
    }

    @Test
    fun aFullPatternStillLeavesRoomToAdd() {
        val slots = collageSlots(7, narrow = 1)

        assertEquals(listOf(1, 2, 1, 2, 1, 2), rowSizes(slots))
    }

    @Test
    fun wideScreensUseRowsOfTwoAndThree() {
        assertEquals(listOf(2, 3, 2, 3, 2), rowSizes(collageSlots(3, narrow = 2)))
    }

    @Test
    fun rowsAreCentred() {
        val slots = collageSlots(0, narrow = 1)

        assertEquals(listOf(0f), slots.filter { it.row == 0 }.map { it.column })
        assertEquals(listOf(-0.5f, 0.5f), slots.filter { it.row == 1 }.map { it.column })
    }

    @Test
    fun manyItemsAllGetASlot() {
        assertTrue(collageSlots(50, narrow = 1).size > 50)
    }

    @Test
    fun diamondFitsTheWidthAndShortScreens() {
        assertEquals(200f, diamondSize(400f, 800f, narrow = 1), 0.01f)
        assertEquals(180f, diamondSize(800f, 300f, narrow = 2), 0.01f)
    }

    @Test
    fun scrollSettlesOnTheNearestRow() {
        assertEquals(200, snapTarget(240, step = 100f, max = 1000))
        assertEquals(300, snapTarget(260, step = 100f, max = 1000))
    }

    @Test
    fun theEndOfTheBoardStaysReachable() {
        assertEquals(430, snapTarget(425, step = 100f, max = 430))
    }

    @Test
    fun tiltGrowsFromTheCentreAndIsCapped() {
        assertEquals(0f, tiltDegrees(0f, 400f), 0.01f)
        assertEquals(4f, tiltDegrees(200f, 400f), 0.01f)
        assertEquals(-8f, tiltDegrees(-900f, 400f), 0.01f)
    }
}
