package com.visionboard.app.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.visionboard.app.models.StickyNote;

import java.util.List;

@Dao
public interface StickyNoteDao {

    @Insert
    long insert(StickyNote stickyNote);

    // Used when pulling from the cloud, where the id may already exist locally.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsert(StickyNote stickyNote);

    @Update
    void update(StickyNote stickyNote);

    @Delete
    void delete(StickyNote stickyNote);

    @Query("SELECT * FROM sticky_notes ORDER BY createdAt DESC")
    LiveData<List<StickyNote>> getAllStickyNotes();

    @Query("SELECT * FROM sticky_notes ORDER BY createdAt DESC")
    List<StickyNote> getAllStickyNotesSync();

    @Query("SELECT * FROM sticky_notes WHERE id = :id")
    LiveData<StickyNote> getStickyNoteById(int id);

    @Query("DELETE FROM sticky_notes WHERE id = :id")
    void deleteById(int id);

    @Query("SELECT * FROM sticky_notes WHERE updatedAt > :timestamp ORDER BY updatedAt ASC")
    List<StickyNote> getModifiedSince(long timestamp);

    @Query("SELECT id FROM sticky_notes WHERE updatedAt > :timestamp")
    List<Integer> getModifiedIds(long timestamp);

    @Query("SELECT * FROM sticky_notes ORDER BY createdAt DESC LIMIT :limit")
    List<StickyNote> getRecentNotes(int limit);
}
