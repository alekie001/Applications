package com.visionboard.app.presentation.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.visionboard.app.domain.repository.BibleVerseRepository
import com.visionboard.app.domain.repository.VisionRepository
import com.visionboard.app.models.BibleVerse
import com.visionboard.app.models.VisionItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val visionRepository: VisionRepository,
    private val bibleVerseRepository: BibleVerseRepository
) : ViewModel() {
    
    val visionItems: LiveData<List<VisionItem>> = visionRepository.getAllVisionItems()
    val randomBibleVerse: LiveData<BibleVerse> = bibleVerseRepository.getRandomVerse()
    
    // Daily quote (static for MVP)
    val dailyQuote = "The secret of getting ahead is getting started. Take the first step in faith — you don't have to see the whole staircase."
    val dailyQuoteAuthor = "Martin Luther King Jr."
    
    init {
        // Initialize with default Bible verse if database is empty
        viewModelScope.launch {
            val count = bibleVerseRepository.getVersesCount()
            if (count.value == 0) {
                initializeBibleVerses()
            }
        }
    }
    
    private suspend fun initializeBibleVerses() {
        val defaultVerses = listOf(
            BibleVerse("Jeremiah", 29, 11, "\"For I know the plans I have for you, declares the Lord, plans to prosper you and not to harm you, plans to give you hope and a future.\"", "Jeremiah 29:11"),
            BibleVerse("Proverbs", 3, 5, "\"Trust in the Lord with all your heart and lean not on your own understanding.\"", "Proverbs 3:5"),
            BibleVerse("Philippians", 4, 13, "\"I can do all this through him who gives me strength.\"", "Philippians 4:13"),
            BibleVerse("Psalm", 23, 4, "\"Even though I walk through the darkest valley, I will fear no evil, for you are with me.\"", "Psalm 23:4"),
            BibleVerse("John", 3, 16, "\"For God so loved the world that he gave his one and only Son, that whoever believes in him shall not perish but have eternal life.\"", "John 3:16")
        )
        bibleVerseRepository.insertVerses(defaultVerses)
    }
}
