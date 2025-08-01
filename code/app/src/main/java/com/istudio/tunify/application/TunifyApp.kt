package com.istudio.tunify.application

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import com.google.android.gms.cast.framework.CastContext
import com.google.firebase.FirebaseApp
import com.istudio.tunify.BuildConfig
import com.istudio.tunify.core.logger.di.LoggerEntryPoint
import com.istudio.tunify.utils.ImageCacheConfig.tunifyImageLoader
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class TunifyApp : Application(), ImageLoaderFactory {

    override fun onCreate() {
        super.onCreate()
        //Initialise Firebase
        FirebaseApp.initializeApp(this)
        // Casting Functionality
        CastContext.getSharedInstance(this)
        //Initialise logger
        initLogger()
    }

    /**
     * Initialise the logger from the logger module
     */
    private fun initLogger() {
        EntryPointAccessors.fromApplication(
            this, LoggerEntryPoint::class.java
        ).logger().apply {
            init(BuildConfig.DEBUG)
            d("Logger initialized from Application")
        }
    }

    override fun newImageLoader(): ImageLoader {
        return tunifyImageLoader(this)
    }
}