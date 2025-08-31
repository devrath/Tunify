package com.istudio.tunify.core.common.error

object ErrorCodes {
    // Network/Connectivity
    const val NO_INTERNET        = "TUN-NET-001"
    const val DNS_FAIL           = "TUN-NET-002"
    const val TLS_HANDSHAKE      = "TUN-NET-003"
    const val TIMEOUT            = "TUN-NET-004"

    // HTTP
    const val HTTP_401           = "TUN-HTTP-401"
    const val HTTP_403           = "TUN-HTTP-403"
    const val HTTP_404           = "TUN-HTTP-404"
    const val HTTP_429           = "TUN-HTTP-429"
    const val HTTP_4XX           = "TUN-HTTP-4XX"
    const val HTTP_5XX           = "TUN-HTTP-5XX"

    // Data/Parsing
    const val JSON_PARSE         = "TUN-DATA-001"

    // Generic
    const val UNKNOWN            = "TUN-UNK-001"
}