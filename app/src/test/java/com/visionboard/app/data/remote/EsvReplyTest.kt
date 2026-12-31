package com.visionboard.app.data.remote

import org.junit.Assert.assertEquals
import org.junit.Test

class EsvReplyTest {

    private fun problem(status: Int, body: String) = (parseEsvReply(status, body) as EsvReply.Failure).problem

    @Test
    fun readsAPassageWithoutChangingIt() {
        assertEquals(EsvReply.Passage("Line one\n  line two (ESV)"), parseEsvReply(200, """{"text":"Line one\n  line two (ESV)"}"""))
    }

    @Test
    fun recognisesEachProblem() {
        assertEquals(EsvProblem.NOT_SET_UP, problem(503, """{"error":"not_configured"}"""))
        assertEquals(EsvProblem.INVALID_REFERENCE, problem(404, """{"error":"invalid_reference"}"""))
        assertEquals(EsvProblem.BUSY, problem(429, """{"error":"busy"}"""))
        assertEquals(EsvProblem.UNAVAILABLE, problem(502, """{"error":"unavailable"}"""))
    }

    @Test
    fun anythingUnreadableIsUnavailable() {
        assertEquals(EsvProblem.UNAVAILABLE, problem(200, "<html>"))
        assertEquals(EsvProblem.UNAVAILABLE, problem(200, "{}"))
        assertEquals(EsvProblem.UNAVAILABLE, problem(404, "<html>"))
        assertEquals(EsvProblem.BUSY, problem(429, ""))
    }
}
