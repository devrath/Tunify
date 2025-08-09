package com.istudio.tunify.features.radio.domain

import androidx.paging.PagingData
import com.istudio.tunify.core.model.Country
import com.istudio.tunify.core.model.RadioStation
import com.istudio.tunify.features.radio.data.repository.RadioRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class FetchAllPagedCountriesUseCase @Inject constructor(
    private val repository: RadioRepository
) {
    operator fun invoke(searchQuery: String): Flow<PagingData<Country>> {
        return repository.getPagedCountries(searchQuery)
    }
}