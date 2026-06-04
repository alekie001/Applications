package com.visionboard.app.viewmodels;

import android.app.Application;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.visionboard.app.models.Event;
import com.visionboard.app.repository.EventRepository;

import java.util.List;

import dagger.hilt.android.lifecycle.HiltViewModel;

import javax.inject.Inject;

@HiltViewModel
public class EventViewModel extends AndroidViewModel {
    
    private final EventRepository repository;
    private final LiveData<List<Event>> allEvents;
    
    @Inject
    public EventViewModel(Application application) {
        super(application);
        this.repository = new EventRepository(application);
        this.allEvents = repository.getAllEvents();
    }
    
    public LiveData<List<Event>> getAllEvents() {
        return allEvents;
    }
    
    public LiveData<List<Event>> getUpcomingEvents() {
        return repository.getUpcomingEvents();
    }
    
    public LiveData<Event> getEventById(int id) {
        return repository.getEventById(id);
    }
    
    public void insert(Event event) {
        repository.insert(event);
    }
    
    public void update(Event event) {
        repository.update(event);
    }
    
    public void delete(Event event) {
        repository.delete(event);
    }
    
    public void deleteById(int id) {
        repository.deleteById(id);
    }
}
