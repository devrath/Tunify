package com.istudio.tunify.features.radio.data.mappers

import com.istudio.tunify.core.database.entities.LanguagesEntity
import com.istudio.tunify.core.model.Language
import com.istudio.tunify.core.network.models.LanguageDto

// DTO → Domain
fun LanguageDto.toDomain(): Language {
    return Language(
        name = languageName,
        stationCount = stationCount
    )
}

// DTO → Entity
fun LanguageDto.toEntity(): LanguagesEntity {
    return LanguagesEntity(
        languageName = languageName,
        stationCount = stationCount
    )
}

// Domain → Entity
fun Language.toEntity(): LanguagesEntity {
    return LanguagesEntity(
        languageName = name,
        stationCount = stationCount
    )
}

// Entity → Domain
fun LanguagesEntity.toDomain(): Language {
    return Language(
        name = languageName,
        stationCount = stationCount
    )
}