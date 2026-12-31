package com.visionboard.app.domain.account

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class AuthErrorsTest {

    @Test
    fun doesNotRevealWhetherAnEmailHasAnAccount() {
        assertEquals(authMessageFor("ERROR_USER_NOT_FOUND"), authMessageFor("ERROR_WRONG_PASSWORD"))
        assertEquals(authMessageFor("ERROR_USER_NOT_FOUND"), authMessageFor("ERROR_INVALID_CREDENTIAL"))
    }

    @Test
    fun neverShowsTechnicalText() {
        assertFalse(authMessage(RuntimeException("INTERNAL: 0x17 stack")).contains("0x17"))
        assertFalse(authMessageFor("ERROR_SOMETHING_NEW").contains("ERROR"))
    }
}
