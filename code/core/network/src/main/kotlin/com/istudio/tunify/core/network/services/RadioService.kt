package com.istudio.tunify.core.network.services

import com.istudio.tunify.core.network.models.CountryDto
import com.istudio.tunify.core.network.models.RadioStationDto

interface RadioService {
    suspend fun getCountries(): List<CountryDto>
    suspend fun getFlagUrl(countryCode: String): String
    suspend fun getAllStationsByCountryCode(countryCode: String): List<RadioStationDto>
}