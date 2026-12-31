package com.visionboard.app.presentation.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.visionboard.app.domain.repository.EventRepository
import com.visionboard.app.models.Event
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Reminders follow the events by themselves: see EventRepository. */
@HiltViewModel
class EventsViewModel @Inject constructor(private val events: EventRepository) : ViewModel() {

    val allEvents: LiveData<List<Event>> = events.all

    fun addEvent(title: String, description: String, eventTime: Long, reminderMinutes: Int) {
        viewModelScope.launch { events.add(Event(title, description, eventTime, reminderMinutes)) }
    }

    fun updateEvent(event: Event, title: String, description: String, eventTime: Long, reminderMinutes: Int) {
        event.title = title
        event.description = description
        event.eventTime = eventTime
        event.reminderMinutes = reminderMinutes
        viewModelScope.launch { events.update(event) }
    }

    fun setCompleted(event: Event, completed: Boolean) {
        event.isCompleted = completed
        viewModelScope.launch { events.update(event) }
    }

    fun deleteEvent(event: Event) {
        viewModelScope.launch { events.delete(event) }
    }
}
