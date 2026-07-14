package com.istudio.tunify.core.network.providers.route

interface RouteProvider {
    fun getCountriesRoute(): String
    fun getLanguagesRoute(): String
    fun getStationsRoute(): String
    fun getTopClickedStationsRoute(limit: Int): String
    fun getTopVotedStationsRoute(limit: Int): String
    fun getTagsRoute(): String
    fun getVoteRoute(stationUuid: String): String
    fun getClickRoute(stationUuid: String): String
}
