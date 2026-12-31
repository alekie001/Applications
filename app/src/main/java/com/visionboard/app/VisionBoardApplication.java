package com.visionboard.app;

import android.app.Application;

import com.visionboard.app.notifications.ReminderSchedulerKt;
import com.visionboard.app.notifications.VisionBoardMessagingService;
import com.visionboard.app.utils.NotificationHelper;
import com.visionboard.app.workers.DailyWorkerKt;

import dagger.hilt.android.HiltAndroidApp;

@HiltAndroidApp
public class VisionBoardApplication extends Application {

    @Override
    public void onCreate() {
        super.onCreate();

        NotificationHelper.createNotificationChannels(this);

        // For announcements sent from the Firebase console
        VisionBoardMessagingService.subscribeToEventReminders();
        VisionBoardMessagingService.subscribeToVisionUpdates();
        VisionBoardMessagingService.subscribeToSyncStatus();

        // A restored backup has events but no alarms
        ReminderSchedulerKt.restoreReminders(this);

        DailyWorkerKt.updateDailyNotifications(this);
    }
}
