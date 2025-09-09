package com.istudio.tunify.features.radio.domain

import androidx.paging.PagingData
import com.istudio.tunify.core.domain.util.DataError
import com.istudio.tunify.core.domain.util.Result
import com.istudio.tunify.core.model.RadioStation
import com.istudio.tunify.core.preferences.service.UserPreferences
import com.istudio.tunify.features.radio.data.repository.RadioRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class FetchAllPagedStationsUseCase @Inject constructor(
    private val repository: RadioRepository,
    private val userPreferences: UserPreferences
) {
    operator fun invoke(searchQuery: String) : Flow<PagingData<RadioStation>> = flow{
        val latitude = userPreferences.latitude.first()
        val longitude = userPreferences.longitude.first()
        emitAll(repository.getPagedRadioStations(searchQuery,latitude,longitude))
    }
}