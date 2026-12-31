package com.visionboard.app.database;

import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Update;

import com.visionboard.app.models.SyncedItem;

import java.util.List;

/** The queries every kind of item needs. */
public interface ItemDao<T extends SyncedItem> {

    @Insert
    long insert(T item);

    // Used by sync, where the item may already be on this phone.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsert(T item);

    @Update
    void update(T item);

    @Delete
    void delete(T item);

    /** Everything, read straight away. Must be called off the main thread. */
    List<T> getAllNow();
}
