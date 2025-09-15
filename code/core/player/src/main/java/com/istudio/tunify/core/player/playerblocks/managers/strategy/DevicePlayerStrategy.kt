package com.istudio.tunify.core.player.playerblocks.managers.strategy

import com.istudio.tunify.core.player.playerblocks.callbacks.PlaybackErrorHandler
import com.istudio.tunify.core.player.playerblocks.callbacks.PlayerState
import com.istudio.tunify.core.player.playerblocks.managers.deviceplayer.DevicePlayerManager
import javax.inject.Inject

class DevicePlayerStrategy @Inject constructor(
    private val devicePlayerManager: DevicePlayerManager,
    private val errorHandler: PlaybackErrorHandler
) : PlayerStrategy {

    override val isAvailable: Boolean
        get() = devicePlayerManager.isInitialized()

    override fun getCurrentlyPlayingMediaItemUrl(): String {
        return devicePlayerManager.getCurrentlyPlayingMediaItemUrl()?:""
    }

    override fun play(title: String, artWork: String, mediaItemUrl: String, isLive: Boolean) {
        try {
            devicePlayerManager.play(
                title = title,
                artWork = artWork,
                mediaItemUrl = mediaItemUrl,
                isLive = isLive
            )
        } catch (e: Exception) {
            //errorHandler.handleError(e)
            throw e
        }
    }

    override fun pause() {
        devicePlayerManager.pause()
    }

    override fun stop() {
        devicePlayerManager.stop()
    }

    override fun setVolume(volume: Float) {
        devicePlayerManager.setVolume(volume)
    }

    override fun readyAndPlaying() = devicePlayerManager.readyAndPlaying()

    override fun isPlaying() = devicePlayerManager.isPlaying()

    override fun getVolume() = devicePlayerManager.getVolume()

    override fun captionsOn() = devicePlayerManager.captionsOn()

    override fun liveNow() =  devicePlayerManager.liveNow()

    override fun isSameStationPlaying(url: String) = devicePlayerManager.isSameStationPlaying(url)

    fun isInitilized() = devicePlayerManager.isInitialized()

    override suspend fun initializeController(
        onStateChanged: (Boolean, Boolean) -> Unit,
        onPlayerStateChanged: (PlayerState) -> Unit
    ) {
        devicePlayerManager.initializeController(onStateChanged, onPlayerStateChanged)
    }

    override fun setCastAvailabilityCallbacks(
        onCastAvailable: () -> Unit,
        onCastUnavailable: () -> Unit
    ) {
        // Device strategy doesn't handle cast callbacks, so these can be empty
    }

}