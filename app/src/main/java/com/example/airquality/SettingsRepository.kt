package com.example.airquality

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// One DataStore for the whole app. Declared once, at top level.
private val Context.dataStore by preferencesDataStore(name = "settings")

class SettingsRepository(context: Context) {
    private val appContext = context.applicationContext
    private val useGpsKey = booleanPreferencesKey("use_gps")

    val useGps: Flow<Boolean> = appContext.dataStore.data.map { it[useGpsKey] ?: false }

    suspend fun setUseGps(enabled: Boolean) {
        appContext.dataStore.edit { it[useGpsKey] = enabled }
    }
}