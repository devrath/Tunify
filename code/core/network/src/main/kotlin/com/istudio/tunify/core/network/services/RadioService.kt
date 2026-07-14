package com.istudio.tunify.core.network.services

import com.istudio.tunify.core.common.error.DataResult
import com.istudio.tunify.core.network.models.CountryDto
import com.istudio.tunify.core.network.models.LanguageDto
import com.istudio.tunify.core.network.models.RadioStationDto
import com.istudio.tunify.core.network.models.StationActionResponseDto
import com.istudio.tunify.core.network.models.TagDto

interface RadioService {
    suspend fun getCountries(): DataResult<List<CountryDto>>
    suspend fun getLanguages(): DataResult<List<LanguageDto>>
    suspend fun getAllStations(): DataResult<List<RadioStationDto>>
    suspend fun getTopClickedStations(limit: Int): DataResult<List<RadioStationDto>>
    suspend fun getTopVotedStations(limit: Int): DataResult<List<RadioStationDto>>
    suspend fun getTags(limit: Int): DataResult<List<TagDto>>
    suspend fun getStationsByTag(
        tag: String,
        limit: Int,
        orderByVotes: Boolean
    ): DataResult<List<RadioStationDto>>
    suspend fun voteForStation(stationUuid: String): DataResult<StationActionResponseDto>
    suspend fun registerStationClick(stationUuid: String): DataResult<StationActionResponseDto>
}
