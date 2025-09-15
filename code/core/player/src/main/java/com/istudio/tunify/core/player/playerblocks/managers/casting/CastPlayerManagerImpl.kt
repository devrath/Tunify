package com.istudio.tunify.core.player.playerblocks.managers.casting

import android.annotation.SuppressLint
import android.content.Context
import android.net.wifi.WifiInfo
import android.net.wifi.WifiManager
import androidx.core.net.toUri
import androidx.media3.cast.CastPlayer
import androidx.media3.cast.SessionAvailabilityListener
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.util.UnstableApi
import com.google.android.gms.cast.framework.CastContext
import com.google.android.gms.cast.framework.CastSession
import com.istudio.tunify.core.player.Constants.areSupportedMimeTypes
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

@UnstableApi
class CastPlayerManagerImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : CastPlayerManager {

    override var onCastAvailable: () -> Unit = {}
    override var onCastUnavailable: () -> Unit = {}

    private val castPlayer by lazy { CastPlayer(CastContext.getSharedInstance(context)) }

    private var currentStreamUrl: String = ""
    private var currentTitle: String = ""
    private var currentArtworkUrl: String = ""
    private var currentArtist: String = ""

    init {
        castPlayer.setSessionAvailabilityListener(object : SessionAvailabilityListener {
            override fun onCastSessionAvailable() {
                onCastAvailable()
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

    override fun setMediaInfo(streamUrl: String, title: String, artworkUrl: String, artist: String) {
        currentStreamUrl = streamUrl
        currentTitle = title
        currentArtworkUrl = artworkUrl
        currentArtist = artist
    }

    override fun play() {
        val mediaItem = buildMediaItem(currentStreamUrl, currentTitle, currentArtworkUrl, currentArtist)
        castPlayer.setMediaItem(mediaItem)
        castPlayer.prepare()
        castPlayer.play()
    }

    override fun pause() {
        castPlayer.pause()
    }

    override fun resume() {
        castPlayer.play()
    }

    override fun stop() {
        castPlayer.pause()
        castPlayer.stop()
    }

    override fun setVolume(volume: Float) {
        castPlayer.volume = volume
    }

    override fun getVolume() = castPlayer.volume

    override fun release() {
        castPlayer.release()
    }

    override fun readyAndPlaying() = castPlayer.isPlaying

    override fun isSameNetwork(): Boolean {
        val castSession = getCastSession()
        val localIp = getLocalDeviceIp()
        val castDeviceIp = castSession?.castDevice?.inetAddress?.hostAddress
        return localIp == castDeviceIp
    }

    override fun isSameStationPlaying(url: String): Boolean {
        val currentPlayingUrl = getCurrentlyPlayingMediaItemUrl()
        return urlsEqual(currentPlayingUrl, url)
    }

    override fun liveNow() = castPlayer.isCurrentMediaItemLive && castPlayer.isCurrentMediaItemDynamic

    override fun captionsOn() = castPlayer.currentTracks.groups.any { it.isSelected && it.type == C.TRACK_TYPE_TEXT }

    override fun getCurrentlyPlayingMediaItemUrl(): String {
        return castPlayer.currentMediaItem?.localConfiguration?.uri?.toString() ?: ""
    }

    private fun urlsEqual(a: String?, b: String?): Boolean {
        if (a.isNullOrBlank() || b.isNullOrBlank()) return false
        return a.trim().removeSuffix("/").equals(b.trim().removeSuffix("/"), ignoreCase = true)
    }

    private fun buildMediaItem(streamUrl: String, title: String, artworkUrl: String, artist: String): MediaItem {
        val mimeType = areSupportedMimeTypes(streamUrl)
        return MediaItem.Builder()
            .setUri(streamUrl)
            .setMimeType(mimeType)
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(title)
                    .setArtworkUri(artworkUrl.toUri())
                    .setArtist(artist)
                    .build()
            ).build()
    }

    private fun getCastSession(): CastSession? {
        val sessionManager = CastContext.getSharedInstance(context).sessionManager
        return sessionManager.currentCastSession
    }

    @SuppressLint("ServiceCast")
    private fun getLocalDeviceIp(): String? {
        val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
        val connectionInfo: WifiInfo = wifiManager.connectionInfo
        val ip = connectionInfo.ipAddress
        return intToIp(ip)
    }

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