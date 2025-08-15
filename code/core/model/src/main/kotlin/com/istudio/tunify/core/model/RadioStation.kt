package com.istudio.tunify.core.model

import kotlinx.serialization.Serializable

@Serializable
data class RadioStation(
    val id: String,
    val name: String,
    val streamUrl: String,
    val homepage: String,
    val favicon: String,
    val country: String,
    val countryCode: String,
    val countryFlag: String,
    val state: String,
    val language: String,
    val tags: String,
    val codec: String,
    val bitrate: Int,
    val votes: Int,
    val latitude: Double?,
    val longitude: Double?,
    val isFavourite: Boolean
)

