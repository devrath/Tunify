package com.istudio.tunify.core.model

import kotlinx.serialization.Serializable

@Serializable
data class Language(
    val name: String,
    val stationCount: Int,
)
