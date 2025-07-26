package com.istudio.tunify.core.network.services

import com.istudio.tunify.core.network.models.CountryDto
import com.istudio.tunify.core.network.models.RadioStationDto
import com.istudio.tunify.core.network.providers.route.RouteProvider
import com.istudio.tunify.core.network.providers.url.BaseUrlProvider
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.headers
import io.ktor.http.HttpHeaders
import io.ktor.http.ContentType
import io.ktor.http.append
import javax.inject.Inject

class RadioServiceImpl @Inject constructor(
    private val client: HttpClient,
    private val baseUrlProvider: BaseUrlProvider,
    private val routeProvider: RouteProvider
): RadioService {
    override suspend fun getCountries(): List<CountryDto> {
        // Ex: https://fi1.api.radio-browser.info/json/countries
        val url = baseUrlProvider.getRadioBaseUrl() + routeProvider.getCountriesRoute()
        return client.get(url).body()
    }

    override suspend fun getFlagUrl(countryCode: String): String {
        // Ex: https://flagcdn.com/w320/in.png
        val url = baseUrlProvider.getFlagBaseUrl() + routeProvider.getFlagRoute(countryCode)
        return client.get(url).body()
    }

    override suspend fun getAllStationsByCountryCode(countryCode: String): List<RadioStationDto> {
        // Ex: https://fi1.api.radio-browser.info/json/stations/search?countrycode=IN&hidebroken=true&reverse=true
        val url = baseUrlProvider.getRadioBaseUrl() + routeProvider.getStationsByCountryCodeRoute(countryCode)
        return client.get(url).body()
    }
}