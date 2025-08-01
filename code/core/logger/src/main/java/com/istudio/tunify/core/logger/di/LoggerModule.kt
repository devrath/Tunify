package com.istudio.tunify.core.logger.di

import com.istudio.tunify.core.logger.Logger
import com.istudio.tunify.core.logger.TimberLogger
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

// So you can use it in Application
@Module
@InstallIn(SingletonComponent::class)
abstract class LoggerModule {
    @Binds
    @Singleton
    abstract fun bindLogger(impl: TimberLogger): Logger
}
