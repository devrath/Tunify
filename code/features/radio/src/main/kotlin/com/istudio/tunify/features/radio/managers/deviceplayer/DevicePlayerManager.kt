package com.istudio.tunify.features.radio.managers.deviceplayer

import androidx.media3.session.MediaController

interface DevicePlayerManager {
    suspend fun initializeController(onStateChanged: (MediaController, Boolean, Boolean) -> Unit): MediaController
    fun play(mediaItemUrl: String, isLive: Boolean)
    fun pause()
    fun stop()
    fun setVolume(volume: Float)
    fun isPlaying(): Boolean
}