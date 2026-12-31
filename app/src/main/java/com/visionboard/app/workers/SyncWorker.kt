package com.visionboard.app.workers

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.visionboard.app.data.remote.FirebaseAuthService
import com.visionboard.app.data.remote.OtherAccountException
import com.visionboard.app.data.remote.SyncService
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.withTimeoutOrNull

/** Syncs as soon as there is a connection, even if the app has been closed. */
class SyncWorker(context: Context, parameters: WorkerParameters) : CoroutineWorker(context, parameters) {

    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface Services {
        fun sync(): SyncService
        fun auth(): FirebaseAuthService
    }

    override suspend fun doWork(): Result {
        val services = EntryPointAccessors.fromApplication(applicationContext, Services::class.java)
        if (services.auth().currentUserId == null) return Result.success()
        val error = withTimeoutOrNull(TIMEOUT_MS) { services.sync().sync() }
            ?.let { it.exceptionOrNull() ?: return Result.success() }
        return when {
            // Settings asks the person what to do.
            error is OtherAccountException -> Result.success()
            runAttemptCount >= MAX_TRIES -> Result.failure()
            else -> Result.retry()
        }
    }

    private companion object {
        const val TIMEOUT_MS = 5 * 60_000L
        const val MAX_TRIES = 5
    }
}

/** Syncs soon. Does nothing for someone without an account. */
fun requestSync(context: Context) {
    val request = OneTimeWorkRequestBuilder<SyncWorker>()
        .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
        .build()
    // Starting over is safe, and picks up changes made while a sync was running.
    WorkManager.getInstance(context)
        .enqueueUniqueWork("sync", ExistingWorkPolicy.REPLACE, request)
}
