package com.istudio.tunify.features.radio.data.repository

import com.istudio.tunify.core.domain.util.DataError
import com.istudio.tunify.core.model.Country
import com.istudio.tunify.core.domain.util.Result
import com.istudio.tunify.core.model.RadioStation


interface RadioRepository {
    suspend fun fetchCountries(): Result<List<Country>, DataError>
    suspend fun getAllStationsByYourCountry(): Result<List<RadioStation>, DataError>
}