package com.visionboard.app.notifications

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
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
    fun appStartOnlyRestoresRemindersThatAreStillAhead() {
        assertTrue(shouldRestore(now + 60 * minute, 15, completed = false, now = now))
        // Already inside the window: restoring would repeat the notification on every launch.
        assertFalse(shouldRestore(now + 5 * minute, 15, completed = false, now = now))
        assertFalse(shouldRestore(now - minute, 15, completed = false, now = now))
        assertFalse(shouldRestore(now + 60 * minute, 15, completed = true, now = now))
    }

    @Test
    fun pastEventGetsNoReminder() {
        assertNull(reminderTriggerAt(now - minute, 15, now))
        assertNull(reminderTriggerAt(now, 15, now))
    }
}
