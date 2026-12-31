package com.visionboard.app.presentation.ui.notes

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar

class NoteTextTest {

    private fun time(day: Int, hour: Int) = Calendar.getInstance().apply {
        clear()
        set(2026, Calendar.DECEMBER, day, hour, 45)
    }.timeInMillis

    @Test
    fun firstLineIsTheTitleAndTheRestAreLines() {
        assertEquals("Things to remember", noteTitle("  Things to remember\n\nBuy groceries\n Reply "))
        assertEquals(listOf("Buy groceries", "Reply"), noteLines("  Things to remember\n\nBuy groceries\n Reply "))
    }

    @Test
    fun aOneLineNoteShowsItsTextInBothPlaces() {
        assertEquals(listOf("Call mum"), noteLines("Call mum"))
    }

    @Test
    fun datesReadAsTodayYesterdayOrTheDay() {
        val now = time(30, 21)

        assertEquals("Today • 8:45 PM", noteDate(time(30, 20), now))
        assertEquals("Yesterday", noteDate(time(29, 23), now))
        assertEquals("Dec 28", noteDate(time(28, 9), now))
    }

    @Test
    fun searchIgnoresCaseAndBlankSearchKeepsEverything() {
        assertEquals(true, matches("Buy Groceries", "  grocer "))
        assertEquals(true, matches("Anything", ""))
        assertEquals(false, matches("Buy milk", "eggs"))
    }
}
