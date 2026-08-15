package com.visionboard.app.models

/**
 * Tracks the last successful sync timestamp for each collection.
 * Used for incremental sync to avoid re-syncing unchanged data.
 *
 * Stores checkpoint data in SharedPreferences for persistence.
 */
data class SyncCheckpoint(
    val visionCheckpointTime: Long = 0L,
    val eventCheckpointTime: Long = 0L,
    val noteCheckpointTime: Long = 0L,
    val lastSyncTimestamp: Long = 0L,
    val isSyncing: Boolean = false,
    val syncErrorMessage: String? = null
) {
    /**
     * Returns true if any checkpoint is outdated (older than specified age in milliseconds).
     * Default 24 hours.
     */
    fun isOutdated(maxAgeMs: Long = 24 * 60 * 60 * 1000): Boolean {
        val now = System.currentTimeMillis()
        return (now - lastSyncTimestamp) > maxAgeMs
    }

    /**
     * Returns the oldest checkpoint time across all collections.
     */
    fun getOldestCheckpoint(): Long {
        return listOf(visionCheckpointTime, eventCheckpointTime, noteCheckpointTime)
            .filter { it > 0L }
            .minOrNull() ?: 0L
    }

    /**
     * Creates a new checkpoint with updated timestamp for a specific collection.
     */
    fun updateVisionCheckpoint(newTime: Long): SyncCheckpoint {
        return this.copy(
            visionCheckpointTime = newTime,
            lastSyncTimestamp = System.currentTimeMillis()
        )
    }

    fun updateEventCheckpoint(newTime: Long): SyncCheckpoint {
        return this.copy(
            eventCheckpointTime = newTime,
            lastSyncTimestamp = System.currentTimeMillis()
        )
    }

    fun updateNoteCheckpoint(newTime: Long): SyncCheckpoint {
        return this.copy(
            noteCheckpointTime = newTime,
            lastSyncTimestamp = System.currentTimeMillis()
        )
    }

    fun updateAllCheckpoints(newTime: Long): SyncCheckpoint {
        return this.copy(
            visionCheckpointTime = newTime,
            eventCheckpointTime = newTime,
            noteCheckpointTime = newTime,
            lastSyncTimestamp = System.currentTimeMillis()
        )
    }

    fun markSyncing(syncing: Boolean): SyncCheckpoint {
        return this.copy(isSyncing = syncing)
    }

    fun setError(message: String?): SyncCheckpoint {
        return this.copy(syncErrorMessage = message)
    }
}
