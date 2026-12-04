package com.example.airquality

data class CityListUiState(
    val query: String = "",
    val selectedCountry: String? = null,
    val readings: Map<String, Int> = emptyMap(),
    val failed: Set<String> = emptySet(),
    val stale: Set<String> = emptySet()
) {
    // Country names for the filter chips, taken from the city data
    val countries: List<String>
        get() = cities.map { it.country }.distinct()

    // Cities that match both the selected country and the search text
    val filteredCities: List<City>
        get() = cities.filter { city ->
            (selectedCountry == null || city.country == selectedCountry) &&
                    city.name.contains(query.trim(), ignoreCase = true)
        }
}