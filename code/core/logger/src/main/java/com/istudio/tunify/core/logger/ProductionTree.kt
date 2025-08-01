package com.istudio.tunify.core.logger

import timber.log.Timber

class ProductionTree : Timber.Tree() {
    override fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
        // Add crash reporting tool integration here
        // Example: FirebaseCrashlytics.getInstance().log(message)
    }
}