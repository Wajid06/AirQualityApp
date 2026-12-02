package com.example.airquality

data class SettingsUiState(
    val useGps: Boolean = false,
    val permissionDenied: Boolean = false
)