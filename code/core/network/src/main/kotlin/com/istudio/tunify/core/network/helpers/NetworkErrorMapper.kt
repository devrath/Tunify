package com.istudio.tunify.core.network.helpers

import com.istudio.tunify.core.domain.util.DataError
import io.ktor.client.plugins.*
import java.io.IOException
import kotlinx.serialization.SerializationException

object NetworkErrorMapper {
    fun mapException(e: Throwable): DataError.Network {
        return when (e) {
            is HttpRequestTimeoutException -> DataError.Network.REQUEST_TIMEOUT
            is ClientRequestException -> when (e.response.status.value) {
                401 -> DataError.Network.UNAUTHORIZED
                409 -> DataError.Network.CONFLICT
                429 -> DataError.Network.TOO_MANY_REQUESTS
                413 -> DataError.Network.PAYLOAD_TOO_LARGE
                else -> DataError.Network.UNKNOWN
            }
            is ServerResponseException -> DataError.Network.SERVER_ERROR
            is IOException -> DataError.Network.NO_INTERNET
            is SerializationException -> DataError.Network.SERIALIZATION
            else -> DataError.Network.UNKNOWN
        }
    }
}