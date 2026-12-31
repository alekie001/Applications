package com.visionboard.app.presentation.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.visionboard.app.data.local.ImageStore
import com.visionboard.app.domain.repository.VisionRepository
import com.visionboard.app.models.VisionItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class VisionViewModel @Inject constructor(private val visions: VisionRepository) : ViewModel() {

    val allVisions: LiveData<List<VisionItem>> = visions.all

    fun addVision(title: String, description: String, imagePath: String = "", category: String = "") {
        viewModelScope.launch {
            visions.add(VisionItem(title, description, imagePath).also { it.category = category })
        }
    }

    fun updateVision(item: VisionItem, title: String, description: String, imagePath: String, category: String) {
        val replaced = item.imagePath.takeIf { it != imagePath }
        item.title = title
        item.description = description
        item.imagePath = imagePath
        item.category = category
        viewModelScope.launch {
            visions.update(item)
            withContext(Dispatchers.IO) { ImageStore.delete(replaced) }
        }
    }

    fun setAchieved(item: VisionItem, achieved: Boolean) {
        item.achieved = achieved
        viewModelScope.launch { visions.update(item) }
    }

    fun deleteVision(item: VisionItem) {
        viewModelScope.launch { visions.delete(item) }
    }
}
