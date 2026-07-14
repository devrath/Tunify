package com.istudio.tunify.core.network.models

import kotlinx.serialization.Serializable

/**
 * Shared response shape for the Radio Browser station actions:
 * voting for a station ("/vote/{uuid}") and registering a listen
 * click ("/url/{uuid}").
 */
@Serializable
data class StationActionResponseDto(
    val ok: Boolean = false,
    val message: String = ""
)
