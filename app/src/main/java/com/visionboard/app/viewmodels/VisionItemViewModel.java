package com.visionboard.app.viewmodels;

import android.app.Application;

import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;

import com.visionboard.app.models.VisionItem;
import com.visionboard.app.repository.VisionItemRepository;

import java.util.List;

import dagger.hilt.android.lifecycle.HiltViewModel;

import javax.inject.Inject;

@HiltViewModel
public class VisionItemViewModel extends AndroidViewModel {
    
    private final VisionItemRepository repository;
    private final LiveData<List<VisionItem>> allVisionItems;
    
    @Inject
    public VisionItemViewModel(Application application) {
        super(application);
        this.repository = new VisionItemRepository(application);
        this.allVisionItems = repository.getAllVisionItems();
    }
    
    public LiveData<List<VisionItem>> getAllVisionItems() {
        return allVisionItems;
    }
    
    public LiveData<VisionItem> getVisionItemById(int id) {
        return repository.getVisionItemById(id);
    }
    
    public void insert(VisionItem visionItem) {
        repository.insert(visionItem);
    }
    
    public void update(VisionItem visionItem) {
        repository.update(visionItem);
    }
    
    public void delete(VisionItem visionItem) {
        repository.delete(visionItem);
    }
    
    public void deleteById(int id) {
        repository.deleteById(id);
    }
}
