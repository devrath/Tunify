package com.istudio.tunify.core.player.playerblocks.network

import kotlinx.coroutines.flow.Flow

interface NetworkMonitor {
    fun isConnected(): Boolean
    val isOnline: Flow<Boolean>
}