package com.visionboard.app.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.visionboard.app.models.VisionItem;

import java.util.List;

@Dao
public interface VisionItemDao {
    
    @Insert
    long insert(VisionItem visionItem);
    
    @Update
    void update(VisionItem visionItem);
    
    @Delete
    void delete(VisionItem visionItem);
    
    @Query("SELECT * FROM vision_items ORDER BY createdAt DESC")
    LiveData<List<VisionItem>> getAllVisionItems();
    
    @Query("SELECT * FROM vision_items WHERE id = :id")
    LiveData<VisionItem> getVisionItemById(int id);
    
    @Query("DELETE FROM vision_items WHERE id = :id")
    void deleteById(int id);
}
