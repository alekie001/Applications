package com.visionboard.app.data.local

import com.google.gson.JsonParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class EsvCacheTest {

    @get:Rule
    val folder = TemporaryFolder()

    private fun passage(reference: String, savedAt: Long) = CachedPassage(reference, "Placeholder", savedAt)

    @Test
    fun countsVersesInAReference() {
        assertEquals(1, verseCount("John 3:16"))
        assertEquals(2, verseCount("Proverbs 3:5-6"))
    }

    @Test
    fun dropsTheOldestFirstAndCountsVersesNotPassages() {
        val saved = listOf(passage("A 1:1-2", 1), passage("B 1:1", 2))
        assertEquals(listOf("B 1:1", "C 1:1-2"), withPassage(saved, passage("C 1:1-2", 3), limit = 4).map { it.reference })
    }

    @Test
    fun savingAgainReplacesTheOldCopy() {
        val saved = withPassage(listOf(passage("A 1:1", 1)), passage("A 1:1", 5))
        assertEquals(listOf(5L), saved.map { it.savedAt })
    }

    @Test
    fun survivesARestartAndADamagedFile() {
        val file = File(folder.root, "esv.json")
        EsvCache(file).save(passage("A 1:1", 1))
        assertEquals("Placeholder", EsvCache(file).find("A 1:1")?.text)
        file.writeText("not json")
        assertNull(EsvCache(file).find("A 1:1"))
    }

    @Test
    fun staysUnderHalfOfEveryBookInUse() {
        // The shortest books the daily verse comes from.
        val verses = mapOf("Habakkuk" to 56, "2 Timothy" to 83, "Philippians" to 104, "James" to 108, "Galatians" to 149, "Lamentations" to 154)
        val long = setOf("John", "Jeremiah", "Proverbs", "Isaiah", "Joshua", "Psalm", "Romans", "Matthew", "Hebrews", "1 Corinthians")
        for (reference in shippedReferences()) {
            val book = reference.substringBeforeLast(' ')
            assertTrue("Check the length of $book", book in long || ESV_CACHE_VERSES <= verses.getValue(book) / 2)
        }
    }

    @Test
    fun theServerKnowsEveryVerseTheAppUses() {
        val server = JsonParser.parseString(projectFile("esv-server/references.json").readText()).asJsonArray.map { it.asString }
        assertEquals(shippedReferences(), server)
    }

    private fun shippedReferences() =
        parseVerses(projectFile("app/src/main/assets/bible_verses.json").readText()).map { it.reference }

    /** Tests run in the app folder or in the project folder, depending on what starts them. */
    private fun projectFile(path: String) = listOf(File(path), File("../$path")).first { it.exists() }
}
