package com.example.airquality

import androidx.room.Entity
import androidx.room.PrimaryKey

// One saved reading per location: a city name, or "gps" for the user's location
@Entity(tableName = "readings")
data class CachedReading(
    @PrimaryKey val locationKey: String,
    val name: String,
    val latitude: Double,
    val longitude: Double,
    val aqi: Int,
    val updatedAt: Long // milliseconds since 1970
)