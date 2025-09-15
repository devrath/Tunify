package com.istudio.tunify.core.player.playerblocks.managers.strategy

import com.istudio.tunify.core.player.playerblocks.callbacks.PlaybackErrorHandler
import com.istudio.tunify.core.player.playerblocks.callbacks.PlayerState
import com.istudio.tunify.core.player.playerblocks.managers.casting.CastPlayerManager
import javax.inject.Inject

class CastPlayerStrategy @Inject constructor(
    private val castPlayerManager: CastPlayerManager,
    private val errorHandler: PlaybackErrorHandler
) : PlayerStrategy {

    // Our strategy is based on whether the cast-player is available or not
    override val isAvailable: Boolean
        get() = castPlayerManager.isAvailable

    override fun getCurrentlyPlayingMediaItemUrl(): String {
        return castPlayerManager.getCurrentlyPlayingMediaItemUrl()
    }

    override fun play(title: String, artWork: String, mediaItemUrl: String, isLive: Boolean) {
        castPlayerManager.play()
    }

    override fun pause() {
        castPlayerManager.pause()
    }

    override fun stop() {
        castPlayerManager.stop()
    }

    override fun setVolume(volume: Float) {
        castPlayerManager.setVolume(volume)
    }

    override fun liveNow() =  castPlayerManager.liveNow()

    override fun captionsOn() = castPlayerManager.captionsOn()

    override fun isPlaying() = castPlayerManager.isPlaying

    override fun getVolume() = castPlayerManager.getVolume()

    override fun readyAndPlaying() = castPlayerManager.readyAndPlaying()

    override fun isSameStationPlaying(url: String) = castPlayerManager.isSameStationPlaying(url)

    fun isCastingSameNetwork() = castPlayerManager.isSameNetwork()

    fun setMediaInfoForCasting(streamUrl: String, title: String, artworkUrl: String, artist: String){
        castPlayerManager.setMediaInfo(streamUrl,title,artworkUrl,artist)
    }

    override suspend fun initializeController(
        onStateChanged: (Boolean, Boolean) -> Unit,
        onPlayerStateChanged: (PlayerState) -> Unit
    ) {
        // Cast strategy might not need this, or could handle it differently
        // For now, we'll leave it empty since casting initialization is different
    }

    override fun setCastAvailabilityCallbacks(
        onCastAvailable: () -> Unit,
        onCastUnavailable: () -> Unit
    ) {
        castPlayerManager.onCastAvailable = onCastAvailable
        castPlayerManager.onCastUnavailable = onCastUnavailable
    }
}