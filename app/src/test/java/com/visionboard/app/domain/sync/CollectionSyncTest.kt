package com.visionboard.app.domain.sync

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class CollectionSyncTest {

    @Test
    fun uploadsItemsChangedSinceTheCheckpointThenAdvancesIt() = runBlocking {
        var askedSince = -1L
        var advancedTo = -1L

        val count = syncSince(
            since = 100, startedAt = 500,
            load = { askedSince = it; listOf("a", "b") },
            save = { Result.success(Unit) },
            advance = { advancedTo = it }
        )

        assertEquals(2, count)
        assertEquals(100, askedSince)
        assertEquals(500, advancedTo)
    }

    @Test
    fun failedUploadThrowsAndKeepsTheCheckpoint() {
        var advanced = false

        assertThrows(IllegalStateException::class.java) {
            runBlocking {
                syncSince(
                    since = 100, startedAt = 500,
                    load = { listOf("a") },
                    save = { Result.failure(IllegalStateException("offline")) },
                    advance = { advanced = true }
                )
            }
        }

        assertEquals(false, advanced)
    }
}
