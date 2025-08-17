package com.istudio.tunify.features.radio.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import com.istudio.tunify.core.database.RadioDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import androidx.core.content.edit
import com.istudio.tunify.core.database.dao.LanguagesDao
import com.istudio.tunify.core.database.dao.RadioStationDao

@Module
@InstallIn(SingletonComponent::class)
object RadioDatabaseModule {

    private const val DB_NAME = "tunify_db"
    private const val RESCUE_PREF = "room_rescue_prefs"
    private const val RESCUE_FLAG = "wiped_once"

    @Provides
    @Singleton
    fun provideRadioDatabase(@ApplicationContext context: Context): RadioDatabase {
        val builder = Room.databaseBuilder(context, RadioDatabase::class.java, DB_NAME)
            // If *no* migration path exists, wipe (safe for cache-like data).
            .fallbackToDestructiveMigration()
            // Optional: if version ever goes backwards, wipe.
            .fallbackToDestructiveMigrationOnDowngrade()
        // If you have any manual migrations, add them here:
        // .addMigrations(MIGRATION_8_9, ...)

        return openResilient(builder, context)
    }

    /**
     * Try to open (which triggers migrations). If it crashes, do a one-time destructive reset,
     * then try once more. If that also fails, rethrow the original error.
     */
    private fun openResilient(
        builder: RoomDatabase.Builder<RadioDatabase>,
        context: Context
    ): RadioDatabase {
        return try {
            builder.build().also { it.openHelper.writableDatabase } // force open -> run migrations now
                .also { clearRescueFlag(context) }
        } catch (t: Throwable) {
            val prefs = context.getSharedPreferences(RESCUE_PREF, Context.MODE_PRIVATE)
            val alreadyWiped = prefs.getBoolean(RESCUE_FLAG, false)

            if (!alreadyWiped) {
                // TODO: log the failure to Crashlytics/NewRelic with DB version info if available.
                context.deleteDatabase(DB_NAME)
                prefs.edit { putBoolean(RESCUE_FLAG, true) }

                // Build again (with destructive fallbacks) and force open.
                builder.build().also { it.openHelper.writableDatabase }
                    .also { clearRescueFlag(context) } // success -> reset flag
            } else {
                // We already wiped once, and it still fails -> rethrow to avoid infinite loops.
                throw t
            }
        }
    }

    private fun clearRescueFlag(context: Context) {
        context.getSharedPreferences(RESCUE_PREF, Context.MODE_PRIVATE)
            .edit { putBoolean(RESCUE_FLAG, false) }
    }

    @Provides
    fun provideRadioStationDao(db: RadioDatabase): RadioStationDao = db.radioStationDao()

    @Provides
    fun provideCountiesDao(db: RadioDatabase): RadioStationDao = db.radioStationDao()

    @Provides
    fun provideLanguagesDao(db: RadioDatabase): LanguagesDao = db.languagesDao()
}
