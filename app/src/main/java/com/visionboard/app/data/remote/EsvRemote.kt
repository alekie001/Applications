package com.visionboard.app.data.remote

import com.google.gson.JsonParser
import com.visionboard.app.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import javax.inject.Inject

enum class EsvProblem { OFFLINE, NOT_SET_UP, INVALID_REFERENCE, BUSY, UNAVAILABLE }

sealed interface EsvReply {
    /** [text] is exactly as Crossway sent it. Never change it. */
    data class Passage(val text: String) : EsvReply
    data class Failure(val problem: EsvProblem) : EsvReply
}

fun interface EsvSource {
    suspend fun fetch(reference: String): EsvReply
}

/** Reads a reply from the server in `esv-server`. */
fun parseEsvReply(status: Int, body: String): EsvReply {
    val json = runCatching { JsonParser.parseString(body).asJsonObject }.getOrNull()
    fun text(name: String) = json?.get(name)?.takeIf { it.isJsonPrimitive }?.asString?.takeIf { it.isNotBlank() }
    if (status == HttpURLConnection.HTTP_OK) {
        return text("text")?.let { EsvReply.Passage(it) } ?: EsvReply.Failure(EsvProblem.UNAVAILABLE)
    }
    return EsvReply.Failure(
        when (text("error")) {
            "not_configured" -> EsvProblem.NOT_SET_UP
            "invalid_reference" -> EsvProblem.INVALID_REFERENCE
            "busy" -> EsvProblem.BUSY
            else -> if (status == 429) EsvProblem.BUSY else EsvProblem.UNAVAILABLE
        }
    )
}

/** Asks our own server, which holds the API key. */
class EsvRemote @Inject constructor() : EsvSource {

    override suspend fun fetch(reference: String): EsvReply = withContext(Dispatchers.IO) {
        val server = BuildConfig.ESV_SERVER_URL
        if (server.isBlank()) return@withContext EsvReply.Failure(EsvProblem.NOT_SET_UP)
        try {
            val query = URLEncoder.encode(reference, "UTF-8")
            val connection = URL("${server.trimEnd('/')}/api/esv?q=$query").openConnection() as HttpURLConnection
            try {
                connection.connectTimeout = 10_000
                connection.readTimeout = 15_000
                val status = connection.responseCode
                val stream = if (status < 400) connection.inputStream else connection.errorStream
                parseEsvReply(status, stream?.bufferedReader()?.use { it.readText() }.orEmpty())
            } finally {
                connection.disconnect()
            }
        } catch (e: IOException) {
            EsvReply.Failure(EsvProblem.OFFLINE)
        }
    }
}
