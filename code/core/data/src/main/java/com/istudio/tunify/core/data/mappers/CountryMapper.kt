package com.istudio.tunify.core.data.mappers

import com.istudio.tunify.core.network.models.CountryDto
import com.istudio.tunify.core.model.Country

fun CountryDto.toDomain(): Country {
    return Country(
        countryName = countryName,
        countryCode = countryCode,
        stationCount = stationCount
    )
}