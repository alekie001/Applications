package com.visionboard.app.data.remote

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.visionboard.app.domain.repository.VisionRepository
import com.visionboard.app.domain.repository.EventRepository
import com.visionboard.app.domain.repository.StickyNoteRepository
import com.visionboard.app.models.SyncStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.atomic.AtomicInteger
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirestoreSyncService @Inject constructor(
    private val firestoreService: FirebaseFirestoreService,
    private val visionRepository: VisionRepository,
    private val eventRepository: EventRepository,
    private val noteRepository: StickyNoteRepository
) {
    
    private val _syncStatus = MutableLiveData<SyncStatus>(
        SyncStatus(isSyncing = false)
    )
    val syncStatus: LiveData<SyncStatus> = _syncStatus
    
    suspend fun syncAllData(userId: String): Result<SyncStatus> {
        return withContext(Dispatchers.IO) {
            try {
                _syncStatus.postValue(SyncStatus(isSyncing = true))
                
                val syncStartTime = System.currentTimeMillis()
                var itemsSynced = 0
                val errors = mutableListOf<String>()
                
                // Sync visions
                try {
                    val visions = visionRepository.getAllVisionItemsSync()
                    firestoreService.saveVisions(userId, visions)
                    itemsSynced += visions.size
                } catch (e: Exception) {
                    errors.add("Vision sync failed: ${e.message}")
                }
                
                // Sync events
                try {
                    val events = eventRepository.getAllEventsSync()
                    firestoreService.saveEvents(userId, events)
                    itemsSynced += events.size
                } catch (e: Exception) {
                    errors.add("Event sync failed: ${e.message}")
                }
                
                // Sync notes
                try {
                    val notes = noteRepository.getAllNotesSync()
                    firestoreService.saveNotes(userId, notes)
                    itemsSynced += notes.size
                } catch (e: Exception) {
                    errors.add("Note sync failed: ${e.message}")
                }
                
                val newStatus = SyncStatus(
                    isSyncing = false,
                    lastSyncTime = System.currentTimeMillis(),
                    itemsSynced = itemsSynced,
                    syncError = if (errors.isNotEmpty()) errors.joinToString(", ") else null
                )
                
                _syncStatus.postValue(newStatus)
                Result.success(newStatus)
                
            } catch (e: Exception) {
                val failureStatus = SyncStatus(
                    isSyncing = false,
                    syncError = e.message
                )
                _syncStatus.postValue(failureStatus)
                Result.failure(e)
            }
        }
    }
    
    suspend fun syncVisions(userId: String): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                val visions = visionRepository.getAllVisionItemsSync()
                firestoreService.saveVisions(userId, visions)
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    suspend fun syncEvents(userId: String): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                val events = eventRepository.getAllEventsSync()
                firestoreService.saveEvents(userId, events)
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    suspend fun syncNotes(userId: String): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                val notes = noteRepository.getAllNotesSync()
                firestoreService.saveNotes(userId, notes)
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    suspend fun pullDataFromCloud(userId: String): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                _syncStatus.postValue(SyncStatus(isSyncing = true))
                
                // Pull visions
                firestoreService.getVisions(userId).fold(
                    onSuccess = { visions ->
                        visions.forEach { visionRepository.insertVisionItem(it) }
                    },
                    onFailure = { /* Log error but continue */ }
                )
                
                // Pull events
                firestoreService.getEvents(userId).fold(
                    onSuccess = { events ->
                        events.forEach { eventRepository.insertEvent(it) }
                    },
                    onFailure = { /* Log error but continue */ }
                )
                
                // Pull notes
                firestoreService.getNotes(userId).fold(
                    onSuccess = { notes ->
                        notes.forEach { noteRepository.insertStickyNote(it) }
                    },
                    onFailure = { /* Log error but continue */ }
                )
                
                _syncStatus.postValue(SyncStatus(
                    isSyncing = false,
                    lastSyncTime = System.currentTimeMillis()
                ))
                
                Result.success(Unit)
            } catch (e: Exception) {
                _syncStatus.postValue(SyncStatus(
                    isSyncing = false,
                    syncError = e.message
                ))
                Result.failure(e)
            }
        }
    }
}
