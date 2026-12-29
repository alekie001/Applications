package com.visionboard.app.models;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

import java.io.Serializable;

@Entity(tableName = "events")
public class Event implements Serializable {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public String title;
    public String description;
    public long eventTime; // Timestamp for the event
    public int reminderMinutes; // Minutes before event to trigger reminder
    public boolean isCompleted;
    public long createdAt;
    public long updatedAt; // Required by EventRepository.getModifiedSince() for incremental sync

    public Event() {
    }

    @Ignore
    public Event(String title, String description, long eventTime, int reminderMinutes) {
        this.title = title;
        this.description = description;
        this.eventTime = eventTime;
        this.reminderMinutes = reminderMinutes;
        this.isCompleted = false;
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = System.currentTimeMillis();
    }
}
