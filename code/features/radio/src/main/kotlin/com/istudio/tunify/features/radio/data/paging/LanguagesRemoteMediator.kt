// features/radio/data/paging/LanguagesRemoteMediator.kt
package com.istudio.tunify.features.radio.data.paging

import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingState
import androidx.paging.RemoteMediator
import androidx.room.withTransaction
import com.istudio.tunify.core.common.error.AppErrorException
import com.istudio.tunify.core.common.error.DataResult
import com.istudio.tunify.core.database.RadioDatabase
import com.istudio.tunify.core.database.entities.LanguagesEntity
import com.istudio.tunify.core.logger.Logger
import com.istudio.tunify.core.network.services.RadioService
import com.istudio.tunify.core.preferences.service.UserPreferences
import com.istudio.tunify.features.radio.data.mappers.toEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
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
        logger.d("LanguagesRemoteMediator: LoadType=$loadType | Anchor=${state.anchorPosition}")

        if (loadType != LoadType.REFRESH) {
            return MediatorResult.Success(endOfPaginationReached = true)
        }

        return try {
            val now = System.currentTimeMillis()
            val lastFetchTime = userPreferences.languagesLastFetchTimestamp.first()
            val isStale = now - lastFetchTime >= ONE_WEEK_MILLIS

            if (!isStale) {
                logger.d("LanguagesRemoteMediator: Skipping fetch (cached < 7 days)")
                return MediatorResult.Success(endOfPaginationReached = true)
            }

            fetchFromRemoteAndCache(now)
            MediatorResult.Success(endOfPaginationReached = true)
        } catch (e: AppErrorException) {
            logger.e(e, "LanguagesRemoteMediator: AppError code=${e.appError.code} status=${e.appError.httpStatus}")
            MediatorResult.Error(e)
        } catch (e: Exception) {
            logger.e(e, "LanguagesRemoteMediator: Unexpected error")
            MediatorResult.Error(e)
        }
    }

    private suspend fun fetchFromRemoteAndCache(now: Long) = withContext(Dispatchers.IO) {
        logger.d("LanguagesRemoteMediator: Fetching data from server...")

        val stationLanguages = database.radioStationDao()
            .getAllStationsForSorting()
            .map { it.language }
            .toSet()

        when (val res = radioService.getLanguages()) {
            is DataResult.Success -> {
                val filtered = res.data.filter { it.languageName in stationLanguages }
                val entities = filtered.map { it.toEntity() }
                database.withTransaction {
                    database.languagesDao().clearLanguages()
                    database.languagesDao().insertAll(entities)
                }
                userPreferences.updateLanguagesLastFetchTimestamp(now)
                logger.d("LanguagesRemoteMediator: Fetch + Cache completed")
            }
            is DataResult.Error -> throw AppErrorException(res.error)
        }
    }
}
