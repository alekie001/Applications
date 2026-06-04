package com.visionboard.app.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.visionboard.app.database.AppDatabase;
import com.visionboard.app.database.BibleVerseDao;
import com.visionboard.app.models.BibleVerse;

import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class BibleVerseRepository {
    
    private final BibleVerseDao bibleVerseDao;
    private final Executor executor = Executors.newSingleThreadExecutor();
    
    public BibleVerseRepository(Application application) {
        AppDatabase database = AppDatabase.getInstance(application);
        this.bibleVerseDao = database.bibleVerseDao();
    }
    
    public LiveData<BibleVerse> getRandomVerse() {
        return bibleVerseDao.getRandomVerse();
    }
    
    public LiveData<BibleVerse> getVerseById(int id) {
        return bibleVerseDao.getVerseById(id);
    }
    
    public LiveData<Integer> getVersesCount() {
        return bibleVerseDao.getVersesCount();
    }
    
    public void insert(BibleVerse verse) {
        executor.execute(() -> bibleVerseDao.insert(verse));
    }
    
    public void insertAll(List<BibleVerse> verses) {
        executor.execute(() -> bibleVerseDao.insertAll(verses));
    }
    
    public BibleVerse getFirstVerse() {
        return bibleVerseDao.getFirstVerse();
    }
}
