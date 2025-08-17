package com.istudio.tunify.appupdate.di

import com.istudio.tunify.appupdate.internal.PlayAppUpdateControllerImpl
import com.istudio.tunify.appupdate.publicaccess.AppUpdateController
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Hilt binding that exposes the interface to the app, while hiding the impl.
 *
 * WHY:
 * - Your app depends only on AppUpdateController — clean boundary for tests/fakes.
 *
 * HOW:
 * - @Binds tells Hilt to use PlayAppUpdateControllerImpl whenever AppUpdateController is requested.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class AppUpdateBindingModule {
    @Binds
    @Singleton
    abstract fun bindAppUpdateController(
        impl: PlayAppUpdateControllerImpl
    ): AppUpdateController
}