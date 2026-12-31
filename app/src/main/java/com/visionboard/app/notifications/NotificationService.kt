package com.visionboard.app.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import com.visionboard.app.MainActivity
import com.visionboard.app.R
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationService @Inject constructor(
    private val context: Context
) {
    
    companion object {
        const val EVENT_REMINDER_CHANNEL_ID = "event_reminders"
        const val VISION_MILESTONE_CHANNEL_ID = "vision_milestones"
        const val SYNC_STATUS_CHANNEL_ID = "sync_status"
        const val GENERAL_CHANNEL_ID = "general"
    }
    
    init {
        createNotificationChannels()
    }
    
    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            
            // Event Reminders Channel
            val eventChannel = NotificationChannel(
                EVENT_REMINDER_CHANNEL_ID,
                "Event Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifications for upcoming events and deadlines"
                enableVibration(true)
                setShowBadge(true)
            }
            notificationManager.createNotificationChannel(eventChannel)
            
            // Vision Milestones Channel
            val visionChannel = NotificationChannel(
                VISION_MILESTONE_CHANNEL_ID,
                "Vision Milestones",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Notifications for vision progress and milestones"
                enableVibration(false)
                setShowBadge(true)
            }
            notificationManager.createNotificationChannel(visionChannel)
            
            // Sync Status Channel
            val syncChannel = NotificationChannel(
                SYNC_STATUS_CHANNEL_ID,
                "Sync Status",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Notifications for data synchronization status"
                enableVibration(false)
                setShowBadge(false)
            }
            notificationManager.createNotificationChannel(syncChannel)
            
            // General Channel
            val generalChannel = NotificationChannel(
                GENERAL_CHANNEL_ID,
                "General",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "General notifications from VisionBoard+"
                enableVibration(false)
                setShowBadge(true)
            }
            notificationManager.createNotificationChannel(generalChannel)
        }
    }
    
    fun showEventReminder(
        eventTitle: String,
        eventDescription: String,
        eventTime: String,
        groupKey: String = "event_reminders"
    ) {
        val notificationId = eventTitle.hashCode()
        val pendingIntent = createPendingIntent(
            requestCode = notificationId,
            destination = "events",
            notificationType = "event_reminder",
            title = eventTitle
        )
        
        val notification = NotificationCompat.Builder(context, EVENT_REMINDER_CHANNEL_ID)
            .setContentTitle(eventTitle)
            .setContentText(eventDescription)
            .setSubText("Due: $eventTime")
            .setSmallIcon(R.drawable.ic_notification)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setGroup(groupKey)
            .setGroupSummary(false)
            .build()
        
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(notificationId, notification)
    }
    
    fun showVisionMilestone(
        visionTitle: String,
        milestone: String,
        progress: Int,
        groupKey: String = "vision_updates"
    ) {
        val notificationId = visionTitle.hashCode()
        val pendingIntent = createPendingIntent(
            requestCode = notificationId,
            destination = "vision",
            notificationType = "vision_milestone",
            title = visionTitle
        )
        
        val notification = NotificationCompat.Builder(context, VISION_MILESTONE_CHANNEL_ID)
            .setContentTitle("$visionTitle Milestone!")
            .setContentText(milestone)
            .setProgress(100, progress, false)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setGroup(groupKey)
            .setGroupSummary(false)
            .build()
        
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(notificationId, notification)
    }
    
    fun showSyncStatus(title: String, message: String, isSuccess: Boolean) {
        val notificationId = System.currentTimeMillis().toInt()
        val pendingIntent = createPendingIntent(
            requestCode = notificationId,
            destination = "settings",
            notificationType = "sync_status",
            title = title
        )
        
        val notification = NotificationCompat.Builder(context, SYNC_STATUS_CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(message)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
        
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(notificationId, notification)
    }
    
    fun showGeneralNotification(title: String, message: String) {
        val notificationId = System.currentTimeMillis().toInt()
        val pendingIntent = createPendingIntent(
            requestCode = notificationId,
            destination = null,
            notificationType = "general",
            title = title
        )
        
        val notification = NotificationCompat.Builder(context, GENERAL_CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(message)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
        
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(notificationId, notification)
    }
    
    private fun createPendingIntent(
        requestCode: Int,
        destination: String?,
        notificationType: String,
        title: String
    ): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            destination?.let {
                action = Intent.ACTION_VIEW
                data = Uri.parse("visionboard://open/$it")
            }
            putExtra("notification_type", notificationType)
            putExtra("notification_title", title)
            putExtra("screen_route", destination ?: "home")
        }

        return PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun cancelNotification(notificationId: Int) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.cancel(notificationId)
    }
    
    fun cancelAllNotifications() {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.cancelAll()
    }
}
