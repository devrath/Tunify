package com.istudio.tunify.features.radio.presentation.screens.player

import android.content.Context
import android.util.Log
import androidx.annotation.OptIn
import androidx.core.net.toUri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaController
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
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

    lateinit var radioStation: RadioStation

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

    fun showSpeedDialog(show: Boolean) {
        _uiState.update { it.copy(showSpeedDialog = show) }
    }

    fun showSubtitleDialog(show: Boolean) {
        _uiState.update { it.copy(showSubtitleDialog = show) }
    }

    fun showAudioDialog(show: Boolean) {
        _uiState.update { it.copy(showAudioDialog = show) }
    }

    fun onSeekBack() {
        _uiState.value.controller?.seekBack()
    }

    fun onSeekForward() {
        _uiState.value.controller?.seekForward()
    }

    fun showResolutionDialog(show: Boolean) {
        _uiState.update { it.copy(showResolutionDialog = show) }
    }

    /*fun onSourceSelected(source: VideoSourceType) {
        _uiState.update { it.copy(selectedSource = source) }
        startNewMedia() // reload with new source
    }*/

    fun noConnectivityRetry() {
        startNewMedia()
    }

    fun onToggleCaptions() {
        _uiState.value.controller?.let { controller ->
            val newValue = !_uiState.value.captionsEnabled
            _uiState.update { it.copy(captionsEnabled = newValue) }

            controller.trackSelectionParameters = controller.trackSelectionParameters
                .buildUpon()
                .setPreferredTextLanguage("en")
                .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, !newValue)
                .build()
        }
    }

    fun onPlaybackSpeedSelected(speed: Float) {
        _uiState.value.controller?.setPlaybackSpeed(speed)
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
                        subtitleLanguages = if (state is PlayerState.PlayerReady) listAvailableSubtitleLanguages() else it.subtitleLanguages,
                        audioLanguages = if (state is PlayerState.PlayerReady) listAvailableAudioLanguages() else it.audioLanguages,
                        availableResolutions = if (state is PlayerState.PlayerReady) listAvailableResolutions() else it.availableResolutions,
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
            val videoUrl = radioStation.streamUrl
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

    /*private fun fallbackToNextSource() {
        Log.e(APP_TAG, "Max retries reached. Switching to fallback stream.")
        // Switch to fallback source
        _uiState.update { it.copy(selectedSource = VideoSourceType.MP4) }
        startNewMedia()
    }*/

    private fun noConnectivityEnvironment() {
        _uiState.update {
            it.copy(
                playerState = PlayerState.NoConnectivity,
            )
        }
    }

    fun onSubtitleLanguageSelected(language: String) {
        _uiState.update { it.copy(captionsEnabled = true) }
        _uiState.value.controller?.let { controller ->
            controller.trackSelectionParameters = controller.trackSelectionParameters
                .buildUpon()
                .setPreferredTextLanguage(language)
                .setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
                .build()
        }
    }

    @OptIn(UnstableApi::class)
    fun listAvailableSubtitleLanguages(): List<String> {
        val controller = _uiState.value.controller ?: return emptyList()
        return controller.currentTracks.groups
            .filter { it.type == C.TRACK_TYPE_TEXT }
            .flatMap { group ->
                (0 until group.length)
                    .mapNotNull { index -> group.getTrackFormat(index).language }
            }
            .distinct()
    }

    @OptIn(UnstableApi::class)
    fun listAvailableAudioLanguages(): List<String> {
        val controller = _uiState.value.controller ?: return emptyList()
        return controller.currentTracks.groups
            .filter { it.type == C.TRACK_TYPE_AUDIO }
            .flatMap { group ->
                (0 until group.length)
                    .mapNotNull { index -> group.getTrackFormat(index).language }
            }
            .distinct()
    }

    fun onAudioLanguageSelected(language: String) {
        _uiState.value.controller?.let { controller ->
            controller.trackSelectionParameters = controller.trackSelectionParameters
                .buildUpon()
                .setPreferredAudioLanguage(language)
                .build()
        }
    }

    fun onResolutionSelected(height: Int) {
        _uiState.value.controller?.let { controller ->
            controller.trackSelectionParameters = controller.trackSelectionParameters
                .buildUpon()
                .setMaxVideoSize(Integer.MAX_VALUE, height)
                .build()
        }
    }

    @OptIn(UnstableApi::class)
    fun listAvailableResolutions(): List<Int> {
        val controller = _uiState.value.controller ?: return emptyList()
        return controller.currentTracks.groups
            .filter { it.type == C.TRACK_TYPE_VIDEO }
            .flatMap { group ->
                (0 until group.length)
                    .mapNotNull { index -> group.getTrackFormat(index).height }
            }
            .distinct()
            .sortedDescending()
    }
}

data class PlayerUiState(
    val controller: MediaController? = null,
    val playerState: PlayerState = PlayerState.PlayerIdle,
    val subtitleLanguages: List<String> = emptyList(),
    val audioLanguages: List<String> = emptyList(),
    val availableResolutions: List<Int> = emptyList(),
    val isServiceRunning: Boolean = false,
    val captionsEnabled: Boolean = false,
    val isPlaying: Boolean = false,
    val isLiveStream: Boolean = false,
    val showSpeedDialog: Boolean = false,
    val showSubtitleDialog: Boolean = false,
    val showAudioDialog: Boolean = false,
    val showResolutionDialog: Boolean = false
)