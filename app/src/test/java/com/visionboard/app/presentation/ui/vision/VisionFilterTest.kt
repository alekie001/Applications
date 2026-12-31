package com.visionboard.app.presentation.ui.vision

import com.visionboard.app.models.VisionItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VisionFilterTest {

    private fun vision(title: String, category: String? = null, achieved: Boolean = false) =
        VisionItem(title, "", "").also { it.category = category; it.achieved = achieved }

    private val items = listOf(vision("a", "Travel"), vision("b", "Health", true), vision("c", "Travel"), vision("d"))

    @Test
    fun offersOnlyFiltersThatMatchSomething() {
        assertEquals(listOf("All", "Health", "Travel", "Achieved"), visionFilters(items))
        assertTrue(visionFilters(listOf(vision("a"), vision("b", ""))).isEmpty())
    }

    @Test
    fun filtersByCategoryAndByAchieved() {
        assertEquals(listOf("a", "c"), filterVisions(items, "Travel").map { it.title })
        assertEquals(listOf("b"), filterVisions(items, FILTER_ACHIEVED).map { it.title })
        assertEquals(4, filterVisions(items, FILTER_ALL).size)
    }
}
