package com.istudio.tunify.application

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import com.google.android.gms.cast.framework.CastContext
import com.istudio.tunify.utils.ImageCacheConfig.tunifyImageLoader
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class TunifyApp : Application(), ImageLoaderFactory {

    override fun onCreate() {
        super.onCreate()
        // Casting Functionality
        CastContext.getSharedInstance(this)
    }

    override fun newImageLoader(): ImageLoader {
        return tunifyImageLoader(this)
    }
}