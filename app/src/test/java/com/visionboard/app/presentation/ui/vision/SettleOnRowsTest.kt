package com.visionboard.app.presentation.ui.vision

import androidx.compose.foundation.MutatePriority
import androidx.compose.foundation.ScrollState
import androidx.compose.runtime.MonotonicFrameClock
import androidx.compose.runtime.snapshots.Snapshot
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.coroutines.yield
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class SettleOnRowsTest {

    /** Draws a frame as soon as one is asked for, and passes on state changes as the screen would. */
    private object Frames : MonotonicFrameClock {
        private var time = 0L
        override suspend fun <R> withFrameNanos(onFrame: (Long) -> R): R {
            Snapshot.sendApplyNotifications()
            yield()
            time += 16_000_000
            return onFrame(time)
        }
    }

    private suspend fun ScrollState.drag(distance: Float) = scroll(MutatePriority.UserInput) {
        repeat(10) {
            scrollBy(distance / 10)
            Snapshot.sendApplyNotifications()
            yield()
        }
    }

    private suspend fun waitForFrames(count: Int) = repeat(count) {
        yield()
        Snapshot.sendApplyNotifications()
    }

    // The timeout matters: settling once cancelled and restarted itself for ever.
    @Test(timeout = 20_000)
    fun landsOnTheNearestRowAndStops() = runBlocking {
        withContext(Frames) {
            val scroll = ScrollState(0)
            val settling = launch { scroll.settleOnRows(100f) }
            waitForFrames(5)
            for ((distance, expected) in listOf(130f to 100, 60f to 200, -90f to 100)) {
                scroll.drag(distance)
                waitForFrames(300)
                assertEquals(expected, scroll.value)
                assertFalse(scroll.isScrollInProgress)
            }

            // A touch while it is still settling takes over, and it settles again afterwards.
            scroll.drag(40f)
            waitForFrames(3)
            scroll.drag(100f)
            waitForFrames(300)
            assertEquals(200, scroll.value)
            settling.cancel()
        }
    }
}
