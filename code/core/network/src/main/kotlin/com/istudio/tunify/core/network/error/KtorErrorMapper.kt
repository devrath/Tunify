package com.istudio.tunify.core.network.error

import com.istudio.tunify.core.common.error.AppError
import com.istudio.tunify.core.common.error.ErrorCodes
import io.ktor.client.plugins.*
import io.ktor.client.statement.*
import io.ktor.http.*
import io.ktor.serialization.ContentConvertException
import io.ktor.util.network.UnresolvedAddressException
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import java.net.*
import javax.net.ssl.SSLException

private data class StatusDescriptor(val code: String, val msg: String)

// 4xx map
private val CLIENT_STATUS: Map<Int, StatusDescriptor> = mapOf(
    400 to StatusDescriptor(ErrorCodes.HTTP_400, "The request was invalid."),
    401 to StatusDescriptor(ErrorCodes.HTTP_401, "You’re not signed in or your session expired."),
    402 to StatusDescriptor(ErrorCodes.HTTP_402, "Payment is required to access this."),
    403 to StatusDescriptor(ErrorCodes.HTTP_403, "You don’t have access to this content."),
    404 to StatusDescriptor(ErrorCodes.HTTP_404, "We couldn’t find what you’re looking for."),
    405 to StatusDescriptor(ErrorCodes.HTTP_405, "This action isn’t allowed."),
    406 to StatusDescriptor(ErrorCodes.HTTP_406, "The requested format isn’t available."),
    407 to StatusDescriptor(ErrorCodes.HTTP_407, "Proxy authentication is required."),
    408 to StatusDescriptor(ErrorCodes.HTTP_408, "The request timed out."),
    409 to StatusDescriptor(ErrorCodes.HTTP_409, "There’s a conflict with the current state."),
    410 to StatusDescriptor(ErrorCodes.HTTP_410, "This resource is no longer available."),
    411 to StatusDescriptor(ErrorCodes.HTTP_411, "Content length header is required."),
    412 to StatusDescriptor(ErrorCodes.HTTP_412, "A required condition for this request failed."),
    413 to StatusDescriptor(ErrorCodes.HTTP_413, "The content is too large."),
    414 to StatusDescriptor(ErrorCodes.HTTP_414, "The link is too long."),
    415 to StatusDescriptor(ErrorCodes.HTTP_415, "This media type isn’t supported."),
    416 to StatusDescriptor(ErrorCodes.HTTP_416, "The requested range is invalid."),
    417 to StatusDescriptor(ErrorCodes.HTTP_417, "Expected headers/conditions were not met."),
    422 to StatusDescriptor(ErrorCodes.HTTP_422, "The data couldn’t be processed."),
    423 to StatusDescriptor(ErrorCodes.HTTP_423, "The resource is locked."),
    424 to StatusDescriptor(ErrorCodes.HTTP_424, "A dependent operation failed."),
    425 to StatusDescriptor(ErrorCodes.HTTP_425, "It’s too early to retry this request."),
    426 to StatusDescriptor(ErrorCodes.HTTP_426, "Please upgrade the client to continue."),
    429 to StatusDescriptor(ErrorCodes.HTTP_429, "Too many requests. Please try again later."),
    431 to StatusDescriptor(ErrorCodes.HTTP_431, "Request headers are too large.")
)
private val CLIENT_FALLBACK = StatusDescriptor(ErrorCodes.HTTP_4XX, "There was a problem with your request.")

// 5xx map
private val SERVER_STATUS: Map<Int, StatusDescriptor> = mapOf(
    500 to StatusDescriptor(ErrorCodes.HTTP_500, "The server had a problem. Please try again."),
    501 to StatusDescriptor(ErrorCodes.HTTP_501, "This feature isn’t supported by the server."),
    502 to StatusDescriptor(ErrorCodes.HTTP_502, "Received an invalid response from upstream."),
    503 to StatusDescriptor(ErrorCodes.HTTP_503, "Service is temporarily unavailable."),
    504 to StatusDescriptor(ErrorCodes.HTTP_504, "The upstream server timed out."),
    505 to StatusDescriptor(ErrorCodes.HTTP_505, "HTTP version not supported by the server."),
    506 to StatusDescriptor(ErrorCodes.HTTP_506, "Server configuration error (negotiation loop)."),
    507 to StatusDescriptor(ErrorCodes.HTTP_507, "The server ran out of storage.")
)
private val SERVER_FALLBACK = StatusDescriptor(ErrorCodes.HTTP_5XX, "The server is having trouble. Please try again.")

suspend fun mapKtorThrowable(t: Throwable): AppError = when (t) {
    is CancellationException -> throw t // preserve cancellation

    is ClientRequestException -> t.response.toClientHttp(t)
    is ServerResponseException -> t.response.toServerHttp(t)
    is RedirectResponseException -> {
        val status = t.response.status
        val body = safeBodyText(t.response)
        AppError.ClientHttp(ErrorCodes.HTTP_3XX, "Unexpected redirect.", status.value, body, t)
    }

    // Timeouts & connectivity
    is HttpRequestTimeoutException, is SocketTimeoutException ->
        AppError.Timeout(ErrorCodes.TIMEOUT, "The request timed out. Please check your connection and try again.", t)
    is UnknownHostException, is UnresolvedAddressException ->
        AppError.Network(ErrorCodes.DNS_FAIL, "No internet connection. Please check your network.", t)
    is ConnectException ->
        AppError.Network(ErrorCodes.NO_INTERNET, "Can’t reach the server. Please check your connection.", t)
    is SSLException ->
        AppError.Security(ErrorCodes.TLS_HANDSHAKE, "Secure connection failed. Please try again on a trusted network.", t)

    // Parsing / conversion
    is SerializationException, is ContentConvertException ->
        AppError.Parsing(ErrorCodes.JSON_PARSE, "We couldn’t read the server response.", t)

    else ->
        AppError.Unknown(ErrorCodes.UNKNOWN, "Something went wrong. Please try again.", t)
}

private suspend fun HttpResponse.toClientHttp(cause: Throwable): AppError.ClientHttp {
    val body = safeBodyText(this)
    val d = CLIENT_STATUS[status.value] ?: CLIENT_FALLBACK
    return AppError.ClientHttp(d.code, d.msg, status.value, body, cause)
}

private suspend fun HttpResponse.toServerHttp(cause: Throwable): AppError.ServerHttp {
    val body = safeBodyText(this)
    val d = SERVER_STATUS[status.value] ?: SERVER_FALLBACK
    return AppError.ServerHttp(d.code, d.msg, status.value, body, cause)
}

private suspend fun safeBodyText(response: HttpResponse): String? =
    runCatching { response.bodyAsText() }.getOrNull()
