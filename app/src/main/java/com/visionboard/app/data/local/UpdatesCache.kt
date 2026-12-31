package com.visionboard.app.data.local

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.visionboard.app.data.remote.Quote
import com.visionboard.app.data.remote.UpdateItem
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

/** The last successful result of each feed, for when there is no connection. */
class UpdatesCache @Inject constructor(@ApplicationContext context: Context) {

    private val preferences = context.getSharedPreferences("updates_cache", Context.MODE_PRIVATE)
    private val type = object : TypeToken<List<UpdateItem>>() {}.type

    fun load(feed: String): List<UpdateItem> = runCatching {
        Gson().fromJson<List<UpdateItem>>(preferences.getString(feed, null), type)
    }.getOrNull().orEmpty()

    /** The last fetched quote and the day it was fetched on. */
    fun loadQuote(): Pair<String, Quote>? = runCatching {
        val day = preferences.getString("quote_day", null)!!
        day to Gson().fromJson(preferences.getString("quote", null), Quote::class.java)!!
    }.getOrNull()

    fun saveQuote(day: String, quote: Quote) {
        preferences.edit().putString("quote_day", day).putString("quote", Gson().toJson(quote)).apply()
    }

    fun save(feed: String, items: List<UpdateItem>) {
        preferences.edit().putString(feed, Gson().toJson(items)).apply()
    }
}
