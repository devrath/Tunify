package com.istudio.tunify.features.radio.data.mappers

import com.istudio.tunify.core.database.entities.RadioStationEntity
import com.istudio.tunify.core.network.models.RadioStationDto
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class RadioStationMapperTest {

    private fun dto(url: String = "http://stream.example.com/live", isFavourite: Boolean = false) = RadioStationDto(
        changeUuid = "change-1",
        stationUuid = "station-1",
        serverUuid = null,
        name = "Test Station",
        url = url,
        resolvedUrl = url,
        homepage = "https://example.com",
        favicon = "https://example.com/favicon.png",
        tags = "pop,rock",
        country = "The United States Of America",
        countryCode = "US",
        isoRegionCode = null,
        state = "California",
        language = "english",
        languageCodes = "en",
        votes = 10,
        lastChangeTime = "2026-01-01 00:00:00",
        lastChangeTimeIso8601 = "2026-01-01T00:00:00Z",
        codec = "MP3",
        bitrate = 128,
        hls = 0,
        lastCheckOk = 1,
        lastCheckTime = null,
        lastCheckTimeIso8601 = null,
        lastCheckOkTime = null,
        lastCheckOkTimeIso8601 = null,
        lastLocalCheckTime = null,
        lastLocalCheckTimeIso8601 = null,
        clickTimestamp = null,
        clickTimestampIso8601 = null,
        clickCount = 0,
        clickTrend = 0,
        sslError = 0,
        latitude = 34.0,
        longitude = -118.0,
        geoDistance = null,
        hasExtendedInfo = false,
        isFavourite = isFavourite
    )

    @Test
    fun `toEntity upgrades insecure http stream url to https`() {
        val entity = dto(url = "http://stream.example.com/live").toEntity()
        assertEquals("https://stream.example.com/live", entity.streamUrl)
    }

    @Test
    fun `toEntity leaves already secure stream url untouched`() {
        val entity = dto(url = "https://stream.example.com/live").toEntity()
        assertEquals("https://stream.example.com/live", entity.streamUrl)
    }

    @Test
    fun `toEntity builds country flag url from country code`() {
        val entity = dto().toEntity()
        assertEquals("https://flagcdn.com/w320/us.png", entity.countryFlag)
    }

    @Test
    fun `isFavourite is transient and always false when deserialized from the network`() {
        // The real API response never contains an "isFavourite" key. Since the field is
        // @Transient, kotlinx.serialization can only ever populate it with its default (false) -
        // toEntity() therefore can't be relied on to preserve favourite status across a refresh.
        // Callers that refresh cached stations must restore it themselves (see RadioRemoteMediator).
        val json = """{"changeuuid":"change-1","stationuuid":"station-1","serveruuid":null,
            |"name":"Test Station","url":"https://stream.example.com/live",
            |"url_resolved":"https://stream.example.com/live","homepage":"https://example.com",
            |"favicon":"https://example.com/favicon.png","tags":"pop,rock",
            |"country":"The United States Of America","countrycode":"US","iso_3166_2":null,
            |"state":"California","language":"english","languagecodes":"en","votes":10,
            |"lastchangetime":"2026-01-01 00:00:00","lastchangetime_iso8601":"2026-01-01T00:00:00Z",
            |"codec":"MP3","bitrate":128,"hls":0,"lastcheckok":1,"lastchecktime":null,
            |"lastchecktime_iso8601":null,"lastcheckoktime":null,"lastcheckoktime_iso8601":null,
            |"lastlocalchecktime":null,"lastlocalchecktime_iso8601":null,"clicktimestamp":null,
            |"clicktimestamp_iso8601":null,"clickcount":0,"clicktrend":0,"ssl_error":0,
            |"geo_lat":34.0,"geo_long":-118.0,"geo_distance":null,"has_extended_info":false}
        """.trimMargin()

        val deserialized = Json { ignoreUnknownKeys = true }.decodeFromString<RadioStationDto>(json)
        assertFalse(deserialized.isFavourite)
        assertFalse(deserialized.toEntity().isFavourite)
    }

    @Test
    fun `entity to domain mapping preserves favourite flag`() {
        val entity = RadioStationEntity(
            id = "station-1",
            name = "Test Station",
            streamUrl = "https://stream.example.com/live",
            homepage = "https://example.com",
            favicon = "https://example.com/favicon.png",
            country = "The United States Of America",
            countryCode = "US",
            countryFlag = "https://flagcdn.com/w320/us.png",
            state = "California",
            language = "english",
            tags = "pop,rock",
            codec = "MP3",
            bitrate = 128,
            votes = 10,
            latitude = 34.0,
            longitude = -118.0,
            isFavourite = true
        )
        val domain = entity.toDomain()
        assertEquals(true, domain.isFavourite)
        assertEquals(entity.id, domain.id)
    }
}
