package com.istudio.tunify.features.radio.managers.deviceplayer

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

class DevicePlayerManagerImpl @Inject constructor(
    private val sessionController: VideoMediaController,
): DevicePlayerManager {

    private var mediaController: MediaController? = null

    override suspend fun initializeController(
        onStateChanged: (MediaController, Boolean, Boolean) -> Unit
    ): MediaController {
        return withContext(Dispatchers.Main) {
            val controller = sessionController.initialize()
            controller.addListener(
                PlayerStateListener(controller) { _ ->
                    val isLive = controller.isCurrentMediaItemLive && controller.isCurrentMediaItemDynamic
                    onStateChanged(controller, controller.isPlaying, isLive)
                }
            )
            mediaController = controller
            controller
        }
    }

    @OptIn(UnstableApi::class)
    override fun play(mediaItemUrl: String, isLive: Boolean) {
        val mediaItem = MediaItem.Builder()
            .setUri(mediaItemUrl)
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
}
