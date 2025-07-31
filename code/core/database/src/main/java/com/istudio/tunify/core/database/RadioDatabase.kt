package com.istudio.tunify.core.database

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [RadioStationEntity::class],
    version = 1,
    exportSchema = false
)
abstract class RadioDatabase : RoomDatabase() {
    abstract fun radioStationDao(): RadioStationDao
}