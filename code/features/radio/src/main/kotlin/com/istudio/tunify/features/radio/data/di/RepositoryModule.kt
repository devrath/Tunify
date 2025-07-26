package com.istudio.tunify.features.radio.data.di

import com.istudio.tunify.features.radio.data.repository.RadioRepository
import com.istudio.tunify.features.radio.data.repository.RadioRepositoryImpl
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