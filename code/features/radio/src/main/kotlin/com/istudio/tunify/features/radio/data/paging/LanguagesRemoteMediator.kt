package com.istudio.tunify.features.radio.data.paging

import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingState
import androidx.paging.RemoteMediator
import coil.network.HttpException
import com.istudio.tunify.core.database.RadioDatabase
import com.istudio.tunify.core.database.entities.LanguagesEntity
import com.istudio.tunify.core.logger.Logger
import com.istudio.tunify.core.network.services.RadioService
import com.istudio.tunify.core.preferences.service.UserPreferences
import com.istudio.tunify.features.radio.data.mappers.toEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.io.IOException
import javax.inject.Inject

@OptIn(ExperimentalPagingApi::class)
class LanguagesRemoteMediator @Inject constructor(
    private val radioService: RadioService,
    private val database: RadioDatabase,
    private val logger: Logger,
    private val userPreferences: UserPreferences
) : RemoteMediator<Int, LanguagesEntity>() {

    companion object {
        private const val ONE_WEEK_MILLIS = 7 * 24 * 60 * 60 * 1000L
    }

    override suspend fun load(
        loadType: LoadType,
        state: PagingState<Int, LanguagesEntity>
    ): MediatorResult {
        logger.d("LanguagesRemoteMediator: LoadType = $loadType | Anchor = ${state.anchorPosition}")

        if (loadType != LoadType.REFRESH) {
            return MediatorResult.Success(endOfPaginationReached = true)
        }

        return try {
            val now = System.currentTimeMillis()
            val lastFetchTime = userPreferences.languagesLastFetchTimestamp.first()

            val isStale = now - lastFetchTime >= ONE_WEEK_MILLIS

            if (!isStale) {
                logger.d("LanguagesRemoteMediator: Skipping fetch (cached within last 7 days)")
                return MediatorResult.Success(endOfPaginationReached = true)
            }

            fetchFromRemoteAndCache(now)

            MediatorResult.Success(endOfPaginationReached = true)
        } catch (e: IOException) {
            logger.e(e, "LanguagesRemoteMediator: IO error")
            return MediatorResult.Error(e)
        } catch (e: HttpException) {
            logger.e(e, "LanguagesRemoteMediator: HTTP error")
            return MediatorResult.Error(e)
        } catch (e: Exception) {
            logger.e(e, "LanguagesRemoteMediator: Unexpected error")
            return MediatorResult.Error(e)
        }
    }

    private suspend fun fetchFromRemoteAndCache(now: Long) = withContext(Dispatchers.IO) {
        logger.d("LanguagesRemoteMediator: Fetching data from server...")

        database.languagesDao().clearLanguages()

        val allStations = database.radioStationDao().getAllStationsForSorting() // All radio stations
        val stationLanguages = allStations.map { it.language }.toSet() // List of languages from available stations

        val languagesFromServer = radioService.getLanguages() // All languages from server

        val filteredLanguages = languagesFromServer.filter { it.languageName in stationLanguages } // Filter languages that are available in the stations

        database.languagesDao().insertAll(filteredLanguages.map { it.toEntity() })

        userPreferences.updateLanguagesLastFetchTimestamp(now)

        logger.d("LanguagesRemoteMediator: Fetch + Cache completed")
    }
}
