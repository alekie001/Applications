package com.visionboard.app.domain.account

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AccountDeletionTest {

    @Test
    fun loginOlderThanFiveMinutesIsNotRecent() {
        assertTrue(AccountDeletion.isLoginRecent(lastSignIn = 1_000, now = 1_000 + 299_999))
        assertFalse(AccountDeletion.isLoginRecent(lastSignIn = 1_000, now = 1_000 + 300_000))
    }

    @Test
    fun staleLoginDeletesNothing() = runBlocking {
        var ran = 0

        val result = AccountDeletion.run(loginIsRecent = false, { ran++; Result.success(Unit) })

        assertTrue(result.isFailure)
        assertEquals(0, ran)
    }

    @Test
    fun firstFailedStepStopsTheRest() = runBlocking {
        val ran = mutableListOf<String>()

        val result = AccountDeletion.run(
            loginIsRecent = true,
            { ran += "data"; Result.success(Unit) },
            { ran += "auth"; Result.failure(IllegalStateException("offline")) },
            { ran += "local"; Result.success(Unit) }
        )

        assertEquals("offline", result.exceptionOrNull()?.message)
        assertEquals(listOf("data", "auth"), ran)
    }
}
