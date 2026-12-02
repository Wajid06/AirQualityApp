package com.example.airquality

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CityListViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(CityListUiState())
    val uiState: StateFlow<CityListUiState> = _uiState.asStateFlow()

    private val inFlight = mutableSetOf<String>()

    fun onQueryChange(query: String) {
        _uiState.update { it.copy(query = query) }
    }

    fun onCountrySelected(country: String?) {
        _uiState.update { it.copy(selectedCountry = country) }
    }

    // Called when a row appears on screen. Loads its reading if we don't have one.
    fun loadReading(city: City) {
        if (city.name in _uiState.value.readings || city.name in inFlight) return
        inFlight.add(city.name)

        viewModelScope.launch {
            try {
                val aqi = AirQualityApi.fetchUsAqi(city.latitude, city.longitude)
                _uiState.update {
                    it.copy(
                        readings = it.readings + (city.name to aqi),
                        failed = it.failed - city.name
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("AirQuality", "Fetch failed for ${city.name}", e)
                _uiState.update { it.copy(failed = it.failed + city.name) }
            } finally {
                inFlight.remove(city.name)
            }
        }
    }

    fun retry(city: City) {_uiState.update { it.copy(failed = it.failed - city.name) }
        loadReading(city)
    }

}