package com.visionboard.app.models

/** What the sign-in forms show about the last action. */
data class AuthState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null
)
