package com.visionboard.app.domain.repository

import androidx.lifecycle.LiveData
import com.visionboard.app.database.UserDao
import com.visionboard.app.models.User
import com.visionboard.app.data.remote.FirebaseAuthService
import com.visionboard.app.data.remote.FirebaseFirestoreService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class UserRepository @Inject constructor(
    private val userDao: UserDao,
    private val firebaseAuthService: FirebaseAuthService,
    private val firestoreService: FirebaseFirestoreService
) {
    
    fun getCurrentUserLive(): LiveData<User> {
        return userDao.getCurrentUserLive()
    }
    
    suspend fun getCurrentUser(): User? = withContext(Dispatchers.IO) {
        userDao.getCurrentUser()
    }
    
    suspend fun saveUserLocally(user: User) = withContext(Dispatchers.IO) {
        userDao.insert(user)
    }
    
    suspend fun updateUserLocally(user: User) = withContext(Dispatchers.IO) {
        userDao.update(user)
    }
    
    suspend fun syncUserToCloud(user: User): Result<Unit> = withContext(Dispatchers.IO) {
        firestoreService.saveUser(user)
    }
    
    suspend fun signUpWithEmail(email: String, password: String): Result<User> {
        return try {
            val firebaseResult = firebaseAuthService.signUpWithEmail(email, password)
            if (firebaseResult.isSuccess) {
                val firebaseUser = firebaseResult.getOrNull()!!
                val user = User(
                    id = firebaseUser.uid,
                    email = firebaseUser.email ?: email,
                    name = ""
                )
                // Save locally
                saveUserLocally(user)
                // Save to cloud
                syncUserToCloud(user)
                Result.success(user)
            } else {
                Result.failure(firebaseResult.exceptionOrNull() ?: Exception("Unknown error"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun signInWithEmail(email: String, password: String): Result<User> {
        return try {
            val firebaseResult = firebaseAuthService.signInWithEmail(email, password)
            if (firebaseResult.isSuccess) {
                val firebaseUser = firebaseResult.getOrNull()!!
                val user = firebaseAuthService.getCurrentUserAsModel()
                if (user != null) {
                    saveUserLocally(user)
                    Result.success(user)
                } else {
                    Result.failure(Exception("Failed to load user data"))
                }
            } else {
                Result.failure(firebaseResult.exceptionOrNull() ?: Exception("Unknown error"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun signInWithGoogle(idToken: String): Result<User> {
        return try {
            val firebaseResult = firebaseAuthService.signInWithGoogle(idToken)
            if (firebaseResult.isSuccess) {
                val firebaseUser = firebaseResult.getOrNull()!!
                val user = firebaseAuthService.getCurrentUserAsModel()
                if (user != null) {
                    saveUserLocally(user)
                    syncUserToCloud(user)
                    Result.success(user)
                } else {
                    Result.failure(Exception("Failed to load user data"))
                }
            } else {
                Result.failure(firebaseResult.exceptionOrNull() ?: Exception("Unknown error"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun signOut(): Result<Unit> {
        return try {
            val result = firebaseAuthService.signOut()
            if (result.isSuccess) {
                withContext(Dispatchers.IO) {
                    userDao.clearAll()
                }
            }
            result
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    fun isUserSignedIn(): Boolean = firebaseAuthService.isUserSignedIn()
    
    suspend fun deleteAccount(): Result<Unit> {
        return try {
            val userId = firebaseAuthService.currentUserId
            if (userId != null) {
                // Delete from Firestore
                firestoreService.deleteUser(userId)
                // Delete from local DB
                withContext(Dispatchers.IO) {
                    userDao.clearAll()
                }
                Result.success(Unit)
            } else {
                Result.failure(Exception("No user signed in"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
