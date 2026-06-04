package com.visionboard.app.workers;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import com.visionboard.app.models.BibleVerse;
import com.visionboard.app.repository.BibleVerseRepository;
import com.visionboard.app.utils.BibleVerseLoader;

import java.util.List;

public class BibleVerseInitializationWorker extends Worker {
    
    public BibleVerseInitializationWorker(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }
    
    @NonNull
    @Override
    public Result doWork() {
        try {
            // Load verses from assets
            List<BibleVerse> verses = BibleVerseLoader.loadVersesFromAssets(
                getApplicationContext(), 
                "bible_verses.json"
            );
            
            if (verses != null && !verses.isEmpty()) {
                BibleVerseRepository repository = new BibleVerseRepository(
                    (android.app.Application) getApplicationContext()
                );
                repository.insertAll(verses);
                return Result.success();
            } else {
                return Result.retry();
            }
        } catch (Exception e) {
            e.printStackTrace();
            return Result.retry();
        }
    }
}
