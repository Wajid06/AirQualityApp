package com.example.airquality

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue

@Composable
fun AppNavigation(modifier: Modifier = Modifier) {
    val navController = rememberNavController()

    var selectedCityName by rememberSaveable { mutableStateOf(defaultCity.name) }
    val selectedCity = cities.firstOrNull { it.name == selectedCityName } ?: defaultCity

    NavHost(
        navController = navController,
        startDestination = "home",
        modifier = modifier
    ) {
        composable("home") {
            AirQualityScreen(
                city = selectedCity,
                onViewCities = { navController.navigate("cities") }
            )
        }
        composable("cities") {
            CityListScreen(
                onBack = { navController.popBackStack() },
                onCitySelected = { city ->
                    selectedCityName = city.name
                    navController.popBackStack()
                }
            )
        }
    }
}