package com.istudio.tunify.features.radio.domain.repository

import com.istudio.tunify.features.radio.domain.models.Country
import kotlinx.coroutines.flow.Flow

interface CountryRepository {
    fun getAllCountries(): Flow<List<Country>>
}