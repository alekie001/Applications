package com.visionboard.app.domain.repository

import android.content.Context
import androidx.lifecycle.LiveData
import com.visionboard.app.data.remote.FirebaseAuthService
import com.visionboard.app.data.remote.FirebaseFirestoreService
import com.visionboard.app.data.remote.attempt
import com.visionboard.app.database.UserDao
import com.visionboard.app.domain.account.AccountDeletion
import com.visionboard.app.models.User
import com.visionboard.app.utils.PreferenceManager
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject

class UserRepository @Inject constructor(
    @ApplicationContext context: Context,
    private val userDao: UserDao,
    private val auth: FirebaseAuthService,
    private val cloud: FirebaseFirestoreService,
    visions: VisionRepository,
    events: EventRepository,
    notes: StickyNoteRepository
) {
    private val preferences = PreferenceManager(context)
    private val collections = listOf(visions, events, notes).map { it.collection }

    fun getCurrentUserLive(): LiveData<User> = userDao.getCurrentUserLive()

    suspend fun signUp(name: String, email: String, password: String): Result<Unit> =
        auth.signUpWithEmail(email, password).onSuccess {
            // The account exists from here on. A name that can't be saved can be set under Profile.
            if (name.isNotBlank()) {
                auth.updateName(name)
                preferences.displayName = null
            }
            saveAccount(name)
        }

    suspend fun signIn(email: String, password: String): Result<Unit> =
        auth.signInWithEmail(email, password).onSuccess {
            auth.getCurrentUserAsModel()?.let {
                userDao.insert(it)
                // The account's name takes over from one typed in as a guest.
                if (it.name.isNotBlank()) preferences.displayName = null
            }
        }

    suspend fun signOut(): Result<Unit> = attempt {
        auth.signOut()
        userDao.clearAll()
        preferences.displayName = null
    }

    /** The name to greet with: the one set on this phone, or the account's. "" for none. */
    fun greetingName(account: User?): String = preferences.displayName ?: account?.name.orEmpty()

    /** Works at once and without an account. With one, the name is also saved there for other phones. */
    suspend fun updateName(name: String): Result<Unit> {
        preferences.displayName = name
        if (auth.currentUser == null || name.isBlank()) return Result.success(Unit)
        return auth.updateName(name).onSuccess { saveAccount(name) }
    }

    private suspend fun saveAccount(name: String) {
        val account = auth.getCurrentUserAsModel()?.copy(name = name) ?: return
        userDao.insert(account)
        // Firestore keeps trying in the background, so a slow connection must not hold up the screen.
        withTimeoutOrNull(CLOUD_WAIT_MS) { cloud.saveUser(account) }
    }

    /** Sends the email to [address], or to the signed-in account's own address. */
    suspend fun sendPasswordReset(address: String? = null): Result<String> {
        val email = address ?: auth.currentUser?.email
            ?: return Result.failure(IllegalStateException("This account has no email address"))
        return auth.resetPassword(email).map { email }
    }

    fun isUserSignedIn(): Boolean = auth.currentUser != null

    suspend fun deleteAccount(): Result<Unit> {
        val userId = auth.currentUserId
            ?: return Result.failure(IllegalStateException("No user signed in"))
        return AccountDeletion.run(
            loginIsRecent = !auth.requiresRecentLogin(),
            { cloud.deleteUser(userId, collections) },
            { auth.deleteCurrentUser() },
            {
                attempt {
                    userDao.clearAll()
                    preferences.displayName = null
                    preferences.syncOwner = null
                    preferences.lastSync = 0
                }
            }
        )
    }

    private companion object {
        const val CLOUD_WAIT_MS = 5_000L
    }
}
