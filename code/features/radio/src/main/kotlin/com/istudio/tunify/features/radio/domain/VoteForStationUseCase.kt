package com.istudio.tunify.features.radio.domain

import com.istudio.tunify.core.common.error.DataResult
import com.istudio.tunify.core.model.VoteResult
import com.istudio.tunify.features.radio.data.repository.RadioRepository
import javax.inject.Inject

class VoteForStationUseCase @Inject constructor(
    private val repository: RadioRepository
) {
    suspend operator fun invoke(stationId: String): DataResult<VoteResult> =
        repository.voteForStation(stationId)
}
