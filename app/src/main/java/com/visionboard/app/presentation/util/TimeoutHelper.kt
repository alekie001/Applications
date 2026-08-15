package com.visionboard.app.presentation.util

import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Helper for adding timeout functionality to coroutine operations.
 */
object TimeoutHelper {
    /**
     * Standard timeout for authentication operations (sign in, sign up, etc.)
     */
    const val AUTH_OPERATION_TIMEOUT_MS = 30000L // 30 seconds

    /**
     * Standard timeout for sync operations
     */
    const val SYNC_OPERATION_TIMEOUT_MS = 60000L // 60 seconds

    /**
     * Standard timeout for auth status checks
     */
    const val AUTH_CHECK_TIMEOUT_MS = 5000L // 5 seconds

    /**
     * Executes a suspend function with timeout.
     * Returns null if operation times out.
     *
     * @param timeoutMs Timeout in milliseconds
     * @param block The suspend function to execute
     * @return Result of the operation, or null if timeout occurs
     */
    suspend inline fun <T> withTimeout(
        timeoutMs: Long,
        crossinline block: suspend () -> T
    ): T? {
        return try {
            withTimeoutOrNull(timeoutMs) {
                block()
            }
        } catch (e: TimeoutCancellationException) {
            null
        }
    }

    /**
     * Executes a suspend function with timeout, throwing exception on timeout.
     *
     * @param timeoutMs Timeout in milliseconds
     * @param timeoutMessage Custom message for timeout exception
     * @param block The suspend function to execute
     * @return Result of the operation
     * @throws TimeoutException If operation times out
     */
    suspend inline fun <T> withTimeoutOrThrow(
        timeoutMs: Long,
        timeoutMessage: String = "Operation timed out",
        crossinline block: suspend () -> T
    ): T {
        return withTimeoutOrNull(timeoutMs) {
            block()
        } ?: throw TimeoutException(timeoutMessage)
    }
}

/**
 * Custom exception for timeout operations.
 */
class TimeoutException(message: String) : Exception(message)
