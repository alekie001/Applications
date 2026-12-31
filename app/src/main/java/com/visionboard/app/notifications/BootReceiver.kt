package com.visionboard.app.notifications

import android.app.AlarmManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.visionboard.app.database.AppDatabase
import kotlin.concurrent.thread

/**
 * Alarms are cleared on reboot, so set them again for events still to come. Also when exact
 * alarms have just been allowed, to make the existing ones exact.
 */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == AlarmManager.ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED) {
            return restoreReminders(context)
        }
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val pending = goAsync()
        thread {
            try {
                val scheduler = ReminderScheduler(context.applicationContext)
                AppDatabase.getInstance(context).eventDao().getAllNow()
                    .filterNot { it.isCompleted }
                    .forEach(scheduler::schedule)
            } finally {
                pending.finish()
            }
        }
    }
}
