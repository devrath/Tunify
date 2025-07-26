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
    }

    override val latitude: Flow<Double> = context.appDataStore.data.map {
        it[LATITUDE_KEY] ?: 0.0
    }

    override val longitude: Flow<Double> = context.appDataStore.data.map {
        it[LONGITUDE_KEY] ?: 0.0
    }

    override suspend fun setLocation(latitude: Double, longitude: Double) {
        context.appDataStore.edit {
            it[LATITUDE_KEY] = latitude
            it[LONGITUDE_KEY] = longitude
        }
    }
}