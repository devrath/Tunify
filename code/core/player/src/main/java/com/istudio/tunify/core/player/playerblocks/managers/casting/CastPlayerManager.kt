package com.istudio.tunify.core.player.playerblocks.managers.casting

interface CastPlayerManager {
    val isAvailable: Boolean
    val isPlaying: Boolean

    fun setMediaInfo(streamUrl: String, title: String, artworkUrl: String, artist: String)
    fun play()
    fun pause()
    fun resume()
    fun setVolume(volume: Float)
    fun release()
    fun isSameNetwork(): Boolean

    var onCastAvailable: () -> Unit
    var onCastUnavailable: () -> Unit
}
