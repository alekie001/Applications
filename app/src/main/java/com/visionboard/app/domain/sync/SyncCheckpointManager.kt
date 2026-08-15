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

    /**
     * Loads the current sync checkpoint from storage.
     */
    fun loadCheckpoint(): SyncCheckpoint {
        return SyncCheckpoint(
            visionCheckpointTime = prefs.getLong(KEY_VISION_CHECKPOINT, 0L),
            eventCheckpointTime = prefs.getLong(KEY_EVENT_CHECKPOINT, 0L),
            noteCheckpointTime = prefs.getLong(KEY_NOTE_CHECKPOINT, 0L),
            lastSyncTimestamp = prefs.getLong(KEY_LAST_SYNC_TIME, 0L),
            syncErrorMessage = prefs.getString(KEY_SYNC_ERROR, null)
        )
    }

    /**
     * Saves a checkpoint to storage.
     */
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

    /**
     * Updates only the vision checkpoint timestamp.
     */
    fun updateVisionCheckpoint(timestamp: Long) {
        val current = loadCheckpoint()
        saveCheckpoint(current.updateVisionCheckpoint(timestamp))
    }

    /**
     * Updates only the event checkpoint timestamp.
     */
    fun updateEventCheckpoint(timestamp: Long) {
        val current = loadCheckpoint()
        saveCheckpoint(current.updateEventCheckpoint(timestamp))
    }

    /**
     * Updates only the note checkpoint timestamp.
     */
    fun updateNoteCheckpoint(timestamp: Long) {
        val current = loadCheckpoint()
        saveCheckpoint(current.updateNoteCheckpoint(timestamp))
    }

    /**
     * Updates all checkpoint timestamps to the given value.
     * Called after a successful full sync.
     */
    fun updateAllCheckpoints(timestamp: Long) {
        val current = loadCheckpoint()
        saveCheckpoint(current.updateAllCheckpoints(timestamp))
    }

    /**
     * Records a sync error.
     */
    fun recordError(errorMessage: String) {
        val current = loadCheckpoint()
        saveCheckpoint(current.setError(errorMessage))
    }

    /**
     * Clears any recorded error.
     */
    fun clearError() {
        val current = loadCheckpoint()
        saveCheckpoint(current.setError(null))
    }

    /**
     * Resets all checkpoints to zero (for testing or full resync).
     */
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

    /**
     * Returns the oldest checkpoint time (for incremental sync).
     */
    fun getOldestCheckpoint(): Long {
        return loadCheckpoint().getOldestCheckpoint()
    }

    /**
     * Returns time elapsed since last successful sync in milliseconds.
     */
    fun getTimeSinceLastSync(): Long {
        val lastSync = loadCheckpoint().lastSyncTimestamp
        return if (lastSync > 0) {
            System.currentTimeMillis() - lastSync
        } else {
            Long.MAX_VALUE // Never synced
        }
    }

    /**
     * Returns true if a sync is needed based on time elapsed.
     * Default threshold: 24 hours
     */
    fun isSyncNeeded(maxAgeMs: Long = 24 * 60 * 60 * 1000): Boolean {
        return getTimeSinceLastSync() > maxAgeMs
    }
}
