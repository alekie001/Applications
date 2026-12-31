package com.visionboard.app.notifications;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.text.format.DateUtils;

import com.visionboard.app.utils.NotificationHelper;

public class EventReminderReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        String title = intent.getStringExtra("event_title");
        long time = intent.getLongExtra("event_time", 0);
        String text = time == 0 ? "Coming up soon" : "Starts " + DateUtils.formatDateTime(context, time,
                DateUtils.FORMAT_SHOW_WEEKDAY | DateUtils.FORMAT_SHOW_DATE | DateUtils.FORMAT_SHOW_TIME);
        NotificationHelper.sendEventReminder(context, intent.getIntExtra("event_id", 0),
                title != null ? title : "Event reminder", text);
    }
}
