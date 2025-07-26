package com.istudio.tunify.core.network.providers.route

interface RouteProvider {
    fun getCountriesRoute(): String
    fun getFlagRoute(countryCode: String): String
    fun getStationsByCountryCodeRoute(countryCode: String): String
}