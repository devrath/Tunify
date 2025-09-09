package com.istudio.tunify.features.radio.domain

import com.istudio.tunify.core.network.observers.NetworkMonitorImpl
import javax.inject.Inject

class ConnectivityUseCase @Inject constructor(
    private val connectivityObserver: NetworkMonitorImpl
) {
    operator fun invoke() = connectivityObserver.isConnected()
}