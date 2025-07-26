package com.istudio.tunify.core.network.services

import com.istudio.tunify.core.network.models.CountryDto

interface RadioService {
    suspend fun fetchCountries(): List<CountryDto>
    suspend fun fetchFlagUrl(countryCode: String): String
}