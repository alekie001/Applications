package com.visionboard.app.presentation.lock

/** Short trips to a photo picker or a browser tab shouldn't ask again. */
private const val GRACE_MS = 60_000L

/**
 * Whether the app is locked. Held in memory only, so a fresh start is always locked.
 * Times are milliseconds since the phone booted, which changing the clock can't move.
 */
class AppLock {
    private var unlocked = false
    private var leftAt: Long? = null

    fun unlock() {
        unlocked = true
        leftAt = null
    }

    fun leave(now: Long) {
        if (unlocked && leftAt == null) leftAt = now
    }

    fun comeBack(now: Long) {
        if (isLocked(now)) unlocked = false
        leftAt = null
    }

    fun isLocked(now: Long): Boolean = !unlocked || leftAt?.let { now - it >= GRACE_MS } == true

    companion object {
        /** One per process, so rotating the screen doesn't lock the app. */
        val instance = AppLock()
    }
}
