package com.istudio.tunify.features.radio.presentation.screens.player

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.util.UnstableApi
import com.istudio.tunify.core.model.RadioStation
import com.istudio.tunify.core.network.observers.ConnectivityObserver
import com.istudio.tunify.core.player.playerblocks.callbacks.PlaybackErrorHandler
import com.istudio.tunify.core.player.playerblocks.callbacks.PlayerState
import com.istudio.tunify.core.player.playerblocks.managers.casting.CastPlayerManager
import com.istudio.tunify.core.player.playerblocks.managers.deviceplayer.DevicePlayerManager
import com.istudio.tunify.core.player.playerblocks.managers.strategy.PlayerStrategyContext
import com.istudio.tunify.core.player.playerblocks.managers.timer.SleepTimerManager
import com.istudio.tunify.core.player.playerblocks.network.NetworkMonitor
import com.istudio.tunify.features.radio.domain.FetchStationByUrlUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@UnstableApi
@HiltViewModel
class PlayerViewModel @Inject constructor(
    private val playerStrategyContext: PlayerStrategyContext,
    private val devicePlayerManager: DevicePlayerManager,
    private val castPlayerManager: CastPlayerManager,
    private val sleepTimerManager: SleepTimerManager,
    private val errorHandler: PlaybackErrorHandler,
    private val networkMonitor: NetworkMonitor,
    private val connectivityObserver: ConnectivityObserver,
    private val fetchStationByUrlUseCase: FetchStationByUrlUseCase,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(PlayerUiState())
    val uiState: StateFlow<PlayerUiState> = _uiState.asStateFlow()

    /*---------------------------------------------------------------------------------------------
     * Lifecycle
     *--------------------------------------------------------------------------------------------*/

    init {
        observeConnectivity()
        setupErrorHandlers()
        initializeCastCallbacks()
        initializePlayer()
        setupTimerListeners()
    }

    override fun onCleared() {
        playerStrategyContext.getCurrentStrategy().stop()
        sleepTimerManager.cancelTimer()
        super.onCleared()
    }

    /*---------------------------------------------------------------------------------------------
     * Initialization
     *--------------------------------------------------------------------------------------------*/

    private fun setupTimerListeners() {
        viewModelScope.launch {
            updateSleepTimer()
        }

        sleepTimerManager.setOnTimerCompleteListenerMainThread {
            onSleepTimerComplete()
        }
    }

    private fun observeConnectivity() {
        connectivityObserver.observeForever { isConnected ->
            if (isConnected) {
                uiBuffering()
                startNewMedia()
            } else {
                _uiState.value = _uiState.value.copy(isSystemConnectedToInternet = false)
                pausePlayerOnDisconnect()
            }
        }
    }

    private fun pausePlayerOnDisconnect() {
        playerStrategyContext.getCurrentStrategy().pause()
        uiPaused()
    }

    private fun setupErrorHandlers() {
        errorHandler.apply {
            onMaxRetryReached = { /* fallbackToNextSource() */ }
            noConnectivity = { noConnectivityEnvironment() }
        }
    }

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

    private fun initializeCastCallbacks() {
        castPlayerManager.onCastAvailable = {
            playerStrategyContext.selectStrategy(true)
            _uiState.update { it.copy(isCasting = true) }
        }
        castPlayerManager.onCastUnavailable = {
            playerStrategyContext.selectStrategy(false)
            _uiState.update { it.copy(isCasting = false) }
        }
    }

    /*---------------------------------------------------------------------------------------------
     * UI Event Handlers
     *--------------------------------------------------------------------------------------------*/

    fun refreshFromController() {
        viewModelScope.launch { syncUiFromController() }
    }

    fun isPlayerActive(): Boolean {
        return playerStrategyContext.isPlaying()
    }

    /**
     * Called on first time before opening the player screen
     */
    fun setRadioStation(radioStation: RadioStation) {
        // <---> We update the radio station here to be used for the complete player session <----->
        _uiState.update { it.copy(radioStation = radioStation) }
        // Update cast player with stream URL and metadata
        val station = _uiState.value.radioStation?: return
        playerStrategyContext.setMediaInfoForCasting(
            streamUrl = station.streamUrl,
            title = station.name,
            artworkUrl = station.favicon,
            artist = station.country
        )
    }

    /**
     * Called if the player is already playing
     */
    fun resetMedia(it: RadioStation) {
        if(!isSameStationPlaying(it.streamUrl)){
            playerStrategyContext.getCurrentStrategy().stop()
            _uiState.value = PlayerUiState()
            setRadioStation(it)
            initializePlayer()
        }else{
            viewModelScope.launch { syncUiFromController() }
        }
    }

    fun onPlayPauseToggle() {
        val strategy = playerStrategyContext.getCurrentStrategy()
        val station = _uiState.value.radioStation ?: return

        // Use a conditional to toggle based on the current state of the strategy
        if (_uiState.value.isPlaying) {
            strategy.pause()
            uiPaused()
        } else {
            strategy.play(
                title = station.name,
                artWork = station.favicon,
                mediaItemUrl = station.streamUrl,
                isLive = _uiState.value.isLiveStream
            )
            uiPlaying()
        }
    }

    fun onPrevious() {
        TODO("Not yet implemented")
    }

    fun onNext() {
        TODO("Not yet implemented")
    }

    fun onVolumeChange(volume: Float) {
        playerStrategyContext.getCurrentStrategy().setVolume(volume)
        updateUiStateOnVolume(volume)
    }

    suspend fun getCurrentRadioStation(): RadioStation? {
        val mediaUrl = playerStrategyContext.getCurrentStrategy().getCurrentlyPlayingMediaItemUrl()
        return when {
            mediaUrl.isEmpty() -> return null
            else -> resolveFromCache(mediaUrl)
        }
    }

    fun checkCastingNetwork() {
        _uiState.update { it.copy(isCastingOnSameNetwork = playerStrategyContext.isCastingInSameNetwork()) }
    }

    fun initiateHydration() = viewModelScope.launch {
        if (isPlayerActive()) {
            refreshFromController()
        }
    }


    /*---------------------------------------------------------------------------------------------
     * Device Player Logic (ExoPlayer)
     *--------------------------------------------------------------------------------------------*/

    private suspend fun syncUiFromController() {
        if(!playerStrategyContext.isRadioInstantiated()) return

        val strategy = playerStrategyContext.getCurrentStrategy()

        val readyAndPlaying = strategy.readyAndPlaying()
        val liveNow = strategy.liveNow()
        val captionsOn = strategy.captionsOn()
        val volume = strategy.getVolume()
        val isCasting = playerStrategyContext.isCasting()
        val isCastingOnSameNetwork = playerStrategyContext.isCastingInSameNetwork()
        val isInternetConnected = networkMonitor.isConnected()
        val station = getCurrentRadioStation()
        val playerState = if (readyAndPlaying) PlayerState.PlayerPlaying else PlayerState.PlayerPaused

        _uiState.update {
            it.copy(
                isPlaying = readyAndPlaying,
                playerState = playerState,
                volume = volume,
                isLiveStream = liveNow,
                captionsEnabled = captionsOn,
                radioStation = station,
                isCasting = isCasting,
                isCastingOnSameNetwork = isCastingOnSameNetwork,
                isSystemConnectedToInternet = isInternetConnected
            )
        }
    }

    /*---------------------------------------------------------------------------------------------
     * Playback Routing
     *--------------------------------------------------------------------------------------------*/

    private fun startNewMedia() = viewModelScope.launch {
        try {
            if (!networkMonitor.isConnected()) {
                noConnectivityEnvironment()
                return@launch
            }

            val station = _uiState.value.radioStation ?: return@launch

            // Use the context to select and then get the correct strategy
            val strategy = playerStrategyContext.selectStrategy(preferCasting = false)

            // The strategy will handle the actual play logic
            strategy.play(
                title = station.name,
                artWork = station.favicon,
                mediaItemUrl = station.streamUrl,
                isLive = _uiState.value.isLiveStream
            )
        } catch (ex: Exception) {
            ex.printStackTrace()
        }
    }

    private fun noConnectivityEnvironment() {
        _uiState.update { it.copy(isSystemConnectedToInternet = false) }
    }

    private suspend fun resolveFromCache(url: String): RadioStation? {
        if (url.isBlank()) return null
        return runCatching {
            fetchStationByUrlUseCase.invoke(url).firstOrNull()
        }.getOrNull()

    }

    private fun isSameStationPlaying(streamUrl: String) = playerStrategyContext.getCurrentStrategy().isSameStationPlaying(streamUrl)

    /*---------------------------------------------------------------------------------------------
     * Timer Updates
     *--------------------------------------------------------------------------------------------*/

    fun startSleepTimer(durationMs: Long) {
        sleepTimerManager.startTimer(durationMs)
    }

    private fun updateSleepTimer() = viewModelScope.launch {
        sleepTimerManager.remainingTimeMs.collect { remainingMs ->
            _uiState.update { it.copy(sleepTimerRemainingMs = remainingMs) }
        }
    }

    fun cancelSleepTimer() {
        sleepTimerManager.cancelTimer()
    }

    private fun onSleepTimerComplete() {
        playerStrategyContext.getCurrentStrategy().pause()
        _uiState.update {
            it.copy(isPlaying = false, playerState = PlayerState.PlayerPaused)
        }
    }

    /*---------------------------------------------------------------------------------------------
     * UI Updates
     *--------------------------------------------------------------------------------------------*/
    private fun uiBuffering() {
        _uiState.value = _uiState.value.copy(
            playerState = PlayerState.PlayerBuffering,
            isSystemConnectedToInternet = true
        )
    }

    private fun uiPaused() {
        _uiState.update {
            it.copy(
                isPlaying = false,
                playerState = PlayerState.PlayerPaused
            )
        }
    }

    private fun uiPlaying() {
        _uiState.update {
            it.copy(
                isPlaying = true,
                playerState = PlayerState.PlayerPlaying
            )
        }
    }

    private fun updateUiStateOnVolume(volume: Float) {
        _uiState.update { it.copy(volume = volume) }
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