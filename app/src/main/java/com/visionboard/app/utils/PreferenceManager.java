package com.visionboard.app.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class PreferenceManager {
    
    private static final String PREF_NAME = "visionboard_prefs";
    private static final String KEY_GUEST_MODE = "guest_mode";
    private static final String KEY_APP_LOCK = "app_lock";
    private static final String KEY_DAILY_VERSE = "daily_verse";
    private static final String KEY_DAILY_MOTIVATION = "daily_motivation";
    private static final String KEY_SYNC_OWNER = "sync_owner";
    private static final String KEY_LAST_SYNC = "last_sync";
    
    private final SharedPreferences sharedPreferences;
    
    public PreferenceManager(Context context) {
        this.sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }
    
    // Using the app without an account
    public void setGuestMode(boolean enabled) {
        sharedPreferences.edit().putBoolean(KEY_GUEST_MODE, enabled).apply();
    }

    public boolean isGuestMode() {
        return sharedPreferences.getBoolean(KEY_GUEST_MODE, false);
    }

    // Ask for a fingerprint when the app is opened
    public void setAppLockOn(boolean on) {
        sharedPreferences.edit().putBoolean(KEY_APP_LOCK, on).apply();
    }

    public boolean isAppLockOn() {
        return sharedPreferences.getBoolean(KEY_APP_LOCK, false);
    }

    // Daily notifications
    public void setDailyVerseOn(boolean on) {
        sharedPreferences.edit().putBoolean(KEY_DAILY_VERSE, on).apply();
    }

    public boolean isDailyVerseOn() {
        return sharedPreferences.getBoolean(KEY_DAILY_VERSE, true);
    }

    public void setDailyMotivationOn(boolean on) {
        sharedPreferences.edit().putBoolean(KEY_DAILY_MOTIVATION, on).apply();
    }

    public boolean isDailyMotivationOn() {
        return sharedPreferences.getBoolean(KEY_DAILY_MOTIVATION, true);
    }

    /** The account this phone's items were last synced with, or null. */
    public String getSyncOwner() {
        return sharedPreferences.getString(KEY_SYNC_OWNER, null);
    }

    public void setSyncOwner(String userId) {
        sharedPreferences.edit().putString(KEY_SYNC_OWNER, userId).apply();
    }

    /** When the last sync finished, or 0. */
    public long getLastSync() {
        return sharedPreferences.getLong(KEY_LAST_SYNC, 0);
    }

    public void setLastSync(long time) {
        sharedPreferences.edit().putLong(KEY_LAST_SYNC, time).apply();
    }

    private static final String KEY_APPEARANCE = "appearance";
    private static final String KEY_DISPLAY_NAME = "display_name";
    private static final String KEY_READ_ESV = "read_esv";

    /** The name of an Appearance, or null before one has been chosen. */
    public String getAppearance() {
        return sharedPreferences.getString(KEY_APPEARANCE, null);
    }

    public void setAppearance(String name) {
        sharedPreferences.edit().putString(KEY_APPEARANCE, name).apply();
    }

    /** The name for the greeting, "" for none, or null to use the account's name. */
    public String getDisplayName() {
        return sharedPreferences.getString(KEY_DISPLAY_NAME, null);
    }

    public void setDisplayName(String name) {
        sharedPreferences.edit().putString(KEY_DISPLAY_NAME, name).apply();
    }

    /** Whether to show the daily verse in the ESV. */
    public boolean isReadingEsv() {
        return sharedPreferences.getBoolean(KEY_READ_ESV, false);
    }

    public void setReadingEsv(boolean on) {
        sharedPreferences.edit().putBoolean(KEY_READ_ESV, on).apply();
    }

    private static final String KEY_PENDING_DESIGN = "pending_design";

    /** A shared picture still waiting for a title, or null. */
    public String getPendingDesign() {
        return sharedPreferences.getString(KEY_PENDING_DESIGN, null);
    }

    public void setPendingDesign(String path) {
        sharedPreferences.edit().putString(KEY_PENDING_DESIGN, path).apply();
    }
}
