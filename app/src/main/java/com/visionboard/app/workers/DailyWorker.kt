package com.visionboard.app.workers

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.visionboard.app.data.local.UpdatesCache
import com.visionboard.app.data.local.verseOfTheDay
import com.visionboard.app.utils.NotificationHelper
import com.visionboard.app.utils.PreferenceManager
import java.util.Calendar
import java.util.concurrent.TimeUnit

private const val KIND = "kind"
private const val VERSE = "daily_verse"
private const val MOTIVATION = "daily_motivation"

/** Shows the day's verse or motivation as a notification. */
class DailyWorker(context: Context, parameters: WorkerParameters) : CoroutineWorker(context, parameters) {

    override suspend fun doWork(): Result {
        when (inputData.getString(KIND)) {
            VERSE -> verseOfTheDay(applicationContext).let {
                NotificationHelper.sendBibleVerse(applicationContext, it.reference, it.text)
            }
            MOTIVATION -> NotificationHelper.sendMotivation(
                applicationContext,
                UpdatesCache(applicationContext).loadQuote()?.second?.let { "${it.text} — ${it.author} (ZenQuotes.io)" }
                    ?: "Take one small step towards a dream on your board today."
            )
        }
        return Result.success()
    }
}

/** Milliseconds from [now] until the clock next shows [hour]. */
fun delayUntilHour(hour: Int, now: Calendar): Long {
    val next = (now.clone() as Calendar).apply {
        set(Calendar.HOUR_OF_DAY, hour)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
        if (timeInMillis <= now.timeInMillis) add(Calendar.DAY_OF_MONTH, 1)
    }
    return next.timeInMillis - now.timeInMillis
}

/** Schedules the daily notifications that are switched on in Settings, and stops the others. */
fun updateDailyNotifications(context: Context) {
    val preferences = PreferenceManager(context)
    val work = WorkManager.getInstance(context)
    // From before they had a set time.
    work.cancelUniqueWork("bible_verse_daily")
    work.cancelUniqueWork("motivation_daily")

    fun update(kind: String, on: Boolean, hour: Int) {
        if (!on) {
            work.cancelUniqueWork(kind)
            return
        }
        val request = PeriodicWorkRequestBuilder<DailyWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(delayUntilHour(hour, Calendar.getInstance()), TimeUnit.MILLISECONDS)
            .setInputData(workDataOf(KIND to kind))
            .build()
        work.enqueueUniquePeriodicWork(kind, ExistingPeriodicWorkPolicy.KEEP, request)
    }
    update(VERSE, preferences.isDailyVerseOn, hour = 7)
    update(MOTIVATION, preferences.isDailyMotivationOn, hour = 12)
}
