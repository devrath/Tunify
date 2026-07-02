package com.istudio.tunify.features.radio.data.mappers

import android.content.Context
import com.istudio.tunify.core.common.error.AppErrorException
import com.istudio.tunify.features.radio.R
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

data class UiError(
    val code: String? = null,   // e.g., "HTTP 404", "TIMEOUT", "OFFLINE"
    val message: String,        // user-facing
    val details: String? = null // raw/technical details if you want a toggle
)

fun Throwable.toUiError(ctx: Context): UiError = when (this) {
    is AppErrorException -> UiError(
        code = appError.code,
        message = appError.userMessage,
        details = appError.cause?.localizedMessage
    )
    is UnknownHostException -> UiError(
        code = ctx.getString(R.string.err_offline_code),
        message = ctx.getString(R.string.err_offline_message),
        details = localizedMessage
    )
    is SocketTimeoutException -> UiError(
        code = ctx.getString(R.string.err_timeout_code),
        message = ctx.getString(R.string.err_timeout_message),
        details = localizedMessage
    )
    is IOException -> UiError(
        code = ctx.getString(R.string.err_network_code),
        message = ctx.getString(R.string.err_network_message),
        details = localizedMessage
    )
    else -> UiError(
        code = ctx.getString(R.string.err_unexpected_code),
        message = localizedMessage ?: ctx.getString(R.string.err_unexpected_message),
        details = toString()
    )
}