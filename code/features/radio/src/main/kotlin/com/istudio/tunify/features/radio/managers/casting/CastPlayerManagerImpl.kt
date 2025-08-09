package com.istudio.tunify.features.radio.managers.casting

import android.annotation.SuppressLint
import android.content.Context
import android.net.wifi.WifiInfo
import android.net.wifi.WifiManager
import androidx.core.net.toUri
import androidx.media3.cast.CastPlayer
import androidx.media3.cast.SessionAvailabilityListener
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.util.UnstableApi
import com.google.android.gms.cast.framework.CastContext
import com.google.android.gms.cast.framework.CastSession
import com.istudio.tunify.core.model.RadioStation
import com.istudio.tunify.core.player.Constants.areSupportedMimeTypes
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

@UnstableApi
class CastPlayerManagerImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : CastPlayerManager {

    override var onCastAvailable: (RadioStation) -> Unit = {}
    override var onCastUnavailable: () -> Unit = {}

    private val castPlayer by lazy { CastPlayer(CastContext.getSharedInstance(context)) }

    private var currentRadioStation: RadioStation? = null

    init {
        castPlayer.setSessionAvailabilityListener(object : SessionAvailabilityListener {
            override fun onCastSessionAvailable() {
                currentRadioStation?.let(onCastAvailable)
            }

            override fun onCastSessionUnavailable() {
                onCastUnavailable()
            }
        })
    }

    override val isAvailable: Boolean
        get() = castPlayer.isCastSessionAvailable

    override val isPlaying: Boolean
        get() = castPlayer.isPlaying

    override fun setRadioStation(station: RadioStation) {
        currentRadioStation = station
    }

    override fun play(station: RadioStation) {
        currentRadioStation = station
        castPlayer.setMediaItem(buildMediaItem(station))
        castPlayer.prepare()
        castPlayer.play()
    }

    override fun pause() {
        castPlayer.pause()
    }

    override fun resume() {
        castPlayer.play()
    }

    override fun setVolume(volume: Float) {
        castPlayer.volume = volume
    }

    override fun release() {
        castPlayer.release()
    }

    // This function checks if the device and cast player are on the same network
    override fun isSameNetwork(): Boolean {
        val castSession = getCastSession()
        val localIp = getLocalDeviceIp()

        // Cast player session may not be available at the time
        val castDeviceIp = castSession?.castDevice?.inetAddress?.hostAddress

        // Compare local IP and cast device IP (both are Strings now)
        return localIp == castDeviceIp
    }

    private fun buildMediaItem(station: RadioStation): MediaItem {
        val mimeType = areSupportedMimeTypes(station.streamUrl)
        return MediaItem.Builder()
            .setUri(station.streamUrl)
            .setMimeType(mimeType)
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(station.name)
                    .setArtworkUri(station.favicon.toUri())
                    .setArtist(station.country)
                    .build()
            ).build()
    }

    // Get the current CastSession from CastContext
    private fun getCastSession(): CastSession? {
        val sessionManager = CastContext.getSharedInstance(context).sessionManager
        return sessionManager.currentCastSession
    }

    // Get the local device's IP address
    @SuppressLint("ServiceCast")
    private fun getLocalDeviceIp(): String? {
        val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
        val connectionInfo: WifiInfo = wifiManager.connectionInfo
        val ip = connectionInfo.ipAddress
        return intToIp(ip)
    }

    // Convert IP address from int to string format
    @SuppressLint("DefaultLocale")
    private fun intToIp(ipInt: Int): String {
        return String.format(
            "%d.%d.%d.%d",
            (ipInt and 0xFF),
            (ipInt shr 8 and 0xFF),
            (ipInt shr 16 and 0xFF),
            (ipInt shr 24 and 0xFF)
        )
    }
}