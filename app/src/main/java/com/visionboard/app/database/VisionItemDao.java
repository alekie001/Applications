package com.visionboard.app.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Query;

import com.visionboard.app.models.VisionItem;

import java.util.List;

@Dao
public interface VisionItemDao extends ItemDao<VisionItem> {

    @Query("SELECT * FROM vision_items ORDER BY createdAt DESC")
    LiveData<List<VisionItem>> getAll();

    @Override
    @Query("SELECT * FROM vision_items ORDER BY createdAt DESC")
    List<VisionItem> getAllNow();
}
