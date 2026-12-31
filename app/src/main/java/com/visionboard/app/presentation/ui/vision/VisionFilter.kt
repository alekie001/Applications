package com.visionboard.app.presentation.ui.vision

import com.visionboard.app.models.VisionItem

const val FILTER_ALL = "All"
const val FILTER_ACHIEVED = "Achieved"

/** The filters worth offering: only those that match something. Empty when there is nothing to choose. */
fun visionFilters(items: List<VisionItem>): List<String> {
    val categories = items.mapNotNull { it.category?.takeIf(String::isNotEmpty) }.distinct().sorted()
    val achieved = listOf(FILTER_ACHIEVED).filter { items.any { item -> item.achieved } }
    return (categories + achieved).let { if (it.isEmpty()) it else listOf(FILTER_ALL) + it }
}

fun filterVisions(items: List<VisionItem>, filter: String): List<VisionItem> = when (filter) {
    FILTER_ALL -> items
    FILTER_ACHIEVED -> items.filter { it.achieved }
    else -> items.filter { it.category == filter }
}
