package com.visionboard.app.workers;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.visionboard.app.utils.NotificationHelper;

public class BibleVerseReminderWorker extends Worker {
    
    public BibleVerseReminderWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }
    
    @NonNull
    @Override
    public Result doWork() {
        try {
            // Send Bible verse notification
            NotificationHelper.sendBibleVerseNotification(getApplicationContext());
            return Result.success();
        } catch (Exception e) {
            e.printStackTrace();
            return Result.retry();
        }
    }
}
