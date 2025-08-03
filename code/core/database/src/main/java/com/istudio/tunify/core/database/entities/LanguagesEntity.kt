package com.istudio.tunify.core.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "languages")
data class LanguagesEntity(
    @PrimaryKey val languageName: String,
    val stationCount: Int
)
