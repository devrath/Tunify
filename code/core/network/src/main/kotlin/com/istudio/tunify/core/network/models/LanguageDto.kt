package com.istudio.tunify.core.network.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LanguageDto(
    @SerialName("name") val languageName: String,
    @SerialName("stationcount") val stationCount: Int
)