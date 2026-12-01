package com.example.airquality

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HomeViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private var fetchJob: Job? = null

    init {
        refresh()
    }

    fun selectCity(city: City) {
        if (city.name == _uiState.value.city.name) return
        _uiState.value = HomeUiState(city = city)
        refresh()
    }

    fun refresh() {
        val city = _uiState.value.city
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }

        fetchJob?.cancel()
        fetchJob = viewModelScope.launch {
            try {
                val aqi = AirQualityApi.fetchUsAqi(city.latitude, city.longitude)
                _uiState.update { it.copy(aqi = aqi, isLoading = false) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("AirQuality", "Fetch failed", e)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Couldn't load air quality. Check your connection and try again."
                    )
                }
            }
        }
    }
}