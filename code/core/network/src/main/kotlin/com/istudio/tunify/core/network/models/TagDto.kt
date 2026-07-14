package com.istudio.tunify.core.network.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TagDto(
    val name: String,
    @SerialName("stationcount") val stationCount: Int = 0
)
