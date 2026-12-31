package com.visionboard.app.presentation.lock

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppLockTest {

    @Test
    fun aFreshStartIsLocked() {
        assertTrue(AppLock().isLocked(now = 0))
    }

    @Test
    fun unlockingLastsWhileTheAppStaysOpen() {
        val lock = AppLock().apply { unlock() }
        assertFalse(lock.isLocked(now = 10 * 60_000L))
    }

    @Test
    fun aShortTripAwayDoesNotAskAgain() {
        val lock = AppLock().apply { unlock(); leave(now = 1_000) }
        assertFalse(lock.isLocked(now = 1_000 + 59_000))
        // Back in the app, the old departure no longer counts.
        lock.comeBack(now = 60_000)
        assertFalse(lock.isLocked(now = 10 * 60_000L))
    }

    @Test
    fun aMinuteAwayLocksAgain() {
        val lock = AppLock().apply { unlock(); leave(now = 1_000) }
        lock.comeBack(now = 1_000 + 60_000)
        assertTrue(lock.isLocked(now = 1_000 + 60_000))
    }

    @Test
    fun leavingALockedAppDoesNotUnlockIt() {
        val lock = AppLock().apply { leave(now = 1_000) }
        lock.comeBack(now = 2_000)
        assertTrue(lock.isLocked(now = 2_000))
    }
}
