package com.visionboard.app.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.visionboard.app.models.Event;

import java.util.List;

@Dao
public interface EventDao {

    @Insert
    long insert(Event event);

    // Used when pulling from the cloud, where the id may already exist locally.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsert(Event event);

    @Update
    void update(Event event);

    @Delete
    void delete(Event event);

    @Query("SELECT * FROM events ORDER BY eventTime ASC")
    LiveData<List<Event>> getAllEvents();

    @Query("SELECT * FROM events ORDER BY eventTime ASC")
    List<Event> getAllEventsSync();

    @Query("SELECT * FROM events WHERE id = :id")
    LiveData<Event> getEventById(int id);

    @Query("SELECT * FROM events WHERE isCompleted = 0 ORDER BY eventTime ASC")
    LiveData<List<Event>> getUpcomingEvents();

    @Query("DELETE FROM events WHERE id = :id")
    void deleteById(int id);

    @Query("SELECT * FROM events WHERE updatedAt > :timestamp ORDER BY updatedAt ASC")
    List<Event> getModifiedSince(long timestamp);

    @Query("SELECT id FROM events WHERE updatedAt > :timestamp")
    List<Integer> getModifiedIds(long timestamp);

    @Query("SELECT * FROM events ORDER BY eventTime DESC LIMIT :limit")
    List<Event> getRecentEvents(int limit);
}
