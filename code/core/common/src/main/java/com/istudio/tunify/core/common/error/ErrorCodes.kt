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

    // 3xx (rarely thrown; kept generic)
    const val HTTP_3XX            = "TUN-HTTP-3XX"

    // 4xx specifics
    const val HTTP_400            = "TUN-HTTP-400"
    const val HTTP_402            = "TUN-HTTP-402"
    const val HTTP_405            = "TUN-HTTP-405"
    const val HTTP_406            = "TUN-HTTP-406"
    const val HTTP_407            = "TUN-HTTP-407"
    const val HTTP_408            = "TUN-HTTP-408"
    const val HTTP_409            = "TUN-HTTP-409"
    const val HTTP_410            = "TUN-HTTP-410"
    const val HTTP_411            = "TUN-HTTP-411"
    const val HTTP_412            = "TUN-HTTP-412"
    const val HTTP_413            = "TUN-HTTP-413"
    const val HTTP_414            = "TUN-HTTP-414"
    const val HTTP_415            = "TUN-HTTP-415"
    const val HTTP_416            = "TUN-HTTP-416"
    const val HTTP_417            = "TUN-HTTP-417"
    const val HTTP_422            = "TUN-HTTP-422"
    const val HTTP_423            = "TUN-HTTP-423"
    const val HTTP_424            = "TUN-HTTP-424"
    const val HTTP_425            = "TUN-HTTP-425"
    const val HTTP_426            = "TUN-HTTP-426"
    const val HTTP_431            = "TUN-HTTP-431"

    // 5xx specifics
    const val HTTP_500            = "TUN-HTTP-500"
    const val HTTP_501            = "TUN-HTTP-501"
    const val HTTP_502            = "TUN-HTTP-502"
    const val HTTP_503            = "TUN-HTTP-503"
    const val HTTP_504            = "TUN-HTTP-504"
    const val HTTP_505            = "TUN-HTTP-505"
    const val HTTP_506            = "TUN-HTTP-506"
    const val HTTP_507            = "TUN-HTTP-507"
}