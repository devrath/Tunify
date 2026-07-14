package com.istudio.tunify.core.network.providers.route

import javax.inject.Inject

class RouteProviderImpl @Inject constructor() : RouteProvider {

    override fun getCountriesRoute() = "/countries"
    override fun getLanguagesRoute() = "/languages"
    override fun getStationsRoute() = "/stations/search"
    override fun getTopClickedStationsRoute(limit: Int) = "/stations/topclick/$limit"
    override fun getTopVotedStationsRoute(limit: Int) = "/stations/topvote/$limit"
    override fun getTagsRoute() = "/tags"
    override fun getVoteRoute(stationUuid: String) = "/vote/$stationUuid"
    override fun getClickRoute(stationUuid: String) = "/url/$stationUuid"
}
