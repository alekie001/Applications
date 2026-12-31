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
import android.content.Context
import com.visionboard.app.data.local.BibleVerse
import com.visionboard.app.data.local.EsvCache
import com.visionboard.app.data.remote.EsvRemote
import com.visionboard.app.domain.verse.VerseReader
import com.visionboard.app.domain.verse.VerseState
import com.visionboard.app.domain.verse.VerseVersion
import com.visionboard.app.utils.PreferenceManager
import kotlinx.coroutines.Job
import java.io.File
import com.visionboard.app.data.local.UpdatesCache
import com.visionboard.app.data.local.verseOfTheDay
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.visionboard.app.data.remote.Quote
import com.visionboard.app.data.remote.UpdatesRemote
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.visionboard.app.domain.repository.UserRepository
import com.visionboard.app.domain.repository.VisionRepository
import com.visionboard.app.models.User
import com.visionboard.app.models.VisionItem
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    visionRepository: VisionRepository,
    @ApplicationContext private val context: Context,
    private val userRepository: UserRepository,
    eventRepository: EventRepository,
    noteRepository: StickyNoteRepository,
    esv: EsvRemote,
    private val remote: UpdatesRemote,
    private val cache: UpdatesCache
) : ViewModel() {
    
    val user: LiveData<User> = userRepository.getCurrentUserLive()
    val events: LiveData<List<Event>> = eventRepository.all
    val notes: LiveData<List<StickyNote>> = noteRepository.all
    val visionItems: LiveData<List<VisionItem>> = visionRepository.all

    fun greetingName(account: User?): String = userRepository.greetingName(account)

    private val preferences = PreferenceManager(context)
    private val reader = VerseReader(esv, EsvCache(File(context.cacheDir, "esv.json")))
    private var original: BibleVerse? = null
    private var verseJob: Job? = null

    var verse by mutableStateOf<VerseState?>(null)
        private set
    
    /** Today's quote from the web, the last one saved, or a built-in one before any has loaded. */
    var quote by mutableStateOf(cache.loadQuote()?.second ?: BUILT_IN_QUOTE)
        private set

    init {
        refresh()
    }

    /** Brings the verse and quote up to today. */
    fun refresh() {
        viewModelScope.launch {
            val today = withContext(Dispatchers.IO) { verseOfTheDay(context) }
            if (today != original) {
                original = today
                showVerse()
            }
        }
        refreshQuote()
    }

    /** Switches the verse between the World English Bible and the ESV, and remembers the choice. */
    fun switchVersion() {
        preferences.isReadingEsv = !preferences.isReadingEsv
        showVerse()
    }

    /** Shows the verse in the chosen version. Also tries again after a failure. */
    fun showVerse() {
        val today = original ?: return
        val chosen = if (preferences.isReadingEsv) VerseVersion.ESV else VerseVersion.WEB
        // Switching back must not be undone by an ESV reply that arrives late.
        verseJob?.cancel()
        verse = reader.start(today, chosen)
        if (chosen == VerseVersion.ESV) verseJob = viewModelScope.launch { verse = reader.esv(today) }
    }

    /** Fetches a new quote at most once a day. */
    private fun refreshQuote() {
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
