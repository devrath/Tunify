package com.istudio.tunify.features.radio.data.repository

import com.istudio.tunify.core.domain.util.DataError
import com.istudio.tunify.features.radio.data.mappers.toDomain
import com.istudio.tunify.core.model.Country
import com.istudio.tunify.core.network.services.RadioService
import com.istudio.tunify.core.domain.util.Result
import com.istudio.tunify.core.model.RadioStation
import com.istudio.tunify.core.network.helpers.NetworkErrorMapper
import javax.inject.Inject

class RadioRepositoryImpl @Inject constructor(
    private val radioService: RadioService
): RadioRepository {

    override suspend fun fetchCountries(): Result<List<Country>, DataError> {
        return try {
            val countries = radioService.getCountries().map { it.toDomain() }
            Result.Success(countries)
        } catch (e: Exception) {
            Result.Error(NetworkErrorMapper.mapException(e))
        }
    }

    override suspend fun getAllStationsByYourCountry(): Result<List<RadioStation>, DataError> {
        return try {
            val countries = radioService.getAllStationsByYourCountry().map { it.toDomain() }
            Result.Success(countries)
        } catch (e: Exception) {
            Result.Error(NetworkErrorMapper.mapException(e))
        }
    }
}