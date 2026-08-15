package com.visionboard.app.notifications

import android.util.Log
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.analytics.logEvent
import dagger.hilt.android.qualifiers.ApplicationContext
import android.content.Context
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Logs notification-related events to Firebase Analytics
 * Enables tracking of notification effectiveness and user engagement
 */
@Singleton
class NotificationAnalyticsLogger @Inject constructor(
    @ApplicationContext private val context: Context
) {
    
    private val firebaseAnalytics = FirebaseAnalytics.getInstance(context)
    
    // Event names
    companion object {
        private const val TAG = "NotificationAnalytics"
        const val EVENT_NOTIFICATION_RECEIVED = "notification_received"
        const val EVENT_NOTIFICATION_OPENED = "notification_opened"
        const val EVENT_NOTIFICATION_DISMISSED = "notification_dismissed"
        
        // Parameter names
        const val PARAM_TYPE = "type"
        const val PARAM_TITLE = "title"
        const val PARAM_TIMESTAMP = "timestamp"
        const val PARAM_VALIDATION_RESULT = "validation_result"
        const val PARAM_SCREEN_ROUTE = "screen_route"
    }
    
    /**
     * Logs when a notification is received from FCM
     * @param notificationType Type of notification (event_reminder, vision_milestone, etc.)
     * @param title Title/subject of the notification
     * @param isValidated Whether the payload passed validation
     */
    fun logNotificationReceived(
        notificationType: String,
        title: String,
        isValidated: Boolean = true
    ) {
        try {
            firebaseAnalytics.logEvent(EVENT_NOTIFICATION_RECEIVED) {
                param(PARAM_TYPE, notificationType)
                param(PARAM_TITLE, truncateValue(title, 100))
                param(PARAM_TIMESTAMP, System.currentTimeMillis())
                param(PARAM_VALIDATION_RESULT, if (isValidated) "valid" else "invalid")
            }
            Log.d(TAG, "Logged notification_received: type=$notificationType, title=$title")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to log notification_received", e)
        }
    }
    
    /**
     * Logs when a notification is opened/tapped by the user
     * @param notificationType Type of notification that was opened
     * @param title Title of the notification
     * @param screenRoute Route/destination the notification navigated to
     */
    fun logNotificationOpened(
        notificationType: String,
        title: String,
        screenRoute: String? = null
    ) {
        try {
            firebaseAnalytics.logEvent(EVENT_NOTIFICATION_OPENED) {
                param(PARAM_TYPE, notificationType)
                param(PARAM_TITLE, truncateValue(title, 100))
                param(PARAM_TIMESTAMP, System.currentTimeMillis())
                if (screenRoute != null) {
                    param(PARAM_SCREEN_ROUTE, screenRoute)
                }
            }
            Log.d(TAG, "Logged notification_opened: type=$notificationType, route=$screenRoute")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to log notification_opened", e)
        }
    }
    
    /**
     * Logs when a notification is dismissed/swiped away by the user
     * @param notificationType Type of notification that was dismissed
     * @param title Title of the notification
     */
    fun logNotificationDismissed(
        notificationType: String,
        title: String
    ) {
        try {
            firebaseAnalytics.logEvent(EVENT_NOTIFICATION_DISMISSED) {
                param(PARAM_TYPE, notificationType)
                param(PARAM_TITLE, truncateValue(title, 100))
                param(PARAM_TIMESTAMP, System.currentTimeMillis())
            }
            Log.d(TAG, "Logged notification_dismissed: type=$notificationType")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to log notification_dismissed", e)
        }
    }
    
    /**
     * Logs when a notification payload validation fails
     * Helps identify problematic notification sources
     * @param notificationType Type of notification
     * @param validationError Description of the validation error
     */
    fun logValidationFailure(
        notificationType: String,
        validationError: String
    ) {
        try {
            firebaseAnalytics.logEvent("notification_validation_failed") {
                param(PARAM_TYPE, notificationType)
                param("error_message", truncateValue(validationError, 100))
                param(PARAM_TIMESTAMP, System.currentTimeMillis())
            }
            Log.w(TAG, "Logged validation failure: type=$notificationType, error=$validationError")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to log validation failure", e)
        }
    }
    
    /**
     * Logs topic subscription events
     * Helps track notification subscription success
     */
    fun logTopicSubscription(topicName: String, success: Boolean) {
        try {
            firebaseAnalytics.logEvent("topic_subscription") {
                param("topic_name", topicName)
                param("success", if (success) "yes" else "no")
                param(PARAM_TIMESTAMP, System.currentTimeMillis())
            }
            Log.d(TAG, "Logged topic subscription: topic=$topicName, success=$success")
        } catch (e: Exception) {
            Log.e(TAG, "Failed to log topic subscription", e)
        }
    }
    
    /**
     * Truncates string values for Firebase Analytics
     * Firebase has limits on parameter value length
     * @param value Value to truncate
     * @param maxLength Maximum allowed length
     * @return Truncated value
     */
    private fun truncateValue(value: String, maxLength: Int): String {
        return if (value.length > maxLength) {
            value.substring(0, maxLength) + "..."
        } else {
            value
        }
    }
}
