package com.istudio.tunify.features.radio.managers.deviceplayer

import androidx.media3.session.MediaController
import com.istudio.tunify.core.player.playerblocks.callbacks.PlayerState

interface DevicePlayerManager {
    suspend fun initializeController(
        onStateChanged: (Boolean, Boolean) -> Unit,
        onPlayerStateChanged: (PlayerState) -> Unit
    ): MediaController
    fun play(
        title: String,
        artWork: String,
        mediaItemUrl: String,
        isLive: Boolean
    )
    fun pause()
    fun stop()
    fun setVolume(volume: Float)
    fun isPlaying(): Boolean
    fun isInitialized(): Boolean
    fun isSameMediaCurrentlyPlaying(mediaItemUrl: String): Boolean
    fun controller(): MediaController?
}