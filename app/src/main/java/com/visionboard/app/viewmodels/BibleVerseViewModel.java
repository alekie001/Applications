package com.visionboard.app.viewmodels;

import android.app.Application;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.visionboard.app.models.BibleVerse;
import com.visionboard.app.repository.BibleVerseRepository;

import dagger.hilt.android.lifecycle.HiltViewModel;

import javax.inject.Inject;

@HiltViewModel
public class BibleVerseViewModel extends AndroidViewModel {
    
    private final BibleVerseRepository repository;
    private final LiveData<BibleVerse> randomVerse;
    private final LiveData<Integer> versesCount;
    
    @Inject
    public BibleVerseViewModel(Application application) {
        super(application);
        this.repository = new BibleVerseRepository(application);
        this.randomVerse = repository.getRandomVerse();
        this.versesCount = repository.getVersesCount();
    }
    
    public LiveData<BibleVerse> getRandomVerse() {
        return randomVerse;
    }
    
    public LiveData<BibleVerse> getVerseById(int id) {
        return repository.getVerseById(id);
    }
    
    public LiveData<Integer> getVersesCount() {
        return versesCount;
    }
}
