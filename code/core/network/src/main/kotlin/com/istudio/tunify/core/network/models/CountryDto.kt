package com.istudio.tunify.core.network.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CountryDto(
    @SerialName("name") val countryName: String,
    @SerialName("iso_3166_1") val countryCode: String,
    @SerialName("stationcount") val stationCount: Int
)