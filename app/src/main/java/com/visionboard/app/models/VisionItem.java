package com.visionboard.app.models;

import androidx.room.Entity;
import androidx.room.Ignore;

@Entity(tableName = "vision_items")
public class VisionItem extends SyncedItem {
    public String title;
    public String description;
    public String imagePath; // file:// address of this phone's copy, or empty
    public String category; // null or empty when there is none
    public boolean achieved;
    
    public VisionItem() {
    }

    @Ignore
    public VisionItem(String title, String description, String imagePath) {
        this.title = title;
        this.description = description;
        this.imagePath = imagePath;
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = System.currentTimeMillis();
    }
}
