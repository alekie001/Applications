package com.visionboard.app.domain.repository

import androidx.lifecycle.LiveData
import com.visionboard.app.database.VisionItemDao
import com.visionboard.app.models.VisionItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class VisionRepository @Inject constructor(
    private val visionItemDao: VisionItemDao
) {
    
    fun getAllVisionItems(): LiveData<List<VisionItem>> {
        return visionItemDao.getAllVisionItems()
    }
    
    suspend fun getAllVisionItemsSync(): List<VisionItem> = withContext(Dispatchers.IO) {
        visionItemDao.getAllVisionItemsSync()
    }
    
    fun getVisionItemById(id: Int): LiveData<VisionItem> {
        return visionItemDao.getVisionItemById(id)
    }
    
    suspend fun insertVisionItem(visionItem: VisionItem): Long = withContext(Dispatchers.IO) {
        visionItemDao.insert(visionItem)
    }
    
    suspend fun upsertVisionItem(visionItem: VisionItem) = withContext(Dispatchers.IO) {
        visionItemDao.upsert(visionItem)
    }
    
    suspend fun updateVisionItem(visionItem: VisionItem) = withContext(Dispatchers.IO) {
        visionItem.updatedAt = System.currentTimeMillis()
        visionItemDao.update(visionItem)
    }
    
    suspend fun deleteVisionItem(visionItem: VisionItem) = withContext(Dispatchers.IO) {
        visionItemDao.delete(visionItem)
    }
    
    suspend fun deleteVisionItemById(id: Int) = withContext(Dispatchers.IO) {
        visionItemDao.deleteById(id)
    }

    // Change tracking methods for incremental sync
    suspend fun getModifiedSince(timestamp: Long): List<VisionItem> = withContext(Dispatchers.IO) {
        visionItemDao.getModifiedSince(timestamp)
    }

    suspend fun getModifiedIds(timestamp: Long): List<Int> = withContext(Dispatchers.IO) {
        visionItemDao.getModifiedIds(timestamp)
    }

    suspend fun getRecentItems(limit: Int): List<VisionItem> = withContext(Dispatchers.IO) {
        visionItemDao.getRecentItems(limit)
    }
}
