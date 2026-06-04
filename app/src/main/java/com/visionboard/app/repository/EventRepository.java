package com.visionboard.app.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.visionboard.app.database.AppDatabase;
import com.visionboard.app.database.EventDao;
import com.visionboard.app.models.Event;

import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class EventRepository {
    
    private final EventDao eventDao;
    private final Executor executor = Executors.newSingleThreadExecutor();
    
    public EventRepository(Application application) {
        AppDatabase database = AppDatabase.getInstance(application);
        this.eventDao = database.eventDao();
    }
    
    public LiveData<List<Event>> getAllEvents() {
        return eventDao.getAllEvents();
    }
    
    public LiveData<List<Event>> getUpcomingEvents() {
        return eventDao.getUpcomingEvents();
    }
    
    public LiveData<Event> getEventById(int id) {
        return eventDao.getEventById(id);
    }
    
    public void insert(Event event) {
        executor.execute(() -> eventDao.insert(event));
    }
    
    public void update(Event event) {
        executor.execute(() -> eventDao.update(event));
    }
    
    public void delete(Event event) {
        executor.execute(() -> eventDao.delete(event));
    }
    
    public void deleteById(int id) {
        executor.execute(() -> eventDao.deleteById(id));
    }
}
