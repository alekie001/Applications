package com.visionboard.app.presentation.viewmodel

import com.visionboard.app.domain.repository.EventRepository
import com.visionboard.app.domain.repository.StickyNoteRepository
import com.visionboard.app.models.Event
import com.visionboard.app.models.StickyNote
import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import com.visionboard.app.domain.repository.BibleVerseRepository
import com.visionboard.app.domain.repository.UserRepository
import com.visionboard.app.domain.repository.VisionRepository
import com.visionboard.app.models.BibleVerse
import com.visionboard.app.models.User
import com.visionboard.app.models.VisionItem
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val visionRepository: VisionRepository,
    private val bibleVerseRepository: BibleVerseRepository,
    userRepository: UserRepository,
    eventRepository: EventRepository,
    noteRepository: StickyNoteRepository
) : ViewModel() {
    
    val user: LiveData<User> = userRepository.getCurrentUserLive()
    val events: LiveData<List<Event>> = eventRepository.getAllEvents()
    val notes: LiveData<List<StickyNote>> = noteRepository.getAllStickyNotes()
    val visionItems: LiveData<List<VisionItem>> = visionRepository.getAllVisionItems()
    val randomBibleVerse: LiveData<BibleVerse> = bibleVerseRepository.getRandomVerse()
    
    // Daily quote (static for MVP)
    val dailyQuote = "The secret of getting ahead is getting started. Take the first step in faith — you don't have to see the whole staircase."
    val dailyQuoteAuthor = "Martin Luther King Jr."
}
