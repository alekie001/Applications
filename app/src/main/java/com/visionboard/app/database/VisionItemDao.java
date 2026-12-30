package com.visionboard.app.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.visionboard.app.models.VisionItem;

import java.util.List;

@Dao
public interface VisionItemDao {

    @Insert
    long insert(VisionItem visionItem);

    // Used when pulling from the cloud, where the id may already exist locally.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsert(VisionItem visionItem);

    @Update
    void update(VisionItem visionItem);

    @Delete
    void delete(VisionItem visionItem);

    @Query("SELECT * FROM vision_items ORDER BY createdAt DESC")
    LiveData<List<VisionItem>> getAllVisionItems();

    // Synchronous variant required by VisionRepository.getAllVisionItemsSync()
    // (used by FirestoreSyncService / IncrementalSyncService full-sync path)
    @Query("SELECT * FROM vision_items ORDER BY createdAt DESC")
    List<VisionItem> getAllVisionItemsSync();

    @Query("SELECT * FROM vision_items WHERE id = :id")
    LiveData<VisionItem> getVisionItemById(int id);

    @Query("DELETE FROM vision_items WHERE id = :id")
    void deleteById(int id);

    // --- Change tracking for incremental sync (IncrementalSyncService) ---

    @Query("SELECT * FROM vision_items WHERE updatedAt > :timestamp ORDER BY updatedAt ASC")
    List<VisionItem> getModifiedSince(long timestamp);

    @Query("SELECT id FROM vision_items WHERE updatedAt > :timestamp")
    List<Integer> getModifiedIds(long timestamp);

    @Query("SELECT * FROM vision_items ORDER BY createdAt DESC LIMIT :limit")
    List<VisionItem> getRecentItems(int limit);
}
