package com.visionboard.app.domain.repository

import androidx.lifecycle.LiveData
import com.visionboard.app.database.BibleVerseDao
import com.visionboard.app.models.BibleVerse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class BibleVerseRepository @Inject constructor(
    private val bibleVerseDao: BibleVerseDao
) {
    
    fun getRandomVerse(): LiveData<BibleVerse> {
        return bibleVerseDao.getRandomVerse()
    }
    
    fun getVerseById(id: Int): LiveData<BibleVerse> {
        return bibleVerseDao.getVerseById(id)
    }
    
    fun getVersesCount(): LiveData<Int> {
        return bibleVerseDao.getVersesCount()
    }
    
    suspend fun insertVerse(verse: BibleVerse): Long = withContext(Dispatchers.IO) {
        bibleVerseDao.insert(verse)
    }
    
    suspend fun insertVerses(verses: List<BibleVerse>) = withContext(Dispatchers.IO) {
        bibleVerseDao.insertAll(verses)
    }
    
    suspend fun getFirstVerse(): BibleVerse? = withContext(Dispatchers.IO) {
        bibleVerseDao.getFirstVerse()
    }
}
