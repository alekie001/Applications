package com.visionboard.app.presentation.lock

import android.os.SystemClock
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.visionboard.app.utils.PreferenceManager
import com.visionboard.app.presentation.ui.theme.Accent
import com.visionboard.app.presentation.ui.theme.Ink
import com.visionboard.app.presentation.ui.theme.Page
import com.visionboard.app.presentation.ui.theme.VisionBoardTheme

/** True while the lock screen is up, for anything that must not appear over it. */
val LocalAppLocked = compositionLocalOf { false }

/**
 * Asks for a fingerprint before showing [content], when that is switched on. Once shown, the
 * content stays underneath a later lock, so whatever was open there is still open afterwards.
 */
@Composable
fun LockGate(content: @Composable () -> Unit) {
    val activity = LocalActivity.current as FragmentActivity
    val preferences = remember { PreferenceManager(activity) }
    val lock = AppLock.instance

    // Without a screen lock on the phone there is no way to prove anything, so don't trap anyone.
    fun shouldBeLocked() = preferences.isAppLockOn &&
        canAuthenticate(activity) && lock.isLocked(SystemClock.elapsedRealtime())

    var locked by remember { mutableStateOf(shouldBeLocked()) }
    var shown by remember { mutableStateOf(!locked) }
    var asked by remember { mutableStateOf(false) }

    fun ask() = authenticate(activity, "Unlock VisionBoard+") {
        lock.unlock()
        locked = false
        shown = true
        asked = false
    }

    DisposableEffect(activity) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> {
                    hideInRecents(activity, preferences.isAppLockOn)
                    lock.comeBack(SystemClock.elapsedRealtime())
                    locked = shouldBeLocked()
                }
                // Ask by itself once; after a cancel the button is there.
                Lifecycle.Event.ON_RESUME -> if (locked && !asked) {
                    asked = true
                    ask()
                }
                Lifecycle.Event.ON_STOP ->
                    if (!activity.isChangingConfigurations) lock.leave(SystemClock.elapsedRealtime())
                else -> {}
            }
        }
        activity.lifecycle.addObserver(observer)
        onDispose { activity.lifecycle.removeObserver(observer) }
    }

    if (shown) CompositionLocalProvider(LocalAppLocked provides locked, content = content)

    if (locked) {
        // A window of its own, so it also covers any dialog the app had open.
        Dialog(
            onDismissRequest = {},
            properties = DialogProperties(
                dismissOnBackPress = false,
                dismissOnClickOutside = false,
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false // Covers the edges of the screen too.
            )
        ) {
            VisionBoardTheme { LockScreen(onUnlock = ::ask) }
        }
    }
}

@Composable
private fun LockScreen(onUnlock: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().background(Page),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Default.Fingerprint, contentDescription = null, tint = Accent, modifier = Modifier.size(72.dp))
        Spacer(Modifier.height(16.dp))
        Text("VisionBoard+ is locked", style = MaterialTheme.typography.titleLarge, color = Ink)
        Spacer(Modifier.height(24.dp))
        Button(onClick = onUnlock, colors = ButtonDefaults.buttonColors(containerColor = Accent)) {
            Text("Unlock")
        }
    }
}
