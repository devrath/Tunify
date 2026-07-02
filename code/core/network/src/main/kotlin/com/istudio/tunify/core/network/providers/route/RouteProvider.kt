package com.istudio.tunify.core.network.providers.route

interface RouteProvider {
    fun getCountriesRoute(): String
    fun getLanguagesRoute(): String
    fun getStationsRoute(): String
}