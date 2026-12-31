package com.visionboard.app.domain.account

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuthException

/** What to tell the person when signing in or up fails. */
fun authMessage(error: Throwable): String = when (error) {
    is FirebaseAuthException -> authMessageFor(error.errorCode)
    is FirebaseNetworkException -> "No connection. Check your internet and try again."
    is FirebaseTooManyRequestsException -> "Too many attempts. Wait a few minutes and try again."
    is IllegalStateException -> error.message ?: GENERAL
    else -> GENERAL
}

private const val GENERAL = "Something went wrong. Please try again."

fun authMessageFor(code: String): String = when (code) {
    // One message for all three, so nobody can test which addresses have an account.
    "ERROR_WRONG_PASSWORD", "ERROR_USER_NOT_FOUND", "ERROR_INVALID_CREDENTIAL" ->
        "That email and password don't match an account."
    "ERROR_INVALID_EMAIL" -> "That doesn't look like an email address."
    "ERROR_EMAIL_ALREADY_IN_USE" -> "This email already has an account. Sign in instead."
    "ERROR_WEAK_PASSWORD" -> "Choose a longer password, with at least 6 characters."
    "ERROR_USER_DISABLED" -> "This account has been turned off."
    "ERROR_REQUIRES_RECENT_LOGIN" -> "For your security, sign out, sign in again, then try once more."
    else -> GENERAL
}
