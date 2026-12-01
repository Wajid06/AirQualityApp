package com.example.airquality

data class HomeUiState(
    val city: City = defaultCity,
    val aqi: Int? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)