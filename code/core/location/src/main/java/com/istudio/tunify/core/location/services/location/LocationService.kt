package com.istudio.tunify.core.location.services.location

import android.location.Location

interface LocationService {
    suspend fun getCurrentLocation(): Location?
}