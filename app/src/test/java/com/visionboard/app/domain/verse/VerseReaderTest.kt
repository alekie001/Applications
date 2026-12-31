package com.visionboard.app.domain.verse

import com.visionboard.app.data.local.BibleVerse
import com.visionboard.app.data.local.EsvCache
import com.visionboard.app.data.remote.EsvProblem
import com.visionboard.app.data.remote.EsvReply
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/** Uses placeholder text only: ESV passages must not be stored in the project. */
class VerseReaderTest {

    @get:Rule
    val folder = TemporaryFolder()

    private val verse = BibleVerse("John 3:16", "Original placeholder")
    private val passage = EsvReply.Passage("ESV placeholder. (ESV)")
    private var reply: EsvReply = passage
    private var asked = 0
    private var time = 1_000L
    private val day = 24 * 60 * 60_000L

    private val reader by lazy {
        VerseReader({ asked++; reply }, EsvCache(File(folder.root, "esv.json")), { time })
    }

    private fun esv() = runBlocking { reader.esv(verse) }

    @Test
    fun startsWithTheOriginalWhileTheEsvLoads() {
        val state = reader.start(verse, VerseVersion.ESV)
        assertEquals("Original placeholder", state.text)
        assertEquals(VerseVersion.WEB, state.shown)
        assertTrue(state.loading)
        assertFalse(reader.start(verse, VerseVersion.WEB).loading)
    }

    @Test
    fun showsTheEsvTextUnchanged() {
        val state = esv()
        assertEquals("ESV placeholder. (ESV)", state.text)
        assertEquals(VerseVersion.ESV, state.shown)
        assertNull(state.problem)
    }

    @Test
    fun usesTheSavedCopyForAWeek() {
        esv()
        esv()
        assertEquals(1, asked)
        time += 8 * day
        esv()
        assertEquals(2, asked)
    }

    @Test
    fun offlineUsesAnOldSavedCopy() {
        esv()
        time += 30 * day
        reply = EsvReply.Failure(EsvProblem.OFFLINE)
        assertEquals(VerseVersion.ESV, esv().shown)
        assertNull(esv().problem)
    }

    @Test
    fun everyFailureKeepsTheOriginalAndExplains() {
        for (problem in EsvProblem.entries) {
            reply = EsvReply.Failure(problem)
            val state = esv()
            assertEquals("Original placeholder", state.text)
            assertEquals(VerseVersion.WEB, state.shown)
            assertEquals(VerseVersion.ESV, state.chosen)
            assertEquals(problem.message(), state.problem)
            assertFalse(state.loading)
        }
    }

    @Test
    fun tryingAgainWorksAfterAFailure() {
        reply = EsvReply.Failure(EsvProblem.BUSY)
        esv()
        reply = passage
        assertEquals(VerseVersion.ESV, esv().shown)
    }
}
