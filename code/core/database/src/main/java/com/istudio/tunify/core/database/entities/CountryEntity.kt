package com.istudio.tunify.core.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "countries")
data class CountryEntity(
    @PrimaryKey val countryCode: String,
    val countryName: String,
    val countryFlag: String,
    val stationCount: Int
)
