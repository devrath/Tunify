package com.istudio.tunify.core.logger

import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TimberLogger @Inject constructor() : Logger {

    override fun init(isDebug: Boolean) {
        if (Timber.treeCount > 0) return
        when {
            isDebug -> Timber.plant(Timber.DebugTree())
            else -> Timber.plant(ProductionTree())
        }
    }

    override fun d(message: String) {
        Timber.d(message)
    }

    override fun e(throwable: Throwable, message: String) {
        Timber.e(throwable, message)
    }

    override fun i(message: String) {
        Timber.i(message)
    }
}