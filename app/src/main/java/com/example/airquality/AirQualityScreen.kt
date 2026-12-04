package com.example.airquality

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.airquality.ui.theme.AirQualityTheme

@Composable
fun AirQualityScreen(
    uiState: HomeUiState,
    onRefresh: () -> Unit,
    onViewCities: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = if (uiState.useGps) "Your location" else uiState.city.name,
            style = MaterialTheme.typography.headlineLarge,
            textAlign = TextAlign.Center
        )
        Text(
            text = if (uiState.useGps) {
                uiState.coordinates
                    ?.let { "%.2f, %.2f".format(it.first, it.second) }
                    ?: "Finding your location..."
            } else {
                uiState.city.country
            },
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Air Quality Index",
            style = MaterialTheme.typography.titleMedium
        )
        Spacer(modifier = Modifier.height(16.dp))

        val aqi = uiState.aqi
        if (aqi != null) {
            val status = statusForAqi(aqi)
            Text(
                text = aqi.toString(),
                fontSize = 96.sp,
                fontWeight = FontWeight.Bold,
                color = status.color
            )
            Text(
                text = status.label,
                style = MaterialTheme.typography.headlineMedium,
                color = status.color,
                textAlign = TextAlign.Center
            )
        } else if (uiState.isLoading) {
            CircularProgressIndicator()
        }

        uiState.lastUpdated?.let {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Last updated: ${formatLastUpdated(it)}",
                style = MaterialTheme.typography.bodySmall
            )
        }

        uiState.staleMessage?.let {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center
            )
        }

        uiState.errorMessage?.let {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(32.dp))
        Button(onClick = onRefresh, enabled = !uiState.isLoading) {
            Text(
                when {
                    uiState.isLoading -> "Loading..."
                    uiState.errorMessage != null -> "Try again"
                    else -> "Refresh"
                }
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        OutlinedButton(onClick = onViewCities) {
            Text("Cities")
        }
        TextButton(onClick = onOpenSettings) {
            Text("Settings")
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Data: Open-Meteo / CAMS",
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Preview(showBackground = true)
@Composable
fun AirQualityScreenPreview() {
    AirQualityTheme {
        AirQualityScreen(
            uiState = HomeUiState(aqi = 42),
            onRefresh = {},
            onViewCities = {},
            onOpenSettings = {}
        )
    }
}