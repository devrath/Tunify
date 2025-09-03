package com.istudio.tunify.features.radio.domain

import com.istudio.tunify.core.common.TunifyConstants.ONE_WEEK_MILLIS
import com.istudio.tunify.core.common.error.DataResult
import com.istudio.tunify.core.network.models.RadioStationDto
import com.istudio.tunify.core.preferences.service.UserPreferences
import com.istudio.tunify.features.radio.data.repository.RadioRepository
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class FetchInitialStationsUseCase @Inject constructor(
    private val repository: RadioRepository,
    private val userPreferences: UserPreferences
) {
    suspend operator fun invoke(searchQuery: String): DataResult<List<RadioStationDto>> {
        val now = System.currentTimeMillis()
        val lastFetchTime = userPreferences.lastFetchTimestamp.first()
        val isStale = now - lastFetchTime >= ONE_WEEK_MILLIS

        return when {
            !isStale -> DataResult.Success(emptyList())
            else -> repository.getRadioStations(searchQuery)
        }
    }
}