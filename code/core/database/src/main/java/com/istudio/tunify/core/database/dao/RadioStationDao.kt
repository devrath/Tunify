package com.istudio.tunify.core.database.dao

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.istudio.tunify.core.database.entities.RadioStationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RadioStationDao {
    @Query("""
        SELECT * FROM radio_stations
        WHERE (
            LOWER(country)  LIKE '%' || LOWER(:searchQuery) || '%' OR 
            LOWER(language) LIKE '%' || LOWER(:searchQuery) || '%' OR 
            LOWER(state)    LIKE '%' || LOWER(:searchQuery) || '%' OR
            LOWER(name)     LIKE '%' || LOWER(:searchQuery) || '%'
        )
        -- Put items with missing coords at the end
        ORDER BY 
          CASE WHEN latitude IS NULL OR longitude IS NULL THEN 1 ELSE 0 END,
          ((latitude - :lat) * (latitude - :lat) + (longitude - :lng) * (longitude - :lng)) ASC,
          name ASC
    """)
    fun getAllStationsByDistance(
        searchQuery: String,
        lat: Double,
        lng: Double
    ): PagingSource<Int, RadioStationEntity>

    @Query("SELECT COUNT(*) FROM radio_stations")
    suspend fun countAll(): Int

    @Query("""
        SELECT * FROM radio_stations
        WHERE isFavourite = 1 AND (LOWER(country) LIKE '%' || LOWER(:searchQuery) || '%' OR 
               LOWER(language) LIKE '%' || LOWER(:searchQuery) || '%' OR 
               LOWER(state) LIKE '%' || LOWER(:searchQuery) || '%' OR
               LOWER(name) LIKE '%' || LOWER(:searchQuery) || '%')
        ORDER BY name ASC
    """)
    fun getAllFavouriteStations(searchQuery: String): PagingSource<Int, RadioStationEntity>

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

    @Query("SELECT * FROM radio_stations WHERE streamUrl = :url LIMIT 1")
    fun getStationByUrl(url: String): Flow<RadioStationEntity?>

    @Query("UPDATE radio_stations SET isFavourite = CASE WHEN :isFavourite THEN 1 ELSE 0 END WHERE id = :id")
    suspend fun setFavourite(id: String, isFavourite: Boolean): Int

    @Query("SELECT id FROM radio_stations WHERE isFavourite = 1")
    suspend fun getFavouriteStationIds(): List<String>

    @Query("UPDATE radio_stations SET isFavourite = 1 WHERE id IN (:ids)")
    suspend fun markFavourites(ids: List<String>)
}
