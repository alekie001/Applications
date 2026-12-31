package com.visionboard.app.presentation.ui.home

import org.junit.Assert.assertEquals
import org.junit.Test

class HomeSummaryTest {

    @Test
    fun visionPreviewCountsDreamsAndNamesOne() {
        assertEquals("Add your first dream and watch your board come alive.", visionSummary(emptyList()))
        assertEquals("1 dream on your board: New car.", visionSummary(listOf("New car")))
        assertEquals("2 dreams on your board, including New car.", visionSummary(listOf("New car", "Home")))
    }

    @Test
    fun eventPreviewNamesTheNextOne() {
        assertEquals("Nothing planned yet. Add your next step.", eventSummary(null, null))
        assertEquals("Next up: Interview, Thu 31 Dec.", eventSummary("Interview", "Thu 31 Dec"))
    }

    @Test
    fun notePreviewCountsNotesAndShowsTheLatest() {
        assertEquals("No notes yet. Jot down your first thought.", noteSummary(emptyList()))
        assertEquals("1 note. Latest: Shopping.", noteSummary(listOf("Shopping")))
        assertEquals("2 notes. Latest: Shopping.", noteSummary(listOf("Shopping", "Ideas")))
    }
}
