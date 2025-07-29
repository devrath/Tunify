package com.istudio.tunify.features.radio.data.mappers

import com.istudio.tunify.core.model.RadioStation
import com.istudio.tunify.core.network.NetworkConstants.FLAG_BASE_URL
import com.istudio.tunify.core.network.NetworkConstants.FLAG_SIZE_PATH
import com.istudio.tunify.core.network.models.RadioStationDto

fun RadioStationDto.toDomain(): RadioStation {
    val countryFlag = "$FLAG_BASE_URL/$FLAG_SIZE_PATH/${countryCode.lowercase()}.png"
    return RadioStation(
        id = stationUuid,
        name = name,
        streamUrl = resolvedUrl,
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
        longitude = longitude
    )
}