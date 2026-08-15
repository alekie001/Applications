package com.visionboard.app.models

// Data class for auth state
data class AuthState(
    val isAuthenticated: Boolean = false,
    val user: User? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

// Data class for sync status
data class SyncStatus(
    val isSyncing: Boolean = false,
    val lastSyncTime: Long = 0,
    val syncError: String? = null,
    val itemsSynced: Int = 0
)
