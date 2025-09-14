package com.istudio.tunify.features.radio.di

import android.content.Context
import androidx.annotation.OptIn
import androidx.media3.common.util.UnstableApi
import com.istudio.tunify.core.player.playerblocks.controllers.VideoMediaController
import com.istudio.tunify.core.player.playerblocks.network.NetworkMonitor
import com.istudio.tunify.core.player.playerblocks.managers.casting.CastPlayerManager
import com.istudio.tunify.core.player.playerblocks.managers.casting.CastPlayerManagerImpl
import com.istudio.tunify.core.player.playerblocks.managers.deviceplayer.DevicePlayerManager
import com.istudio.tunify.core.player.playerblocks.managers.deviceplayer.DevicePlayerManagerImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object CastingModule {

    @OptIn(UnstableApi::class)
    @Provides
    @Singleton
    fun provideCastPlayerManagerImpl(
        @ApplicationContext context: Context
    ): CastPlayerManager {
        return CastPlayerManagerImpl(context)
    }

    @Provides
    @Singleton
    fun provideDevicePlayerManager(
        sessionController: VideoMediaController,
        networkMonitor: NetworkMonitor,
        @ApplicationContext context: Context
    ): DevicePlayerManager {
        return DevicePlayerManagerImpl(sessionController,networkMonitor,context)
    }

}