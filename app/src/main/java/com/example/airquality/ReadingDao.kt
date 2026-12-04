package com.example.airquality

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert

@Dao
interface ReadingDao {
    @Query("SELECT * FROM readings WHERE locationKey = :key")
    suspend fun get(key: String): CachedReading?

    // Inserts a new row, or replaces the existing one with the same key
    @Upsert
    suspend fun upsert(reading: CachedReading)
}