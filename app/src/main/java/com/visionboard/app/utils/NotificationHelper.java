package com.visionboard.app.utils;

import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;

import com.visionboard.app.MainActivity;
import com.visionboard.app.R;
import com.visionboard.app.notifications.EventReminderReceiver;

public class NotificationHelper {
    
    private static final String CHANNEL_ID_BIBLE = "bible_verse_channel";
    private static final String CHANNEL_ID_MOTIVATION = "motivation_channel";
    private static final String CHANNEL_ID_EVENTS = "events_channel";
    private static final int NOTIFICATION_ID_BIBLE = 1;
    private static final int NOTIFICATION_ID_MOTIVATION = 2;
    
    public static void createNotificationChannels(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationManager notificationManager = 
                context.getSystemService(NotificationManager.class);
            
            NotificationChannel bibleChannel = new NotificationChannel(
                CHANNEL_ID_BIBLE,
                "Bible Verses",
                NotificationManager.IMPORTANCE_DEFAULT
            );
            bibleChannel.setDescription("Daily Bible verse notifications");
            
            NotificationChannel motivationChannel = new NotificationChannel(
                CHANNEL_ID_MOTIVATION,
                "Motivation",
                NotificationManager.IMPORTANCE_DEFAULT
            );
            motivationChannel.setDescription("Daily motivation notifications");
            
            NotificationChannel eventsChannel = new NotificationChannel(
                CHANNEL_ID_EVENTS,
                "Events",
                NotificationManager.IMPORTANCE_HIGH
            );
            eventsChannel.setDescription("Event reminder notifications");
            
            notificationManager.createNotificationChannel(bibleChannel);
            notificationManager.createNotificationChannel(motivationChannel);
            notificationManager.createNotificationChannel(eventsChannel);
        }
    }
    
    public static void sendBibleVerseNotification(Context context) {
        Intent intent = new Intent(context, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(
            context, 0, intent, 
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID_BIBLE)
            .setSmallIcon(R.drawable.ic_launcher_background)
            .setContentTitle("Daily Bible Verse")
            .setContentText("Tap to view today's verse")
            .setContentIntent(pendingIntent)
            .setAutoCancel(true);
        
        NotificationManager notificationManager = 
            context.getSystemService(NotificationManager.class);
        notificationManager.notify(NOTIFICATION_ID_BIBLE, builder.build());
    }
    
    public static void sendMotivationNotification(Context context) {
        Intent intent = new Intent(context, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID_MOTIVATION)
            .setSmallIcon(R.drawable.ic_launcher_background)
            .setContentTitle("Stay Motivated!")
            .setContentText("You've got this! Check your vision board.")
            .setContentIntent(pendingIntent)
            .setAutoCancel(true);
        
        NotificationManager notificationManager = 
            context.getSystemService(NotificationManager.class);
        notificationManager.notify(NOTIFICATION_ID_MOTIVATION, builder.build());
    }
    
    public static void sendEventReminder(Context context, String eventTitle) {
        Intent intent = new Intent(context, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID_EVENTS)
            .setSmallIcon(R.drawable.ic_launcher_background)
            .setContentTitle("Event Reminder")
            .setContentText(eventTitle)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true);
        
        NotificationManager notificationManager = 
            context.getSystemService(NotificationManager.class);
        notificationManager.notify((int) System.currentTimeMillis(), builder.build());
    }
    
    public static void scheduleExactEventReminder(Context context, long triggerAtMillis, String eventTitle) {
        Intent intent = new Intent(context, EventReminderReceiver.class);
        intent.putExtra("event_title", eventTitle);
        
        int requestCode = (int) (triggerAtMillis / 1000);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
            context, requestCode, intent,
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        
        AlarmManager alarmManager = context.getSystemService(AlarmManager.class);
        try {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            );
        } catch (SecurityException e) {
            e.printStackTrace();
        }
    }
}
