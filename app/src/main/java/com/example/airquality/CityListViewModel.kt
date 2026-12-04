package com.example.airquality

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CityListViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AirQualityRepository.create(application)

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
    // Called when a row appears on screen. Loads its reading unless we already have a fresh one.
    fun loadReading(city: City) {
        val state = _uiState.value
        val hasFreshReading = city.name in state.readings && city.name !in state.stale
        if (hasFreshReading || city.name in inFlight) return
        inFlight.add(city.name)

        viewModelScope.launch {
            try {
                val result = repository.load(city.name, city.name) {
                    city.latitude to city.longitude
                }
                val isStale = result is LoadResult.Cached
                _uiState.update {
                    it.copy(
                        readings = it.readings + (city.name to result.reading.aqi),
                        failed = it.failed - city.name,
                        stale = if (isStale) it.stale + city.name else it.stale - city.name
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