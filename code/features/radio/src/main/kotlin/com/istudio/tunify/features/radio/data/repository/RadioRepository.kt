package com.istudio.tunify.features.radio.data.repository

import androidx.paging.PagingData
import com.istudio.tunify.core.common.error.DataResult
import com.istudio.tunify.core.domain.util.DataError
import com.istudio.tunify.core.model.Country
import com.istudio.tunify.core.domain.util.Result
import com.istudio.tunify.core.model.Language
import com.istudio.tunify.core.model.RadioStation
import com.istudio.tunify.core.network.models.RadioStationDto
import kotlinx.coroutines.flow.Flow


interface RadioRepository {
    fun getPagedCountries(searchQuery: String): Flow<PagingData<Country>>
    fun getPagedLanguages(searchQuery: String): Flow<PagingData<Language>>
    fun getPagedRadioStations(
        searchQuery: String, latitude: Double, longitude: Double
    ): Flow<PagingData<RadioStation>>
    fun getPagedFavouriteRadioStations(searchQuery: String): Flow<PagingData<RadioStation>>
    fun getPagedRadioStationsByLanguage(languageName: String): Flow<PagingData<RadioStation>>
    fun getPagedRadioStationsByCountry(countryName: String): Flow<PagingData<RadioStation>>
    fun getStationByUrlUseCase(url: String): Flow<RadioStation>
    suspend fun setFavouriteUseCase(isFavourite: Boolean, radioStation: RadioStation)
    suspend fun getRadioStations(searchQuery: String): DataResult<List<RadioStationDto>>
}