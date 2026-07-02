package com.istudio.tunify.features.radio.data.mappers

import com.istudio.tunify.core.database.entities.LanguagesEntity
import com.istudio.tunify.core.model.Language
import com.istudio.tunify.core.network.models.LanguageDto

// DTO → Entity
fun LanguageDto.toEntity(): LanguagesEntity {
    return LanguagesEntity(
        languageName = languageName,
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