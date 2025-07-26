package com.istudio.tunify.core.network.services

import com.istudio.tunify.core.network.models.CountryDto
import com.istudio.tunify.core.network.models.RadioStationDto
import java.util.Locale

interface RadioService {
    companion object {
        const val FLAG_SIZE_PATH = "w320"
        val COUNTRY_CODE: String
            get() = Locale.getDefault().country
    }
    suspend fun getCountries(): List<CountryDto>
    suspend fun getFlagUrl(
        width: String = FLAG_SIZE_PATH,
        countryCode: String = COUNTRY_CODE
    ): String
    suspend fun getAllStationsByYourCountry(
        countryCode: String = COUNTRY_CODE
    ): List<RadioStationDto>
}