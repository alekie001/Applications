package com.visionboard.app.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Query;

import com.visionboard.app.models.Event;

import java.util.List;

@Dao
public interface EventDao extends ItemDao<Event> {

    @Query("SELECT * FROM events ORDER BY eventTime ASC")
    LiveData<List<Event>> getAll();

    @Override
    @Query("SELECT * FROM events ORDER BY eventTime ASC")
    List<Event> getAllNow();
}
