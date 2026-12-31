package com.visionboard.app.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class PreferenceManager {
    
    private static final String PREF_NAME = "visionboard_prefs";
    private static final String KEY_DARK_MODE = "dark_mode";
    private static final String KEY_LAST_BIBLE_VERSE_DATE = "last_bible_verse_date";
    private static final String KEY_LAST_MOTIVATION_DATE = "last_motivation_date";
    private static final String KEY_FIRST_LAUNCH = "first_launch";
    private static final String KEY_GUEST_MODE = "guest_mode";
    private static final String KEY_APP_LOCK = "app_lock";
    
    private final SharedPreferences sharedPreferences;
    
    public PreferenceManager(Context context) {
        this.sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }
    
    // Dark Mode
    public void setDarkMode(boolean enabled) {
        sharedPreferences.edit().putBoolean(KEY_DARK_MODE, enabled).apply();
    }
    
    public boolean isDarkMode() {
        return sharedPreferences.getBoolean(KEY_DARK_MODE, false);
    }
    
    // Bible Verse Date Cache
    public void setLastBibleVerseDate(String date) {
        sharedPreferences.edit().putString(KEY_LAST_BIBLE_VERSE_DATE, date).apply();
    }
    
    public String getLastBibleVerseDate() {
        return sharedPreferences.getString(KEY_LAST_BIBLE_VERSE_DATE, "");
    }
    
    // Motivation Date Cache
    public void setLastMotivationDate(String date) {
        sharedPreferences.edit().putString(KEY_LAST_MOTIVATION_DATE, date).apply();
    }
    
    public String getLastMotivationDate() {
        return sharedPreferences.getString(KEY_LAST_MOTIVATION_DATE, "");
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

    // First Launch
    public void setFirstLaunch(boolean isFirstLaunch) {
        sharedPreferences.edit().putBoolean(KEY_FIRST_LAUNCH, isFirstLaunch).apply();
    }
    
    public boolean isFirstLaunch() {
        return sharedPreferences.getBoolean(KEY_FIRST_LAUNCH, true);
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
