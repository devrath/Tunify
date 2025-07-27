package com.istudio.tunify.features.radio.presentation.screens.player

import android.content.Context
import androidx.annotation.OptIn
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.MimeTypes
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaController
import com.istudio.tunify.core.model.RadioStation
import com.istudio.tunify.core.player.playerblocks.callbacks.PlaybackErrorHandler
import com.istudio.tunify.core.player.playerblocks.callbacks.PlayerState
import com.istudio.tunify.core.player.playerblocks.callbacks.PlayerStateListener
import com.istudio.tunify.core.player.playerblocks.controllers.VideoMediaController
import com.istudio.tunify.core.player.playerblocks.controllers.VideoPlaybackController
import com.istudio.tunify.core.player.playerblocks.network.NetworkMonitor
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PlayerViewModel @Inject constructor(
    private val sessionController: VideoMediaController,
    private val playbackController: VideoPlaybackController,
    private val errorHandler: PlaybackErrorHandler,
    private val networkMonitor: NetworkMonitor,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(PlayerUiState())
    val uiState: StateFlow<PlayerUiState> = _uiState.asStateFlow()

    init {
        errorHandler.apply {
            onMaxRetryReached = {
                //fallbackToNextSource()
            }
            noConnectivity = {
                noConnectivityEnvironment()
            }
        }
        initializePlayer()
    }

    override fun onCleared() {
        pauseVideo()
        stopVideo()
        super.onCleared()
    }

    /**
     * We set the radio Station here
     */
    fun setRadioStation(radioStation: RadioStation) {
        _uiState.update { state -> state.copy(radioStation = radioStation) }
    }

    fun onPlayPauseToggle() {
        _uiState.value.controller?.let {
            if (it.isPlaying) {
                it.pause()
                _uiState.update { state -> state.copy(isPlaying = false) }
            } else {
                it.play()
                _uiState.update { state -> state.copy(isPlaying = true) }
            }
        }
    }

    fun onVolumeChange(volume: Float) {
        _uiState.update { it.copy(volume = volume) }
        _uiState.value.controller?.volume = volume
    }

    fun noConnectivityRetry() {
        startNewMedia()
    }

    @OptIn(UnstableApi::class)
    private suspend fun initializeController() {
        val controller = sessionController.initialize()
        controller.addListener(
            PlayerStateListener(controller) { state ->
                val isLive = controller.isCurrentMediaItemLive && controller.isCurrentMediaItemDynamic
                _uiState.update {
                    it.copy(
                        playerState = state,
                        isPlaying = controller.isPlaying,
                        isLiveStream = isLive
                    )
                }
            }
        )
        _uiState.update { it.copy(controller = controller) }
        startNewMedia()
    }

    private fun playVideo() = playbackController.play()

    private fun pauseVideo() = playbackController.pause()

    private fun stopVideo() = sessionController.release()


    @OptIn(UnstableApi::class)
    fun startNewMedia() = viewModelScope.launch{
        try {

            if (!networkMonitor.isConnected()) {
                noConnectivityEnvironment()
                return@launch
            }

            //val source = radioStation.streamUrl
            _uiState.value.radioStation?.streamUrl?.let {
                val videoUrl = it
                val artworkUrl = "Constants.ART_WORK_URL"
                val title = "Title"
                val artist = "Artist"

                val mimeType = when {
                    videoUrl.endsWith(".m3u8", ignoreCase = true) -> MimeTypes.APPLICATION_M3U8
                    videoUrl.endsWith(".mp4", ignoreCase = true) -> MimeTypes.VIDEO_MP4
                    else -> MimeTypes.VIDEO_UNKNOWN
                }

                val mediaItem = MediaItem.Builder()
                    .setUri(videoUrl)
                    .setMimeType(mimeType)
                    .setMediaMetadata(
                        MediaMetadata.Builder()
                            .setTitle(title)
                            //.setArtworkUri(artworkUrl.toUri())
                            .setArtist(artist)
                            .build()
                    )
                    .build()

                delay(200) // Optional small buffer

                _uiState.value.controller?.apply {
                    setMediaItem(mediaItem)
                    prepare()
                    play()
                }
                if(uiState.value.isLiveStream){
                    _uiState.value.controller?.seekToDefaultPosition()
                }
            }
        } catch (ex: Exception) {
            ex.printStackTrace()
        }
    }

    private fun initializePlayer() {
        viewModelScope.launch {
            try {
                initializeController()
                playVideo()
            } catch (e: Exception) {
                //Log.e(APP_TAG, "Error while starting playback", e)
            }
        }
    }

    private fun noConnectivityEnvironment() {
        _uiState.update {
            it.copy(
                playerState = PlayerState.NoConnectivity,
            )
        }
    }
}

data class PlayerUiState(
    var radioStation: RadioStation? = null,
    val controller: MediaController? = null,
    val playerState: PlayerState = PlayerState.PlayerIdle,
    val isServiceRunning: Boolean = false,
    val captionsEnabled: Boolean = false,
    val isPlaying: Boolean = false,
    val isLiveStream: Boolean = false,
    val showSpeedDialog: Boolean = false,
    val showSubtitleDialog: Boolean = false,
    val showAudioDialog: Boolean = false,
    val showResolutionDialog: Boolean = false,
    val volume: Float = 0.7f
)