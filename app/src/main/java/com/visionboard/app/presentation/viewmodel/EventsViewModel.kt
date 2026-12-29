package com.visionboard.app.presentation.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.visionboard.app.domain.repository.EventRepository
import com.visionboard.app.models.Event
import com.visionboard.app.notifications.ReminderScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EventsViewModel @Inject constructor(
    private val eventRepository: EventRepository,
    private val reminderScheduler: ReminderScheduler
) : ViewModel() {
    
    val allEvents: LiveData<List<Event>> = eventRepository.getAllEvents()
    val upcomingEvents: LiveData<List<Event>> = eventRepository.getUpcomingEvents()
    
    fun addEvent(title: String, description: String, eventTime: Long, reminderMinutes: Int = 15) {
        viewModelScope.launch {
            val event = Event(title, description, eventTime, reminderMinutes)
            event.id = eventRepository.insertEvent(event).toInt()
            reminderScheduler.schedule(event)
        }
    }
    
    fun updateEvent(event: Event) {
        viewModelScope.launch {
            event.updatedAt = System.currentTimeMillis()
            eventRepository.updateEvent(event)
            reminderScheduler.cancel(event.id)
            if (!event.isCompleted) reminderScheduler.schedule(event)
        }
    }
    
    fun deleteEvent(event: Event) {
        viewModelScope.launch {
            eventRepository.deleteEvent(event)
            reminderScheduler.cancel(event.id)
        }
    }
    
    fun deleteEventById(id: Int) {
        viewModelScope.launch {
            eventRepository.deleteEventById(id)
            reminderScheduler.cancel(id)
        }
    }
    
    fun markEventAsCompleted(event: Event) {
        viewModelScope.launch {
            event.isCompleted = true
            event.updatedAt = System.currentTimeMillis()
            eventRepository.updateEvent(event)
            reminderScheduler.cancel(event.id)
        }
    }
}
