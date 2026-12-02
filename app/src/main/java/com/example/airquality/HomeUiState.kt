package com.example.airquality

data class HomeUiState(
    val city: City = defaultCity,
    val useGps: Boolean = false,
    val coordinates: Pair<Double, Double>? = null,
    val aqi: Int? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)