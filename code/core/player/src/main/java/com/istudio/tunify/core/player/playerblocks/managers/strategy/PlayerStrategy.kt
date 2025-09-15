package com.istudio.tunify.core.player.playerblocks.managers.strategy

import com.istudio.tunify.core.player.playerblocks.callbacks.PlayerState

interface PlayerStrategy {
    fun play(title: String, artWork: String, mediaItemUrl: String, isLive: Boolean)
    fun pause()
    fun stop()
    fun setVolume(volume: Float)
    fun isPlaying(): Boolean
    fun getVolume(): Float
    fun liveNow(): Boolean
    fun captionsOn(): Boolean
    fun readyAndPlaying(): Boolean
    fun isSameStationPlaying(url: String): Boolean
    val isAvailable: Boolean
    fun getCurrentlyPlayingMediaItemUrl(): String
    suspend fun initializeController(
        onStateChanged: (Boolean, Boolean) -> Unit,
        onPlayerStateChanged: (PlayerState) -> Unit
    )
    fun setCastAvailabilityCallbacks(
        onCastAvailable: () -> Unit,
        onCastUnavailable: () -> Unit
    )
}