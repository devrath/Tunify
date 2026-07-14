package com.istudio.tunify.features.radio.data.mappers

import com.istudio.tunify.core.database.entities.RadioStationEntity
import com.istudio.tunify.core.model.RadioStation
import com.istudio.tunify.core.network.NetworkConstants.FLAG_BASE_URL
import com.istudio.tunify.core.network.NetworkConstants.FLAG_SIZE_PATH
import com.istudio.tunify.core.network.models.RadioStationDto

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
 * Mapping the network object straight to the domain object. Used for API-ordered
 * lists (Discover) where the ranking and click statistics from the server must
 * survive, unlike the Room round-trip which re-sorts and drops them.
 */
fun RadioStationDto.toDomain(isFavourite: Boolean = false): RadioStation =
    toEntity().toDomain().copy(
        clickCount = clickCount,
        clickTrend = clickTrend,
        isFavourite = isFavourite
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