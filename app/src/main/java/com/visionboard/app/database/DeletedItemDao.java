package com.visionboard.app.database;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.visionboard.app.models.DeletedItem;

import java.util.List;

@Dao
public interface DeletedItemDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(DeletedItem item);

    @Query("SELECT * FROM deleted_items WHERE collection = :collection")
    List<DeletedItem> getAll(String collection);

    @Delete
    void delete(List<DeletedItem> items);
}
