package com.istudio.tunify.core.database

import android.content.Context
import androidx.room.Room
import com.istudio.tunify.core.database.dao.LanguagesDao
import com.istudio.tunify.core.database.dao.RadioStationDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RadioDatabaseModule {

    @Provides
    @Singleton
    fun provideRadioDatabase(@ApplicationContext context: Context): RadioDatabase {
        /**
         * We pass application context and the Database class and provide a name for database
         */
        return Room.databaseBuilder(
            context,
            RadioDatabase::class.java,
            "tunify_db"
        ).build()
    }

    @Provides
    fun provideRadioStationDao(db: RadioDatabase): RadioStationDao = db.radioStationDao()

    @Provides
    fun provideCountiesDao(db: RadioDatabase): RadioStationDao = db.radioStationDao()

    @Provides
    fun provideLanguagesDao(db: RadioDatabase): LanguagesDao = db.languagesDao()
}