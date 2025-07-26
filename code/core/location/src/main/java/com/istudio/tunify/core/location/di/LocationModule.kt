package com.istudio.tunify.core.location.di

import android.content.Context
import com.istudio.tunify.core.location.services.location.LocationService
import com.istudio.tunify.core.location.services.location.LocationServiceImpl
import com.istudio.tunify.core.location.services.permission.PermissionHandlerService
import com.istudio.tunify.core.location.services.permission.PermissionHandlerServiceImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object LocationModule {

    @Provides
    @Singleton
    fun provideLocationService(
        @ApplicationContext context: Context
    ): LocationService = LocationServiceImpl(context)

    @Provides
    @Singleton
    fun providePermissionHandler(
        @ApplicationContext context: Context
    ): PermissionHandlerService = PermissionHandlerServiceImpl(context)
}