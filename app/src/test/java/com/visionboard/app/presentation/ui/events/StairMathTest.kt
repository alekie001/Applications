package com.visionboard.app.presentation.ui.events

import org.junit.Assert.assertEquals
import org.junit.Test

class StairMathTest {

    @Test
    fun stepsClimbToTheRightAndThenTurnBack() {
        assertEquals(
            listOf(0.2f, 0.36f, 0.64f, 0.8f, 0.64f, 0.36f, 0.2f, 0.36f),
            (0..7).map(::stairFraction)
        )
    }

    @Test
    fun showsEventsFromTheChosenDayOnwardEarliestFirst() {
        assertEquals(listOf(100L, 150L, 300L), timesFrom(listOf(300L, 99L, 150L, 100L), dayStart = 100L) { it })
    }

    @Test
    fun alwaysDrawsAtLeastFourSteps() {
        assertEquals(4, stairCount(0))
        assertEquals(4, stairCount(3))
        assertEquals(6, stairCount(6))
    }
}
