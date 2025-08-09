package com.istudio.tunify.features.radio.managers.casting

import com.istudio.tunify.core.model.RadioStation

interface CastPlayerManager {
    val isAvailable: Boolean
    val isPlaying: Boolean

    fun setRadioStation(station: RadioStation)
    fun play(station: RadioStation)
    fun pause()
    fun resume()
    fun setVolume(volume: Float)
    fun release()
    fun isSameNetwork(): Boolean

    var onCastAvailable: (RadioStation) -> Unit
    var onCastUnavailable: () -> Unit
}
