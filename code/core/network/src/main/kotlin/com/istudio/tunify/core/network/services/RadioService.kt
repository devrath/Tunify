package com.istudio.tunify.core.network.services

import com.istudio.tunify.core.network.NetworkConstants.COUNTRY_CODE
import com.istudio.tunify.core.network.NetworkConstants.FLAG_SIZE_PATH
import com.istudio.tunify.core.network.models.CountryDto
import com.istudio.tunify.core.network.models.RadioStationDto
import java.util.Locale

interface RadioService {
    suspend fun getCountries(): List<CountryDto>
    suspend fun getAllStationsByYourCountry(
        countryCode: String = COUNTRY_CODE
    ): List<RadioStationDto>
    suspend fun getAllStations(): List<RadioStationDto>
}