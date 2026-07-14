package com.istudio.tunify.features.radio.domain

import com.istudio.tunify.features.radio.data.repository.RadioRepository
import javax.inject.Inject

class RegisterStationClickUseCase @Inject constructor(
    private val repository: RadioRepository
) {
    suspend operator fun invoke(stationId: String) = repository.registerStationClick(stationId)
}
