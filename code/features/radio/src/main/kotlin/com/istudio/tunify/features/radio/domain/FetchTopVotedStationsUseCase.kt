package com.istudio.tunify.features.radio.domain

import com.istudio.tunify.core.common.error.DataResult
import com.istudio.tunify.core.model.RadioStation
import com.istudio.tunify.features.radio.data.repository.RadioRepository
import javax.inject.Inject

class FetchTopVotedStationsUseCase @Inject constructor(
    private val repository: RadioRepository
) {
    suspend operator fun invoke(limit: Int = DEFAULT_LIMIT): DataResult<List<RadioStation>> =
        repository.getTopVotedStations(limit)

    companion object {
        const val DEFAULT_LIMIT = 50
    }
}
