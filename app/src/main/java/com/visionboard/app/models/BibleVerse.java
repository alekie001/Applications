package com.visionboard.app.models;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

import java.io.Serializable;

@Entity(tableName = "bible_verses")
public class BibleVerse implements Serializable {
    
    @PrimaryKey(autoGenerate = true)
    public int id;
    
    public String book;
    public int chapter;
    public int verse;
    public String text;
    public String reference; // e.g., "John 3:16"
    
    public BibleVerse(String book, int chapter, int verse, String text, String reference) {
        this.book = book;
        this.chapter = chapter;
        this.verse = verse;
        this.text = text;
        this.reference = reference;
    }
}
