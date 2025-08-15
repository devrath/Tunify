package com.istudio.tunify.features.radio.data.mappers

import com.istudio.tunify.core.database.entities.RadioStationEntity
import com.istudio.tunify.core.model.RadioStation
import com.istudio.tunify.core.network.NetworkConstants.FLAG_BASE_URL
import com.istudio.tunify.core.network.NetworkConstants.FLAG_SIZE_PATH
import com.istudio.tunify.core.network.models.RadioStationDto

/**
 * Mapping the network object to the local object for displaying in the UI
 */
fun RadioStationDto.toDomain(): RadioStation {
    val countryFlag = "$FLAG_BASE_URL/$FLAG_SIZE_PATH/${countryCode.lowercase()}.png"
    val secureStreamUrl = resolvedUrl
        .trim()
        .replaceFirst(Regex("^http://", RegexOption.IGNORE_CASE), "https://")
    return RadioStation(
        id = stationUuid,
        name = name,
        streamUrl = secureStreamUrl,
        homepage = homepage,
        favicon = favicon,
        country = country,
        countryCode = countryCode,
        countryFlag = countryFlag,
        state = state,
        language = language,
        tags = tags,
        codec = codec,
        bitrate = bitrate,
        votes = votes,
        latitude = latitude,
        longitude = longitude,
        isFavourite = isFavourite
    )
}

/**
 * Mapping the database object to the local object for displaying in the UI
 */
fun RadioStationEntity.toDomain(): RadioStation = RadioStation(
    id = this.id,
    name = this.name,
    streamUrl = this.streamUrl,
    homepage = this.homepage,
    favicon = this.favicon,
    country = this.country,
    countryCode = this.countryCode,
    countryFlag = this.countryFlag,
    state = this.state,
    language = this.language,
    tags = this.tags,
    codec = this.codec,
    bitrate = this.bitrate,
    votes = this.votes,
    latitude = this.latitude,
    longitude = this.longitude,
    isFavourite = this.isFavourite
)

/**
 * Mapping the network object to the database object for storing in the database
 */
fun RadioStationDto.toEntity(): RadioStationEntity {
    val countryFlag = "$FLAG_BASE_URL/$FLAG_SIZE_PATH/${countryCode.lowercase()}.png"
    val secureStreamUrl = this.url
        .trim()
        .replaceFirst(Regex("^http://", RegexOption.IGNORE_CASE), "https://")
    return RadioStationEntity(
        id = this.stationUuid,
        name = this.name,
        streamUrl = secureStreamUrl,
        homepage = this.homepage,
        favicon = this.favicon,
        country = this.country,
        countryCode = this.countryCode,
        countryFlag = countryFlag,
        state = this.state,
        language = this.language,
        tags = this.tags,
        codec = this.codec,
        bitrate = this.bitrate,
        votes = this.votes,
        latitude = this.latitude,
        longitude = this.longitude,
        isFavourite = this.isFavourite
    )
}