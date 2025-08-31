package com.istudio.tunify.core.common.error

sealed interface AppError {
    val code: String           // Stable internal code for analytics/support
    val userMessage: String    // UI-friendly message
    val cause: Throwable? get() = null
    val httpStatus: Int? get() = null

    data class Network(
        override val code: String,
        override val userMessage: String,
        override val cause: Throwable? = null
    ) : AppError

    data class ClientHttp(
        override val code: String,
        override val userMessage: String,
        override val httpStatus: Int,
        val rawBody: String? = null,
        override val cause: Throwable? = null
    ) : AppError

    data class ServerHttp(
        override val code: String,
        override val userMessage: String,
        override val httpStatus: Int,
        val rawBody: String? = null,
        override val cause: Throwable? = null
    ) : AppError

    data class Timeout(
        override val code: String,
        override val userMessage: String,
        override val cause: Throwable? = null
    ) : AppError

    data class Parsing(
        override val code: String,
        override val userMessage: String,
        override val cause: Throwable? = null
    ) : AppError

    data class Security(
        override val code: String,
        override val userMessage: String,
        override val cause: Throwable? = null
    ) : AppError

    data class Unknown(
        override val code: String,
        override val userMessage: String,
        override val cause: Throwable? = null
    ) : AppError
}