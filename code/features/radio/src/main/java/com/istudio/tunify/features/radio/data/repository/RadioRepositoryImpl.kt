package com.istudio.tunify.features.radio.data.repository

import com.istudio.tunify.features.radio.data.mappers.toDomain
import com.istudio.tunify.core.model.Country
import com.istudio.tunify.core.network.services.RadioService

class RadioRepositoryImpl(
    private val radioService: RadioService
) : RadioRepository {

    override suspend fun fetchCountries(): List<Country> {
        return radioService.fetchCountries().map { it.toDomain() }
    }

}