package com.istudio.tunify.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.istudio.tunify.core.database.dao.CountryDao
import com.istudio.tunify.core.database.dao.LanguagesDao
import com.istudio.tunify.core.database.dao.RadioStationDao
import com.istudio.tunify.core.database.entities.CountryEntity
import com.istudio.tunify.core.database.entities.LanguagesEntity
import com.istudio.tunify.core.database.entities.RadioStationEntity

@Database(
    entities = [RadioStationEntity::class, CountryEntity::class, LanguagesEntity::class],
    version = 2,
    exportSchema = false
)
abstract class RadioDatabase : RoomDatabase() {
    abstract fun radioStationDao(): RadioStationDao
    abstract fun countriesDao(): CountryDao
    abstract fun languagesDao(): LanguagesDao
}