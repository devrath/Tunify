package com.istudio.tunify.features.radio.data.paging

import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingState
import androidx.paging.RemoteMediator
import androidx.room.withTransaction
import com.istudio.tunify.core.common.TunifyConstants.ONE_WEEK_MILLIS
import com.istudio.tunify.core.common.error.AppError
import com.istudio.tunify.core.common.error.AppErrorException
import com.istudio.tunify.core.common.error.DataResult
import com.istudio.tunify.core.common.error.ErrorCodes
import com.istudio.tunify.core.database.RadioDatabase
import com.istudio.tunify.core.database.entities.RadioStationEntity
import com.istudio.tunify.core.logger.Logger
import com.istudio.tunify.core.network.services.RadioService
import com.istudio.tunify.core.player.playerblocks.network.NetworkMonitor
import com.istudio.tunify.core.preferences.service.UserPreferences
import com.istudio.tunify.features.radio.data.mappers.toEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import javax.inject.Inject

@OptIn(ExperimentalPagingApi::class)
class RadioRemoteMediator @Inject constructor(
    private val radioService: RadioService,
    private val database: RadioDatabase,
    private val logger: Logger,
    private val userPreferences: UserPreferences,
    private val networkMonitor: NetworkMonitor
) : RemoteMediator<Int, RadioStationEntity>() {

    override suspend fun initialize(): InitializeAction = InitializeAction.LAUNCH_INITIAL_REFRESH

    override suspend fun load(
        loadType: LoadType,
        state: PagingState<Int, RadioStationEntity>
    ): MediatorResult {
        logger.d("RadioRemoteMediator: LoadType=$loadType | Anchor=${state.anchorPosition}")

        if (loadType != LoadType.REFRESH) {
            return MediatorResult.Success(endOfPaginationReached = true)
        }

        return try {
            val now = System.currentTimeMillis()
            val lastFetchTime = userPreferences.lastFetchTimestamp.first()
            val isStale = now - lastFetchTime >= ONE_WEEK_MILLIS

            if (!isStale) {
                logger.d("RadioRemoteMediator: Skipping fetch (cached < 7 days)")
                return MediatorResult.Success(endOfPaginationReached = true)
            }

            // If offline, only error if there is no cache to show
            if (!networkMonitor.isConnected()) {
                val hasLocal = database.radioStationDao().countAll() > 0
                if (hasLocal) {
                    logger.d("RadioRemoteMediator: Offline but cache exists → serve cache")
                    return MediatorResult.Success(endOfPaginationReached = true)
                }
                // Surface a typed error for UI
                return MediatorResult.Error(
                    AppErrorException(
                        AppError.Network(
                            code = ErrorCodes.NO_INTERNET,
                            userMessage = "You’re offline. Please check your connection."
                        )
                    )
                )
            }

            fetchFromRemoteAndCache(now)
            MediatorResult.Success(endOfPaginationReached = true)
        } catch (e: AppErrorException) {
            logger.e(e, "RadioRemoteMediator: AppError code=${e.appError.code} status=${e.appError.httpStatus}")
            MediatorResult.Error(e)
        } catch (e: Exception) {
            logger.e(e, "RadioRemoteMediator: Unexpected error")
            MediatorResult.Error(e)
        }
    }

    private suspend fun fetchFromRemoteAndCache(now: Long) = withContext(Dispatchers.IO) {
        logger.d("RadioRemoteMediator: Fetching data from server...")

        when (val res = radioService.getAllStations()) {
            is DataResult.Success -> {
                val entities = res.data.map { it.toEntity() }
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
                logger.d("RadioRemoteMediator: Fetch + Cache completed")
            }
            is DataResult.Error -> {
                throw AppErrorException(res.error)
            }
        }
    }
}
