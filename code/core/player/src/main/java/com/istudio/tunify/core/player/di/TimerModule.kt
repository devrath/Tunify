package com.istudio.tunify.core.player.di

import com.istudio.tunify.core.player.playerblocks.managers.timer.SleepTimerManager
import com.istudio.tunify.core.player.playerblocks.managers.timer.SleepTimerManagerImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
interface TimerModule {

    @Binds
    @Singleton
    fun bindSleepTimerManager(impl: SleepTimerManagerImpl): SleepTimerManager
}