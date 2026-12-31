package com.visionboard.app

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.visionboard.app.presentation.lock.LockGate
import com.visionboard.app.notifications.NotificationAnalyticsLogger
import com.visionboard.app.presentation.ui.VisionBoardApp
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
// A FragmentActivity because the fingerprint prompt needs one.
class MainActivity : FragmentActivity() {

    @Inject
    lateinit var analyticsLogger: NotificationAnalyticsLogger

    private val requestNotificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (!isGranted) {
            Toast.makeText(
                this,
                "Notification permission was not granted. You can enable it later in Settings.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val notificationType = intent.getStringExtra("notification_type")
        val notificationTitle = intent.getStringExtra("notification_title")
        if (!notificationType.isNullOrBlank() && !notificationTitle.isNullOrBlank()) {
            analyticsLogger.logNotificationOpened(
                notificationType = notificationType,
                title = notificationTitle,
                screenRoute = intent.getStringExtra("screen_route")
            )
        }

        requestNotificationPermissionIfNeeded()

        setContent {
            LockGate { VisionBoardApp() }
        }
    }

    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return
        }

        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            requestNotificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }
}
