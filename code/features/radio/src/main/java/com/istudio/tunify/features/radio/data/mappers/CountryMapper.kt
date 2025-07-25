package com.istudio.tunify.features.radio.data.mappers

import com.istudio.tunify.features.radio.data.dto.CountryDto
import com.istudio.tunify.features.radio.domain.models.Country

fun CountryDto.toDomain() : Country {
    return Country(
        countryName = name,
        isoAlpha2Code = isoAlpha2Code,
        totalStations = stationCount
    )
}