package com.istudio.tunify.features.radio.data.repository

import androidx.paging.ExperimentalPagingApi
import androidx.paging.PagingData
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
import com.istudio.tunify.core.database.RadioDatabase
import com.istudio.tunify.core.logger.Logger
import com.istudio.tunify.core.model.Language
import com.istudio.tunify.core.network.models.RadioStationDto
import com.istudio.tunify.core.player.playerblocks.network.NetworkMonitor
import com.istudio.tunify.core.preferences.service.UserPreferences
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
}