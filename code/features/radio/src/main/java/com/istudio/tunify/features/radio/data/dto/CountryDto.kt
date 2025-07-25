package com.istudio.tunify.features.radio.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CountryDto(
    @SerialName("name") val name: String,
    @SerialName("iso_3166_1") val isoAlpha2Code: String,
    @SerialName("stationcount") val stationCount: Int
)