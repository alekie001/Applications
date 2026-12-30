package com.visionboard.app.notifications

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ReminderTimeTest {

    private val now = 10_000_000L
    private val minute = 60_000L

    @Test
    fun futureEventFiresTheChosenMinutesBefore() {
        assertEquals(now + 45 * minute, reminderTriggerAt(now + 60 * minute, 15, now))
    }

    @Test
    fun eventInsideTheReminderWindowFiresNow() {
        assertEquals(now, reminderTriggerAt(now + 5 * minute, 15, now))
    }

    @Test
    fun pastEventGetsNoReminder() {
        assertNull(reminderTriggerAt(now - minute, 15, now))
        assertNull(reminderTriggerAt(now, 15, now))
    }
}
