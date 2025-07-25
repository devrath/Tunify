package com.istudio.tunify.core.data.di

import com.istudio.tunify.core.data.repository.RadioRepository
import com.istudio.tunify.core.data.repository.RadioRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    abstract fun bindRadioRepository(
        impl: RadioRepositoryImpl
    ): RadioRepository

}