package com.visionboard.app.notifications;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

import com.visionboard.app.utils.NotificationHelper;

public class EventReminderReceiver extends BroadcastReceiver {
    
    @Override
    public void onReceive(Context context, Intent intent) {
        String eventTitle = intent.getStringExtra("event_title");
        NotificationHelper.sendEventReminder(context, eventTitle != null ? eventTitle : "Event Reminder");
    }
}
