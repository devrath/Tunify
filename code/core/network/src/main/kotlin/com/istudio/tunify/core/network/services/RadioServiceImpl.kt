package com.istudio.tunify.core.network.services

import com.istudio.tunify.core.network.models.CountryDto
import com.istudio.tunify.core.network.models.RadioStationDto
import com.istudio.tunify.core.network.providers.route.RouteProvider
import com.istudio.tunify.core.network.providers.url.BaseUrlProvider
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.headers
import io.ktor.client.request.parameter
import io.ktor.client.request.url
import io.ktor.http.HttpHeaders
import io.ktor.http.ContentType
import io.ktor.http.append
import javax.inject.Inject

class RadioServiceImpl @Inject constructor(
    private val client: HttpClient,
    private val baseUrlProvider: BaseUrlProvider,
    private val routeProvider: RouteProvider
): RadioService {

    companion object {
        const val PARAM_COUNTRY_CODE = "countrycode"
        const val PARAM_HIDE_BROKEN = "hidebroken"
        const val PARAM_REVERSE = "reverse"
        const val PARAM_HLS = "hls"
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
        val route = routeProvider.getStationsByCountryCodeRoute(countryCode)

        return client.get {
            url("$baseUrl$route")
            parameter(PARAM_COUNTRY_CODE, countryCode)
            parameter(PARAM_HIDE_BROKEN, true)
            parameter(PARAM_REVERSE, true)
            parameter(PARAM_HLS, 1)
        }.body<List<RadioStationDto>>().filter { it.url.endsWith(".m3u8", ignoreCase = true) }
    }
}