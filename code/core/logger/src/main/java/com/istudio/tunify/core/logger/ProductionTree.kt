package com.istudio.tunify.core.logger

import com.google.firebase.crashlytics.FirebaseCrashlytics
import timber.log.Timber

class ProductionTree : Timber.Tree() {
    override fun log(priority: Int, tag: String?, message: String, t: Throwable?) {
        val crashlytics = FirebaseCrashlytics.getInstance()
        crashlytics.log(message)
        if (t != null) {
            crashlytics.recordException(t)
        }
    }
}