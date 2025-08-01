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
import com.istudio.tunify.features.radio.data.mappers.toEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import javax.inject.Inject

@OptIn(ExperimentalPagingApi::class)
class RadioRemoteMediator @Inject constructor(
    private val radioService: RadioService,
    private val database: RadioDatabase,
    private val logger: Logger
) : RemoteMediator<Int, RadioStationEntity>() {

    override suspend fun load(
        loadType: LoadType,
        state: PagingState<Int, RadioStationEntity>
    ): MediatorResult {
        logger.d("RadioRemoteMediator:-> LoadType: $loadType | AnchorPos: ${state.anchorPosition}")

        return try {
            withContext(Dispatchers.IO) {
                if (loadType == LoadType.REFRESH) {
                    database.radioStationDao().clearAll()
                }

                val remoteStations = radioService.getAllStations()
                val entities = remoteStations.map { it.toEntity() }
                database.radioStationDao().insertAll(entities)
            }

            MediatorResult.Success(endOfPaginationReached = true) // not paginated
        } catch (e: IOException) {
            logger.e(e, "RadioRemoteMediator:-> IO error")
            MediatorResult.Error(e)
        } catch (e: HttpException) {
            logger.e(e, "RadioRemoteMediator:-> HTTP error")
            MediatorResult.Error(e)
        } catch (e: Exception) {
            logger.e(e, "Unexpected error:-> HTTP error")
            MediatorResult.Error(e)
        }
    }
}