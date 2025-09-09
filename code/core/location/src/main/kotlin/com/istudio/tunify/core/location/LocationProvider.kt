package com.istudio.tunify.core.location

import android.annotation.SuppressLint
import android.location.Location
import com.google.android.gms.location.FusedLocationProviderClient
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LocationProvider @Inject constructor(
    private val fusedClient: FusedLocationProviderClient
) {
    /**
     * Returns the last known location (may be null if none cached yet).
     * Ensure ACCESS_COARSE/FINE is granted before calling.
     */
    @SuppressLint("MissingPermission")
    suspend fun getLastKnownLatLng(): Pair<Double, Double>? {
        val loc: Location? = fusedClient.lastLocation.await()
        return loc?.let { it.latitude to it.longitude }
    }
}