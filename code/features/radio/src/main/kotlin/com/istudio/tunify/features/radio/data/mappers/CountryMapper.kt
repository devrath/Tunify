package com.istudio.tunify.features.radio.data.mappers

import com.istudio.tunify.core.database.entities.CountryEntity
import com.istudio.tunify.core.network.models.CountryDto
import com.istudio.tunify.core.model.Country
import com.istudio.tunify.core.network.NetworkConstants.FLAG_BASE_URL
import com.istudio.tunify.core.network.NetworkConstants.FLAG_SIZE_PATH

// DTO → Domain
fun CountryDto.toDomain(): Country {
    val countryFlag = "$FLAG_BASE_URL/$FLAG_SIZE_PATH/${countryCode.lowercase()}.png"
    return Country(
        countryName = countryName,
        countryCode = countryCode,
        stationCount = stationCount,
        countryFlag = countryFlag
    )
}

// DTO → Entity
fun CountryDto.toEntity(): CountryEntity {
    val countryFlag = "$FLAG_BASE_URL/$FLAG_SIZE_PATH/${countryCode.lowercase()}.png"
    return CountryEntity(
        countryCode = countryCode,
        countryName = countryName,
        countryFlag = countryFlag,
        stationCount = stationCount
    )
}

// Domain → Entity
fun Country.toEntity(): CountryEntity = CountryEntity(
    countryCode = countryCode,
    countryName = countryName,
    countryFlag = countryFlag,
    stationCount = stationCount
)

// Entity → Domain
fun CountryEntity.toDomain(): Country = Country(
    countryCode = countryCode,
    countryName = countryName,
    countryFlag = countryFlag,
    stationCount = stationCount
)
