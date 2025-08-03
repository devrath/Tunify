package com.istudio.tunify.core.preferences.service

import kotlinx.coroutines.flow.Flow

interface UserPreferences {
    val latitude: Flow<Double>
    val longitude: Flow<Double>
    suspend fun setLocation(latitude: Double, longitude: Double)

    val lastFetchTimestamp: Flow<Long>
    suspend fun updateLastFetchTimestamp(timeMillis: Long = System.currentTimeMillis())

    val countriesLastFetchTimestamp: Flow<Long>
    suspend fun updateCountriesLastFetchTimestamp(timeMillis: Long = System.currentTimeMillis())

    val languagesLastFetchTimestamp: Flow<Long>
    suspend fun updateLanguagesLastFetchTimestamp(timeMillis: Long = System.currentTimeMillis())
}