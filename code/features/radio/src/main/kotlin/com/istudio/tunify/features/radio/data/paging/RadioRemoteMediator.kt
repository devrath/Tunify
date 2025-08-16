package com.istudio.tunify.features.radio.data.paging

import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingState
import androidx.paging.RemoteMediator
import coil.network.HttpException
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
import java.io.IOException
import javax.inject.Inject

@OptIn(ExperimentalPagingApi::class)
class RadioRemoteMediator @Inject constructor(
    private val radioService: RadioService,
    private val database: RadioDatabase,
    private val logger: Logger,
    private val userPreferences: UserPreferences,
    private val networkMonitor: NetworkMonitor
) : RemoteMediator<Int, RadioStationEntity>() {

    companion object {
        private const val ONE_WEEK_MILLIS = 7 * 24 * 60 * 60 * 1000L
    }

    override suspend fun initialize(): InitializeAction {
        // Keep default behaviour (initial refresh). We'll skip the network in load() if not needed.
        return InitializeAction.LAUNCH_INITIAL_REFRESH
    }

    override suspend fun load(
        loadType: LoadType,
        state: PagingState<Int, RadioStationEntity>
    ): MediatorResult {
        logger.d("RadioRemoteMediator: LoadType = $loadType | Anchor = ${state.anchorPosition}")

        // We only support a single page (full refresh); no prepend/append
        if (loadType != LoadType.REFRESH) {
            return MediatorResult.Success(endOfPaginationReached = true)
        }

        return try {
            val now = System.currentTimeMillis()
            val lastFetchTime = userPreferences.lastFetchTimestamp.first()
            val isStale = now - lastFetchTime >= ONE_WEEK_MILLIS

            // If not stale, skip hitting network; DB keeps serving cached rows
            if (!isStale) {
                logger.d("RadioRemoteMediator: Skipping fetch (cached within last 7 days)")
                return MediatorResult.Success(endOfPaginationReached = true)
            }

            // Connectivity-aware: if offline, only error when there's no cache
            if (!networkMonitor.isConnected()) {
                val hasLocal = database.radioStationDao().countAll() > 0
                if (hasLocal) {
                    logger.d("RadioRemoteMediator: Offline, but cache exists → show cache")
                    return MediatorResult.Success(endOfPaginationReached = true)
                } else {
                    logger.d("RadioRemoteMediator: Offline and no cache → error to trigger UI")
                    return MediatorResult.Error(IllegalStateException("offline"))
                }
            }

            // Online + stale → fetch and cache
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