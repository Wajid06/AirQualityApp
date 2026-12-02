package com.example.airquality

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val settings = SettingsRepository(application)
    private val locationRepository = LocationRepository(application)

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private var fetchJob: Job? = null

    init {
        // Reload whenever the "Use my location" setting changes
        viewModelScope.launch {
            var firstValue = true
            settings.useGps.collect { useGps ->
                if (firstValue || useGps != _uiState.value.useGps) {
                    firstValue = false
                    _uiState.update {
                        it.copy(
                            useGps = useGps,
                            aqi = null,
                            coordinates = null,
                            errorMessage = null
                        )
                    }
                    refresh()
                }
            }
        }
    }

    // Picking a city from the list switches GPS mode off
    fun selectCity(city: City) {
        val current = _uiState.value
        if (city.name == current.city.name && !current.useGps) return
        _uiState.value = HomeUiState(city = city, useGps = false)
        viewModelScope.launch { settings.setUseGps(false) }
        refresh()
    }

    fun refresh() {
        val state = _uiState.value
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        fetchJob?.cancel()
        fetchJob = viewModelScope.launch {
            try {
                val latitude: Double
                val longitude: Double
                if (state.useGps) {
                    val location = locationRepository.getCurrentLocation()
                    latitude = location.latitude
                    longitude = location.longitude
                } else {
                    latitude = state.city.latitude
                    longitude = state.city.longitude
                }

                val aqi = AirQualityApi.fetchUsAqi(latitude, longitude)
                _uiState.update {
                    it.copy(
                        aqi = aqi,
                        isLoading = false,
                        coordinates = if (state.useGps) latitude to longitude else null
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("AirQuality", "Fetch failed", e)
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = e.toUserMessage())
                }
            }
        }
    }
}