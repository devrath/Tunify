package com.istudio.tunify.features.radio.domain

import com.istudio.tunify.core.common.error.DataResult
import com.istudio.tunify.core.model.RadioStation
import com.istudio.tunify.features.radio.data.repository.RadioRepository
import javax.inject.Inject

class FetchStationsByTagUseCase @Inject constructor(
    private val repository: RadioRepository
) {
    suspend operator fun invoke(
        tag: String,
        limit: Int = DEFAULT_LIMIT,
        orderByVotes: Boolean = false
    ): DataResult<List<RadioStation>> = repository.getStationsByTag(tag, limit, orderByVotes)

    companion object {
        const val DEFAULT_LIMIT = 50
    }
}
