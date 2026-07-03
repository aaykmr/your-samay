package com.yoursamay.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yoursamay.app.core.sync.SyncScheduler
import com.yoursamay.app.data.auth.AuthManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val isLoggedIn: Boolean = false,
    val email: String? = null,
    val isSyncing: Boolean = false,
    val syncMessage: String? = null
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val authManager: AuthManager,
    private val syncScheduler: SyncScheduler
) : ViewModel() {

    private val _state = MutableStateFlow(SettingsUiState())
    val state: StateFlow<SettingsUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            authManager.observeAuth().collect { auth ->
                _state.value = _state.value.copy(
                    isLoggedIn = auth != null,
                    email = auth?.email
                )
            }
        }
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            try {
                authManager.login(email, password)
            } catch (e: Exception) {
                _state.value = _state.value.copy(syncMessage = e.message)
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            authManager.logout()
        }
    }

    fun syncNow() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isSyncing = true, syncMessage = null)
            syncScheduler.enqueueImmediate()
            _state.value = _state.value.copy(isSyncing = false, syncMessage = "Sync scheduled")
        }
    }
}
