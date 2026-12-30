package com.visionboard.app.models;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

import java.io.Serializable;

@Entity(tableName = "vision_items")
public class VisionItem implements Serializable {
    
    @PrimaryKey(autoGenerate = true)
    public int id;
    
    public String title;
    public String description;
    public String imagePath; // Store only URI string, let Glide handle loading
    public long createdAt;
    public long updatedAt;
    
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
