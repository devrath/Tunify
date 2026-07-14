package com.istudio.tunify.features.radio.data.repository

import androidx.paging.ExperimentalPagingApi
import androidx.paging.PagingData
import androidx.room.withTransaction
import com.istudio.tunify.features.radio.data.mappers.toDomain
import com.istudio.tunify.core.model.Country
import com.istudio.tunify.core.network.services.RadioService
import com.istudio.tunify.core.model.RadioStation
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.map
import com.istudio.tunify.core.common.error.DataResult
import com.istudio.tunify.core.common.error.onError
import com.istudio.tunify.core.common.error.onSuccess
import com.istudio.tunify.core.database.RadioDatabase
import com.istudio.tunify.core.logger.Logger
import com.istudio.tunify.core.model.Language
import com.istudio.tunify.core.model.Tag
import com.istudio.tunify.core.model.VoteResult
import com.istudio.tunify.core.network.models.RadioStationDto
import com.istudio.tunify.core.player.playerblocks.network.NetworkMonitor
import com.istudio.tunify.core.preferences.service.UserPreferences
import com.istudio.tunify.features.radio.data.mappers.toEntity
import com.istudio.tunify.features.radio.data.paging.LanguagesRemoteMediator
import com.istudio.tunify.features.radio.data.paging.RadioByCountryRemoteMediator
import com.istudio.tunify.features.radio.data.paging.RadioByLanguageRemoteMediator
import com.istudio.tunify.features.radio.data.paging.RadioCountiesRemoteMediator
import com.istudio.tunify.features.radio.data.paging.RadioRemoteMediator
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

