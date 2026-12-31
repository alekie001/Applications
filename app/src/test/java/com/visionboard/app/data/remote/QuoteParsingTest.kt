package com.visionboard.app.data.remote

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class QuoteParsingTest {

    @Test
    fun readsTheQuoteAndItsAuthor() {
        assertEquals(
            Quote("Keep going.", "Someone"),
            parseQuote("""[{"q":"Keep going. ","a":"Someone","h":"<p>"}]""")
        )
    }

    @Test
    fun theSitesOwnNoticesAreNotQuotes() {
        assertNull(parseQuote("""[{"q":"Too many requests.","a":"zenquotes.io"}]"""))
        assertNull(parseQuote("[]"))
        assertNull(parseQuote("<html>"))
    }
}
