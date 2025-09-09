package com.istudio.tunify.core.network.observers

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.Build
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Simple singleton to check and observe connectivity.
 * Call Connectivity.init(appContext) once (e.g., in Application or via Hilt module below).
 */
object NetworkMonitorImpl {

    private lateinit var cm: ConnectivityManager
    private var initialized = false

    private val _isOnline = MutableStateFlow(false)
    /** Hot state: true when internet is available & validated. */
    val isOnline: StateFlow<Boolean> = _isOnline

    /** One-shot check; requires init() OR pass a context to checkNow(). */
    fun isConnected(): Boolean = _isOnline.value

    /** Initialize and start listening to changes (idempotent). */
    fun init(context: Context) {
        if (initialized) return
        cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        _isOnline.value = currentStatus()

        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()

        cm.registerNetworkCallback(request, object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                _isOnline.value = true
            }
            override fun onLost(network: Network) {
                _isOnline.value = currentStatus()
            }
            override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) {
                _isOnline.value = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                        (caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED))
            }
            override fun onUnavailable() {
                _isOnline.value = false
            }
        })
        initialized = true
    }

    /** One-shot check that DOES NOT require init (uses given Context). */
    fun checkNow(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        return currentStatus(cm)
    }

    // ----- internals -----
    private fun currentStatus(): Boolean = currentStatus(cm)

    private fun currentStatus(cm: ConnectivityManager): Boolean {
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        val hasInternet = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        val validatedOk = Build.VERSION.SDK_INT < Build.VERSION_CODES.M ||
                caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        return hasInternet && validatedOk
    }
}