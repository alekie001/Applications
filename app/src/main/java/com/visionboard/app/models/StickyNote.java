package com.visionboard.app.models;

import androidx.room.Entity;
import androidx.room.Ignore;

@Entity(tableName = "sticky_notes")
public class StickyNote extends SyncedItem {
    public String content;
    public String color; // Hex color code
    public int xPosition; // For positioning on canvas
    public int yPosition;
    public boolean archived;
    
    public StickyNote() {
    }

    @Ignore
    public StickyNote(String content, String color) {
        this.content = content;
        this.color = color;
        this.xPosition = 0;
        this.yPosition = 0;
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = System.currentTimeMillis();
    }
}
