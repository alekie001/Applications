package com.visionboard.app.presentation.ui.events

import com.visionboard.app.presentation.ui.components.suggestedEventTime
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar

class EventTimesTest {

    private fun at(day: Int, hour: Int, minute: Int = 0) = Calendar.getInstance().apply {
        clear()
        set(2026, Calendar.JUNE, day, hour, minute)
    }.timeInMillis

    @Test
    fun aNewEventStartsAtTheNextHourOfTheChosenDay() {
        assertEquals(at(10, 15), suggestedEventTime(dayStart = at(10, 0), now = at(10, 14, 20)))
        assertEquals(at(12, 15), suggestedEventTime(dayStart = at(12, 0), now = at(10, 14, 20)))
        assertEquals(at(10, 15), suggestedEventTime(dayStart = at(8, 0), now = at(10, 14, 20)))
    }

    @Test
    fun pastEventsAreTheOnesBeforeToday() {
        assertEquals(listOf(5L, 9L), timesBefore(listOf(9L, 10L, 5L), dayStart = 10L) { it })
    }
}
