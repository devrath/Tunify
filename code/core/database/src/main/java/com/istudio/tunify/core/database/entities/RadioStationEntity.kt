package com.istudio.tunify.core.database.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "radio_stations",
    indices = [
        Index("country"),
        Index("language"),
        Index("streamUrl"),
        Index("isFavourite")
    ]
)
data class RadioStationEntity(
    @PrimaryKey val id: String,
    val name: String,
    val streamUrl: String,
    val homepage: String,
    val favicon: String,
    val country: String,
    val countryCode: String,
    val countryFlag: String,
    val state: String,
    val language: String,
    val tags: String,
    val codec: String,
    val bitrate: Int,
    val votes: Int,
    val latitude: Double?,
    val longitude: Double?,
    // Add other properties as needed within app
    val isFavourite: Boolean = false
)
