package com.istudio.tunify.core.network.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

@Serializable
data class RadioStationDto(
    @SerialName("changeuuid") val changeUuid: String,
    @SerialName("stationuuid") val stationUuid: String,
    @SerialName("serveruuid") val serverUuid: String?,
    val name: String,
    val url: String,
    @SerialName("url_resolved") val resolvedUrl: String,
    val homepage: String,
    val favicon: String,
    val tags: String,
    val country: String,
    @SerialName("countrycode") val countryCode: String,
    @SerialName("iso_3166_2") val isoRegionCode: String?,
    val state: String,
    val language: String,
    @SerialName("languagecodes") val languageCodes: String,
    val votes: Int,
    @SerialName("lastchangetime") val lastChangeTime: String,
    @SerialName("lastchangetime_iso8601") val lastChangeTimeIso8601: String,
    val codec: String,
    val bitrate: Int,
    val hls: Int,
    @SerialName("lastcheckok") val lastCheckOk: Int,
    @SerialName("lastchecktime") val lastCheckTime: String?,
    @SerialName("lastchecktime_iso8601") val lastCheckTimeIso8601: String?,
    @SerialName("lastcheckoktime") val lastCheckOkTime: String?,
    @SerialName("lastcheckoktime_iso8601") val lastCheckOkTimeIso8601: String?,
    @SerialName("lastlocalchecktime") val lastLocalCheckTime: String?,
    @SerialName("lastlocalchecktime_iso8601") val lastLocalCheckTimeIso8601: String?,
    @SerialName("clicktimestamp") val clickTimestamp: String?,
    @SerialName("clicktimestamp_iso8601") val clickTimestampIso8601: String?,
    @SerialName("clickcount") val clickCount: Int,
    @SerialName("clicktrend") val clickTrend: Int,
    @SerialName("ssl_error") val sslError: Int,
    @SerialName("geo_lat") val latitude: Double? = null,
    @SerialName("geo_long") val longitude: Double? = null,
    @SerialName("geo_distance") val geoDistance: Double? = null,
    @SerialName("has_extended_info") val hasExtendedInfo: Boolean,
    @Transient val isFavourite: Boolean = false
)
