package com.istudio.tunify.features.radio.data.mappers

import com.istudio.tunify.core.model.Tag
import com.istudio.tunify.core.network.models.TagDto

/**
 * Mapping the network object to the local object for displaying in the UI
 */
fun TagDto.toDomain(): Tag = Tag(
    name = this.name,
    stationCount = this.stationCount
)
