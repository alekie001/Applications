package com.visionboard.app.utils;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;

import androidx.core.app.NotificationCompat;

import com.visionboard.app.MainActivity;
import com.visionboard.app.R;

/** The notifications the app makes itself. Ones sent through Firebase are in NotificationService. */
public class NotificationHelper {

    private static final String CHANNEL_ID_BIBLE = "bible_verse_channel";
    private static final String CHANNEL_ID_MOTIVATION = "motivation_channel";
    private static final String CHANNEL_ID_EVENTS = "events_channel";
    private static final int NOTIFICATION_ID_BIBLE = 1;
    private static final int NOTIFICATION_ID_MOTIVATION = 2;
    /** Keeps each event's own notification apart from the fixed ones above. */
    private static final String EVENT_TAG = "event";

    public static void createNotificationChannels(Context context) {
        addChannel(context, CHANNEL_ID_BIBLE, "Bible Verses", "Daily Bible verse notifications",
                NotificationManager.IMPORTANCE_DEFAULT);
        addChannel(context, CHANNEL_ID_MOTIVATION, "Motivation", "Daily motivation notifications",
                NotificationManager.IMPORTANCE_DEFAULT);
        addChannel(context, CHANNEL_ID_EVENTS, "Events", "Event reminder notifications",
                NotificationManager.IMPORTANCE_HIGH);
    }

    private static void addChannel(Context context, String id, String name, String description, int importance) {
        NotificationChannel channel = new NotificationChannel(id, name, importance);
        channel.setDescription(description);
        context.getSystemService(NotificationManager.class).createNotificationChannel(channel);
    }

    /** Opens the app on a page, such as "events". Null opens Home. */
    public static PendingIntent openPage(Context context, String page) {
        Intent intent = new Intent(context, MainActivity.class)
                .setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        if (page != null) {
            intent.setAction(Intent.ACTION_VIEW).setData(Uri.parse("visionboard://open/" + page));
        }
        return PendingIntent.getActivity(
                context, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    private static NotificationCompat.Builder builder(Context context, String channel, String title, String text) {
        return new NotificationCompat.Builder(context, channel)
                .setSmallIcon(R.drawable.ic_notification)
                .setContentTitle(title)
                .setContentText(text)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(text))
                .setAutoCancel(true);
    }

    public static void sendBibleVerse(Context context, String reference, String verse) {
        context.getSystemService(NotificationManager.class).notify(NOTIFICATION_ID_BIBLE,
                builder(context, CHANNEL_ID_BIBLE, reference, verse)
                        .setContentIntent(openPage(context, null)).build());
    }

    public static void sendMotivation(Context context, String message) {
        context.getSystemService(NotificationManager.class).notify(NOTIFICATION_ID_MOTIVATION,
                builder(context, CHANNEL_ID_MOTIVATION, "Today's motivation", message)
                        .setContentIntent(openPage(context, "vision")).build());
    }

    public static void sendEventReminder(Context context, int eventId, String title, String text) {
        context.getSystemService(NotificationManager.class).notify(EVENT_TAG, eventId,
                builder(context, CHANNEL_ID_EVENTS, title, text)
                        .setContentIntent(openPage(context, "events"))
                        .setCategory(NotificationCompat.CATEGORY_REMINDER)
                        // The title stays off the lock screen when the phone hides private content.
                        .setVisibility(NotificationCompat.VISIBILITY_PRIVATE).build());
    }
}
