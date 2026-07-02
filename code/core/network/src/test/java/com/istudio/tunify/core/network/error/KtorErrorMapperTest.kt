package com.istudio.tunify.core.network.error

import com.istudio.tunify.core.common.error.AppError
import com.istudio.tunify.core.common.error.ErrorCodes
import io.ktor.util.network.UnresolvedAddressException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.SerializationException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLException

class KtorErrorMapperTest {

    @Test
    fun `unknown host maps to dns fail`() = runBlocking {
        val error = mapKtorThrowable(UnknownHostException())
        assertEquals(ErrorCodes.DNS_FAIL, error.code)
    }

    @Test
    fun `unresolved address maps to dns fail`() = runBlocking {
        val error = mapKtorThrowable(UnresolvedAddressException())
        assertEquals(ErrorCodes.DNS_FAIL, error.code)
    }

    @Test
    fun `connect exception maps to no internet`() = runBlocking {
        val error = mapKtorThrowable(ConnectException())
        assertEquals(ErrorCodes.NO_INTERNET, error.code)
    }

    @Test
    fun `socket timeout maps to timeout error`() = runBlocking {
        val error = mapKtorThrowable(SocketTimeoutException())
        assertEquals(ErrorCodes.TIMEOUT, error.code)
        assert(error is AppError.Timeout)
    }

    @Test
    fun `ssl exception maps to tls handshake security error`() = runBlocking {
        val error = mapKtorThrowable(SSLException("bad cert"))
        assertEquals(ErrorCodes.TLS_HANDSHAKE, error.code)
        assert(error is AppError.Security)
    }

    @Test
    fun `serialization exception maps to json parse error`() = runBlocking {
        val error = mapKtorThrowable(SerializationException("bad json"))
        assertEquals(ErrorCodes.JSON_PARSE, error.code)
        assert(error is AppError.Parsing)
    }

    @Test
    fun `unrecognized throwable maps to unknown error`() = runBlocking {
        val error = mapKtorThrowable(IllegalStateException("boom"))
        assertEquals(ErrorCodes.UNKNOWN, error.code)
    }

    @Test
    fun `cancellation exception is rethrown, not swallowed`() {
        assertThrows(CancellationException::class.java) {
            runBlocking { mapKtorThrowable(CancellationException("cancelled")) }
        }
    }
}
