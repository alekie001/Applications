package com.visionboard.app.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.visionboard.app.database.AppDatabase;
import com.visionboard.app.database.StickyNoteDao;
import com.visionboard.app.models.StickyNote;

import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class StickyNoteRepository {
    
    private final StickyNoteDao stickyNoteDao;
    private final Executor executor = Executors.newSingleThreadExecutor();
    
    public StickyNoteRepository(Application application) {
        AppDatabase database = AppDatabase.getInstance(application);
        this.stickyNoteDao = database.stickyNoteDao();
    }
    
    public LiveData<List<StickyNote>> getAllStickyNotes() {
        return stickyNoteDao.getAllStickyNotes();
    }
    
    public LiveData<StickyNote> getStickyNoteById(int id) {
        return stickyNoteDao.getStickyNoteById(id);
    }
    
    public void insert(StickyNote stickyNote) {
        executor.execute(() -> stickyNoteDao.insert(stickyNote));
    }
    
    public void update(StickyNote stickyNote) {
        executor.execute(() -> stickyNoteDao.update(stickyNote));
    }
    
    public void delete(StickyNote stickyNote) {
        executor.execute(() -> stickyNoteDao.delete(stickyNote));
    }
    
    public void deleteById(int id) {
        executor.execute(() -> stickyNoteDao.deleteById(id));
    }
}
