package com.istudio.tunify.core.database.dao

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.istudio.tunify.core.database.entities.LanguagesEntity

@Dao
interface LanguagesDao {

    @Query("""
        SELECT * FROM languages
        WHERE LOWER(languageName) LIKE '%' || LOWER(:searchQuery) || '%'
        ORDER BY languageName ASC
    """)
    fun getAllLanguages(searchQuery: String): PagingSource<Int, LanguagesEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(languages: List<LanguagesEntity>)

    @Query("DELETE FROM languages")
    suspend fun clearLanguages()
}