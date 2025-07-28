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

@UnstableApi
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

    private val castPlayer: CastPlayer by lazy {
        CastPlayer(CastContext.getSharedInstance(context)).apply {
            setSessionAvailabilityListener(object : SessionAvailabilityListener {
                override fun onCastSessionAvailable() {
                    uiState.value.radioStation?.let {
                        castRadioStation(it)
                    }
                }

                override fun onCastSessionUnavailable() {
                    _uiState.update { it.copy(isCasting = false) }
                }
            })
        }
    }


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
        _uiState.update { it.copy(volume = volume) }
        //_uiState.value.controller?.volume = volume
        if (_uiState.value.isCasting) {
            castPlayer.volume = volume
        } else {
            _uiState.value.controller?.volume = volume
        }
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

            _uiState.value.radioStation?.let { radioStation ->
                if (castPlayer.isCastSessionAvailable) {
                    castRadioStation(radioStation)
                    return@launch
                }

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
        } catch (ex: Exception) {
            ex.printStackTrace()
        }
    }

    @OptIn(UnstableApi::class)
    private fun castRadioStation(radioStation: RadioStation) {
        val mediaItem = buildMediaItem(radioStation)
        _uiState.update { it.copy(isCasting = true, isPlaying = true) }
        castPlayer.setMediaItem(mediaItem)
        castPlayer.prepare()
        castPlayer.play()
    }

    private fun buildMediaItem(radioStation: RadioStation): MediaItem {
        val url = radioStation.streamUrl
        val artworkUrl = radioStation.favicon
        val title = radioStation.name
        val artist = radioStation.country

        val mimeType = when {
            url.endsWith(".m3u8", ignoreCase = true) -> MimeTypes.APPLICATION_M3U8
            url.endsWith(".mpd", ignoreCase = true) -> MimeTypes.APPLICATION_MPD

            url.endsWith(".mp4", ignoreCase = true) -> MimeTypes.VIDEO_MP4
            url.endsWith(".mkv", ignoreCase = true) -> MimeTypes.VIDEO_MATROSKA
            url.endsWith(".webm", ignoreCase = true) -> MimeTypes.VIDEO_WEBM
            url.endsWith(".ts", ignoreCase = true) -> MimeTypes.VIDEO_MP2T
            url.endsWith(".3gp", ignoreCase = true) -> MimeTypes.VIDEO_H263
            url.endsWith(".avi", ignoreCase = true) -> MimeTypes.VIDEO_AVI
            url.endsWith(".flv", ignoreCase = true) -> MimeTypes.VIDEO_FLV
            url.endsWith(".mpg", ignoreCase = true) -> MimeTypes.VIDEO_MPEG
            url.endsWith(".mpeg", ignoreCase = true) -> MimeTypes.VIDEO_MPEG
            url.endsWith(".mp2", ignoreCase = true) -> MimeTypes.VIDEO_PS

            url.endsWith(".aac", ignoreCase = true) -> MimeTypes.AUDIO_AAC
            url.endsWith(".mp3", ignoreCase = true) -> MimeTypes.AUDIO_MPEG
            url.endsWith(".flac", ignoreCase = true) -> MimeTypes.AUDIO_FLAC
            url.endsWith(".opus", ignoreCase = true) -> MimeTypes.AUDIO_OPUS
            url.endsWith(".ogg", ignoreCase = true) -> MimeTypes.AUDIO_OGG
            url.endsWith(".wav", ignoreCase = true) -> MimeTypes.AUDIO_WAV
            url.endsWith(".alac", ignoreCase = true) -> MimeTypes.AUDIO_ALAC
            url.endsWith(".amr", ignoreCase = true) -> MimeTypes.AUDIO_AMR
            url.endsWith(".ac3", ignoreCase = true) -> MimeTypes.AUDIO_AC3
            url.endsWith(".eac3", ignoreCase = true) -> MimeTypes.AUDIO_E_AC3

            url.endsWith(".vtt", ignoreCase = true) -> MimeTypes.TEXT_VTT
            url.endsWith(".srt", ignoreCase = true) -> MimeTypes.APPLICATION_SUBRIP

            else -> MimeTypes.AUDIO_UNKNOWN
        }

        return MediaItem.Builder()
            .setUri(url)
            .setMimeType(mimeType)
            .setMediaMetadata(
                MediaMetadata.Builder()
                    .setTitle(title)
                    .setArtworkUri(artworkUrl?.toUri())
                    .setArtist(artist)
                    .build()
            )
            .build()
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
    val volume: Float = 0.7f,
    val isCasting: Boolean = false
)