package com.istudio.tunify.core.network.providers.route

import javax.inject.Inject

class RouteProviderImpl @Inject constructor() : RouteProvider {

    override fun getCountriesRoute() = "/countries"
    override fun getLanguagesRoute() = "/languages"
    override fun getFlagRoute(width: String, countryCode: String) = "/$width/${countryCode.lowercase()}.png"
    override fun getStationsRoute() = "/stations/search"
}