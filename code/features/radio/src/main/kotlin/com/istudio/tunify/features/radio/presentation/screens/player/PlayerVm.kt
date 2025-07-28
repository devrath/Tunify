package com.istudio.tunify.features.radio.presentation.screens.player

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaController
import com.istudio.tunify.core.model.RadioStation
import com.istudio.tunify.core.player.playerblocks.callbacks.PlaybackErrorHandler
import com.istudio.tunify.core.player.playerblocks.callbacks.PlayerState
import com.istudio.tunify.core.player.playerblocks.network.NetworkMonitor
import com.istudio.tunify.features.radio.managers.casting.CastPlayerManager
import com.istudio.tunify.features.radio.managers.deviceplayer.DevicePlayerManager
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
    private val devicePlayerManager: DevicePlayerManager,
    private val castPlayerManager: CastPlayerManager,
    private val errorHandler: PlaybackErrorHandler,
    private val networkMonitor: NetworkMonitor,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(PlayerUiState())
    val uiState: StateFlow<PlayerUiState> = _uiState.asStateFlow()

    init {
        errorHandler.apply {
            onMaxRetryReached = {
                // fallbackToNextSource()
            }
            noConnectivity = {
                noConnectivityEnvironment()
            }
        }

        initializeCastManager()
        initializePlayer()
    }

    override fun onCleared() {
        stopDevicePlayer()
        castPlayerManager.release()
        super.onCleared()
    }

    // region UI Events

    fun setRadioStation(radioStation: RadioStation) {
        _uiState.update { state -> state.copy(radioStation = radioStation) }
        castPlayerManager.setRadioStation(radioStation)
    }

    fun onPlayPauseToggle() {
        if (_uiState.value.isCasting) {
            toggleCastPlayback()
        } else {
            toggleDevicePlayback()
        }
    }

    fun onVolumeChange(volume: Float) {
        if (_uiState.value.isCasting) {
            castPlayerManager.setVolume(volume)
        } else {
            devicePlayerManager.setVolume(volume)
        }
        _uiState.update { it.copy(volume = volume) }
    }

    // endregion

    // region Cast Player

    private fun initializeCastManager() {
        castPlayerManager.apply {
            onCastAvailable = { station ->
                _uiState.update { it.copy(isCasting = true) }
                playInCastingRadioStation(station)
            }
            onCastUnavailable = {
                _uiState.update { it.copy(isCasting = false) }
            }
        }
    }

    private fun toggleCastPlayback() {
        if (castPlayerManager.isPlaying) {
            castPlayerManager.pause()
            _uiState.update { s -> s.copy(isPlaying = false) }
        } else {
            castPlayerManager.resume()
            _uiState.update { s -> s.copy(isPlaying = true) }
        }
    }

    private fun playInCastingRadioStation(radioStation: RadioStation) {
        _uiState.update { it.copy(isCasting = true, isPlaying = true) }
        castPlayerManager.play(radioStation)
    }

    // endregion

    // region Device Player

    private fun initializePlayer() {
        viewModelScope.launch {
            try {
                initializeDeviceController()
                startNewMedia()
                startDevicePlayback()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private suspend fun initializeDeviceController() {
        val controller = devicePlayerManager.initializeController { ctrl, isPlaying, isLive ->
            _uiState.update {
                it.copy(
                    controller = ctrl,
                    isPlaying = isPlaying,
                    isLiveStream = isLive
                )
            }
        }
        _uiState.update { it.copy(controller = controller) }
    }

    private fun toggleDevicePlayback() {
        if (devicePlayerManager.isPlaying()) {
            devicePlayerManager.pause()
            _uiState.update { s -> s.copy(isPlaying = false) }
        } else {
            _uiState.value.radioStation?.let {
                devicePlayerManager.play(it.streamUrl, _uiState.value.isLiveStream)
                _uiState.update { s -> s.copy(isPlaying = true) }
            }
        }
    }

    private fun startDevicePlayback() {
        _uiState.value.radioStation?.let {
            devicePlayerManager.play(it.streamUrl, _uiState.value.isLiveStream)
        }
    }

    private fun stopDevicePlayer() {
        devicePlayerManager.pause()
        devicePlayerManager.stop()
    }

    private fun playInDeviceRadioStation(radioStation: RadioStation) {
        devicePlayerManager.play(radioStation.streamUrl, _uiState.value.isLiveStream)
    }

    // endregion

    // region Playback Delegation

    private fun startNewMedia() = viewModelScope.launch {
        try {
            if (!networkMonitor.isConnected()) {
                noConnectivityEnvironment()
                return@launch
            }

            _uiState.value.radioStation?.let { radioStation ->
                if (castPlayerManager.isAvailable) {
                    playInCastingRadioStation(radioStation)
                } else {
                    playInDeviceRadioStation(radioStation)
                }
            }
        } catch (ex: Exception) {
            ex.printStackTrace()
        }
    }

    private fun noConnectivityEnvironment() {
        _uiState.update {
            it.copy(playerState = PlayerState.NoConnectivity)
        }
    }

    // endregion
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