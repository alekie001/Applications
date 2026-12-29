package com.visionboard.app.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.visionboard.app.models.Event
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

/** When to remind about an event, or null if the event has already started. */
fun reminderTriggerAt(eventTime: Long, reminderMinutes: Int, now: Long): Long? {
    if (eventTime <= now) return null
    return maxOf(eventTime - reminderMinutes * 60_000L, now)
}

/** One alarm per event, keyed by the event id. */
class ReminderScheduler @Inject constructor(
    @ApplicationContext private val context: Context
) {

    private val alarmManager = context.getSystemService(AlarmManager::class.java)

    fun schedule(event: Event) {
        val triggerAt = reminderTriggerAt(event.eventTime, event.reminderMinutes, System.currentTimeMillis())
            ?: return
        val intent = pendingIntent(event.id, event.title)
        val exactAllowed = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()
        if (exactAllowed) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, intent)
        } else {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, intent)
        }
    }

    fun cancel(eventId: Int) {
        alarmManager.cancel(pendingIntent(eventId, ""))
    }

    private fun pendingIntent(eventId: Int, title: String): PendingIntent = PendingIntent.getBroadcast(
        context,
        eventId,
        Intent(context, EventReminderReceiver::class.java).putExtra("event_title", title),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
}
