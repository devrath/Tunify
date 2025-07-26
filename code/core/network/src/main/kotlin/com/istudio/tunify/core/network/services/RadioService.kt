package com.istudio.tunify.core.network.services

import com.istudio.tunify.core.network.models.CountryDto
import com.istudio.tunify.core.network.models.RadioStationDto

interface RadioService {
    companion object {
        const val FLAG_SIZE_PATH = "w320"
    }
    suspend fun getCountries(): List<CountryDto>
    suspend fun getFlagUrl(
        width: String = FLAG_SIZE_PATH,
        countryCode: String
    ): String
    suspend fun getAllStationsByCountryCode(countryCode: String): List<RadioStationDto>
}