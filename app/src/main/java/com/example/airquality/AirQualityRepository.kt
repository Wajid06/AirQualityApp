package com.example.airquality

import android.content.Context
import kotlinx.coroutines.CancellationException

sealed class LoadResult {
    abstract val reading: CachedReading

    // Just fetched from the internet
    data class Fresh(override val reading: CachedReading) : LoadResult()

    // The fetch failed, so this is the last saved reading
    data class Cached(override val reading: CachedReading, val error: Throwable) : LoadResult()
}

class AirQualityRepository(private val dao: ReadingDao) {

    suspend fun getCached(key: String): CachedReading? = dao.get(key)

    // Tries the internet first and saves the result. If that fails, falls back to
    // the saved reading. Only throws if there is nothing saved either.
    suspend fun load(
        key: String,
        name: String,
        coordinates: suspend () -> Pair<Double, Double>
    ): LoadResult {
        return try {
            val (latitude, longitude) = coordinates()
            val aqi = AirQualityApi.fetchUsAqi(latitude, longitude)
            val reading = CachedReading(
                locationKey = key,
                name = name,
                latitude = latitude,
                longitude = longitude,
                aqi = aqi,
                updatedAt = System.currentTimeMillis()
            )
            dao.upsert(reading)
            LoadResult.Fresh(reading)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val cached = dao.get(key)
            if (cached != null) LoadResult.Cached(cached, e) else throw e
        }
    }

    companion object {
        fun create(context: Context): AirQualityRepository =
            AirQualityRepository(AppDatabase.get(context).readingDao())
    }
}