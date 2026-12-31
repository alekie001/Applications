package com.visionboard.app.workers

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class DailyTimeTest {

    private fun at(hour: Int, minute: Int) = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        clear()
        set(2026, Calendar.DECEMBER, 31, hour, minute)
    }

    @Test
    fun waitsForTheNextTimeTheClockShowsThatHour() {
        assertEquals(30 * 60_000L, delayUntilHour(7, at(6, 30)))
        assertEquals(24 * 3_600_000L, delayUntilHour(7, at(7, 0)))
        assertEquals(23 * 3_600_000L, delayUntilHour(7, at(8, 0)))
    }
}
