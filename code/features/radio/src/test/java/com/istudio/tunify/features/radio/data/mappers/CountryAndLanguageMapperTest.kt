package com.istudio.tunify.features.radio.data.mappers

import com.istudio.tunify.core.database.entities.CountryEntity
import com.istudio.tunify.core.database.entities.LanguagesEntity
import com.istudio.tunify.core.network.models.CountryDto
import com.istudio.tunify.core.network.models.LanguageDto
import org.junit.Assert.assertEquals
import org.junit.Test

class CountryAndLanguageMapperTest {

    @Test
    fun `country dto to entity builds lowercase flag url`() {
        val dto = CountryDto(countryName = "France", countryCode = "FR", stationCount = 42)
        val entity = dto.toEntity()
        assertEquals("https://flagcdn.com/w320/fr.png", entity.countryFlag)
        assertEquals("FR", entity.countryCode)
        assertEquals(42, entity.stationCount)
    }

    @Test
    fun `country entity to domain is a direct field mapping`() {
        val entity = CountryEntity(
            countryCode = "DE",
            countryName = "Germany",
            countryFlag = "https://flagcdn.com/w320/de.png",
            stationCount = 7
        )
        val domain = entity.toDomain()
        assertEquals(entity.countryCode, domain.countryCode)
        assertEquals(entity.countryName, domain.countryName)
        assertEquals(entity.countryFlag, domain.countryFlag)
        assertEquals(entity.stationCount, domain.stationCount)
    }

    @Test
    fun `language dto to entity is a direct field mapping`() {
        val dto = LanguageDto(languageName = "spanish", stationCount = 5)
        val entity = dto.toEntity()
        assertEquals("spanish", entity.languageName)
        assertEquals(5, entity.stationCount)
    }

    @Test
    fun `language entity to domain is a direct field mapping`() {
        val entity = LanguagesEntity(languageName = "german", stationCount = 3)
        val domain = entity.toDomain()
        assertEquals("german", domain.name)
        assertEquals(3, domain.stationCount)
    }
}
