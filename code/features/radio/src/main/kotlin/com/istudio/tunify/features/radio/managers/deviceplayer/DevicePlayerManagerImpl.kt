package com.istudio.tunify.features.radio.managers.deviceplayer

import android.net.Uri
import androidx.annotation.OptIn
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaController
import com.istudio.tunify.core.player.Constants.areSupportedMimeTypes
import com.istudio.tunify.core.player.playerblocks.callbacks.PlayerStateListener
import com.istudio.tunify.core.player.playerblocks.controllers.VideoMediaController
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import androidx.media3.common.MediaMetadata
import androidx.core.net.toUri
import com.istudio.tunify.core.player.playerblocks.callbacks.PlayerState
import com.istudio.tunify.core.player.playerblocks.network.NetworkMonitor

class DevicePlayerManagerImpl @Inject constructor(
    private val sessionController: VideoMediaController,
    private val networkMonitor: NetworkMonitor,
): DevicePlayerManager {

    private var mediaController: MediaController? = null

    override suspend fun initializeController(
        onStateChanged: (Boolean, Boolean) -> Unit,
        onPlayerStateChanged: (PlayerState) -> Unit
    ): MediaController {
        return withContext(Dispatchers.Main) {
            // Called the session controller to initialise the session and return the media controller
            val controller = sessionController.initialize()
            // Set a listener and pass the controller to the variable along with the onStateChanged callback
            controller.addListener(
                PlayerStateListener(controller,networkMonitor) { state ->
                    val isLive = controller.isCurrentMediaItemLive && controller.isCurrentMediaItemDynamic
                    onStateChanged(controller.isPlaying, isLive)
                    onPlayerStateChanged(state)
                }
            )
            // Save the controller reference locally to manipulate it
            mediaController = controller
            // Return the controller reference to the caller
            controller
        }
    }

    @OptIn(UnstableApi::class)
    override fun play(
        title: String,
        artWork: String,
        mediaItemUrl: String,
        isLive: Boolean
    ) {
        val mediaMetadata = MediaMetadata.Builder()
            .setTitle(title)
            .setArtworkUri(artWork.toUri())
            .build()
        val mediaItem = MediaItem.Builder()
            .setUri(mediaItemUrl)
            .setMediaMetadata(mediaMetadata)
            .setMimeType(areSupportedMimeTypes(mediaItemUrl))
            .build()

        mediaController?.apply {
            setMediaItem(mediaItem)
            prepare()
            play()
            if (isLive) seekToDefaultPosition()
        }
    }

    override fun pause() {
        mediaController?.pause()
    }

    override fun stop() {
        mediaController?.release()
    }

    override fun setVolume(volume: Float) {
        mediaController?.volume = volume
    }

    override fun isPlaying(): Boolean {
        return mediaController?.isPlaying == true
    }

    override fun isInitialized() = mediaController != null

    override fun isSameMediaCurrentlyPlaying(mediaItemUrl: String): Boolean {
        val currentlyPlayingUrl = mediaController?.currentMediaItem?.localConfiguration?.uri.toString()
        return urlsEqual(currentlyPlayingUrl,mediaItemUrl)
    }

    override fun controller() = mediaController

    private fun urlsEqual(a: String?, b: String?): Boolean {
        if (a.isNullOrBlank() || b.isNullOrBlank()) return false
        return a.trim().removeSuffix("/") .equals(b.trim().removeSuffix("/"), ignoreCase = true)
    }

    private fun playerStateListener(
        controller: MediaController,
        networkMonitor: NetworkMonitor,
        onStateChanged: (Boolean, Boolean) -> Unit
    ) = PlayerStateListener(controller,networkMonitor) { _ ->
        // Check if the current media item is live and dynamic
        val isLive = controller.isCurrentMediaItemLive && controller.isCurrentMediaItemDynamic
        // Notify the caller of the current state
        onStateChanged(controller.isPlaying, isLive)
    }
}
