package com.istudio.tunify.core.preferences.service

import kotlinx.coroutines.flow.Flow

interface UserPreferences {
    val latitude: Flow<Double>
    val longitude: Flow<Double>
    suspend fun setLocation(latitude: Double, longitude: Double)
}