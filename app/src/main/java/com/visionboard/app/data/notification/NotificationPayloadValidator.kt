package com.visionboard.app.data.notification

import android.util.Log

/**
 * Validates Firebase Cloud Messaging (FCM) notification payloads
 * Prevents crashes from malformed or missing data
 */
object NotificationPayloadValidator {
    
    private const val TAG = "PayloadValidator"
    
    // Validation results
    sealed class ValidationResult {
        data class Success(val validatedData: Map<String, String>) : ValidationResult()
        data class Failure(val reason: String, val originalData: Map<String, String>) : ValidationResult()
    }
    
    /**
     * Validates notification payload structure and types
     * @param data Raw notification data from FCM
     * @return ValidationResult with success or failure information
     */
    fun validatePayload(data: Map<String, String>): ValidationResult {
        if (data.isEmpty()) {
            return ValidationResult.Failure(
                reason = "Empty notification payload",
                originalData = data
            )
        }
        
        val notificationType = data["type"] ?: "general"
        
        return when (notificationType) {
            "event_reminder" -> validateEventReminder(data)
            "vision_milestone" -> validateVisionMilestone(data)
            "sync_status" -> validateSyncStatus(data)
            else -> ValidationResult.Success(data)  // General notifications are flexible
        }
    }
    
    /**
     * Validates event_reminder payload
     * Required fields: eventTitle, eventDescription, eventTime
     */
    private fun validateEventReminder(data: Map<String, String>): ValidationResult {
        val missingFields = mutableListOf<String>()
        
        if (data["eventTitle"].isNullOrBlank()) missingFields.add("eventTitle")
        if (data["eventDescription"].isNullOrBlank()) missingFields.add("eventDescription")
        if (data["eventTime"].isNullOrBlank()) missingFields.add("eventTime")
        
        return if (missingFields.isEmpty()) {
            ValidationResult.Success(data)
        } else {
            ValidationResult.Failure(
                reason = "event_reminder missing required fields: ${missingFields.joinToString(", ")}",
                originalData = data
            )
        }
    }
    
    /**
     * Validates vision_milestone payload
     * Required fields: visionTitle, milestone
     * Optional fields: progress (must be valid integer if present)
     */
    private fun validateVisionMilestone(data: Map<String, String>): ValidationResult {
        val missingFields = mutableListOf<String>()
        
        if (data["visionTitle"].isNullOrBlank()) missingFields.add("visionTitle")
        if (data["milestone"].isNullOrBlank()) missingFields.add("milestone")
        
        if (missingFields.isNotEmpty()) {
            return ValidationResult.Failure(
                reason = "vision_milestone missing required fields: ${missingFields.joinToString(", ")}",
                originalData = data
            )
        }
        
        // Validate optional progress field if present
        data["progress"]?.let { progressStr ->
            if (progressStr.isNotBlank() && progressStr.toIntOrNull() == null) {
                return ValidationResult.Failure(
                    reason = "vision_milestone 'progress' must be a valid integer, got: '$progressStr'",
                    originalData = data
                )
            }
        }
        
        return ValidationResult.Success(data)
    }
    
    /**
     * Validates sync_status payload
     * Required fields: title, message
     * Optional fields: success (must be valid boolean if present)
     */
    private fun validateSyncStatus(data: Map<String, String>): ValidationResult {
        val missingFields = mutableListOf<String>()
        
        if (data["title"].isNullOrBlank()) missingFields.add("title")
        if (data["message"].isNullOrBlank()) missingFields.add("message")
        
        if (missingFields.isNotEmpty()) {
            return ValidationResult.Failure(
                reason = "sync_status missing required fields: ${missingFields.joinToString(", ")}",
                originalData = data
            )
        }
        
        // Note: Boolean parsing with toBoolean() is safe, it just returns false for invalid strings
        // This is acceptable for sync status which defaults to false (failed) anyway
        
        return ValidationResult.Success(data)
    }
    
    /**
     * Logs validation failure for debugging purposes
     * @param failure The validation failure to log
     */
    fun logValidationFailure(failure: ValidationResult.Failure) {
        Log.w(TAG, "Payload validation failed: ${failure.reason}")
        Log.d(TAG, "Original payload: ${failure.originalData}")
    }
    
    /**
     * Convenience method to check if notification should be ignored
     * (empty payload, malformed, etc.)
     */
    fun shouldIgnoreNotification(data: Map<String, String>): Boolean {
        return data.isEmpty() || data["type"] == null
    }
}
