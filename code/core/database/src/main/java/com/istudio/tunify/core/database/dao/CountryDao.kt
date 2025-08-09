package com.istudio.tunify.core.database.dao

import androidx.paging.PagingSource
import androidx.room.*
import com.istudio.tunify.core.database.entities.CountryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CountryDao {

    @Query("""
        SELECT * FROM countries
        WHERE LOWER(countryName) LIKE '%' || LOWER(:searchQuery) || '%'
        ORDER BY countryName ASC
    """)
    fun getAllCountries(searchQuery: String): PagingSource<Int, CountryEntity>

    @Query("SELECT * FROM countries WHERE countryCode = :code LIMIT 1")
    suspend fun getCountryByCode(code: String): CountryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(countries: List<CountryEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(country: CountryEntity)

    @Query("DELETE FROM countries")
    suspend fun clearCountries()
}