package com.visionboard.app.data.local

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import java.io.File

/**
 * Crossway allows 500 verses or half a book, whichever is less. This is under half of the
 * shortest book in bible_verses.json, so the rule holds whatever is kept.
 */
const val ESV_CACHE_VERSES = 25

data class CachedPassage(val reference: String, val text: String, val savedAt: Long)

/** How many verses a reference like "Proverbs 3:5-6" covers. */
fun verseCount(reference: String): Int {
    val verses = reference.substringAfterLast(':').split('-').mapNotNull { it.trim().toIntOrNull() }
    return if (verses.size == 2) (verses[1] - verses[0] + 1).coerceAtLeast(1) else 1
}

/** Adds [added], then drops the oldest until at most [limit] verses are left. */
fun withPassage(saved: List<CachedPassage>, added: CachedPassage, limit: Int = ESV_CACHE_VERSES): List<CachedPassage> {
    val kept = (saved.filter { it.reference != added.reference } + added).sortedBy { it.savedAt }.toMutableList()
    while (kept.isNotEmpty() && kept.sumOf { verseCount(it.reference) } > limit) kept.removeAt(0)
    return kept
}

/** ESV passages for when there is no connection. The cache folder is never backed up. */
class EsvCache(private val file: File) {

    @Synchronized
    fun find(reference: String): CachedPassage? = load().firstOrNull { it.reference == reference }

    @Synchronized
    fun save(passage: CachedPassage) {
        val json = JsonArray()
        for (item in withPassage(load(), passage)) {
            json.add(JsonObject().apply {
                addProperty("reference", item.reference)
                addProperty("text", item.text)
                addProperty("savedAt", item.savedAt)
            })
        }
        // A full disk only means asking again next time.
        runCatching { file.writeText(json.toString()) }
    }

    private fun load(): List<CachedPassage> = runCatching {
        JsonParser.parseString(file.readText()).asJsonArray.map {
            val item = it.asJsonObject
            CachedPassage(item["reference"].asString, item["text"].asString, item["savedAt"].asLong)
        }
    }.getOrDefault(emptyList())
}
