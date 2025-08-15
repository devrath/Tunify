package com.istudio.tunify.features.radio.domain

import com.istudio.tunify.core.model.RadioStation
import com.istudio.tunify.features.radio.data.repository.RadioRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class FetchStationByUrlUseCase @Inject constructor(
    private val repository: RadioRepository
) {
    operator fun invoke(url: String): Flow<RadioStation> {
        return repository.getStationByUrlUseCase(url)
    }
}