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

    val cityListViewModel: CityListViewModel = viewModel()
    val cityListState by cityListViewModel.uiState.collectAsStateWithLifecycle()

    val settingsViewModel: SettingsViewModel = viewModel()
    val settingsState by settingsViewModel.uiState.collectAsStateWithLifecycle()

    NavHost(
        navController = navController,
        startDestination = "home",
        modifier = modifier
    ) {
        composable("home") {
            AirQualityScreen(
                uiState = homeState,
                onRefresh = homeViewModel::refresh,
                onViewCities = { navController.navigate("cities") },
                onOpenSettings = { navController.navigate("settings") }
            )
        }
        composable("cities") {
            CityListScreen(
                uiState = cityListState,
                onQueryChange = cityListViewModel::onQueryChange,
                onCountrySelected = cityListViewModel::onCountrySelected,
                onCityVisible = cityListViewModel::loadReading,
                onCityClick = { city ->
                    homeViewModel.selectCity(city)
                    navController.popBackStack()
                },
                onRetry = cityListViewModel::retry,
                onBack = { navController.popBackStack() }
            )
        }
        composable("settings") {
            SettingsScreen(
                uiState = settingsState,
                onGpsToggled = settingsViewModel::setUseGps,
                onPermissionResult = settingsViewModel::onPermissionResult,
                onBack = { navController.popBackStack() }
            )
        }
    }
}