package com.example.airquality

import androidx.compose.material3.TextButton
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.airquality.ui.theme.AirQualityTheme

@Composable
fun CityListScreen(
    uiState: CityListUiState,
    onQueryChange: (String) -> Unit,
    onCountrySelected: (String?) -> Unit,
    onCityVisible: (City) -> Unit,
    onCityClick: (City) -> Unit,
    onRetry: (City) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(start = 16.dp, end = 16.dp, top = 24.dp, bottom = 16.dp)
    ) {
        OutlinedTextField(
            value = uiState.query,
            onValueChange = onQueryChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Search cities") },
            singleLine = true
        )
        Spacer(modifier = Modifier.height(16.dp))

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                FilterChip(
                    selected = uiState.selectedCountry == null,
                    onClick = { onCountrySelected(null) },
                    label = { Text("All") }
                )
            }
            items(uiState.countries) { country ->
                FilterChip(
                    selected = uiState.selectedCountry == country,
                    onClick = {
                        // Tapping the selected chip again clears the filter
                        onCountrySelected(
                            if (uiState.selectedCountry == country) null else country
                        )
                    },
                    label = { Text(country) }
                )
            }
        }
        if (uiState.failed.isNotEmpty()) {
            Text(
                text = "Some cities couldn't be loaded. Check your connection and tap Retry.",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (uiState.filteredCities.isEmpty()) {
            Text(
                text = "No cities match your search.",
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyLarge
            )
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                    items(uiState.filteredCities, key = { it.name }) { city ->
                        LaunchedEffect(city.name) { onCityVisible(city) }
                        CityRow(
                            city = city,
                            aqi = uiState.readings[city.name],
                            failed = city.name in uiState.failed,
                            stale = city.name in uiState.stale,
                            onClick = { onCityClick(city) },
                            onRetry = { onRetry(city) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = onBack) {
                    Text("Back")
                }
            }
        }
    }

@Composable
private fun CityRow(
    city: City,
    aqi: Int?,
    failed: Boolean,
    stale: Boolean,
    onClick: () -> Unit,
    onRetry: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(city.name, style = MaterialTheme.typography.titleMedium)
                Text(city.country, style = MaterialTheme.typography.bodySmall)
            }
            if (aqi != null) {
                val status = statusForAqi(aqi)
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "$aqi · ${status.label}",
                        color = status.color,
                        fontWeight = FontWeight.Bold
                    )
                    if (stale) {
                        Text("Saved reading", style = MaterialTheme.typography.bodySmall)
                    }
                }
            } else if (failed) {
                TextButton(onClick = onRetry) { Text("Retry") }
            } else {
                Text("Loading...")
            }
            }
        }
    }


@Preview(showBackground = true)
@Composable
fun CityListScreenPreview() {
    AirQualityTheme {
        CityListScreen(
            uiState = CityListUiState(readings = mapOf("Bath" to 42, "Belfast" to 87)),
            onQueryChange = {},
            onCountrySelected = {},
            onCityVisible = {},
            onCityClick = {},
            onRetry = {},
            onBack = {}
        )
        }
    }
