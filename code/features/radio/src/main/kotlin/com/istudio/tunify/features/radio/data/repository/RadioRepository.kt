package com.istudio.tunify.features.radio.data.repository

import androidx.paging.PagingData
import com.istudio.tunify.core.domain.util.DataError
import com.istudio.tunify.core.model.Country
import com.istudio.tunify.core.domain.util.Result
import com.istudio.tunify.core.model.RadioStation
import kotlinx.coroutines.flow.Flow


interface RadioRepository {
    suspend fun fetchCountries(): Result<List<Country>, DataError>
    suspend fun getAllStationsByYourCountry(): Result<List<RadioStation>, DataError>
    fun getPagedRadioStations(): Flow<PagingData<RadioStation>>
}