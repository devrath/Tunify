package com.istudio.tunify.core.network.client

import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.engine.cio.endpoint
import io.ktor.client.plugins.*
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.*
import io.ktor.client.request.header
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json
import com.istudio.tunify.core.network.BuildConfig
import java.io.IOException

object KtorHttpClient {
    fun create(): HttpClient {
        return HttpClient(CIO) {

            engine {
                // Total request-level timeout enforced by the engine
                requestTimeout = 60_000

                endpoint {
                    connectAttempts = 3
                    connectTimeout = 10_000
                    keepAliveTime = 5_000
                    pipelineMaxSize = 20
                    maxConnectionsPerRoute = 100
                }
            }

            install(DefaultRequest) {
                header(HttpHeaders.ContentType, ContentType.Application.Json)
                header(HttpHeaders.Accept, ContentType.Application.Json)
            }

            install(HttpTimeout) {
                requestTimeoutMillis = 90_000
                connectTimeoutMillis = 90_000
                socketTimeoutMillis = 90_000
            }

            install(HttpRequestRetry) {
                maxRetries = 3
                retryIf { _, response -> response.status.value in 500..599 }
                retryOnExceptionIf { _, cause ->
                    cause is HttpRequestTimeoutException || cause is IOException
                }
                exponentialDelay(base = 500.0, maxDelayMs = 5_000)
            }

            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys = true
                    isLenient = true
                    prettyPrint = false
                })
            }

            install(Logging) {
                logger = Logger.DEFAULT
                level = if (BuildConfig.DEBUG) LogLevel.ALL else LogLevel.NONE
            }
        }
    }
}