@OptIn(ExperimentalPagingApi::class)
class RadioRepositoryImpl @Inject constructor(
    private val radioService: RadioService,
    private val database: RadioDatabase,
    private val logger: Logger,
    private val userPreferences: UserPreferences,
    private val networkMonitor: NetworkMonitor
): RadioRepository {

    override fun getPagedCountries(searchQuery: String):Flow<PagingData<Country>> {

        val pagingSourceFactory = { database.countriesDao().getAllCountries(searchQuery) }
        return  Pager(
            config = PagingConfig(pageSize = 10),
            remoteMediator = RadioCountiesRemoteMediator(
                radioService = radioService,
                database = database,
                logger = logger,
                userPreferences = userPreferences
            ),
            pagingSourceFactory = pagingSourceFactory
        ).flow.map { pagingData ->
            pagingData.map { it.toDomain() }
        }
    }

    override fun getPagedLanguages(searchQuery: String): Flow<PagingData<Language>> {
        val pagingSourceFactory = { database.languagesDao().getAllLanguages(searchQuery) }
        return  Pager(
            config = PagingConfig(pageSize = 10),
            remoteMediator = LanguagesRemoteMediator(
                radioService = radioService,
                database = database,
                logger = logger,
                userPreferences = userPreferences
            ),
            pagingSourceFactory = pagingSourceFactory
        ).flow.map { pagingData ->
            pagingData.map { it.toDomain() }
        }
    }

    @OptIn(ExperimentalPagingApi::class)
    override fun getPagedRadioStations(
        searchQuery: String,
        latitude: Double,
        longitude: Double
    ): Flow<PagingData<RadioStation>> {
        val pagingSourceFactory = {
            database.radioStationDao().getAllStationsByDistance(
                searchQuery = searchQuery, lat = latitude, lng =longitude
            )
        }
        return Pager(
            config = PagingConfig(pageSize = 10),
            remoteMediator = RadioRemoteMediator(radioService, database, logger, userPreferences, networkMonitor),
            pagingSourceFactory = pagingSourceFactory
        ).flow.map { pagingData ->
            pagingData.map {
                it.toDomain()
            }
        }
    }

    override suspend fun getRadioStations(searchQuery: String) = radioService.getAllStations()

    override fun getPagedRadioStationsByLanguage(languageName: String): Flow<PagingData<RadioStation>> {
        val pagingSourceFactory = { database.radioStationDao().getStationsByLanguage(languageName) }
        return Pager(
            config = PagingConfig(pageSize = 10),
            remoteMediator = RadioByLanguageRemoteMediator(logger),
            pagingSourceFactory = pagingSourceFactory
        ).flow.map { pagingData ->
            pagingData.map {
                it.toDomain()
            }
        }
    }

    override fun getPagedRadioStationsByCountry(countryName: String): Flow<PagingData<RadioStation>> {
        val pagingSourceFactory = { database.radioStationDao().getStationsByCountry(countryName) }
        return Pager(
            config = PagingConfig(pageSize = 10),
            remoteMediator = RadioByCountryRemoteMediator(logger),
            pagingSourceFactory = pagingSourceFactory
        ).flow.map { pagingData ->
            pagingData.map {
                it.toDomain()
            }
        }
    }

    @OptIn(ExperimentalPagingApi::class)
    override fun getPagedFavouriteRadioStations(searchQuery: String): Flow<PagingData<RadioStation>> {
        val pagingSourceFactory = { database.radioStationDao().getAllFavouriteStations(searchQuery) }
        return Pager(
            config = PagingConfig(pageSize = 10),
            remoteMediator = RadioRemoteMediator(radioService, database, logger, userPreferences, networkMonitor),
            pagingSourceFactory = pagingSourceFactory
        ).flow.map { pagingData ->
            pagingData.map {
                it.toDomain()
            }
        }
    }

    override fun getStationByUrlUseCase(url: String): Flow<RadioStation> {
        return database.radioStationDao().getStationByUrl(url).map { it?.toDomain() ?: throw Exception("Station not found") }
    }

    override suspend fun setFavouriteUseCase(isFavourite: Boolean, radioStation: RadioStation) {
        database.radioStationDao().setFavourite(radioStation.id, isFavourite)
    }

    override suspend fun getTrendingStations(limit: Int): DataResult<List<RadioStation>> =
        cacheAndMapStations(radioService.getTopClickedStations(limit))

    override suspend fun getTopVotedStations(limit: Int): DataResult<List<RadioStation>> =
        cacheAndMapStations(radioService.getTopVotedStations(limit))

    override suspend fun getStationsByTag(
        tag: String, limit: Int, orderByVotes: Boolean
    ): DataResult<List<RadioStation>> =
        cacheAndMapStations(radioService.getStationsByTag(tag, limit, orderByVotes))

    override suspend fun getTags(limit: Int): DataResult<List<Tag>> =
        when (val res = radioService.getTags(limit)) {
            is DataResult.Success -> DataResult.Success(
                res.data.filter { it.name.isNotBlank() }.map { it.toDomain() }
            )
            is DataResult.Error -> res
        }

    override suspend fun voteForStation(stationId: String): DataResult<VoteResult> =
        when (val res = radioService.voteForStation(stationId)) {
            is DataResult.Success -> DataResult.Success(
                VoteResult(accepted = res.data.ok, message = res.data.message)
            )
            is DataResult.Error -> res
        }

    override suspend fun registerStationClick(stationId: String) {
        // Radio Browser asks clients to register a click whenever a listener
        // starts a stream; this keeps the community click statistics honest.
        radioService.registerStationClick(stationId)
            .onSuccess { logger.d("Station click registered: ${it.message}") }
            .onError { logger.d("Station click failed: ${it.userMessage}") }
    }

    /**
     * Persists API-fetched stations into the Room cache (so playback resolution
     * and favourite toggling keep working) while returning them in the exact
     * order the API ranked them, with the local favourite state overlaid.
     */
    private suspend fun cacheAndMapStations(
        result: DataResult<List<RadioStationDto>>
    ): DataResult<List<RadioStation>> = when (result) {
        is DataResult.Success -> {
            val favouriteIds = database.withTransaction {
                val dao = database.radioStationDao()
                val favIds = dao.getFavouriteStationIds()
                dao.insertAll(result.data.map { it.toEntity() })
                if (favIds.isNotEmpty()) dao.markFavourites(favIds)
                favIds
            }.toHashSet()

            DataResult.Success(
                result.data.map { dto ->
                    dto.toDomain(isFavourite = dto.stationUuid in favouriteIds)
                }
            )
        }
        is DataResult.Error -> result
    }
}