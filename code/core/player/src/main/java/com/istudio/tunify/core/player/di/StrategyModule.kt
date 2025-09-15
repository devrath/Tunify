package com.istudio.tunify.core.player.di

import com.istudio.tunify.core.player.playerblocks.callbacks.PlaybackErrorHandler
import com.istudio.tunify.core.player.playerblocks.managers.casting.CastPlayerManager
import com.istudio.tunify.core.player.playerblocks.managers.deviceplayer.DevicePlayerManager
import com.istudio.tunify.core.player.playerblocks.managers.strategy.CastPlayerStrategy
import com.istudio.tunify.core.player.playerblocks.managers.strategy.DevicePlayerStrategy
import com.istudio.tunify.core.player.playerblocks.managers.strategy.PlayerStrategyContext
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object StrategyModule {

    @Provides
    @Singleton
    fun provideDevicePlayerStrategy(
        devicePlayerManager: DevicePlayerManager,
        errorHandler: PlaybackErrorHandler
    ): DevicePlayerStrategy {
        return DevicePlayerStrategy(devicePlayerManager, errorHandler)
    }

    @Provides
    @Singleton
    fun provideCastPlayerStrategy(
        castPlayerManager: CastPlayerManager,
        errorHandler: PlaybackErrorHandler
    ): CastPlayerStrategy {
        return CastPlayerStrategy(castPlayerManager, errorHandler)
    }

    @Provides
    @Singleton
    fun providePlayerStrategyContext(
        deviceStrategy: DevicePlayerStrategy,
        castStrategy: CastPlayerStrategy,
        castPlayerManager: CastPlayerManager
    ): PlayerStrategyContext {
        return PlayerStrategyContext(deviceStrategy, castStrategy)
    }

}