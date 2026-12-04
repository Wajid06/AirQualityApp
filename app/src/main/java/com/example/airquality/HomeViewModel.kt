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
import java.net.ConnectException
import java.net.UnknownHostException

private const val GPS_KEY = "gps"

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val settings = SettingsRepository(application)
    private val locationRepository = LocationRepository(application)
    private val repository = AirQualityRepository.create(application)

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
                            lastUpdated = null,
                            staleMessage = null,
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
        val key = if (state.useGps) GPS_KEY else state.city.name
        val name = if (state.useGps) "Your location" else state.city.name

        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        fetchJob?.cancel()
        fetchJob = viewModelScope.launch {
            // Show the saved reading straight away while the fresh one loads
            if (state.aqi == null) {
                repository.getCached(key)?.let { cached ->
                    _uiState.update {
                        it.copy(
                            aqi = cached.aqi,
                            lastUpdated = cached.updatedAt,
                            coordinates = coordinatesFor(state.useGps, cached)
                        )
                    }
                }
            }

            try {
                val result = repository.load(key, name) {
                    if (state.useGps) {
                        val location = locationRepository.getCurrentLocation()
                        location.latitude to location.longitude
                    } else {
                        state.city.latitude to state.city.longitude
                    }
                }
                val reading = result.reading
                _uiState.update {
                    it.copy(
                        aqi = reading.aqi,
                        lastUpdated = reading.updatedAt,
                        coordinates = coordinatesFor(state.useGps, reading),
                        staleMessage = (result as? LoadResult.Cached)
                            ?.let { cached -> staleMessageFor(cached.error) },
                        isLoading = false
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // Nothing saved either, so show the error
                Log.e("AirQuality", "Fetch failed", e)
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = e.toUserMessage())
                }
            }
        }
    }

    private fun coordinatesFor(useGps: Boolean, reading: CachedReading) =
        if (useGps) reading.latitude to reading.longitude else null

    private fun staleMessageFor(error: Throwable): String = when (error) {
        is UnknownHostException, is ConnectException ->
            "You're offline. Showing the last saved reading."
        is LocationPermissionException, is LocationUnavailableException ->
            error.toUserMessage() + " Showing the last saved reading."
        else ->
            "Couldn't update just now. Showing the last saved reading."
    }
}