package com.visionboard.app.data.local

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class DailyVerseTest {

    @Test
    fun movesOnEachDayAndStartsAgainAtTheEnd() {
        assertEquals(listOf("b", "c", "a"), (4..6).map { itemForDay(listOf("a", "b", "c"), it) })
    }

    @Test
    fun everyShippedVerseCanBeRead() {
        val verses = parseVerses(File("src/main/assets/bible_verses.json").readText())

        assertTrue(verses.size >= 20)
        assertTrue(verses.all { it.reference.isNotBlank() && it.text.isNotBlank() })
        assertEquals(verses.size, verses.distinctBy { it.reference }.size)
    }
}
