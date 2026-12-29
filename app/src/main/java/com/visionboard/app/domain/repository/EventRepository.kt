package com.visionboard.app.domain.repository

import androidx.lifecycle.LiveData
import com.visionboard.app.database.EventDao
import com.visionboard.app.models.Event
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class EventRepository @Inject constructor(
    private val eventDao: EventDao
) {
    
    fun getAllEvents(): LiveData<List<Event>> {
        return eventDao.getAllEvents()
    }
    
    suspend fun getAllEventsSync(): List<Event> = withContext(Dispatchers.IO) {
        eventDao.getAllEventsSync()
    }
    
    fun getEventById(id: Int): LiveData<Event> {
        return eventDao.getEventById(id)
    }
    
    fun getUpcomingEvents(): LiveData<List<Event>> {
        return eventDao.getUpcomingEvents()
    }
    
    suspend fun insertEvent(event: Event): Long = withContext(Dispatchers.IO) {
        eventDao.insert(event)
    }
    
    suspend fun upsertEvent(event: Event) = withContext(Dispatchers.IO) {
        eventDao.upsert(event)
    }
    
    suspend fun updateEvent(event: Event) = withContext(Dispatchers.IO) {
        event.updatedAt = System.currentTimeMillis()
        eventDao.update(event)
    }
    
    suspend fun deleteEvent(event: Event) = withContext(Dispatchers.IO) {
        eventDao.delete(event)
    }
    
    suspend fun deleteEventById(id: Int) = withContext(Dispatchers.IO) {
        eventDao.deleteById(id)
    }

    // Change tracking methods for incremental sync
    suspend fun getModifiedSince(timestamp: Long): List<Event> = withContext(Dispatchers.IO) {
        eventDao.getModifiedSince(timestamp)
    }

    suspend fun getModifiedIds(timestamp: Long): List<Int> = withContext(Dispatchers.IO) {
        eventDao.getModifiedIds(timestamp)
    }

    suspend fun getRecentEvents(limit: Int): List<Event> = withContext(Dispatchers.IO) {
        eventDao.getRecentEvents(limit)
    }
}
