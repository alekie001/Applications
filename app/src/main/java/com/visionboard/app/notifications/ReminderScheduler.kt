package com.visionboard.app.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.visionboard.app.database.AppDatabase
import com.visionboard.app.models.Event
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlin.concurrent.thread

/** When to remind about an event, or null if the event has already started. */
fun reminderTriggerAt(eventTime: Long, reminderMinutes: Int, now: Long): Long? {
    if (eventTime <= now) return null
    return maxOf(eventTime - reminderMinutes * 60_000L, now)
}

/** Whether app start should set this reminder again. One already due may have been shown. */
fun shouldRestore(eventTime: Long, reminderMinutes: Int, completed: Boolean, now: Long): Boolean =
    !completed && eventTime - reminderMinutes * 60_000L > now

/**
 * Sets reminders again after a restore or force stop, which drop alarms without a reboot.
 * Setting one that already exists only replaces it.
 */
fun restoreReminders(context: Context) {
    val app = context.applicationContext
    thread {
        val scheduler = ReminderScheduler(app)
        val now = System.currentTimeMillis()
        AppDatabase.getInstance(app).eventDao().getAllNow()
            .filter { shouldRestore(it.eventTime, it.reminderMinutes, it.isCompleted, now) }
            .forEach(scheduler::schedule)
    }
}

/**
 * Whether reminders arrive on time. From Android 14 the person has to allow it, and without
 * it a reminder can be an hour late.
 */
fun remindersAreExact(context: Context): Boolean = Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
    context.getSystemService(AlarmManager::class.java).canScheduleExactAlarms()

/** One alarm per event, keyed by the event id. A negative number of reminder minutes means no reminder. */
class ReminderScheduler @Inject constructor(
    @ApplicationContext private val context: Context
) {

    private val alarmManager = context.getSystemService(AlarmManager::class.java)

    fun schedule(event: Event) {
        if (event.reminderMinutes < 0) return
        val triggerAt = reminderTriggerAt(event.eventTime, event.reminderMinutes, System.currentTimeMillis())
            ?: return
        val intent = pendingIntent(event.id, event.title, event.eventTime)
        if (remindersAreExact(context)) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, intent)
        } else {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, intent)
        }
    }

    fun cancel(eventId: Int) {
        alarmManager.cancel(pendingIntent(eventId, "", 0))
    }

    private fun pendingIntent(eventId: Int, title: String?, time: Long): PendingIntent = PendingIntent.getBroadcast(
        context,
        eventId,
        Intent(context, EventReminderReceiver::class.java)
            .putExtra("event_id", eventId)
            .putExtra("event_title", title)
            .putExtra("event_time", time),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )
}
