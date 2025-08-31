package com.istudio.tunify.core.network.error

import com.istudio.tunify.core.common.error.AppError
import com.istudio.tunify.core.common.error.DataResult
import kotlinx.coroutines.CancellationException

suspend inline fun <T> safeNetworkCall(crossinline block: suspend () -> T): DataResult<T> {
    return try {
        DataResult.Success(block())
    } catch (c: CancellationException) {
        throw c
    } catch (t: Throwable) {
        val err: AppError = mapKtorThrowable(t)
        DataResult.Error(err)
    }
}