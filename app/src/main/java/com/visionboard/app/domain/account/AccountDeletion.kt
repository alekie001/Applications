package com.visionboard.app.domain.account

object AccountDeletion {

    /** Firebase refuses to delete an account whose sign-in is older than a few minutes. */
    private const val RECENT_LOGIN_MS = 5 * 60 * 1000L

    fun isLoginRecent(lastSignIn: Long, now: Long): Boolean = now - lastSignIn < RECENT_LOGIN_MS

    /**
     * Runs the deletion steps in order and stops at the first failure.
     * Nothing runs without a recent login, so data is never removed from an account
     * that would then survive.
     */
    suspend fun run(loginIsRecent: Boolean, vararg steps: suspend () -> Result<Unit>): Result<Unit> {
        if (!loginIsRecent) {
            return Result.failure(
                IllegalStateException("For your security, sign out, sign in again, then delete your account.")
            )
        }
        for (step in steps) {
            val result = step()
            if (result.isFailure) return result
        }
        return Result.success(Unit)
    }
}
