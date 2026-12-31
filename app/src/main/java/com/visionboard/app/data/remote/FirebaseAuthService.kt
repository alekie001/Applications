package com.visionboard.app.data.remote

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import com.visionboard.app.domain.account.AccountDeletion
import com.visionboard.app.models.User
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirebaseAuthService @Inject constructor() {

    private val firebaseAuth = FirebaseAuth.getInstance()

    val currentUser: FirebaseUser?
        get() = firebaseAuth.currentUser

    val currentUserId: String?
        get() = firebaseAuth.currentUser?.uid

    suspend fun signUpWithEmail(email: String, password: String): Result<Unit> =
        attempt { firebaseAuth.createUserWithEmailAndPassword(email, password).await() }

    suspend fun signInWithEmail(email: String, password: String): Result<Unit> =
        attempt { firebaseAuth.signInWithEmailAndPassword(email, password).await() }

    fun signOut() = firebaseAuth.signOut()

    suspend fun updateName(name: String): Result<Unit> = attempt {
        val change = UserProfileChangeRequest.Builder().setDisplayName(name).build()
        firebaseAuth.currentUser!!.updateProfile(change).await()
    }

    suspend fun resetPassword(email: String): Result<Unit> =
        attempt { firebaseAuth.sendPasswordResetEmail(email).await() }

    fun requiresRecentLogin(): Boolean {
        val lastSignIn = firebaseAuth.currentUser?.metadata?.lastSignInTimestamp ?: return true
        return !AccountDeletion.isLoginRecent(lastSignIn, System.currentTimeMillis())
    }

    suspend fun deleteCurrentUser(): Result<Unit> =
        attempt { firebaseAuth.currentUser!!.delete().await() }

    fun getCurrentUserAsModel(): User? {
        val user = firebaseAuth.currentUser ?: return null
        return User(
            id = user.uid,
            name = user.displayName ?: "",
            email = user.email ?: "",
            avatarUrl = user.photoUrl?.toString() ?: ""
        )
    }
}
