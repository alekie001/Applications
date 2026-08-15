package com.visionboard.app.domain.sync

import android.content.Context
import android.content.SharedPreferences
import com.visionboard.app.models.SyncCheckpoint
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Manages persistence of sync checkpoints to SharedPreferences.
 * Tracks last successful sync times for incremental sync operations.
 */
@Singleton
class SyncCheckpointManager @Inject constructor(
    @ApplicationContext context: Context
) {
    companion object {
        private const val PREF_NAME = "visionboard_sync_checkpoints"
        private const val KEY_VISION_CHECKPOINT = "vision_checkpoint_time"
        private const val KEY_EVENT_CHECKPOINT = "event_checkpoint_time"
        private const val KEY_NOTE_CHECKPOINT = "note_checkpoint_time"
        private const val KEY_LAST_SYNC_TIME = "last_sync_timestamp"
        private const val KEY_SYNC_ERROR = "sync_error_message"
    }

    private val prefs: SharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    fun loadCheckpoint(): SyncCheckpoint {
        return SyncCheckpoint(
            visionCheckpointTime = prefs.getLong(KEY_VISION_CHECKPOINT, 0L),
            eventCheckpointTime = prefs.getLong(KEY_EVENT_CHECKPOINT, 0L),
            noteCheckpointTime = prefs.getLong(KEY_NOTE_CHECKPOINT, 0L),
            lastSyncTimestamp = prefs.getLong(KEY_LAST_SYNC_TIME, 0L),
            syncErrorMessage = prefs.getString(KEY_SYNC_ERROR, null)
        )
    }

    fun saveCheckpoint(checkpoint: SyncCheckpoint) {
        prefs.edit().apply {
            putLong(KEY_VISION_CHECKPOINT, checkpoint.visionCheckpointTime)
            putLong(KEY_EVENT_CHECKPOINT, checkpoint.eventCheckpointTime)
            putLong(KEY_NOTE_CHECKPOINT, checkpoint.noteCheckpointTime)
            putLong(KEY_LAST_SYNC_TIME, checkpoint.lastSyncTimestamp)
            if (checkpoint.syncErrorMessage != null) {
                putString(KEY_SYNC_ERROR, checkpoint.syncErrorMessage)
            } else {
                remove(KEY_SYNC_ERROR)
            }
            apply()
        }
    }

    fun updateVisionCheckpoint(timestamp: Long) {
        saveCheckpoint(loadCheckpoint().updateVisionCheckpoint(timestamp))
    }

    fun updateEventCheckpoint(timestamp: Long) {
        saveCheckpoint(loadCheckpoint().updateEventCheckpoint(timestamp))
    }

    fun updateNoteCheckpoint(timestamp: Long) {
        saveCheckpoint(loadCheckpoint().updateNoteCheckpoint(timestamp))
    }

    fun updateAllCheckpoints(timestamp: Long) {
        saveCheckpoint(loadCheckpoint().updateAllCheckpoints(timestamp))
    }

    fun recordError(errorMessage: String) {
        saveCheckpoint(loadCheckpoint().setError(errorMessage))
    }

    fun clearError() {
        saveCheckpoint(loadCheckpoint().setError(null))
    }

    fun resetCheckpoints() {
        prefs.edit().apply {
            remove(KEY_VISION_CHECKPOINT)
            remove(KEY_EVENT_CHECKPOINT)
            remove(KEY_NOTE_CHECKPOINT)
            remove(KEY_LAST_SYNC_TIME)
            remove(KEY_SYNC_ERROR)
            apply()
        }
    }

    fun getOldestCheckpoint(): Long = loadCheckpoint().getOldestCheckpoint()

    fun getTimeSinceLastSync(): Long {
        val lastSync = loadCheckpoint().lastSyncTimestamp
        return if (lastSync > 0) System.currentTimeMillis() - lastSync else Long.MAX_VALUE
    }

    fun isSyncNeeded(maxAgeMs: Long = 24 * 60 * 60 * 1000): Boolean {
        return getTimeSinceLastSync() > maxAgeMs
    }
}
