package com.yoursamay.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yoursamay.app.data.repository.AppRepository
import com.yoursamay.app.domain.model.AppLimit
import com.yoursamay.app.domain.model.InstalledApp
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AppsUiState(
    val apps: List<InstalledApp> = emptyList(),
    val limits: Map<String, AppLimit> = emptyMap(),
    val searchQuery: String = "",
    val hasUsagePermission: Boolean = false,
    val isLoading: Boolean = true
)

@HiltViewModel
class AppsViewModel @Inject constructor(
    private val repository: AppRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _apps = MutableStateFlow<List<InstalledApp>>(emptyList())
    private val _hasPermission = MutableStateFlow(false)
    private val _isLoading = MutableStateFlow(true)

    val uiState: StateFlow<AppsUiState> = combine(
        _apps,
        repository.observeLimits(),
        _searchQuery,
        _hasPermission,
        _isLoading
    ) { apps, limits, query, hasPermission, loading ->
        val filtered = if (query.isBlank()) apps
        else apps.filter { it.label.contains(query, ignoreCase = true) }
        AppsUiState(
            apps = filtered,
            limits = limits.associateBy { it.platformAppToken },
            searchQuery = query,
            hasUsagePermission = hasPermission,
            isLoading = loading
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppsUiState())

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _isLoading.value = true
            _hasPermission.value = repository.hasUsageStatsPermission()
            _apps.value = repository.getInstalledApps()
            _isLoading.value = false
        }
    }

    fun onSearchChange(query: String) {
        _searchQuery.value = query
    }

    fun openUsageSettings() {
        repository.openUsageAccessSettings()
    }

    fun setLimit(packageName: String, appName: String, minutes: Int) {
        viewModelScope.launch {
            repository.upsertLimit(packageName, appName, minutes * 60, enabled = true)
        }
    }
}
