package com.visionboard.app.domain.verse

import com.visionboard.app.data.local.BibleVerse
import com.visionboard.app.data.local.CachedPassage
import com.visionboard.app.data.local.EsvCache
import com.visionboard.app.data.remote.EsvProblem
import com.visionboard.app.data.remote.EsvReply
import com.visionboard.app.data.remote.EsvSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

enum class VerseVersion(val label: String) { WEB("WEB"), ESV("ESV") }

/**
 * What the verse card shows. [chosen] is what the person asked for and [shown] is what [text]
 * is in: they differ while the ESV loads, and after it failed.
 */
data class VerseState(
    val reference: String,
    val text: String,
    val shown: VerseVersion = VerseVersion.WEB,
    val chosen: VerseVersion = VerseVersion.WEB,
    val loading: Boolean = false,
    val problem: String? = null
)

fun EsvProblem.message(): String = when (this) {
    EsvProblem.OFFLINE -> "Couldn't get the ESV. Check your connection."
    EsvProblem.NOT_SET_UP -> "The ESV isn't available in this version of the app yet."
    EsvProblem.INVALID_REFERENCE -> "The ESV doesn't have this passage."
    EsvProblem.BUSY -> "Too many people are reading the ESV right now. Try again in a minute."
    EsvProblem.UNAVAILABLE -> "The ESV isn't available right now."
}

/** Finds a passage in the ESV: a fresh saved copy, then the server, then an older saved copy. */
class VerseReader(
    private val source: EsvSource,
    private val cache: EsvCache,
    private val now: () -> Long = System::currentTimeMillis
) {
    /** The state before the ESV has arrived. */
    fun start(verse: BibleVerse, chosen: VerseVersion) =
        VerseState(verse.reference, verse.text, chosen = chosen, loading = chosen == VerseVersion.ESV)

    /** The original [verse] in the ESV, or still in its own version with a message. */
    suspend fun esv(verse: BibleVerse): VerseState = withContext(Dispatchers.IO) {
        val saved = cache.find(verse.reference)
        if (saved != null && now() - saved.savedAt < FRESH_MS) return@withContext inEsv(verse, saved.text)
        when (val reply = source.fetch(verse.reference)) {
            is EsvReply.Passage -> {
                cache.save(CachedPassage(verse.reference, reply.text, now()))
                inEsv(verse, reply.text)
            }
            is EsvReply.Failure -> if (saved != null) inEsv(verse, saved.text) else VerseState(
                verse.reference, verse.text, chosen = VerseVersion.ESV, problem = reply.problem.message()
            )
        }
    }

    private fun inEsv(verse: BibleVerse, text: String) =
        VerseState(verse.reference, text, shown = VerseVersion.ESV, chosen = VerseVersion.ESV)

    private companion object {
        /** Crossway asks for the text to be fetched again now and then. */
        const val FRESH_MS = 7 * 24 * 60 * 60_000L
    }
}
