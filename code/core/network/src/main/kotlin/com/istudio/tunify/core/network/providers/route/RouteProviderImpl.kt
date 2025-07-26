package com.istudio.tunify.core.network.providers.route

import javax.inject.Inject

class RouteProviderImpl @Inject constructor() : RouteProvider {

    override fun getCountriesRoute() = "/countries"
    override fun getFlagRoute(countryCode: String) = "/${countryCode.lowercase()}.png"
    override fun getStationsByCountryCodeRoute(countryCode: String): String {
        return "/stations/search?countrycode=$countryCode&hidebroken=true&reverse=true"
    }


}