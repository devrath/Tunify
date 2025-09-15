package com.istudio.tunify.core.player.playerblocks.managers.casting

interface CastPlayerManager {
    val isAvailable: Boolean
    val isPlaying: Boolean

    fun setMediaInfo(streamUrl: String, title: String, artworkUrl: String, artist: String)
    fun play()
    fun pause()
    fun resume()
    fun stop()
    fun setVolume(volume: Float)
    fun getVolume(): Float
    fun release()
    fun liveNow(): Boolean
    fun captionsOn(): Boolean
    fun readyAndPlaying(): Boolean
    fun isSameNetwork(): Boolean
    fun isSameStationPlaying(url: String): Boolean
    fun getCurrentlyPlayingMediaItemUrl(): String
    var onCastAvailable: () -> Unit
    var onCastUnavailable: () -> Unit
}
