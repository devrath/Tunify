package com.istudio.tunify.core.network.services

import com.istudio.tunify.core.common.MimeTypeUtils
import com.istudio.tunify.core.network.models.CountryDto
import com.istudio.tunify.core.network.models.RadioStationDto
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
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

class RadioServiceImpl @Inject constructor(
    private val client: HttpClient,
    private val baseUrlProvider: BaseUrlProvider,
    private val routeProvider: RouteProvider,
    private val userPreferences: UserPreferences
): RadioService {

    companion object {
        const val PARAM_COUNTRY_CODE = "countrycode"
        const val PARAM_HIDE_BROKEN = "hidebroken"
        const val PARAM_REVERSE = "reverse"
        const val PARAM_HAS_GEO_INFO = "has_geo_info"
        const val PARAM_HLS = "hls"
        val SUPPORTED_FORMATS = MimeTypeUtils.SUPPORTED_FORMATS
    }

    override suspend fun getCountries(): List<CountryDto> {
        // Ex: https://fi1.api.radio-browser.info/json/countries
        val url = baseUrlProvider.getRadioBaseUrl() + routeProvider.getCountriesRoute()
        return client.get(url).body()
    }

    override suspend fun getFlagUrl(
        width: String,
        countryCode: String
    ): String {
        // Ex: https://flagcdn.com/w320/in.png
        val url = baseUrlProvider.getFlagBaseUrl() + routeProvider.getFlagRoute(width, countryCode)
        return client.get(url).body()
    }

    override suspend fun getAllStationsByYourCountry(countryCode: String): List<RadioStationDto> {
        // Ex: https://fi1.api.radio-browser.info/json/stations/search?countrycode=IN&hidebroken=true&reverse=true
        val baseUrl = baseUrlProvider.getRadioBaseUrl()
        val route = routeProvider.getStationsRoute()

        val stations = client.get {
            url("$baseUrl$route")
            parameter(PARAM_COUNTRY_CODE, countryCode)
            parameter(PARAM_HIDE_BROKEN, true)
            parameter(PARAM_REVERSE, true)
            parameter(PARAM_HAS_GEO_INFO, true)
            parameter(PARAM_HLS, 1)
        }.body<List<RadioStationDto>>()
            .filter { radioStation ->
                val hasSupportedFormat = SUPPORTED_FORMATS.any { format ->
                    radioStation.url.endsWith(format, ignoreCase = true)
                }
                // Return true if the format is supported AND geo info is present
                hasSupportedFormat && radioStation.latitude != null && radioStation.longitude != null
            }

        // Assuming you already have user's current location:
        val currentLat = userPreferences.latitude.first()
        val currentLng = userPreferences.longitude.first()

        return stations.sortedWith(compareBy(nullsLast()) { station ->
            station.latitude?.let { lat ->
                station.longitude?.let { lon ->
                    haversineDistance(currentLat, currentLng, lat, lon)
                }
            }
        })
    }

    override suspend fun getAllStations(): List<RadioStationDto> {
        // Ex: https://fi1.api.radio-browser.info/json/stations/search?hidebroken=true&reverse=true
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
                // Return true if the format is supported AND geo info is present
                hasSupportedFormat && radioStation.latitude != null && radioStation.longitude != null
            }

        // Assuming you already have user's current location:
        val currentLat = userPreferences.latitude.first()
        val currentLng = userPreferences.longitude.first()

        return stations.sortedWith(compareBy(nullsLast()) { station ->
            station.latitude?.let { lat ->
                station.longitude?.let { lon ->
                    haversineDistance(currentLat, currentLng, lat, lon)
                }
            }
        })
    }


    private fun haversineDistance(
        lat1: Double, lon1: Double,
        lat2: Double, lon2: Double
    ): Double {
        val R = 6371.0 // Earth radius in kilometers
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2.0) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLon / 2).pow(2.0)

        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return R * c // distance in km
    }
}