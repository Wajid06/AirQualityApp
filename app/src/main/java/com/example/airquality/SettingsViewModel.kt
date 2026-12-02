package com.example.airquality

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = SettingsRepository(application)
    private val permissionDenied = MutableStateFlow(false)

    val uiState: StateFlow<SettingsUiState> =
        combine(repository.useGps, permissionDenied) { useGps, denied ->
            SettingsUiState(useGps = useGps, permissionDenied = denied)
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = SettingsUiState()
        )

    fun setUseGps(enabled: Boolean) {
        permissionDenied.value = false
        viewModelScope.launch { repository.setUseGps(enabled) }
    }

    fun onPermissionResult(granted: Boolean) {
        if (granted) setUseGps(true) else permissionDenied.value = true
    }
}