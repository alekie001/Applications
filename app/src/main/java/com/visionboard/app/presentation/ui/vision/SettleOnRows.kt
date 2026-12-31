package com.visionboard.app.presentation.ui.vision

import androidx.compose.foundation.ScrollState
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

/**
 * Settles on a row once the finger lets go, like a clock hand landing on a mark. Never returns.
 *
 * Settling is scrolling too, so it must not be cancelled by scrolling starting (as collectLatest
 * would): it would cancel itself and start again for ever, freezing the app. Launched on its own,
 * a new touch still stops it, because only one thing can scroll at a time.
 */
suspend fun ScrollState.settleOnRows(stepPx: Float) = coroutineScope {
    snapshotFlow { isScrollInProgress }.collect { moving ->
        if (!moving) {
            val target = snapTarget(value, stepPx, maxValue)
            if (target != value) launch { animateScrollTo(target) }
        }
    }
}
