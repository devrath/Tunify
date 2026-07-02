package com.istudio.tunify.core.network.services

import com.istudio.tunify.core.common.error.DataResult
import com.istudio.tunify.core.network.models.CountryDto
import com.istudio.tunify.core.network.models.LanguageDto
import com.istudio.tunify.core.network.models.RadioStationDto

interface RadioService {
    suspend fun getCountries(): DataResult<List<CountryDto>>
    suspend fun getLanguages(): DataResult<List<LanguageDto>>
    suspend fun getAllStations(): DataResult<List<RadioStationDto>>
}