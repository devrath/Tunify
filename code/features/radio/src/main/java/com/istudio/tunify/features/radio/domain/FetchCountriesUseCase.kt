package com.istudio.tunify.features.radio.domain

import com.istudio.tunify.core.domain.util.DataError
import com.istudio.tunify.core.domain.util.Result
import com.istudio.tunify.core.model.Country
import com.istudio.tunify.features.radio.data.repository.RadioRepository
import javax.inject.Inject

class FetchCountriesUseCase @Inject constructor(
    private val repository: RadioRepository
) {
    suspend operator fun invoke(): Result<List<Country>, DataError> {
        return repository.fetchCountries()
    }
}