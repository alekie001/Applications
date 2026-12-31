package com.visionboard.app.data.remote

import com.google.gson.JsonObject
import com.google.gson.JsonParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

/** One story or project from outside the app. */
data class UpdateItem(val title: String, val detail: String, val url: String)

private const val HACKER_NEWS = "https://hacker-news.firebaseio.com/v0"
private const val GITHUB_SEARCH = "https://api.github.com/search/repositories"

private fun JsonObject.text(name: String): String? =
    get(name)?.takeIf { it.isJsonPrimitive }?.asString?.takeIf { it.isNotBlank() }

private fun JsonObject.number(name: String): Long =
    get(name)?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isNumber }?.asLong ?: 0

/** Links come from strangers, so only web addresses are ever opened. */
private fun webLink(url: String?): String? =
    url?.takeIf { it.startsWith("https://") || it.startsWith("http://") }

private fun count(n: Long, word: String) = if (n == 1L) "1 $word" else "$n ${word}s"

/** A motivation message. [fromWeb] ones must be credited to ZenQuotes on screen. */
data class Quote(val text: String, val author: String, val fromWeb: Boolean = true)

/** The quote in a ZenQuotes reply, or null if it holds a notice from the site instead. */
fun parseQuote(json: String): Quote? = runCatching {
    val quote = JsonParser.parseString(json).asJsonArray.first().asJsonObject
    val text = quote.text("q")?.trim() ?: return null
    val author = quote.text("a")?.trim() ?: return null
    // Rate limit messages arrive as quotes by the site itself.
    if (author == "zenquotes.io") return null
    Quote(text, author)
}.getOrNull()

/** A Hacker News item, or null if it was removed or can't be read. */
fun parseStory(json: String): UpdateItem? = runCatching {
    val story = JsonParser.parseString(json).asJsonObject
    if (story.has("deleted") || story.has("dead")) return null
    val title = story.text("title") ?: return null
    val url = webLink(story.text("url")) ?: "https://news.ycombinator.com/item?id=${story.number("id")}"
    UpdateItem(title, count(story.number("score"), "point"), url)
}.getOrNull()

/** The result of a GitHub repository search. Throws if it isn't one. */
fun parseProjects(json: String): List<UpdateItem> =
    JsonParser.parseString(json).asJsonObject.getAsJsonArray("items").mapNotNull { element ->
        val project = element.asJsonObject
        val name = project.text("full_name") ?: return@mapNotNull null
        val url = webLink(project.text("html_url")) ?: return@mapNotNull null
        val stars = count(project.number("stargazers_count"), "star")
        val detail = listOfNotNull(stars, project.text("description")).joinToString(" · ")
        UpdateItem(name, detail, url)
    }

/** The date seven days before [now], as GitHub search expects it. */
fun weekBefore(now: Long): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(now - 7 * 24 * 60 * 60_000L))

/** Reads the public Hacker News, GitHub and ZenQuotes feeds. None needs a key. */
class UpdatesRemote @Inject constructor() {

    suspend fun topStories(): List<UpdateItem> = coroutineScope {
        val ids = withContext(Dispatchers.IO) {
            JsonParser.parseString(get("$HACKER_NEWS/topstories.json")).asJsonArray.take(15).map { it.asLong }
        }
        ids.map { id ->
            // One story failing should not lose the rest.
            async(Dispatchers.IO) { runCatching { parseStory(get("$HACKER_NEWS/item/$id.json")) }.getOrNull() }
        }.awaitAll().filterNotNull().ifEmpty { throw IOException("No stories could be read") }
    }

    suspend fun newProjects(): List<UpdateItem> = withContext(Dispatchers.IO) {
        val since = weekBefore(System.currentTimeMillis())
        parseProjects(get("$GITHUB_SEARCH?q=created:%3E$since&sort=stars&order=desc&per_page=10"))
    }

    suspend fun todaysQuote(): Quote = withContext(Dispatchers.IO) {
        parseQuote(get("https://zenquotes.io/api/today")) ?: throw IOException("No quote in the reply")
    }

    private fun get(address: String): String {
        val connection = URL(address).openConnection() as HttpURLConnection
        return try {
            connection.connectTimeout = 10_000
            connection.readTimeout = 10_000
            // GitHub refuses requests without a User-Agent.
            connection.setRequestProperty("User-Agent", "android-app")
            if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                throw IOException("HTTP ${connection.responseCode}")
            }
            connection.inputStream.bufferedReader().use { it.readText() }
        } finally {
            connection.disconnect()
        }
    }
}
