package com.visionboard.app.presentation.viewmodel

import com.visionboard.app.domain.repository.EventRepository
import com.visionboard.app.domain.repository.StickyNoteRepository
import com.visionboard.app.models.Event
import com.visionboard.app.models.StickyNote
import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.visionboard.app.data.local.UpdatesCache
import com.visionboard.app.data.remote.Quote
import com.visionboard.app.data.remote.UpdatesRemote
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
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
    noteRepository: StickyNoteRepository,
    private val remote: UpdatesRemote,
    private val cache: UpdatesCache
) : ViewModel() {
    
    val user: LiveData<User> = userRepository.getCurrentUserLive()
    val events: LiveData<List<Event>> = eventRepository.getAllEvents()
    val notes: LiveData<List<StickyNote>> = noteRepository.getAllStickyNotes()
    val visionItems: LiveData<List<VisionItem>> = visionRepository.getAllVisionItems()
    val randomBibleVerse: LiveData<BibleVerse> = bibleVerseRepository.getRandomVerse()
    
    /** Today's quote from the web, the last one saved, or a built-in one before any has loaded. */
    var quote by mutableStateOf(cache.loadQuote()?.second ?: BUILT_IN_QUOTE)
        private set

    init {
        refreshQuote()
    }

    /** Fetches a new quote at most once a day. */
    fun refreshQuote() {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        if (cache.loadQuote()?.first == today) return
        viewModelScope.launch {
            try {
                quote = remote.todaysQuote()
                cache.saveQuote(today, quote)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // Offline or unavailable: keep what is showing.
            }
        }
    }

    private companion object {
        val BUILT_IN_QUOTE = Quote(
            "The secret of getting ahead is getting started. Take the first step in faith — you don't have to see the whole staircase.",
            "Martin Luther King Jr.",
            fromWeb = false
        )
    }
}
