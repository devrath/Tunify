package com.istudio.tunify.features.radio.presentation.screens.player

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.util.UnstableApi
import com.istudio.tunify.core.common.error.DataResult
import com.istudio.tunify.core.model.RadioStation
import com.istudio.tunify.core.player.playerblocks.callbacks.PlaybackErrorHandler
import com.istudio.tunify.core.player.playerblocks.callbacks.PlayerState
import com.istudio.tunify.core.player.playerblocks.network.NetworkMonitor
import com.istudio.tunify.features.radio.domain.FetchStationByUrlUseCase
import com.istudio.tunify.features.radio.domain.RegisterStationClickUseCase
import com.istudio.tunify.features.radio.domain.VoteForStationUseCase
import com.istudio.tunify.core.player.playerblocks.managers.casting.CastPlayerManager
import com.istudio.tunify.core.player.playerblocks.managers.deviceplayer.DevicePlayerManager
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.istudio.tunify.core.player.playerblocks.managers.timer.SleepTimerManager

@UnstableApi
@HiltViewModel
class PlayerViewModel @Inject constructor(
    private val devicePlayerManager: DevicePlayerManager,
    private val castPlayerManager: CastPlayerManager,
    private val sleepTimerManager: SleepTimerManager,
    private val errorHandler: PlaybackErrorHandler,
    private val networkMonitor: NetworkMonitor,
    private val fetchStationByUrlUseCase: FetchStationByUrlUseCase,
    private val voteForStationUseCase: VoteForStationUseCase,
    private val registerStationClickUseCase: RegisterStationClickUseCase,
    @ApplicationContext private val context: Context
) : ViewModel() {

    // Station id whose listen click has already been reported to the Radio
    // Browser directory in this session, to avoid double counting on
    // reconnects and pause/resume cycles.
    private var clickRegisteredStationId: String? = null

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
        // Playback, casting, and the sleep timer are backed by app-scoped singletons
        // (MediaSessionService-driven playback continues after this screen closes),
        // so none of them are torn down here - only this screen's own state goes away.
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
        viewModelScope.launch {
            networkMonitor.isOnline.collect { isConnected ->
                if (isConnected) {
                    uiBuffering()
                    startNewMedia()
                } else {
                    _uiState.value = _uiState.value.copy(isSystemConnectedToInternet = false)
                    pausePlayerOnDisconnect()
                }
            }
        }
    }

    private fun pausePlayerOnDisconnect() {
        when (_uiState.value.isCasting) {
            true -> {
                castPlayerManager.pause()
                uiPaused()
            }
            false -> {
                devicePlayerManager.pause()
                uiPaused()
            }
        }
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
            _uiState.update { it.copy(isCasting = true) }
            playInCastingRadioStation()
        }
        castPlayerManager.onCastUnavailable = {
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
        return castPlayerManager.isPlaying || devicePlayerManager.isPlaying()
    }

    fun setRadioStation(radioStation: RadioStation) {
        _uiState.update {
            val isSameStation = it.radioStation?.id == radioStation.id
            it.copy(
                radioStation = radioStation,
                voteCount = if (isSameStation) it.voteCount else radioStation.votes,
                hasVoted = if (isSameStation) it.hasVoted else false
            )
        }
        // Update cast player with stream URL and metadata
        val station = _uiState.value.radioStation
        station?.let {
            castPlayerManager.setMediaInfo(
                streamUrl = it.streamUrl,
                title = it.name,
                artworkUrl = it.favicon,
                artist = it.country
            )
        }
    }

    fun onPlayPauseToggle() {
        when (_uiState.value.isCasting) {
            true -> toggleCastPlayback()
            false -> toggleDevicePlayback()
        }
    }

    fun onVoteClick() {
        val state = _uiState.value
        val station = state.radioStation ?: return
        if (state.hasVoted || state.isVoting) return

        viewModelScope.launch {
            _uiState.update { it.copy(isVoting = true) }
            val result = voteForStationUseCase(station.id)
            val accepted = result is DataResult.Success && result.data.accepted
            _uiState.update {
                it.copy(
                    isVoting = false,
                    hasVoted = accepted || it.hasVoted,
                    voteCount = if (accepted) it.voteCount + 1 else it.voteCount
                )
            }
        }
    }

    fun onPrevious() {
        TODO("Not yet implemented")
    }

    fun onNext() {
        TODO("Not yet implemented")
    }

    fun onVolumeChange(volume: Float) {
        when (_uiState.value.isCasting) {
            true -> castPlayerManager.setVolume(volume)
            false -> devicePlayerManager.setVolume(volume)
        }
        _uiState.update { it.copy(volume = volume) }
    }

    fun resetMedia(it: RadioStation) {
        if(!isSameStationPlaying(it.streamUrl)){
            devicePlayerManager.stop()
            _uiState.value = PlayerUiState()
            setRadioStation(it)
            initializePlayer()
        }else{
            viewModelScope.launch { syncUiFromController() }
        }
    }

    suspend fun getCurrentRadioStation(): RadioStation? {
        val mediaUrl = devicePlayerManager.getCurrentlyPlayingMediaItemUrl()
        return when {
            mediaUrl != null -> resolveFromCache(mediaUrl)
            else -> null
        }
    }

    fun checkCastingNetwork() {
        _uiState.update { it.copy(isCastingOnSameNetwork = castPlayerManager.isSameNetwork()) }
    }

    fun initiateHydration() = viewModelScope.launch {
        if (isPlayerActive()) {
            refreshFromController()
        }
    }

    /*---------------------------------------------------------------------------------------------
     * Cast Player Logic
     *--------------------------------------------------------------------------------------------*/

    private fun toggleCastPlayback() {
        val isPlaying = castPlayerManager.isPlaying
        if (isPlaying) {
            castPlayerManager.pause()
            uiPaused()
        } else {
            castPlayerManager.resume()
            uiPlaying()
        }
    }

    private fun playInCastingRadioStation() {
        _uiState.update { it.copy(isCasting = true, isPlaying = true) }
        castPlayerManager.play()
    }

    /*---------------------------------------------------------------------------------------------
     * Device Player Logic (ExoPlayer)
     *--------------------------------------------------------------------------------------------*/

    private fun toggleDevicePlayback() {
        val station = _uiState.value.radioStation ?: return
        val isLive = _uiState.value.isLiveStream

        if (devicePlayerManager.isPlaying()) {
            devicePlayerManager.pause()
            uiPaused()
            return
        }

        devicePlayerManager.play(
            title = station.name,
            artWork = station.favicon,
            mediaItemUrl = station.streamUrl,
            isLive = isLive
        )

        uiPlaying()
    }

    private fun playInDeviceRadioStation(radioStation: RadioStation) {
        devicePlayerManager.play(
            title = radioStation.name,
            artWork = radioStation.favicon,
            mediaItemUrl = radioStation.streamUrl,
            isLive = _uiState.value.isLiveStream
        )
    }

    private suspend fun syncUiFromController() {
        devicePlayerManager.controller() ?: return

        val readyAndPlaying = devicePlayerManager.readyAndPlaying()
        val liveNow = devicePlayerManager.liveNow()
        val captionsOn = devicePlayerManager.captionsOn()
        val volume = devicePlayerManager.getVolume()
        val isCasting = castPlayerManager.isPlaying
        val isCastingOnSameNetwork = castPlayerManager.isSameNetwork()
        val isInternetConnected = networkMonitor.isConnected()
        val station = getCurrentRadioStation()
        val playerState = if (readyAndPlaying) PlayerState.PlayerPlaying else PlayerState.PlayerPaused

        _uiState.update {
            val isSameStation = it.radioStation?.id == station?.id
            it.copy(
                isPlaying = readyAndPlaying,
                playerState = playerState,
                volume = volume,
                isLiveStream = liveNow,
                captionsEnabled = captionsOn,
                radioStation = station,
                isCasting = isCasting,
                isCastingOnSameNetwork = isCastingOnSameNetwork,
                isSystemConnectedToInternet = isInternetConnected,
                voteCount = if (isSameStation) it.voteCount else (station?.votes ?: 0),
                hasVoted = if (isSameStation) it.hasVoted else false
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

            when {
                castPlayerManager.isAvailable -> playInCastingRadioStation()
                else -> playInDeviceRadioStation(station)
            }
            registerListenClick(station)
        } catch (ex: Exception) {
            ex.printStackTrace()
        }
    }

    /**
     * Radio Browser API etiquette: report a click once per station when the
     * listener actually starts the stream, so directory popularity stats
     * (click count / trending) stay meaningful.
     */
    private fun registerListenClick(station: RadioStation) {
        if (clickRegisteredStationId == station.id) return
        clickRegisteredStationId = station.id
        viewModelScope.launch {
            runCatching { registerStationClickUseCase(station.id) }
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

    private fun isSameStationPlaying(streamUrl: String) = devicePlayerManager.isSameStationPlaying(streamUrl)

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
        when (_uiState.value.isCasting) {
            true -> castPlayerManager.pause()
            false -> devicePlayerManager.pause()
        }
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
    val sleepTimerRemainingMs: Long? = null,
    val voteCount: Int = 0,
    val hasVoted: Boolean = false,
    val isVoting: Boolean = false
)