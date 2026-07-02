package com.istudio.tunify.features.radio.data.paging

import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingState
import androidx.paging.RemoteMediator
import com.istudio.tunify.core.database.entities.RadioStationEntity
import com.istudio.tunify.core.logger.Logger
import javax.inject.Inject

@OptIn(ExperimentalPagingApi::class)
class RadioByLanguageRemoteMediator @Inject constructor(
    private val logger: Logger
) : RemoteMediator<Int, RadioStationEntity>() {

    override suspend fun load(
        loadType: LoadType,
        state: PagingState<Int, RadioStationEntity>
    ): MediatorResult {
        logger.d("RadioRemoteMediator: Skipping network. Using only local database.")
        return MediatorResult.Success(endOfPaginationReached = true)
    }
}