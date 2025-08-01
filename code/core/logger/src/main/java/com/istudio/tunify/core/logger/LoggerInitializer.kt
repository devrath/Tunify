package com.istudio.tunify.core.logger

import android.app.Application
import timber.log.Timber
import com.istudio.tunify.core.logger.BuildConfig


object LoggerInitializer {
    fun init(application: Application) {
       /* Timber.plant(
            //if (BuildConfig.DEBUG) Timber.DebugTree() else ProductionTree()
        )*/
    }

    private class ProductionTree : Timber.Tree() {
        override fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
            // Add crash reporting tool integration here
            // Example: FirebaseCrashlytics.getInstance().log(message)
        }
    }
}