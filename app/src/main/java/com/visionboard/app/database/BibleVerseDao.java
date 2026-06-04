package com.visionboard.app.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.visionboard.app.models.BibleVerse;

import java.util.List;

@Dao
public interface BibleVerseDao {
    
    @Insert
    long insert(BibleVerse bibleVerse);
    
    @Insert
    void insertAll(List<BibleVerse> verses);
    
    @Query("SELECT * FROM bible_verses ORDER BY RANDOM() LIMIT 1")
    LiveData<BibleVerse> getRandomVerse();
    
    @Query("SELECT * FROM bible_verses WHERE id = :id")
    LiveData<BibleVerse> getVerseById(int id);
    
    @Query("SELECT COUNT(*) FROM bible_verses")
    LiveData<Integer> getVersesCount();
    
    @Query("SELECT * FROM bible_verses LIMIT 1")
    BibleVerse getFirstVerse();
}
