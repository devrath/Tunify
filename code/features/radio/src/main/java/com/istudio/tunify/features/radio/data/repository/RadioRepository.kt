package com.istudio.tunify.features.radio.data.repository

import com.istudio.tunify.features.radio.data.dto.CountryDto

interface RadioRepository {
    suspend fun fetchCountries(): List<CountryDto>
}