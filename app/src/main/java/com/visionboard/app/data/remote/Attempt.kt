package com.visionboard.app.data.remote

import kotlinx.coroutines.CancellationException

/** Runs [block] and returns a failure instead of throwing, but lets a cancelled job stop. */
suspend fun attempt(block: suspend () -> Unit): Result<Unit> = attemptFor { block() }

suspend fun <T> attemptFor(block: suspend () -> T): Result<T> = try {
    Result.success(block())
} catch (e: CancellationException) {
    throw e
} catch (e: Exception) {
    Result.failure(e)
}
