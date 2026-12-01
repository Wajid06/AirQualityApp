package com.example.airquality

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material3.FilterChip
import androidx.compose.foundation.clickable

@Composable
fun CityListScreen(onBack: () -> Unit, modifier: Modifier = Modifier, onCitySelected: (City) -> Unit = {}) {
    val readings = remember { mutableStateMapOf<String, Int>() }
    val failed = remember { mutableStateMapOf<String, Boolean>() }
    var query by rememberSaveable { mutableStateOf("") }
    var selectedCountry by rememberSaveable { mutableStateOf<String?>(null) }
    val countries = remember { cities.map { it.country }.distinct() }
    val filtered = cities.filter { city ->
        (selectedCountry == null || city.country == selectedCountry) &&
                city.name.contains(query.trim(), ignoreCase = true)
    }
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            FilterChip(
                selected = selectedCountry == null,
                onClick = { selectedCountry = null },
                label = { Text("All") }
            )
        }
        items(countries) { country ->
            FilterChip(
                selected = selectedCountry == country,
                onClick = {
                    selectedCountry = if (selectedCountry == country) null else country
                },
                label = { Text(country) }
            )
        }
    }
    Spacer(modifier = Modifier.height(12.dp))

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(start = 16.dp, end = 16.dp, top = 40.dp, bottom = 16.dp)

    ) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Search cities") },
            singleLine = true
        )
        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filtered, key = { it.name }) { city ->
                LaunchedEffect(city.name) {
                    if (readings[city.name] == null) {
                        try {
                            readings[city.name] =
                                AirQualityApi.fetchUsAqi(city.latitude, city.longitude)
                            failed.remove(city.name)
                        } catch (e: CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            failed[city.name] = true
                        }
                    }
                }
                CityRow(
                    city = city,
                    aqi = readings[city.name],
                    failed = failed[city.name] == true,
                    onClick = { onCitySelected(city) }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = onBack) {
            Text("Back")
        }
    }
}

@Composable
private fun CityRow(city: City, aqi: Int?, failed: Boolean, onClick: () -> Unit) {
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
                Text(
                    text = "$aqi · ${status.label}",
                    color = status.color,
                    fontWeight = FontWeight.Bold
                )
            } else {
                Text(if (failed) "Unavailable" else "Loading...")
            }
        }
    }
}