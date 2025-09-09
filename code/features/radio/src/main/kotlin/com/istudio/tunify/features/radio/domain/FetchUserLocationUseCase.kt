package com.istudio.tunify.features.radio.domain

import com.istudio.tunify.core.location.LocationProvider
import javax.inject.Inject

class FetchUserLocationUseCase @Inject constructor(
    private val locationProvider: LocationProvider
) {
    suspend operator fun invoke(): Pair<Double, Double>? {
        // Call only after permission is granted
        return locationProvider.getLastKnownLatLng()
    }
}