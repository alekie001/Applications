package com.visionboard.app.domain.repository

import androidx.lifecycle.LiveData
import com.visionboard.app.database.StickyNoteDao
import com.visionboard.app.models.StickyNote
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class StickyNoteRepository @Inject constructor(
    private val stickyNoteDao: StickyNoteDao
) {
    
    fun getAllStickyNotes(): LiveData<List<StickyNote>> {
        return stickyNoteDao.getAllStickyNotes()
    }
    
    suspend fun getAllNotesSync(): List<StickyNote> = withContext(Dispatchers.IO) {
        stickyNoteDao.getAllStickyNotesSync()
    }
    
    fun getStickyNoteById(id: Int): LiveData<StickyNote> {
        return stickyNoteDao.getStickyNoteById(id)
    }
    
    suspend fun insertStickyNote(stickyNote: StickyNote): Long = withContext(Dispatchers.IO) {
        stickyNoteDao.insert(stickyNote)
    }
    
    suspend fun upsertStickyNote(stickyNote: StickyNote) = withContext(Dispatchers.IO) {
        stickyNoteDao.upsert(stickyNote)
    }
    
    suspend fun updateStickyNote(stickyNote: StickyNote) = withContext(Dispatchers.IO) {
        stickyNote.updatedAt = System.currentTimeMillis()
        stickyNoteDao.update(stickyNote)
    }
    
    suspend fun deleteStickyNote(stickyNote: StickyNote) = withContext(Dispatchers.IO) {
        stickyNoteDao.delete(stickyNote)
    }
    
    suspend fun deleteStickyNoteById(id: Int) = withContext(Dispatchers.IO) {
        stickyNoteDao.deleteById(id)
    }

    // Change tracking methods for incremental sync
    suspend fun getModifiedSince(timestamp: Long): List<StickyNote> = withContext(Dispatchers.IO) {
        stickyNoteDao.getModifiedSince(timestamp)
    }

    suspend fun getModifiedIds(timestamp: Long): List<Int> = withContext(Dispatchers.IO) {
        stickyNoteDao.getModifiedIds(timestamp)
    }

    suspend fun getRecentNotes(limit: Int): List<StickyNote> = withContext(Dispatchers.IO) {
        stickyNoteDao.getRecentNotes(limit)
    }
}
