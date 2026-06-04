package com.visionboard.app.repository;

import android.app.Application;

import androidx.lifecycle.LiveData;

import com.visionboard.app.database.AppDatabase;
import com.visionboard.app.database.VisionItemDao;
import com.visionboard.app.models.VisionItem;

import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class VisionItemRepository {
    
    private final VisionItemDao visionItemDao;
    private final Executor executor = Executors.newSingleThreadExecutor();
    
    public VisionItemRepository(Application application) {
        AppDatabase database = AppDatabase.getInstance(application);
        this.visionItemDao = database.visionItemDao();
    }
    
    public LiveData<List<VisionItem>> getAllVisionItems() {
        return visionItemDao.getAllVisionItems();
    }
    
    public LiveData<VisionItem> getVisionItemById(int id) {
        return visionItemDao.getVisionItemById(id);
    }
    
    public void insert(VisionItem visionItem) {
        executor.execute(() -> visionItemDao.insert(visionItem));
    }
    
    public void update(VisionItem visionItem) {
        executor.execute(() -> visionItemDao.update(visionItem));
    }
    
    public void delete(VisionItem visionItem) {
        executor.execute(() -> visionItemDao.delete(visionItem));
    }
    
    public void deleteById(int id) {
        executor.execute(() -> visionItemDao.deleteById(id));
    }
}
