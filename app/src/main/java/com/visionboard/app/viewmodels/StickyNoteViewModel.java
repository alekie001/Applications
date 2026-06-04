package com.visionboard.app.viewmodels;

import android.app.Application;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.visionboard.app.models.StickyNote;
import com.visionboard.app.repository.StickyNoteRepository;

import java.util.List;

import dagger.hilt.android.lifecycle.HiltViewModel;

import javax.inject.Inject;

@HiltViewModel
public class StickyNoteViewModel extends AndroidViewModel {
    
    private final StickyNoteRepository repository;
    private final LiveData<List<StickyNote>> allStickyNotes;
    
    @Inject
    public StickyNoteViewModel(Application application) {
        super(application);
        this.repository = new StickyNoteRepository(application);
        this.allStickyNotes = repository.getAllStickyNotes();
    }
    
    public LiveData<List<StickyNote>> getAllStickyNotes() {
        return allStickyNotes;
    }
    
    public LiveData<StickyNote> getStickyNoteById(int id) {
        return repository.getStickyNoteById(id);
    }
    
    public void insert(StickyNote stickyNote) {
        repository.insert(stickyNote);
    }
    
    public void update(StickyNote stickyNote) {
        repository.update(stickyNote);
    }
    
    public void delete(StickyNote stickyNote) {
        repository.delete(stickyNote);
    }
    
    public void deleteById(int id) {
        repository.deleteById(id);
    }
}
