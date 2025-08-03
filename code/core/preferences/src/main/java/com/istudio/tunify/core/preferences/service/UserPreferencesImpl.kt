package com.istudio.tunify.core.preferences.service

import android.content.Context
import androidx.datastore.preferences.core.*
import com.istudio.tunify.core.preferences.api.appDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class UserPreferencesImpl @Inject constructor(
    private val context: Context
) : UserPreferences {

    companion object {
        private val LATITUDE_KEY = doublePreferencesKey("latitude")
        private val LONGITUDE_KEY = doublePreferencesKey("longitude")
        private val LAST_FETCH_KEY = longPreferencesKey("last_fetch_timestamp")
        private val COUNTRIES_LAST_FETCH_KEY = longPreferencesKey("countries_last_fetch_timestamp")
        private val LANGUAGES_LAST_FETCH_KEY = longPreferencesKey("languages_last_fetch_timestamp")
    }

    override val latitude: Flow<Double> = context.appDataStore.data.map {
        it[LATITUDE_KEY] ?: 0.0
    }

    override val longitude: Flow<Double> = context.appDataStore.data.map {
        it[LONGITUDE_KEY] ?: 0.0
    }

    override val lastFetchTimestamp: Flow<Long> = context.appDataStore.data.map {
        it[LAST_FETCH_KEY] ?: 0L
    }
    
    override suspend fun setLocation(latitude: Double, longitude: Double) {
        context.appDataStore.edit {
            it[LATITUDE_KEY] = latitude
            it[LONGITUDE_KEY] = longitude
        }
    }

    override suspend fun updateLastFetchTimestamp(timeMillis: Long) {
        context.appDataStore.edit {
            it[LAST_FETCH_KEY] = timeMillis
        }
    }

    override val countriesLastFetchTimestamp: Flow<Long> = context.appDataStore.data.map {
        it[COUNTRIES_LAST_FETCH_KEY] ?: 0L
    }

    override suspend fun updateCountriesLastFetchTimestamp(timeMillis: Long) {
        context.appDataStore.edit {
            it[COUNTRIES_LAST_FETCH_KEY] = timeMillis
        }
    }

    override val languagesLastFetchTimestamp: Flow<Long> = context.appDataStore.data.map {
        it[LANGUAGES_LAST_FETCH_KEY] ?: 0L
    }

    override suspend fun updateLanguagesLastFetchTimestamp(timeMillis: Long) {
        context.appDataStore.edit {
            it[LANGUAGES_LAST_FETCH_KEY] = timeMillis
        }
    }
}