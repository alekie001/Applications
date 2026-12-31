package com.visionboard.app.data.local

import android.content.Context
import com.google.gson.JsonParser
import java.util.Calendar

/** From the World English Bible, which is in the public domain. */
data class BibleVerse(val reference: String, val text: String)

/** The same item all day, and the next one tomorrow. [day] is any count of days. */
fun <T> itemForDay(items: List<T>, day: Int): T = items[Math.floorMod(day, items.size)]

fun parseVerses(json: String): List<BibleVerse> = JsonParser.parseString(json).asJsonArray.map {
    val verse = it.asJsonObject
    BibleVerse(verse["reference"].asString, verse["text"].asString)
}

/** Reads a small file from the app, so call it off the main thread. */
fun verseOfTheDay(context: Context, now: Calendar = Calendar.getInstance()): BibleVerse {
    val json = context.assets.open("bible_verses.json").bufferedReader().use { it.readText() }
    return itemForDay(parseVerses(json), now.get(Calendar.YEAR) * 366 + now.get(Calendar.DAY_OF_YEAR))
}
