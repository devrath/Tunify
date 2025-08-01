package com.istudio.tunify.features.radio.data.paging

import android.util.Log
import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingState
import androidx.paging.RemoteMediator
import coil.network.HttpException
import com.istudio.tunify.core.database.RadioDatabase
import com.istudio.tunify.core.database.RadioStationEntity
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
class RadioRemoteMediator @Inject constructor(
    private val radioService: RadioService,
    private val database: RadioDatabase,
    private val logger: Logger,
    private val userPreferences: UserPreferences
) : RemoteMediator<Int, RadioStationEntity>() {

    companion object {
        private const val ONE_WEEK_MILLIS = 7 * 24 * 60 * 60 * 1000L
    }

    override suspend fun load(
        loadType: LoadType,
        state: PagingState<Int, RadioStationEntity>
    ): MediatorResult {
        logger.d("RadioRemoteMediator: LoadType = $loadType | Anchor = ${state.anchorPosition}")

        if (loadType != LoadType.REFRESH) {
            return MediatorResult.Success(endOfPaginationReached = true)
        }

        return try {
            val now = System.currentTimeMillis()
            val lastFetchTime = userPreferences.lastFetchTimestamp.first()

            val isStale = now - lastFetchTime >= ONE_WEEK_MILLIS

            if (!isStale) {
                logger.d("RadioRemoteMediator: Skipping fetch (cached within last 7 days)")
                return MediatorResult.Success(endOfPaginationReached = true)
            }

            fetchFromRemoteAndCache(now)

            MediatorResult.Success(endOfPaginationReached = true)
        } catch (e: IOException) {
            logger.e(e, "RadioRemoteMediator: IO error")
            MediatorResult.Error(e)
        } catch (e: HttpException) {
            logger.e(e, "RadioRemoteMediator: HTTP error")
            MediatorResult.Error(e)
        } catch (e: Exception) {
            logger.e(e, "RadioRemoteMediator: Unexpected error")
            MediatorResult.Error(e)
        }
    }

    private suspend fun fetchFromRemoteAndCache(now: Long) = withContext(Dispatchers.IO) {
        logger.d("RadioRemoteMediator: Fetching data from server...")

        database.radioStationDao().clearAll()

        val stations = radioService.getAllStations()
        database.radioStationDao().insertAll(stations.map { it.toEntity() })

        userPreferences.updateLastFetchTimestamp(now)

        logger.d("RadioRemoteMediator: Fetch + Cache completed")
    }
}