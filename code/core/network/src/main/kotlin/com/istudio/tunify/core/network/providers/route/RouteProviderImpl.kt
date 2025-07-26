package com.istudio.tunify.core.network.providers.route

import javax.inject.Inject

class RouteProviderImpl @Inject constructor() : RouteProvider {

    override fun getCountriesRoute() = "/countries"
    override fun getFlagRoute(countryCode: String) = "/${countryCode.lowercase()}.png"

}