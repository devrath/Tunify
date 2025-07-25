package com.istudio.tunify.features.radio.data.repository

import com.istudio.tunify.core.domain.util.DataError
import com.istudio.tunify.core.model.Country
import com.istudio.tunify.core.domain.util.Result


interface RadioRepository {
    suspend fun fetchCountries(): Result<List<Country>, DataError>
}