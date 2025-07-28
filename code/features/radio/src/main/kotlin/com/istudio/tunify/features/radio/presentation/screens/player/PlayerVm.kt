package com.istudio.tunify.features.radio.presentation.screens.player

import android.content.Context
import androidx.annotation.OptIn
import androidx.core.net.toUri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.cast.CastPlayer
import androidx.media3.cast.SessionAvailabilityListener
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.MimeTypes
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaController
import com.google.android.gms.cast.framework.CastContext
import com.istudio.tunify.core.model.RadioStation
import com.istudio.tunify.core.player.Constants.areSupportedMimeTypes
import com.istudio.tunify.core.player.playerblocks.callbacks.PlaybackErrorHandler
import com.istudio.tunify.core.player.playerblocks.callbacks.PlayerState
import com.istudio.tunify.core.player.playerblocks.callbacks.PlayerStateListener
import com.istudio.tunify.core.player.playerblocks.controllers.VideoMediaController
import com.istudio.tunify.core.player.playerblocks.network.NetworkMonitor
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@UnstableApi
@HiltViewModel
class PlayerViewModel @Inject constructor(
    private val sessionController: VideoMediaController,
    private val errorHandler: PlaybackErrorHandler,
    private val networkMonitor: NetworkMonitor,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(PlayerUiState())
    val uiState: StateFlow<PlayerUiState> = _uiState.asStateFlow()

    private val castPlayer: CastPlayer by lazy { castingPlayer() }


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
        castPlayer.release()
        super.onCleared()
    }

    /** *******************************************************************************************
     * ******************************* Exposed UI functions to the UI *****************************
     **********************************************************************************************/
    fun setRadioStation(radioStation: RadioStation) {
        _uiState.update { state -> state.copy(radioStation = radioStation) }
    }

    fun onPlayPauseToggle() {
        if (_uiState.value.isCasting) {
            castPlayer.let {
                if (it.isPlaying) {
                    it.pause()
                    _uiState.update { s -> s.copy(isPlaying = false) }
                } else {
                    it.play()
                    _uiState.update { s -> s.copy(isPlaying = true) }
                }
            }
        } else {
            _uiState.value.controller?.let {
                if (it.isPlaying) {
                    it.pause()
                    _uiState.update { s -> s.copy(isPlaying = false) }
                } else {
                    it.play()
                    _uiState.update { s -> s.copy(isPlaying = true) }
                }
            }
        }
    }

    fun onVolumeChange(volume: Float) {
        if (_uiState.value.isCasting) {
            castPlayer.volume = volume
        } else {
            _uiState.value.controller?.volume = volume
        }
        _uiState.update { it.copy(volume = volume) }
    }

    /** *******************************************************************************************
     * ******************************* Exposed UI functions to the UI *****************************
     **********************************************************************************************/

    private fun playVideo() = uiState.value.controller?.play()

    private fun pauseVideo() = uiState.value.controller?.pause()

    private fun stopVideo() = uiState.value.controller?.release()

    private fun initializePlayer() {
        viewModelScope.launch {
            try {
                initializeController()
                startNewMedia()
                playVideo()
            } catch (e: Exception) {
                //Log.e(APP_TAG, "Error while starting playback", e)
            }
        }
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
        // Set the media-controller
        _uiState.update { it.copy(controller = controller) }
    }

    @OptIn(UnstableApi::class)
    fun startNewMedia() = viewModelScope.launch{
        try {
            if (!networkMonitor.isConnected()) {
                noConnectivityEnvironment()
                return@launch
            }

            _uiState.value.radioStation?.let { radioStation ->
                if (castPlayer.isCastSessionAvailable) {
                    playInCastingRadioStation(radioStation)
                    return@launch
                }

                playInDeviceRadioStation(radioStation)
            }
        } catch (ex: Exception) {
            ex.printStackTrace()
        }
    }

    @OptIn(UnstableApi::class)
    private fun playInCastingRadioStation(radioStation: RadioStation) {
        val mediaItem = buildMediaItem(radioStation)
        _uiState.update { it.copy(isCasting = true, isPlaying = true) }
        castPlayer.apply {
            setMediaItem(mediaItem)
            prepare()
            play()
        }
    }

    @OptIn(UnstableApi::class)
    private fun playInDeviceRadioStation(radioStation: RadioStation) {
        val mediaItem = buildMediaItem(radioStation)
        _uiState.value.controller?.apply {
            setMediaItem(mediaItem)
            prepare()
            play()
            if (_uiState.value.isLiveStream) {
                seekToDefaultPosition()
            }
        }
    }

    private fun buildMediaItem(radioStation: RadioStation): MediaItem {
        val url = radioStation.streamUrl
        val artworkUrl = radioStation.favicon
        val title = radioStation.name
        val artist = radioStation.country
        // Check if supported MIME types
        val mimeType = areSupportedMimeTypes(url)
        return MediaItem.Builder()
            .setUri(url)
            .setMimeType(mimeType)
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(title)
                    .setArtworkUri(artworkUrl.toUri())
                    .setArtist(artist)
                    .build()
            )
            .build()
    }

    private fun noConnectivityEnvironment() {
        _uiState.update {
            it.copy(
                playerState = PlayerState.NoConnectivity,
            )
        }
    }

    private fun castingPlayer() = CastPlayer(CastContext.getSharedInstance(context)).apply {
        setSessionAvailabilityListener(object : SessionAvailabilityListener {
            override fun onCastSessionAvailable() {
                uiState.value.radioStation?.let {
                    playInCastingRadioStation(it)
                }
            }

            override fun onCastSessionUnavailable() {
                _uiState.update { it.copy(isCasting = false) }
            }
        })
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
    val volume: Float = 0.7f,
    val isCasting: Boolean = false
)