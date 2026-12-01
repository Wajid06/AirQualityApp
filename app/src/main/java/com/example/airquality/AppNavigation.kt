package com.example.airquality

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

@Composable
fun AppNavigation(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    val homeViewModel: HomeViewModel = viewModel()
    val homeState by homeViewModel.uiState.collectAsStateWithLifecycle()

    NavHost(
        navController = navController,
        startDestination = "home",
        modifier = modifier
    ) {
        composable("home") {
            AirQualityScreen(
                uiState = homeState,
                onRefresh = homeViewModel::refresh,
                onViewCities = { navController.navigate("cities") }
            )
        }
        composable("cities") {
            CityListScreen(
                onBack = { navController.popBackStack() },
                onCitySelected = { city ->
                    homeViewModel.selectCity(city)
                    navController.popBackStack()
                }
            )
        }
    }
}