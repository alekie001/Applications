package com.visionboard.app.presentation.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.visionboard.app.domain.repository.EventRepository
import com.visionboard.app.models.Event
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EventsViewModel @Inject constructor(
    private val eventRepository: EventRepository
) : ViewModel() {
    
    val allEvents: LiveData<List<Event>> = eventRepository.getAllEvents()
    val upcomingEvents: LiveData<List<Event>> = eventRepository.getUpcomingEvents()
    
    fun addEvent(title: String, description: String, eventTime: Long, reminderMinutes: Int = 15) {
        viewModelScope.launch {
            val event = Event(title, description, eventTime, reminderMinutes)
            eventRepository.insertEvent(event)
        }
    }
    
    fun updateEvent(event: Event) {
        viewModelScope.launch {
            eventRepository.updateEvent(event)
        }
    }
    
    fun deleteEvent(event: Event) {
        viewModelScope.launch {
            eventRepository.deleteEvent(event)
        }
    }
    
    fun deleteEventById(id: Int) {
        viewModelScope.launch {
            eventRepository.deleteEventById(id)
        }
    }
    
    fun markEventAsCompleted(event: Event) {
        viewModelScope.launch {
            event.isCompleted = true
            eventRepository.updateEvent(event)
        }
    }
}
