package com.istudio.tunify.features.radio.domain

import androidx.room.withTransaction
import com.istudio.tunify.core.common.TunifyConstants.ONE_WEEK_MILLIS
import com.istudio.tunify.core.common.error.DataResult
import com.istudio.tunify.core.database.RadioDatabase
import com.istudio.tunify.core.network.models.RadioStationDto
import com.istudio.tunify.core.preferences.service.UserPreferences
import com.istudio.tunify.features.radio.data.mappers.toEntity
import com.istudio.tunify.features.radio.data.repository.RadioRepository
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class FetchInitialStationsUseCase @Inject constructor(
    private val repository: RadioRepository,
    private val database: RadioDatabase,
    private val userPreferences: UserPreferences
) {
    suspend operator fun invoke(searchQuery: String): DataResult<Boolean> {
        val now = System.currentTimeMillis()
        val lastFetchTime = userPreferences.lastFetchTimestamp.first()
        val isStale = now - lastFetchTime >= ONE_WEEK_MILLIS

        return when {
            !isStale -> DataResult.Success(true)
            else -> {
                when(val stationsApi = repository.getRadioStations(searchQuery)) {
                    is DataResult.Error -> DataResult.Error(stationsApi.error)
                    is DataResult.Success<List<RadioStationDto>> -> {
                        val entities = stationsApi.data.map { it.toEntity() }
                        database.withTransaction {
                            val dao = database.radioStationDao()
                            val favouriteIds = dao.getFavouriteStationIds()
                            dao.clearAll()
                            dao.insertAll(entities)
                            if (favouriteIds.isNotEmpty()) {
                                dao.markFavourites(favouriteIds)
                            }
                        }
                        userPreferences.updateLastFetchTimestamp(now)
                        DataResult.Success(true)
                    }
                }
            }
        }
    }
}