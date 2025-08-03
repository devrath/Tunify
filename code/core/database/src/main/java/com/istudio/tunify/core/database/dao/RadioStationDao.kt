package com.istudio.tunify.core.database.dao

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.istudio.tunify.core.database.entities.RadioStationEntity

@Dao
interface RadioStationDao {

    @Query("SELECT * FROM radio_stations")
    fun getAllStations(): PagingSource<Int, RadioStationEntity>

    @Query("SELECT * FROM radio_stations WHERE language = :language ORDER BY name ASC")
    fun getStationsByLanguage(language: String): PagingSource<Int, RadioStationEntity>

    @Query("SELECT * FROM radio_stations WHERE country = :country ORDER BY name ASC")
    fun getStationsByCountry(country: String): PagingSource<Int, RadioStationEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(stations: List<RadioStationEntity>)

    @Query("DELETE FROM radio_stations")
    suspend fun clearAll()


    @Query("SELECT * FROM radio_stations")
    fun getAllStationsForSorting(): List<RadioStationEntity>
}
