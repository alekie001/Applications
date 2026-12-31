package com.visionboard.app.data.remote

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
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
    
    suspend fun signUpWithEmail(email: String, password: String): Result<FirebaseUser> = try {
        val result = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
        Result.success(result.user!!)
    } catch (e: Exception) {
        Result.failure(e)
    }
    
    suspend fun signInWithEmail(email: String, password: String): Result<FirebaseUser> = try {
        val result = firebaseAuth.signInWithEmailAndPassword(email, password).await()
        Result.success(result.user!!)
    } catch (e: Exception) {
        Result.failure(e)
    }
    
    suspend fun signInWithGoogle(idToken: String): Result<FirebaseUser> = try {
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        val result = firebaseAuth.signInWithCredential(credential).await()
        Result.success(result.user!!)
    } catch (e: Exception) {
        Result.failure(e)
    }
    
    suspend fun signOut(): Result<Unit> = try {
        firebaseAuth.signOut()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }
    
    suspend fun updateName(name: String): Result<Unit> = try {
        val change = UserProfileChangeRequest.Builder().setDisplayName(name).build()
        firebaseAuth.currentUser!!.updateProfile(change).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun resetPassword(email: String): Result<Unit> = try {
        firebaseAuth.sendPasswordResetEmail(email).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }
    
    fun requiresRecentLogin(): Boolean {
        val lastSignIn = firebaseAuth.currentUser?.metadata?.lastSignInTimestamp ?: return true
        return !AccountDeletion.isLoginRecent(lastSignIn, System.currentTimeMillis())
    }

    suspend fun deleteCurrentUser(): Result<Unit> = try {
        firebaseAuth.currentUser!!.delete().await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    fun isUserSignedIn(): Boolean = firebaseAuth.currentUser != null
    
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
