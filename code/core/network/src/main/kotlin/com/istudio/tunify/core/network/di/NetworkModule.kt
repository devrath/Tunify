package com.istudio.tunify.core.network.di

import android.content.Context
import com.istudio.tunify.core.network.client.KtorHttpClient
import com.istudio.tunify.core.network.observers.ConnectivityObserver
import com.istudio.tunify.core.network.observers.NetworkMonitorImpl
import com.istudio.tunify.core.network.providers.route.RouteProvider
import com.istudio.tunify.core.network.providers.route.RouteProviderImpl
import com.istudio.tunify.core.network.providers.url.BaseUrlProvider
import com.istudio.tunify.core.network.providers.url.BaseUrlProviderImpl
import com.istudio.tunify.core.network.services.RadioService
import com.istudio.tunify.core.network.services.RadioServiceImpl
import com.istudio.tunify.core.preferences.service.UserPreferences
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import io.ktor.client.HttpClient
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideKtorClient(): HttpClient = KtorHttpClient.create()

    @Provides
    @Singleton
    fun provideBaseUrlProvider(): BaseUrlProvider = BaseUrlProviderImpl()

    @Provides
    @Singleton
    fun provideRouteProvider(): RouteProvider = RouteProviderImpl()

    @Provides
    @Singleton
    fun provideRadioService(
        client: HttpClient,
        baseUrlProvider: BaseUrlProvider,
        routeProvider: RouteProvider,
        userPreferences: UserPreferences,
    ): RadioService = RadioServiceImpl(client, baseUrlProvider, routeProvider, userPreferences)


    @Provides
    @Singleton
    fun provideConnectivityObserver(
        @ApplicationContext context: Context
    ) : ConnectivityObserver = ConnectivityObserver(context)

    @Provides
    @Singleton
    fun provideConnectivity(@ApplicationContext context: Context): NetworkMonitorImpl {
        NetworkMonitorImpl.init(context)
        return NetworkMonitorImpl
    }
}