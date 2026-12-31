package com.visionboard.app.presentation.viewmodel

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.visionboard.app.data.remote.OtherAccountException
import com.visionboard.app.data.remote.SyncService
import com.visionboard.app.domain.account.authMessage
import com.visionboard.app.domain.repository.UserRepository
import com.visionboard.app.models.User
import com.visionboard.app.utils.PreferenceManager
import com.visionboard.app.workers.updateDailyNotifications
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject

/** The actions behind the rows in Settings. */
@HiltViewModel
class SettingsViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val userRepository: UserRepository,
    private val syncService: SyncService
) : ViewModel() {

    private val preferences = PreferenceManager(context)

    val user: LiveData<User> = userRepository.getCurrentUserLive()

    private val _message = MutableLiveData<String?>()
    val message: LiveData<String?> = _message

    var lastSync by mutableLongStateOf(preferences.lastSync)
        private set
    var syncNeedsPermission by mutableStateOf(syncService.needsPermission())
        private set
    var verseOn by mutableStateOf(preferences.isDailyVerseOn)
        private set
    var motivationOn by mutableStateOf(preferences.isDailyMotivationOn)
        private set

    /** True while asking whether to add another account's items to this one. */
    var askToMerge by mutableStateOf(false)
        private set

    private var action: Job? = null

    fun toggleVerse() {
        verseOn = !verseOn
        preferences.isDailyVerseOn = verseOn
        updateDailyNotifications(context)
    }

    fun toggleMotivation() {
        motivationOn = !motivationOn
        preferences.isDailyMotivationOn = motivationOn
        updateDailyNotifications(context)
    }

    /** The name typed on this phone, or null to use the account's. */
    var typedName by mutableStateOf(preferences.displayName)
        private set

    fun saveName(name: String) {
        typedName = name.trim()
        run("Saving your name…") {
            userRepository.updateName(name.trim()).fold(
                { "Name saved" },
                { "Saved on this phone, but not to your account. Check your connection and save again." }
            )
        }
    }

    fun syncNow() = sync(mergeAccounts = false)

    fun answerMerge(agreed: Boolean) {
        askToMerge = false
        if (agreed) sync(mergeAccounts = true)
    }

    private fun sync(mergeAccounts: Boolean) = run("Syncing…") {
        syncService.sync(mergeAccounts).fold(
            onSuccess = { changed ->
                lastSync = preferences.lastSync
                syncNeedsPermission = false
                if (changed == 0) "Everything is up to date" else if (changed == 1) "1 item synced" else "$changed items synced"
            },
            onFailure = {
                askToMerge = it is OtherAccountException
                if (askToMerge) null else "Couldn't sync. Check your connection and try again."
            }
        )
    }

    fun sendPasswordReset() = run("Sending…") {
        userRepository.sendPasswordReset().fold({ "Password reset email sent to $it" }, ::authMessage)
    }

    /** One action at a time, with a time limit because Firebase waits forever when offline. */
    private fun run(progress: String, block: suspend () -> String?) {
        if (action?.isActive == true) return
        _message.value = progress
        action = viewModelScope.launch {
            var finished = false
            val text = withTimeoutOrNull(ACCOUNT_TIMEOUT_MS) { block().also { finished = true } }
            _message.value = if (finished) text else "That took too long. Check your connection and try again."
        }
    }
}
