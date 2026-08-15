package com.visionboard.app.domain.sync

import kotlin.math.min

/**
 * Implements exponential backoff retry strategy for failed sync operations.
 *
 * Retry delays:
 * - Attempt 1: 1 second
 * - Attempt 2: 2 seconds
 * - Attempt 3: 4 seconds
 * - Attempt 4: 8 seconds (max)
 *
 * Example usage:
 * ```kotlin
 * val retryPolicy = RetryPolicy(maxRetries = 3)
 * var lastException: Exception? = null
 * for (attempt in 1..retryPolicy.maxRetries) {
 *     try {
 *         syncData()
 *         return // Success
 *     } catch (e: Exception) {
 *         lastException = e
 *         if (attempt < retryPolicy.maxRetries) {
 *             delay(retryPolicy.getDelayMs(attempt))
 *         }
 *     }
 * }
 * throw lastException ?: Exception("All retries failed")
 * ```
 */
data class RetryPolicy(
    val maxRetries: Int = 3,
    val initialDelayMs: Long = 1000L,  // 1 second
    val maxDelayMs: Long = 8000L       // 8 seconds
) {
    init {
        require(maxRetries > 0) { "maxRetries must be > 0" }
        require(initialDelayMs > 0) { "initialDelayMs must be > 0" }
        require(maxDelayMs >= initialDelayMs) { "maxDelayMs must be >= initialDelayMs" }
    }

    /**
     * Calculates delay in milliseconds for a given attempt number (1-based).
     * Uses exponential backoff: delay = initialDelay * 2^(attempt-1), capped at maxDelay
     *
     * @param attemptNumber 1-based attempt number
     * @return delay in milliseconds
     */
    fun getDelayMs(attemptNumber: Int): Long {
        require(attemptNumber > 0) { "attemptNumber must be > 0" }
        
        if (attemptNumber == 1) return initialDelayMs
        
        // Exponential backoff: 2^(attemptNumber - 1) * initialDelay
        val exponentialDelay = initialDelayMs * (1L shl (attemptNumber - 1))
        return min(exponentialDelay, maxDelayMs)
    }

    /**
     * Returns true if the given attempt number is within max retries.
     */
    fun canRetry(attemptNumber: Int): Boolean {
        return attemptNumber < maxRetries
    }

    /**
     * Returns true if this is the last allowed retry attempt.
     */
    fun isLastRetry(attemptNumber: Int): Boolean {
        return attemptNumber == maxRetries
    }

    /**
     * Returns a descriptive string for logging.
     */
    override fun toString(): String {
        return "RetryPolicy(maxRetries=$maxRetries, initialDelay=${initialDelayMs}ms, maxDelay=${maxDelayMs}ms)"
    }
}

/**
 * Result wrapper for sync operations with retry information.
 */
sealed class SyncResult<T> {
    data class Success<T>(
        val data: T,
        val attemptsNeeded: Int = 1,
        val totalDurationMs: Long = 0L
    ) : SyncResult<T>()

    data class Failure<T>(
        val exception: Exception,
        val attemptsUsed: Int,
        val totalDurationMs: Long = 0L,
        val retryPolicy: RetryPolicy? = null
    ) : SyncResult<T>()

    fun isSuccess(): Boolean = this is Success
    fun isFailure(): Boolean = this is Failure

    fun getOrNull(): T? = if (this is Success) this.data else null
    fun exceptionOrNull(): Exception? = if (this is Failure) this.exception else null
}
