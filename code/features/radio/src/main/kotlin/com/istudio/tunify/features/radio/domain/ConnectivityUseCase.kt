package com.istudio.tunify.features.radio.domain

import com.istudio.tunify.core.player.playerblocks.network.NetworkMonitor
import javax.inject.Inject

class ConnectivityUseCase @Inject constructor(
    private val networkMonitor: NetworkMonitor
) {
    operator fun invoke() = networkMonitor.isConnected()
}