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

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(stations: List<RadioStationEntity>)

    @Query("DELETE FROM radio_stations")
    suspend fun clearAll()
}
