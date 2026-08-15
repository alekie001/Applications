package com.visionboard.app.notifications

import android.util.Log
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.visionboard.app.data.notification.NotificationPayloadValidator
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class VisionBoardMessagingService : FirebaseMessagingService() {
    
    @Inject
    lateinit var notificationService: NotificationService
    
    @Inject
    lateinit var analyticsLogger: NotificationAnalyticsLogger
    
    companion object {
        private const val TAG = "VisionBoardMessaging"
        
        @JvmStatic
        fun subscribeToEventReminders() {
            subscribeToEventReminders(null)
        }

        @JvmStatic
        fun subscribeToEventReminders(analyticsLogger: NotificationAnalyticsLogger?) {
            FirebaseMessaging.getInstance().subscribeToTopic("event_reminders")
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        Log.d(TAG, "Subscribed to event_reminders topic")
                        analyticsLogger?.logTopicSubscription("event_reminders", true)
                    } else {
                        Log.e(TAG, "Failed to subscribe to event_reminders topic", task.exception)
                        analyticsLogger?.logTopicSubscription("event_reminders", false)
                    }
                }
        }
        
        @JvmStatic
        fun subscribeToVisionUpdates() {
            subscribeToVisionUpdates(null)
        }

        @JvmStatic
        fun subscribeToVisionUpdates(analyticsLogger: NotificationAnalyticsLogger?) {
            FirebaseMessaging.getInstance().subscribeToTopic("vision_updates")
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        Log.d(TAG, "Subscribed to vision_updates topic")
                        analyticsLogger?.logTopicSubscription("vision_updates", true)
                    } else {
                        Log.e(TAG, "Failed to subscribe to vision_updates topic", task.exception)
                        analyticsLogger?.logTopicSubscription("vision_updates", false)
                    }
                }
        }
        
        @JvmStatic
        fun subscribeToSyncStatus() {
            subscribeToSyncStatus(null)
        }

        @JvmStatic
        fun subscribeToSyncStatus(analyticsLogger: NotificationAnalyticsLogger?) {
            FirebaseMessaging.getInstance().subscribeToTopic("sync_status")
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        Log.d(TAG, "Subscribed to sync_status topic")
                        analyticsLogger?.logTopicSubscription("sync_status", true)
                    } else {
                        Log.e(TAG, "Failed to subscribe to sync_status topic", task.exception)
                        analyticsLogger?.logTopicSubscription("sync_status", false)
                    }
                }
        }
        
        @JvmStatic
        fun unsubscribeFromEventReminders() {
            FirebaseMessaging.getInstance().unsubscribeFromTopic("event_reminders")
        }
        
        @JvmStatic
        fun unsubscribeFromVisionUpdates() {
            FirebaseMessaging.getInstance().unsubscribeFromTopic("vision_updates")
        }
        
        @JvmStatic
        fun unsubscribeFromSyncStatus() {
            FirebaseMessaging.getInstance().unsubscribeFromTopic("sync_status")
        }
    }
    
    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        Log.d(TAG, "Message received from: ${remoteMessage.from}")
        
        // Handle notification payload
        remoteMessage.notification?.let { notification ->
            handleNotification(notification)
        }
        
        // Handle data payload
        if (remoteMessage.data.isNotEmpty()) {
            handleData(remoteMessage.data)
        }
    }
    
    override fun onNewToken(token: String) {
        Log.d(TAG, "Refreshed token: $token")
        
        // Auto-subscribe to all notification topics when token is refreshed
        subscribeToEventReminders(analyticsLogger)
        subscribeToVisionUpdates(analyticsLogger)
        subscribeToSyncStatus(analyticsLogger)
        
        Log.d(TAG, "Auto-subscribed to all notification topics")
    }
    
    private fun handleNotification(notification: RemoteMessage.Notification) {
        val title = notification.title ?: "VisionBoard+"
        val body = notification.body ?: ""
        
        notificationService.showGeneralNotification(title, body)
    }
    
    private fun handleData(data: Map<String, String>) {
        val notificationType = data["type"] ?: "general"
        
        // Validate payload structure before processing
        val validationResult = NotificationPayloadValidator.validatePayload(data)
        
        if (validationResult is NotificationPayloadValidator.ValidationResult.Failure) {
            Log.e(TAG, "Invalid notification payload: ${validationResult.reason}")
            analyticsLogger.logValidationFailure(notificationType, validationResult.reason)
            // Show error notification so user knows something went wrong
            notificationService.showGeneralNotification(
                "Notification Error",
                "Failed to process notification. Please try again later."
            )
            return
        }
        
        // Payload is valid, proceed with handling
        when (notificationType) {
            "event_reminder" -> {
                val eventTitle = data["eventTitle"] ?: "Event Reminder"
                val eventDescription = data["eventDescription"] ?: "You have an upcoming event"
                val eventTime = data["eventTime"] ?: "Soon"
                
                notificationService.showEventReminder(
                    eventTitle = eventTitle,
                    eventDescription = eventDescription,
                    eventTime = eventTime,
                    groupKey = "event_reminders"
                )
                analyticsLogger.logNotificationReceived(
                    notificationType = "event_reminder",
                    title = eventTitle,
                    isValidated = true
                )
            }
            
            "vision_milestone" -> {
                val visionTitle = data["visionTitle"] ?: "Vision"
                val milestone = data["milestone"] ?: "You've reached a milestone!"
                val progress = data["progress"]?.toIntOrNull() ?: 0
                
                notificationService.showVisionMilestone(
                    visionTitle = visionTitle,
                    milestone = milestone,
                    progress = progress,
                    groupKey = "vision_updates"
                )
                analyticsLogger.logNotificationReceived(
                    notificationType = "vision_milestone",
                    title = visionTitle,
                    isValidated = true
                )
            }
            
            "sync_status" -> {
                val title = data["title"] ?: "Sync Update"
                val message = data["message"] ?: "Your data has been synchronized"
                val isSuccess = data["success"]?.toBoolean() ?: true
                
                notificationService.showSyncStatus(
                    title = title,
                    message = message,
                    isSuccess = isSuccess
                )
                analyticsLogger.logNotificationReceived(
                    notificationType = "sync_status",
                    title = title,
                    isValidated = true
                )
            }
            
            else -> {
                val title = data["title"] ?: "VisionBoard+"
                val message = data["message"] ?: "You have a new notification"
                
                notificationService.showGeneralNotification(
                    title = title,
                    message = message
                )
                analyticsLogger.logNotificationReceived(
                    notificationType = "general",
                    title = title,
                    isValidated = true
                )
            }
        }
    }
}
