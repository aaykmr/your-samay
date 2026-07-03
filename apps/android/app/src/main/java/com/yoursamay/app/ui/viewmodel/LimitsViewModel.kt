package com.yoursamay.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yoursamay.app.data.repository.AppRepository
import com.yoursamay.app.domain.model.AppLimit
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LimitsViewModel @Inject constructor(
    private val repository: AppRepository
) : ViewModel() {

    val limits: StateFlow<List<AppLimit>> = repository.observeLimits()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun toggleEnabled(limit: AppLimit) {
        viewModelScope.launch {
            repository.setLimitEnabled(limit, !limit.enabled)
        }
    }

    fun updateLimit(limit: AppLimit, minutes: Int) {
        viewModelScope.launch {
            repository.upsertLimit(
                limit.platformAppToken,
                limit.appName,
                minutes * 60,
                limit.enabled
            )
        }
    }
}
