package com.istudio.tunify.features.radio.managers.casting

import android.content.Context
import androidx.core.net.toUri
import androidx.media3.cast.CastPlayer
import androidx.media3.cast.SessionAvailabilityListener
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.util.UnstableApi
import com.google.android.gms.cast.framework.CastContext
import com.istudio.tunify.core.model.RadioStation
import com.istudio.tunify.core.player.Constants.areSupportedMimeTypes
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

@UnstableApi
class CastPlayerManagerImpl @Inject constructor(
    @ApplicationContext private val context: Context
): CastPlayerManager {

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
}