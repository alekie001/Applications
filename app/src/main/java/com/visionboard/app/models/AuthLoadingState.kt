package com.visionboard.app.models

/**
 * Represents different loading states during authentication and data operations.
 * More granular than a simple boolean for better UX feedback.
 */
sealed class AuthLoadingState {
    /**
     * No loading operation in progress.
     */
    object Idle : AuthLoadingState() {
        override fun toString() = "Idle"
    }

    /**
     * Checking if user is already authenticated at app startup.
     * Typically shows splash screen with subtle animation.
     */
    object CheckingAuth : AuthLoadingState() {
        override fun toString() = "Checking Auth"
    }

    /**
     * User is signing up or signing in with credentials.
     */
    object Authenticating : AuthLoadingState() {
        override fun toString() = "Authenticating"
    }

    /**
     * Auth succeeded, now loading user profile and local data.
     */
    object LoadingUserData : AuthLoadingState() {
        override fun toString() = "Loading User Data"
    }

    /**
     * Auth succeeded, now syncing data with cloud.
     */
    object SyncingData : AuthLoadingState() {
        override fun toString() = "Syncing Data"
    }

    /**
     * Operation timed out - auth check took too long.
     */
    object AuthTimeout : AuthLoadingState() {
        override fun toString() = "Auth Timeout"
    }

    /**
     * Operation timed out - sign in/up took too long.
     */
    object OperationTimeout : AuthLoadingState() {
        override fun toString() = "Operation Timeout"
    }

    /**
     * Check if currently loading (any active operation).
     */
    fun isLoading(): Boolean {
        return this != Idle && this != AuthTimeout && this != OperationTimeout
    }

    /**
     * Check if this is a timeout state.
     */
    fun isTimeout(): Boolean {
        return this == AuthTimeout || this == OperationTimeout
    }

    /**
     * Get user-friendly message for this state.
     */
    fun getMessage(): String {
        return when (this) {
            Idle -> ""
            CheckingAuth -> "Checking credentials..."
            Authenticating -> "Signing in..."
            LoadingUserData -> "Loading your data..."
            SyncingData -> "Syncing with cloud..."
            AuthTimeout -> "Auth check timed out. Proceeding to login."
            OperationTimeout -> "Operation took too long. Please try again."
        }
    }
}
