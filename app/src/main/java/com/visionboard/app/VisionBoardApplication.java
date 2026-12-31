package com.visionboard.app;

import android.app.Application;

import androidx.work.Constraints;
import androidx.work.NetworkType;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import com.visionboard.app.notifications.ReminderSchedulerKt;
import com.visionboard.app.notifications.VisionBoardMessagingService;
import com.visionboard.app.utils.NotificationHelper;
import com.visionboard.app.utils.PreferenceManager;
import com.visionboard.app.workers.BibleVerseInitializationWorker;
import com.visionboard.app.workers.BibleVerseReminderWorker;
import com.visionboard.app.workers.MotivationReminderWorker;

import dagger.hilt.android.HiltAndroidApp;

import java.util.concurrent.TimeUnit;

@HiltAndroidApp
public class VisionBoardApplication extends Application {

    @Override
    public void onCreate() {
        super.onCreate();

        // Initialize notification channels
        NotificationHelper.createNotificationChannels(this);

        // Subscribe to notification topics so the app starts receiving updates
        // immediately
        VisionBoardMessagingService.subscribeToEventReminders();
        VisionBoardMessagingService.subscribeToVisionUpdates();
        VisionBoardMessagingService.subscribeToSyncStatus();

        // A restored backup has events but no alarms
        ReminderSchedulerKt.restoreReminders(this);

        // Initialize shared preferences and check if this is first launch
        PreferenceManager preferenceManager = new PreferenceManager(this);

        if (preferenceManager.isFirstLaunch()) {
            // Load Bible verses on first launch
            WorkManager.getInstance(this).enqueue(
                    new androidx.work.OneTimeWorkRequest.Builder(BibleVerseInitializationWorker.class)
                            .build());

            // Mark as not first launch anymore
            preferenceManager.setFirstLaunch(false);
        }

        // Schedule daily Bible verse reminder
        Constraints constraints = new Constraints.Builder()
                .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
                .build();

        PeriodicWorkRequest bibleVerseReminder = new PeriodicWorkRequest.Builder(
                BibleVerseReminderWorker.class,
                24, TimeUnit.HOURS)
                .setConstraints(constraints)
                .build();

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
                "bible_verse_daily",
                androidx.work.ExistingPeriodicWorkPolicy.KEEP,
                bibleVerseReminder);

        // Schedule daily motivation reminder
        PeriodicWorkRequest motivationReminder = new PeriodicWorkRequest.Builder(
                MotivationReminderWorker.class,
                24, TimeUnit.HOURS)
                .setConstraints(constraints)
                .build();

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
                "motivation_daily",
                androidx.work.ExistingPeriodicWorkPolicy.KEEP,
                motivationReminder);
    }
}