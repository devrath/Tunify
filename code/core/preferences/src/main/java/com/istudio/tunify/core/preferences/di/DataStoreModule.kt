package com.istudio.tunify.core.preferences.di

import android.content.Context
import com.istudio.tunify.core.preferences.service.UserPreferences
import com.istudio.tunify.core.preferences.service.UserPreferencesImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataStoreModule {

    @Provides
    @Singleton
    fun provideUserPreferences(
        @ApplicationContext context: Context
    ): UserPreferences = UserPreferencesImpl(context)
}