package com.visionboard.app

import com.visionboard.app.data.notification.NotificationPayloadValidator
import org.junit.Assert.assertTrue
import org.junit.Test

class NotificationPayloadValidatorTest {

    @Test
    fun validatesEventReminderPayload() {
        val payload = mapOf(
            "type" to "event_reminder",
            "eventTitle" to "Doctor Appointment",
            "eventDescription" to "Don't forget your checkup",
            "eventTime" to "Tomorrow 10:00"
        )

        val result = NotificationPayloadValidator.validatePayload(payload)

        assertTrue(result is NotificationPayloadValidator.ValidationResult.Success)
    }

    @Test
    fun rejectsMissingRequiredFields() {
        val payload = mapOf(
            "type" to "event_reminder",
            "eventDescription" to "Missing title"
        )

        val result = NotificationPayloadValidator.validatePayload(payload)

        assertTrue(result is NotificationPayloadValidator.ValidationResult.Failure)
    }
}
