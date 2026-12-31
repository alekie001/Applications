package com.visionboard.app.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Query;

import com.visionboard.app.models.StickyNote;

import java.util.List;

@Dao
public interface StickyNoteDao extends ItemDao<StickyNote> {

    @Query("SELECT * FROM sticky_notes ORDER BY createdAt DESC")
    LiveData<List<StickyNote>> getAll();

    @Override
    @Query("SELECT * FROM sticky_notes ORDER BY createdAt DESC")
    List<StickyNote> getAllNow();
}
