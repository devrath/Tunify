package com.istudio.tunify.features.radio.managers.deviceplayer

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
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
import androidx.media3.common.C
import androidx.media3.common.Player
import com.istudio.tunify.core.player.playerblocks.callbacks.PlayerState
import com.istudio.tunify.core.player.playerblocks.network.NetworkMonitor
import com.istudio.tunify.features.radio.R
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.ByteArrayOutputStream
import java.nio.ByteBuffer

class DevicePlayerManagerImpl @Inject constructor(
    private val sessionController: VideoMediaController,
    private val networkMonitor: NetworkMonitor,
    @ApplicationContext private val context: Context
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

    private fun bitmapToByteArray(bitmap: Bitmap): ByteArray {
        val stream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
        return stream.toByteArray()
    }

    @OptIn(UnstableApi::class)
    override fun play(
        title: String,
        artWork: String,
        mediaItemUrl: String,
        isLive: Boolean
    ) {

        val defaultArtwork = BitmapFactory.decodeResource(
            context.resources,
            com.istudio.tunify.core.presentation.designsystem.R.mipmap.ic_launcher
        )

        val mediaMetadata = MediaMetadata.Builder()
            .setTitle(title)
            .setArtworkData(
                bitmapToByteArray(defaultArtwork),
                MediaMetadata.PICTURE_TYPE_FRONT_COVER
            )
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
        val controller = mediaController?: return
        controller.pause()
        controller.stop()
    }

    override fun setVolume(volume: Float) {
        mediaController?.volume = volume
    }

    override fun getVolume() = mediaController?.volume ?: 0.0f

    override fun isPlaying(): Boolean {
        return mediaController?.isPlaying == true
    }

    override fun isInitialized() = mediaController != null

    override fun readyAndPlaying(): Boolean {
        return (controller()?.isPlaying == true) && (controller()?.playbackState == Player.STATE_READY)
    }

    override fun liveNow(): Boolean {
        return (controller()?.isCurrentMediaItemLive == true) && (controller()?.isCurrentMediaItemDynamic == true)
    }

    override fun captionsOn(): Boolean {
        val controller = controller()
        return when {
            controller!=null -> controller.currentTracks.groups.any { it.isSelected && it.type == C.TRACK_TYPE_TEXT }
            else -> false
        }
    }

    override fun isSameStationPlaying(url: String): Boolean {
        val controller = controller()
        return if(controller!=null){
            val currentPlayingMediaUrl = controller.currentMediaItem?.localConfiguration?.uri.toString()
            url == currentPlayingMediaUrl
        }else{
            false
        }
    }

    override fun isSameMediaCurrentlyPlaying(mediaItemUrl: String): Boolean {
        val currentlyPlayingUrl = mediaController?.currentMediaItem?.localConfiguration?.uri.toString()
        return urlsEqual(currentlyPlayingUrl,mediaItemUrl)
    }

    override fun controller() = mediaController

    override fun getCurrentlyPlayingMediaItemUrl() = mediaController?.currentMediaItem?.localConfiguration?.uri.toString()

    private fun urlsEqual(a: String?, b: String?): Boolean {
        if (a.isNullOrBlank() || b.isNullOrBlank()) return false
        return a.trim().removeSuffix("/") .equals(b.trim().removeSuffix("/"), ignoreCase = true)
    }
}
