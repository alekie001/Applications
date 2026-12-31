package com.visionboard.app.presentation.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.visionboard.app.data.remote.FirestoreSyncService
import com.visionboard.app.domain.repository.UserRepository
import com.visionboard.app.models.User
import com.visionboard.app.presentation.util.TimeoutHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import javax.inject.Inject

/** The actions behind the account rows in Settings. */
@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val syncService: FirestoreSyncService
) : ViewModel() {

    val user: LiveData<User> = userRepository.getCurrentUserLive()

    private val _message = MutableLiveData<String?>()
    val message: LiveData<String?> = _message

    private var action: Job? = null

    fun saveName(name: String) = run("Saving your name…") {
        userRepository.updateName(name.trim()).fold(
            onSuccess = { "Name saved" },
            onFailure = { "Couldn't save your name: ${it.message}" }
        )
    }

    fun syncNow() = run("Syncing…") {
        val userId = userRepository.currentUserId ?: return@run "Sign in to sync"
        syncService.syncAllData(userId).fold(
            onSuccess = { status ->
                status.syncError?.let { "Sync failed: $it" } ?: "Synced ${status.itemsSynced} items"
            },
            onFailure = { "Sync failed: ${it.message}" }
        )
    }

    fun sendPasswordReset() = run("Sending…") {
        userRepository.sendPasswordReset().fold(
            onSuccess = { "Password reset email sent to $it" },
            onFailure = { "Couldn't send the email: ${it.message}" }
        )
    }

    /** One action at a time, with a time limit because Firebase waits forever when offline. */
    private fun run(progress: String, block: suspend () -> String) {
        if (action?.isActive == true) return
        _message.value = progress
        action = viewModelScope.launch {
            _message.value = TimeoutHelper.withTimeout(TimeoutHelper.AUTH_OPERATION_TIMEOUT_MS) { block() }
                ?: "That took too long. Check your connection and try again."
        }
    }
}
