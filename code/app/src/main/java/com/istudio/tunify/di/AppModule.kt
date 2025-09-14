package com.istudio.tunify.di

import android.os.Build
import com.istudio.tunify.core.common.scopes.qualifiers.MainActivityClass
import com.istudio.tunify.core.common.scopes.qualifiers.OsVersionCode
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import com.istudio.tunify.presentation.MainActivity

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    @OsVersionCode
    fun provideOsVersionCode(): Int = Build.VERSION.SDK_INT

    @Provides
    @MainActivityClass
    fun provideMainActivityClass(): String = MainActivity::class.java.name
}