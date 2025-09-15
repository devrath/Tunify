package com.istudio.tunify.core.player.playerblocks.managers.strategy

import com.istudio.tunify.core.player.playerblocks.callbacks.PlayerState
import javax.inject.Inject

class PlayerStrategyContext @Inject constructor(
    private val deviceStrategy: DevicePlayerStrategy,
    private val castStrategy: CastPlayerStrategy,
) {
    private var currentStrategy: PlayerStrategy = deviceStrategy

    fun selectStrategy(preferCasting: Boolean = false): PlayerStrategy {
        // If user selects casting & casting is available -> use casting else use device
        currentStrategy = when {
            (preferCasting) && castStrategy.isAvailable -> castStrategy
            else -> deviceStrategy
        }
        return currentStrategy
    }

    fun getCurrentStrategy(): PlayerStrategy = currentStrategy

    fun isPlaying() = deviceStrategy.isPlaying() || castStrategy.isPlaying()

    fun isCastingInSameNetwork() = castStrategy.isCastingSameNetwork()

    fun isCasting() = castStrategy.isPlaying()

    fun isCastingAvailable() = castStrategy.isAvailable

    fun isRadioInstantiated() = deviceStrategy.isInitilized()

    fun setMediaInfoForCasting(streamUrl: String, title: String, artworkUrl: String, artist: String){
        castStrategy.isCastingSameNetwork()
    }

    suspend fun initializeDeviceController(
        onStateChanged: (Boolean, Boolean) -> Unit,
        onPlayerStateChanged: (PlayerState) -> Unit
    ) {
        deviceStrategy.initializeController(onStateChanged, onPlayerStateChanged)
    }

    fun initializeCastCallbacks(
        onCastAvailable: () -> Unit,
        onCastUnavailable: () -> Unit
    ) {
        castStrategy.setCastAvailabilityCallbacks(onCastAvailable, onCastUnavailable)
    }
}