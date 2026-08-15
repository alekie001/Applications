package com.visionboard.app.presentation.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.visionboard.app.domain.repository.UserRepository
import com.visionboard.app.models.AuthState
import com.visionboard.app.models.AuthLoadingState
import com.visionboard.app.models.User
import com.visionboard.app.presentation.util.TimeoutHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {
    
    private val _authState = MutableLiveData<AuthState>()
    val authState: LiveData<AuthState> = _authState
    
    private val _isSignedIn = MutableLiveData<Boolean>()
    val isSignedIn: LiveData<Boolean> = _isSignedIn
    
    // Granular loading state for better UX feedback
    private val _loadingState = MutableLiveData<AuthLoadingState>(AuthLoadingState.Idle)
    val loadingState: LiveData<AuthLoadingState> = _loadingState
    
    init {
        checkAuthStatus()
    }
    
    /**
     * Checks if user is authenticated with 5-second timeout.
     * If timeout occurs, navigates to login to provide feedback.
     */
    private fun checkAuthStatus() {
        _loadingState.value = AuthLoadingState.CheckingAuth
        viewModelScope.launch {
            val result = TimeoutHelper.withTimeout(
                timeoutMs = TimeoutHelper.AUTH_CHECK_TIMEOUT_MS
            ) {
                userRepository.isUserSignedIn()
            }
            when {
                result == true -> {
                    _isSignedIn.value = true
                    _authState.value = AuthState(isAuthenticated = true, isLoading = false)
                    _loadingState.value = AuthLoadingState.Idle
                }
                result == false -> {
                    _isSignedIn.value = false
                    _authState.value = AuthState(isAuthenticated = false, isLoading = false)
                    _loadingState.value = AuthLoadingState.Idle
                }
                else -> {
                    // Timeout occurred
                    _loadingState.value = AuthLoadingState.AuthTimeout
                    _isSignedIn.value = false
                    _authState.value = AuthState(isAuthenticated = false, isLoading = false, errorMessage = "Auth check timed out")
                    // Let user know and proceed to login screen
                }
            }
        }
    }
    
    fun signUpWithEmail(email: String, password: String) {
        _loadingState.value = AuthLoadingState.Authenticating
        _authState.value = AuthState(isLoading = true)
        viewModelScope.launch {
            try {
                // Execute with 30-second timeout
                val result = TimeoutHelper.withTimeout(
                    timeoutMs = TimeoutHelper.AUTH_OPERATION_TIMEOUT_MS
                ) {
                    userRepository.signUpWithEmail(email, password)
                }
                
                when {
                    result != null -> {
                        // Success
                        result.fold(
                            onSuccess = { user ->
                                _loadingState.value = AuthLoadingState.LoadingUserData
                                _authState.value = AuthState(
                                    isAuthenticated = true,
                                    user = user,
                                    isLoading = false
                                )
                                _isSignedIn.value = true
                                _loadingState.value = AuthLoadingState.Idle
                            },
                            onFailure = { error ->
                                _authState.value = AuthState(
                                    isAuthenticated = false,
                                    isLoading = false,
                                    errorMessage = error.message
                                )
                                _loadingState.value = AuthLoadingState.Idle
                            }
                        )
                    }
                    else -> {
                        // Timeout
                        _loadingState.value = AuthLoadingState.OperationTimeout
                        _authState.value = AuthState(
                            isAuthenticated = false,
                            isLoading = false,
                            errorMessage = "Sign up took too long. Please check your connection and try again."
                        )
                    }
                }
            } catch (e: Exception) {
                _authState.value = AuthState(
                    isAuthenticated = false,
                    isLoading = false,
                    errorMessage = e.message
                )
                _loadingState.value = AuthLoadingState.Idle
            }
        }
    }
    
    fun signInWithEmail(email: String, password: String) {
        _loadingState.value = AuthLoadingState.Authenticating
        _authState.value = AuthState(isLoading = true)
        viewModelScope.launch {
            try {
                // Execute with 30-second timeout
                val result = TimeoutHelper.withTimeout(
                    timeoutMs = TimeoutHelper.AUTH_OPERATION_TIMEOUT_MS
                ) {
                    userRepository.signInWithEmail(email, password)
                }
                
                when {
                    result != null -> {
                        result.fold(
                            onSuccess = { user ->
                                _loadingState.value = AuthLoadingState.LoadingUserData
                                _authState.value = AuthState(
                                    isAuthenticated = true,
                                    user = user,
                                    isLoading = false
                                )
                                _isSignedIn.value = true
                                _loadingState.value = AuthLoadingState.Idle
                            },
                            onFailure = { error ->
                                _authState.value = AuthState(
                                    isAuthenticated = false,
                                    isLoading = false,
                                    errorMessage = error.message
                                )
                                _loadingState.value = AuthLoadingState.Idle
                            }
                        )
                    }
                    else -> {
                        // Timeout
                        _loadingState.value = AuthLoadingState.OperationTimeout
                        _authState.value = AuthState(
                            isAuthenticated = false,
                            isLoading = false,
                            errorMessage = "Sign in took too long. Please check your connection and try again."
                        )
                    }
                }
            } catch (e: Exception) {
                _authState.value = AuthState(
                    isAuthenticated = false,
                    isLoading = false,
                    errorMessage = e.message
                )
                _loadingState.value = AuthLoadingState.Idle
            }
        }
    }
    
    fun signInWithGoogle(idToken: String) {
        _loadingState.value = AuthLoadingState.Authenticating
        _authState.value = AuthState(isLoading = true)
        viewModelScope.launch {
            try {
                // Execute with 30-second timeout
                val result = TimeoutHelper.withTimeout(
                    timeoutMs = TimeoutHelper.AUTH_OPERATION_TIMEOUT_MS
                ) {
                    userRepository.signInWithGoogle(idToken)
                }
                
                when {
                    result != null -> {
                        result.fold(
                            onSuccess = { user ->
                                _loadingState.value = AuthLoadingState.LoadingUserData
                                _authState.value = AuthState(
                                    isAuthenticated = true,
                                    user = user,
                                    isLoading = false
                                )
                                _isSignedIn.value = true
                                _loadingState.value = AuthLoadingState.Idle
                            },
                            onFailure = { error ->
                                _authState.value = AuthState(
                                    isAuthenticated = false,
                                    isLoading = false,
                                    errorMessage = error.message
                                )
                                _loadingState.value = AuthLoadingState.Idle
                            }
                        )
                    }
                    else -> {
                        // Timeout
                        _loadingState.value = AuthLoadingState.OperationTimeout
                        _authState.value = AuthState(
                            isAuthenticated = false,
                            isLoading = false,
                            errorMessage = "Google sign in took too long. Please try again."
                        )
                    }
                }
            } catch (e: Exception) {
                _authState.value = AuthState(
                    isAuthenticated = false,
                    isLoading = false,
                    errorMessage = e.message
                )
                _loadingState.value = AuthLoadingState.Idle
            }
        }
    }
    
    fun signOut() {
        _loadingState.value = AuthLoadingState.Authenticating
        _authState.value = AuthState(isLoading = true)
        viewModelScope.launch {
            try {
                // Execute with 30-second timeout
                val result = TimeoutHelper.withTimeout(
                    timeoutMs = TimeoutHelper.AUTH_OPERATION_TIMEOUT_MS
                ) {
                    userRepository.signOut()
                }
                
                when {
                    result != null -> {
                        result.fold(
                            onSuccess = {
                                _authState.value = AuthState(
                                    isAuthenticated = false,
                                    isLoading = false
                                )
                                _isSignedIn.value = false
                                _loadingState.value = AuthLoadingState.Idle
                            },
                            onFailure = { error ->
                                _authState.value = AuthState(
                                    isAuthenticated = true,
                                    isLoading = false,
                                    errorMessage = error.message
                                )
                                _loadingState.value = AuthLoadingState.Idle
                            }
                        )
                    }
                    else -> {
                        // Timeout
                        _loadingState.value = AuthLoadingState.OperationTimeout
                        _authState.value = AuthState(
                            isAuthenticated = true,
                            isLoading = false,
                            errorMessage = "Sign out took too long. Please try again."
                        )
                    }
                }
            } catch (e: Exception) {
                _authState.value = AuthState(
                    isAuthenticated = true,
                    isLoading = false,
                    errorMessage = e.message
                )
                _loadingState.value = AuthLoadingState.Idle
            }
        }
    }
    
    fun deleteAccount() {
        _loadingState.value = AuthLoadingState.Authenticating
        _authState.value = AuthState(isLoading = true)
        viewModelScope.launch {
            try {
                // Execute with 30-second timeout
                val result = TimeoutHelper.withTimeout(
                    timeoutMs = TimeoutHelper.AUTH_OPERATION_TIMEOUT_MS
                ) {
                    userRepository.deleteAccount()
                }
                
                when {
                    result != null -> {
                        result.fold(
                            onSuccess = {
                                _authState.value = AuthState(
                                    isAuthenticated = false,
                                    isLoading = false
                                )
                                _isSignedIn.value = false
                                _loadingState.value = AuthLoadingState.Idle
                            },
                            onFailure = { error ->
                                _authState.value = AuthState(
                                    isAuthenticated = true,
                                    isLoading = false,
                                    errorMessage = error.message
                                )
                                _loadingState.value = AuthLoadingState.Idle
                            }
                        )
                    }
                    else -> {
                        // Timeout
                        _loadingState.value = AuthLoadingState.OperationTimeout
                        _authState.value = AuthState(
                            isAuthenticated = true,
                            isLoading = false,
                            errorMessage = "Account deletion took too long. Please try again."
                        )
                    }
                }
            } catch (e: Exception) {
                _authState.value = AuthState(
                    isAuthenticated = true,
                    isLoading = false,
                    errorMessage = e.message
                )
                _loadingState.value = AuthLoadingState.Idle
            }
        }
    }
    
    fun clearError() {
        val current = _authState.value
        if (current != null) {
            _authState.value = current.copy(errorMessage = null)
        }
    }
}
