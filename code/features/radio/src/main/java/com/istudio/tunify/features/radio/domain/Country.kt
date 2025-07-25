package com.istudio.tunify.features.radio.domain

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Country(
    val countryName: String,
    @SerialName("iso_3166_1") val isoAlpha2Code: String,
    @SerialName("station_count") val totalStations: Int
)
