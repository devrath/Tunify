package com.istudio.tunify.core.player.di

import com.istudio.tunify.core.player.playerblocks.controllers.VideoControllerImpl
import com.istudio.tunify.core.player.playerblocks.controllers.VideoMediaController
import com.istudio.tunify.core.player.playerblocks.controllers.VideoPlaybackController
import com.istudio.tunify.core.player.playerblocks.notification.NotificationProviderContract
import com.istudio.tunify.core.player.playerblocks.notification.NotificationProviderContractImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
interface PlayerBindings {

    @Binds
    fun bindSessionController(impl: VideoControllerImpl): VideoMediaController

    @Binds
    fun bindPlaybackController(impl: VideoControllerImpl): VideoPlaybackController

    @Binds
    fun bindNotificationContract(impl: NotificationProviderContractImpl): NotificationProviderContract

}