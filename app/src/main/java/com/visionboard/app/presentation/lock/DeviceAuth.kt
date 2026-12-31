package com.visionboard.app.presentation.lock

import android.app.Activity
import android.content.Context
import android.os.Build
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_WEAK
import androidx.biometric.BiometricManager.Authenticators.DEVICE_CREDENTIAL
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity

// Fingerprint (or face), with the phone's PIN or pattern as the way back in.
private const val ALLOWED = BIOMETRIC_WEAK or DEVICE_CREDENTIAL

/** False when the phone has no screen lock, so there is nothing to check against. */
fun canAuthenticate(context: Context): Boolean =
    BiometricManager.from(context).canAuthenticate(ALLOWED) == BiometricManager.BIOMETRIC_SUCCESS

/** Leaves the picture out of the recent apps list while the lock is on. Needs Android 13. */
fun hideInRecents(activity: Activity, hide: Boolean) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) activity.setRecentsScreenshotEnabled(!hide)
}

/** Shows the system prompt. A wrong finger keeps it open; cancelling just closes it. */
fun authenticate(activity: FragmentActivity, title: String, onSuccess: () -> Unit) {
    val callback = object : BiometricPrompt.AuthenticationCallback() {
        override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) = onSuccess()
    }
    BiometricPrompt(activity, ContextCompat.getMainExecutor(activity), callback).authenticate(
        BiometricPrompt.PromptInfo.Builder()
            .setTitle(title)
            .setAllowedAuthenticators(ALLOWED)
            .build()
    )
}
