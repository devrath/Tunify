package com.istudio.tunify.core.player.playerblocks.managers.deviceplayer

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
    fun getVolume(): Float
    fun isPlaying(): Boolean
    fun isInitialized(): Boolean
    fun readyAndPlaying(): Boolean
    fun liveNow(): Boolean
    fun captionsOn(): Boolean
    fun isSameStationPlaying(url: String): Boolean
    fun isSameMediaCurrentlyPlaying(mediaItemUrl: String): Boolean
    fun controller(): MediaController?
    fun getCurrentlyPlayingMediaItemUrl(): String?
}