package com.istudio.tunify.core.logger

interface Logger {
    fun init(isDebug: Boolean)
    fun d(message: String)
    fun e(throwable: Throwable, message: String = "")
    fun i(message: String)
}