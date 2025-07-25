package com.istudio.tunify.core.data.repository

import com.istudio.tunify.core.model.Country
import com.istudio.tunify.core.network.models.CountryDto


interface RadioRepository {
    suspend fun fetchCountries(): List<Country>
}