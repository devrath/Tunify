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

    // 2. Get language by name
    @Query("SELECT * FROM languages WHERE languageName = :name LIMIT 1")
    suspend fun getLanguageByName(name: String): LanguagesEntity?

    // 3. Insert all languages (replace on conflict)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(languages: List<LanguagesEntity>)

    // 4. Insert a single language
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(language: LanguagesEntity)

    // 5. Delete all entries
    @Query("DELETE FROM languages")
    suspend fun clearLanguages()

    // 6. Get total number of languages
    @Query("SELECT COUNT(*) FROM languages")
    suspend fun getLanguageCount(): Int
}