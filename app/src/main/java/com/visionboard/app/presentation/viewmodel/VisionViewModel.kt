package com.visionboard.app.presentation.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.visionboard.app.domain.repository.VisionRepository
import com.visionboard.app.models.VisionItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class VisionViewModel @Inject constructor(
    private val visionRepository: VisionRepository
) : ViewModel() {
    
    val allVisions: LiveData<List<VisionItem>> = visionRepository.getAllVisionItems()
    
    fun addVision(title: String, description: String, imagePath: String = "") {
        viewModelScope.launch {
            val visionItem = VisionItem(title, description, imagePath)
            visionRepository.insertVisionItem(visionItem)
        }
    }
    
    fun updateVision(visionItem: VisionItem) {
        viewModelScope.launch {
            visionRepository.updateVisionItem(visionItem)
        }
    }
    
    fun deleteVision(visionItem: VisionItem) {
        viewModelScope.launch {
            visionRepository.deleteVisionItem(visionItem)
        }
    }
    
    fun deleteVisionById(id: Int) {
        viewModelScope.launch {
            visionRepository.deleteVisionItemById(id)
        }
    }
}
