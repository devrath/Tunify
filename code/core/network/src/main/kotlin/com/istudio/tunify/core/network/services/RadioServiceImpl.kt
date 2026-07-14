package com.istudio.tunify.core.network.services

import com.istudio.tunify.core.common.DistanceCalculation
import com.istudio.tunify.core.common.MimeTypeUtils
import com.istudio.tunify.core.common.error.DataResult
import com.istudio.tunify.core.network.error.safeNetworkCall
import com.istudio.tunify.core.network.models.CountryDto
import com.istudio.tunify.core.network.models.LanguageDto
import com.istudio.tunify.core.network.models.RadioStationDto
import com.istudio.tunify.core.network.models.StationActionResponseDto
import com.istudio.tunify.core.network.models.TagDto
import com.istudio.tunify.core.network.providers.route.RouteProvider
import com.istudio.tunify.core.network.providers.url.BaseUrlProvider
import com.istudio.tunify.core.preferences.service.UserPreferences
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.url
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class RadioServiceImpl @Inject constructor(
    private val client: HttpClient,
    private val baseUrlProvider: BaseUrlProvider,
    private val routeProvider: RouteProvider,
    private val userPreferences: UserPreferences
) : RadioService {

    companion object {
        const val PARAM_COUNTRY_CODE = "countrycode"
        const val PARAM_HIDE_BROKEN = "hidebroken"
        const val PARAM_REVERSE = "reverse"
        const val PARAM_HAS_GEO_INFO = "has_geo_info"
        const val PARAM_HLS = "hls"
        const val PARAM_ORDER = "order"
        const val PARAM_LIMIT = "limit"
        const val PARAM_TAG = "tag"
        const val ORDER_CLICK_COUNT = "clickcount"
        const val ORDER_VOTES = "votes"
        const val ORDER_STATION_COUNT = "stationcount"
        val SUPPORTED_FORMATS = MimeTypeUtils.SUPPORTED_FORMATS
    }

    override suspend fun getCountries(): DataResult<List<CountryDto>> = safeNetworkCall {
        val url = baseUrlProvider.getRadioBaseUrl() + routeProvider.getCountriesRoute()
        client.get(url).body()
    }

    override suspend fun getLanguages(): DataResult<List<LanguageDto>> = safeNetworkCall {
        val url = baseUrlProvider.getRadioBaseUrl() + routeProvider.getLanguagesRoute()
        client.get(url).body()
    }

    override suspend fun getAllStations(): DataResult<List<RadioStationDto>> = safeNetworkCall {
        val baseUrl = baseUrlProvider.getRadioBaseUrl()
        val route = routeProvider.getStationsRoute()

        val stations = client.get {
            url("$baseUrl$route")
            parameter(PARAM_HIDE_BROKEN, true)
            parameter(PARAM_REVERSE, true)
            parameter(PARAM_HAS_GEO_INFO, true)
            parameter(PARAM_HLS, 1)
        }.body<List<RadioStationDto>>()
            .filter { radioStation ->
                val hasSupportedFormat = SUPPORTED_FORMATS.any { format ->
                    radioStation.url.endsWith(format, ignoreCase = true)
                }
                hasSupportedFormat && radioStation.latitude != null && radioStation.longitude != null
            }

        val currentLat = userPreferences.latitude.first()
        val currentLng = userPreferences.longitude.first()

        stations.sortedWith(compareBy(nullsLast()) { station ->
            station.latitude?.let { lat ->
                station.longitude?.let { lon ->
                    DistanceCalculation.haversineDistance(currentLat, currentLng, lat, lon)
                }
            }
        })
    }

    override suspend fun getTopClickedStations(limit: Int): DataResult<List<RadioStationDto>> =
        safeNetworkCall {
            val url = baseUrlProvider.getRadioBaseUrl() +
                routeProvider.getTopClickedStationsRoute(limit)
            client.get {
                url(url)
                parameter(PARAM_HIDE_BROKEN, true)
            }.body()
        }

    override suspend fun getTopVotedStations(limit: Int): DataResult<List<RadioStationDto>> =
        safeNetworkCall {
            val url = baseUrlProvider.getRadioBaseUrl() +
                routeProvider.getTopVotedStationsRoute(limit)
            client.get {
                url(url)
                parameter(PARAM_HIDE_BROKEN, true)
            }.body()
        }

    override suspend fun getTags(limit: Int): DataResult<List<TagDto>> = safeNetworkCall {
        val url = baseUrlProvider.getRadioBaseUrl() + routeProvider.getTagsRoute()
        client.get {
            url(url)
            parameter(PARAM_ORDER, ORDER_STATION_COUNT)
            parameter(PARAM_REVERSE, true)
            parameter(PARAM_LIMIT, limit)
            parameter(PARAM_HIDE_BROKEN, true)
        }.body()
    }

    override suspend fun getStationsByTag(
        tag: String,
        limit: Int,
        orderByVotes: Boolean
    ): DataResult<List<RadioStationDto>> = safeNetworkCall {
        val url = baseUrlProvider.getRadioBaseUrl() + routeProvider.getStationsRoute()
        client.get {
            url(url)
            parameter(PARAM_TAG, tag)
            parameter(PARAM_ORDER, if (orderByVotes) ORDER_VOTES else ORDER_CLICK_COUNT)
            parameter(PARAM_REVERSE, true)
            parameter(PARAM_LIMIT, limit)
            parameter(PARAM_HIDE_BROKEN, true)
        }.body()
    }

    override suspend fun voteForStation(stationUuid: String): DataResult<StationActionResponseDto> =
        safeNetworkCall {
            val url = baseUrlProvider.getRadioBaseUrl() + routeProvider.getVoteRoute(stationUuid)
            client.get(url).body()
        }

    override suspend fun registerStationClick(stationUuid: String): DataResult<StationActionResponseDto> =
        safeNetworkCall {
            val url = baseUrlProvider.getRadioBaseUrl() + routeProvider.getClickRoute(stationUuid)
            client.get(url).body()
        }
}
