package com.istudio.tunify.core.model

import kotlinx.serialization.Serializable

@Serializable
data class Country(
    val countryName: String,
    val countryCode: String,
    val countryFlag: String,
    val stationCount: Int
)
