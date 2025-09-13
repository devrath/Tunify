package com.istudio.tunify.features.radio.presentation.screens.player

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaController
import com.istudio.tunify.core.model.RadioStation
import com.istudio.tunify.core.network.observers.ConnectivityObserver
import com.istudio.tunify.core.player.playerblocks.callbacks.PlaybackErrorHandler
import com.istudio.tunify.core.player.playerblocks.callbacks.PlayerState
import com.istudio.tunify.core.player.playerblocks.network.NetworkMonitor
import com.istudio.tunify.features.radio.domain.FetchAllPagedStationsByCountryUseCase
import com.istudio.tunify.features.radio.domain.FetchStationByUrlUseCase
import com.istudio.tunify.features.radio.managers.casting.CastPlayerManager
import com.istudio.tunify.features.radio.managers.deviceplayer.DevicePlayerManager
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import android.os.SystemClock
import kotlinx.coroutines.delay

@UnstableApi
@HiltViewModel
class PlayerViewModel @Inject constructor(
    private val devicePlayerManager: DevicePlayerManager,   // Handles local ExoPlayer audio playback
    private val castPlayerManager: CastPlayerManager,       // Handles Google Cast playback
    private val errorHandler: PlaybackErrorHandler,         // Provides error handling hooks (e.g., no connectivity)
    private val networkMonitor: NetworkMonitor,             // Checks online status before playing
    private val connectivityObserver: ConnectivityObserver, // Observe connectivity changes
    private val fetchStationByUrlUseCase: FetchStationByUrlUseCase, // Fetch station by URL
    @ApplicationContext private val context: Context        // Required for Media3 or CastPlayer initialization
) : ViewModel() {

    private var sleepTimerJob: Job? = null

    // Holds the entire player screen UI state
    private val _uiState = MutableStateFlow(PlayerUiState())
    val uiState: StateFlow<PlayerUiState> = _uiState.asStateFlow()

    /*---------------------------------------------------------------------------------------------
     * Lifecycle
     *--------------------------------------------------------------------------------------------*/

    init {
        observeConnectivity()      // Observe connectivity
        setupErrorHandlers()       // Configure error response callbacks
        initializeCastCallbacks()  // Set Cast session lifecycle listeners
        initializePlayer()         // Initialise the player controller and start playback
    }

    override fun onCleared() {
        sleepTimerJob?.cancel()
        stopDevicePlayer()         // Ensure ExoPlayer is stopped and released
        castPlayerManager.release()// Clean up Cast resources
        super.onCleared()
    }

    /*---------------------------------------------------------------------------------------------
     * Initialization
     *--------------------------------------------------------------------------------------------*/

    // Observing the connectivity changes in real time
    private fun observeConnectivity() {
        connectivityObserver.observeForever { isConnected ->
            if (isConnected) {
                _uiState.value = _uiState.value.copy(
                    playerState = PlayerState.PlayerBuffering,
                    isSystemConnectedToInternet = true
                )
                // Reconnect and resume playback
                startNewMedia() // Start the media playback after reconnection
            } else {
                _uiState.value = _uiState.value.copy(isSystemConnectedToInternet = false)
                // Pause the player when disconnected
                pausePlayerOnDisconnect()
            }
        }
    }

    // Pause the player when connectivity is lost
    private fun pausePlayerOnDisconnect() {
        when (_uiState.value.isCasting) {
            true -> {
                castPlayerManager.pause()
                _uiState.update {
                    it.copy(
                        isPlaying = false,
                        playerState = PlayerState.PlayerPaused
                    )
                }
            }
            false -> {
                devicePlayerManager.pause()
                _uiState.update {
                    it.copy(
                        isPlaying = false,
                        playerState = PlayerState.PlayerPaused
                    )
                }
            }
        }
    }

    // Hook custom logic to handle playback errors
    private fun setupErrorHandlers() {
        errorHandler.apply {
            onMaxRetryReached = { /* fallbackToNextSource() */ }
            noConnectivity = { noConnectivityEnvironment() }
        }
    }

    // Initialise the local (device) player and auto-start playback
    private fun initializePlayer() {
        viewModelScope.launch {
            try {
                if(isPlayerActive()) {
                    syncUiFromController()
                    return@launch
                }else{
                    initializeDeviceController()
                    startNewMedia()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // Register state listener on the MediaController to reflect player state in UI
    private suspend fun initializeDeviceController() {
        devicePlayerManager.initializeController(
            onStateChanged = { isPlaying, isLive ->
                _uiState.update {
                    it.copy(
                        isPlaying = isPlaying,
                        isLiveStream = isLive
                    )
                }
            },
            onPlayerStateChanged = { state ->
                _uiState.update { it.copy(playerState = state) }
            }
        )
    }

    // Sets up Cast session events for availability and unavailability
    private fun initializeCastCallbacks() {
        castPlayerManager.onCastAvailable = { station ->
            _uiState.update { it.copy(isCasting = true) }
            playInCastingRadioStation(station)
        }
        castPlayerManager.onCastUnavailable = {
            _uiState.update { it.copy(isCasting = false) }
        }
    }

    /*---------------------------------------------------------------------------------------------
     * UI Event Handlers
     *--------------------------------------------------------------------------------------------*/

    /** Ask VM to hydrate UI from the controller (used on screen resume/launch from notification). */
    fun refreshFromController() {
        viewModelScope.launch { syncUiFromController() }
    }

    fun isPlayerActive(): Boolean {
        return castPlayerManager.isPlaying || devicePlayerManager.isPlaying()
    }

    // Called when user selects a new station to play
    fun setRadioStation(radioStation: RadioStation) {
        _uiState.update { it.copy(radioStation = radioStation) }
        castPlayerManager.setRadioStation(radioStation)
    }

    // Called when user toggles the play/pause button
    fun onPlayPauseToggle() {
        when (_uiState.value.isCasting) {
            true -> toggleCastPlayback()
            false -> toggleDevicePlayback()
        }
    }

    // Called when user clicks previous action
    fun onPrevious() {
        TODO("Not yet implemented")
    }

    // Called when user clicks next action
    fun onNext() {
        TODO("Not yet implemented")
    }

    // Called when user adjusts volume slider
    fun onVolumeChange(volume: Float) {
        when (_uiState.value.isCasting) {
            true -> castPlayerManager.setVolume(volume)
            false -> devicePlayerManager.setVolume(volume)
        }
        _uiState.update { it.copy(volume = volume) }
    }

    // Called when user user changes the media
    fun resetMedia(it: RadioStation) {
        if(!isSameStationPlaying(it.streamUrl)){
            // <-------------- This is a new media ------------------->
            // Stop the existing media if it's playing
            devicePlayerManager.apply {
                if (isPlaying()) {
                    pause()
                    stop()
                }
            }
            // Clear the player states
            _uiState.value = PlayerUiState()
            // Set the new radio station
            setRadioStation(it)
            //initialise the player and play
            initializePlayer()
        }else{
            viewModelScope.launch { syncUiFromController() }
        }
    }

    suspend fun getCurrentRadioStation(): RadioStation? {
        devicePlayerManager.controller()?.let { c ->
            val mediaItem = c.currentMediaItem
            val localConfiguration = mediaItem?.localConfiguration
            val currentPlayingMediaUrl = localConfiguration?.uri.toString()
            val radioStation = resolveFromCache(currentPlayingMediaUrl)
            return radioStation
        }
        return null
    }

    fun checkCastingNetwork() {
        _uiState.update { it.copy(isCastingOnSameNetwork = castPlayerManager.isSameNetwork()) }
    }

    /*---------------------------------------------------------------------------------------------
     * Cast Player Logic
     *--------------------------------------------------------------------------------------------*/

    // Toggles Cast playback state (play/pause)
    private fun toggleCastPlayback() {
        val isPlaying = castPlayerManager.isPlaying
        if (isPlaying) {
            castPlayerManager.pause()
            _uiState.update {
                it.copy(
                    isPlaying = false,
                    playerState = PlayerState.PlayerPaused
                )
            }
        } else {
            castPlayerManager.resume()
            _uiState.update {
                it.copy(
                    isPlaying = true,
                    playerState = PlayerState.PlayerPlaying
                )
            }
        }
    }

    // Starts playback on Cast device
    private fun playInCastingRadioStation(station: RadioStation) {
        _uiState.update { it.copy(isCasting = true, isPlaying = true) }
        castPlayerManager.play(station)
    }

    /*---------------------------------------------------------------------------------------------
     * Device Player Logic (ExoPlayer)
     *--------------------------------------------------------------------------------------------*/

    // Toggle play/pause for local ExoPlayer
    private fun toggleDevicePlayback() {
        val station = _uiState.value.radioStation ?: return
        val url = station.streamUrl
        val isLive = _uiState.value.isLiveStream

        if (devicePlayerManager.isPlaying()) {
            devicePlayerManager.pause()
            _uiState.update {
                it.copy(
                    isPlaying = false,
                    playerState = PlayerState.PlayerPaused
                )
            }
            return
        }

        devicePlayerManager.play(
            title = station.name,
            artWork = station.favicon,
            mediaItemUrl = station.streamUrl,
            isLive = isLive
        )
        _uiState.update {
            it.copy(
                isPlaying = true,
                playerState = PlayerState.PlayerPlaying
            )
        }
    }

    // Direct playback call for local player
    private fun playInDeviceRadioStation(radioStation: RadioStation) {
        devicePlayerManager.play(
            title = radioStation.name,
            artWork = radioStation.favicon,
            mediaItemUrl = radioStation.streamUrl,
            isLive = _uiState.value.isLiveStream
        )
    }

    // Releases local player when ViewModel is cleared
    private fun stopDevicePlayer() {
        devicePlayerManager.pause()
        devicePlayerManager.stop()
    }

    // Syncing the player state with the controller
    private suspend fun syncUiFromController() {
        val c = devicePlayerManager.controller() ?: return
        val isPlayerPlaying = c.isPlaying && (c.playbackState == Player.STATE_READY)
        val mediaItem = c.currentMediaItem
        val localConfiguration = mediaItem?.localConfiguration
        val currentPlayingMediaUrl = localConfiguration?.uri.toString()
        val playerState =
            if (isPlayerPlaying) PlayerState.PlayerPlaying else PlayerState.PlayerPaused
        val isLive = c.isCurrentMediaItemLive && c.isCurrentMediaItemDynamic
        val volume = c.volume
        val captionsEnabled = c.currentTracks.groups.any { group ->
            // If captions enabled and of type text
            group.isSelected && group.type == C.TRACK_TYPE_TEXT
        }
        val isCastingOnSameNetwork = castPlayerManager.isSameNetwork()
        val isCasting = castPlayerManager.isPlaying
        val isConnected = networkMonitor.isConnected()

        val radioStation = getCurrentRadioStation()

        _uiState.update {
            it.copy(
                isPlaying = isPlayerPlaying,
                playerState = playerState,
                volume = volume,
                isLiveStream = isLive,
                captionsEnabled = captionsEnabled,
                radioStation = radioStation,
                isCasting = isCasting,
                isSystemConnectedToInternet = isConnected,
                isCastingOnSameNetwork = isCastingOnSameNetwork,
            )
        }
    }

    /*---------------------------------------------------------------------------------------------
     * Playback Routing
     *--------------------------------------------------------------------------------------------*/

    // Starts playback based on current connectivity and casting state
    private fun startNewMedia() = viewModelScope.launch {
        try {
            if (!networkMonitor.isConnected()) {
                noConnectivityEnvironment()
                return@launch
            }

            val station = _uiState.value.radioStation ?: return@launch

            when {
                castPlayerManager.isAvailable -> playInCastingRadioStation(station)
                else -> playInDeviceRadioStation(station)
            }
        } catch (ex: Exception) {
            ex.printStackTrace()
        }
    }

    // Called when there's no internet connection
    private fun noConnectivityEnvironment() {
        _uiState.update {
            it.copy(isSystemConnectedToInternet = false)
        }
    }

    private suspend fun resolveFromCache(url: String): RadioStation? {
        if (url.isBlank()) return null
        // avoid repeated DB hits if url hasn't changed
        return runCatching {
            fetchStationByUrlUseCase.invoke(url).firstOrNull()
        }.getOrNull()
    }

    private fun isSameStationPlaying(streamUrl: String): Boolean {
        val c = devicePlayerManager.controller()
        return if(c!=null){
            val currentPlayingMediaUrl = c.currentMediaItem?.localConfiguration?.uri.toString()
            streamUrl == currentPlayingMediaUrl
        }else{
            false
        }
    }


    /** Start sleep timer for [durationMs]. Continues to run; auto-pauses on completion. */
    fun startSleepTimer(durationMs: Long) {
        // cancel any existing timer
        sleepTimerJob?.cancel()

        val endAt = SystemClock.elapsedRealtime() + durationMs
        sleepTimerJob = viewModelScope.launch {
            while (true) {
                val remaining = endAt - SystemClock.elapsedRealtime()
                if (remaining > 0) {
                    _uiState.update { it.copy(sleepTimerRemainingMs = remaining) }
                    delay(1_000)
                } else {
                    _uiState.update { it.copy(sleepTimerRemainingMs = 0L) }
                    // Pause playback when we hit zero (don't stop)
                    when (_uiState.value.isCasting) {
                        true  -> castPlayerManager.pause()
                        false -> devicePlayerManager.pause()
                    }
                    _uiState.update {
                        it.copy(isPlaying = false, playerState = PlayerState.PlayerPaused, sleepTimerRemainingMs = null)
                    }
                    break
                }
            }
        }
    }

    /** Cancel any running sleep timer. */
    fun cancelSleepTimer() {
        sleepTimerJob?.cancel()
        sleepTimerJob = null
        _uiState.update { it.copy(sleepTimerRemainingMs = null) }
    }
}

data class PlayerUiState(
    var radioStation: RadioStation? = null,
    val playerState: PlayerState = PlayerState.PlayerIdle,
    val captionsEnabled: Boolean = false,
    val isPlaying: Boolean = false,
    val isLiveStream: Boolean = false,
    val volume: Float = 0.7f,
    val isCasting: Boolean = false,
    val isCastingOnSameNetwork: Boolean = false,
    val isSystemConnectedToInternet: Boolean = true,
    val sleepTimerRemainingMs: Long? = null
)