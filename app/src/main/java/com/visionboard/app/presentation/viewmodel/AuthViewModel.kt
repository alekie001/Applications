package com.visionboard.app.presentation.viewmodel

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.visionboard.app.domain.account.authMessage
import com.visionboard.app.domain.repository.UserRepository
import com.visionboard.app.models.AuthState
import com.visionboard.app.workers.requestSync
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject

/** Firebase waits forever when offline, so everything it does gets a limit. */
const val ACCOUNT_TIMEOUT_MS = 30_000L

@HiltViewModel
class AuthViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _authState = MutableLiveData(AuthState())
    val authState: LiveData<AuthState> = _authState

    private val _isSignedIn = MutableLiveData(userRepository.isUserSignedIn())
    val isSignedIn: LiveData<Boolean> = _isSignedIn

    fun signUp(name: String, email: String, password: String) =
        run { userRepository.signUp(name.trim(), email.trim(), password).map { null } }

    fun signIn(email: String, password: String) =
        run { userRepository.signIn(email.trim(), password).map { null } }

    fun signOut() = run { userRepository.signOut().map { null } }

    fun deleteAccount() = run { userRepository.deleteAccount().map { null } }

    fun sendPasswordReset(email: String) = run {
        userRepository.sendPasswordReset(email.trim())
            .map { "If $it has an account, a reset email is on its way." }
    }

    /** Clears what the last action left on screen, when moving to another form. */
    fun clearMessages() {
        _authState.value = AuthState()
    }

    /** Runs one account action at a time and shows what it returns, or why it failed. */
    private fun run(action: suspend () -> Result<String?>) {
        if (_authState.value?.isLoading == true) return
        _authState.value = AuthState(isLoading = true)
        viewModelScope.launch {
            val result = withTimeoutOrNull(ACCOUNT_TIMEOUT_MS) { action() }
            _authState.value = when {
                result == null -> AuthState(errorMessage = "That took too long. Check your connection and try again.")
                else -> result.fold({ AuthState(infoMessage = it) }, { AuthState(errorMessage = authMessage(it)) })
            }
            val signedIn = userRepository.isUserSignedIn()
            if (signedIn && _isSignedIn.value != true) requestSync(context)
            _isSignedIn.value = signedIn
        }
    }
}
