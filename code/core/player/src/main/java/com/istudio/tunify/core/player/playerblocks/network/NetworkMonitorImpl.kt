package com.istudio.tunify.core.player.playerblocks.network

import android.Manifest
import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import androidx.annotation.RequiresPermission
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged
import javax.inject.Inject

class NetworkMonitorImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : NetworkMonitor {

    @RequiresPermission(Manifest.permission.ACCESS_NETWORK_STATE)
    override fun isConnected(): Boolean {
        // Fetches the system service that knows about networks and their capabilities.
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        return cm?.activeNetwork?.let { network ->
            val capabilities = cm.getNetworkCapabilities(network)
            capabilities?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true
        } ?: false
    }

    @RequiresPermission(Manifest.permission.ACCESS_NETWORK_STATE)
    override val isOnline: Flow<Boolean> = callbackFlow {
        // Fetches the system service that knows about networks and their capabilities.
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

        fun current(): Boolean = runCatching { isConnected() }.getOrDefault(false)

        // Emit initial status
        trySend(current())

        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                // onAvailable: A default network became available → re-evaluate and emit.
                trySend(current())
            }

            override fun onLost(network: Network) {
                // onLost: The default network was lost → emit false immediately.
                trySend(false)
            }

            override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) {
                // onCapabilitiesChanged: Same network but capabilities changed (e.g., Wi-Fi connected but captive portal cleared)
                val hasInternet = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                val isValidated = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
                trySend(hasInternet && isValidated)
            }
        }

        // Best signal of the “active” default network since API 24
        cm.registerDefaultNetworkCallback(callback)
        // Runs when the collector cancels or the flow completes, preventing callback leaks.
        awaitClose { runCatching { cm.unregisterNetworkCallback(callback) } }
    }
        .distinctUntilChanged() // ensures consumers only get changes (true→false→true), not duplicates.
        .conflate() // drops intermediate rapid updates if the collector is slow (you only care about the latest state).
}