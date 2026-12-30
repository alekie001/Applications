package com.visionboard.app.database

import org.junit.Assert.assertEquals
import org.junit.Test

class AppDatabaseMigrationsTest {

    /** Without a migration for every step, an installed app can no longer open its data. */
    @Test
    fun everyVersionStepHasAMigration() {
        val expected = (1 until AppDatabase.VERSION).map { it to it + 1 }
        val actual = AppDatabase.MIGRATIONS.map { it.startVersion to it.endVersion }

        assertEquals(expected, actual)
    }
}
