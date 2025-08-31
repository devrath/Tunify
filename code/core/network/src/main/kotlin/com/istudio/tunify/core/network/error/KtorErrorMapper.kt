package com.istudio.tunify.core.network.error

import com.istudio.tunify.core.common.error.AppError
import com.istudio.tunify.core.common.error.ErrorCodes
import io.ktor.client.plugins.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.util.network.UnresolvedAddressException
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import java.net.*
import javax.net.ssl.SSLException

suspend fun mapKtorThrowable(t: Throwable): AppError = when (t) {
    is CancellationException -> throw t // preserve cooperative cancellation

    // HTTP buckets
    is ClientRequestException -> {
        val status = t.response.status
        val body   = safeBodyText(t.response)
        when (status) {
            HttpStatusCode.Unauthorized -> AppError.ClientHttp(
                ErrorCodes.HTTP_401, "You’re not signed in or your session expired.", status.value, body, t
            )
            HttpStatusCode.Forbidden -> AppError.ClientHttp(
                ErrorCodes.HTTP_403, "You don’t have access to this content.", status.value, body, t
            )
            HttpStatusCode.NotFound -> AppError.ClientHttp(
                ErrorCodes.HTTP_404, "We couldn’t find what you’re looking for.", status.value, body, t
            )
            HttpStatusCode.TooManyRequests -> AppError.ClientHttp(
                ErrorCodes.HTTP_429, "Too many requests. Please try again later.", status.value, body, t
            )
            else -> AppError.ClientHttp(
                ErrorCodes.HTTP_4XX, "There was a problem with your request.", status.value, body, t
            )
        }
    }
    is ServerResponseException -> {
        val status = t.response.status
        val body   = safeBodyText(t.response)
        AppError.ServerHttp(
            ErrorCodes.HTTP_5XX, "The server is having trouble. Please try again.", status.value, body, t
        )
    }
    is RedirectResponseException -> {
        val status = t.response.status
        val body   = safeBodyText(t.response)
        AppError.ClientHttp(
            ErrorCodes.HTTP_4XX, "Unexpected redirect.", status.value, body, t
        )
    }

    // Timeouts & connectivity
    is HttpRequestTimeoutException,
    is SocketTimeoutException -> AppError.Timeout(
        ErrorCodes.TIMEOUT, "The request timed out. Please check your connection and try again.", t
    )
    is UnknownHostException,
    is UnresolvedAddressException -> AppError.Network(
        ErrorCodes.DNS_FAIL, "No internet connection. Please check your network.", t
    )
    is ConnectException -> AppError.Network(
        ErrorCodes.NO_INTERNET, "Can’t reach the server. Please check your connection.", t
    )
    is SSLException -> AppError.Security(
        ErrorCodes.TLS_HANDSHAKE, "Secure connection failed. Please try again on a trusted network.", t
    )

    // Parsing
    is SerializationException -> AppError.Parsing(
        ErrorCodes.JSON_PARSE, "We couldn’t read the server response.", t
    )

    // Fallback
    else -> AppError.Unknown(
        ErrorCodes.UNKNOWN, "Something went wrong. Please try again.", t
    )
}

private suspend fun safeBodyText(response: HttpResponse): String? = runCatching { response.bodyAsText() }.getOrNull()