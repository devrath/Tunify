package com.istudio.tunify.features.radio.data.mappers

import com.istudio.tunify.core.model.RadioStation
import com.istudio.tunify.core.network.models.RadioStationDto

fun RadioStationDto.toDomain(): RadioStation {
    return RadioStation(
        id = stationUuid,
        name = name,
        streamUrl = resolvedUrl,
        homepage = homepage,
        favicon = favicon,
        country = country,
        countryCode = countryCode,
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