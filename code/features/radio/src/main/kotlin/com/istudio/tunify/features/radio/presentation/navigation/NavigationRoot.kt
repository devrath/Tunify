package com.istudio.tunify.features.radio.presentation.navigation

import androidx.annotation.OptIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.media3.common.util.UnstableApi
import androidx.navigation3.runtime.entry
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSavedStateNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import androidx.navigation3.ui.rememberSceneSetupNavEntryDecorator
import com.istudio.tunify.core.player.playerblocks.callbacks.PlayerState
import com.istudio.tunify.features.radio.presentation.screens.player.PlayerScreen
import com.istudio.tunify.features.radio.presentation.screens.player.PlayerViewModel
import com.istudio.tunify.features.radio.presentation.screens.player.composables.TunifyErrorDialog
import com.istudio.tunify.features.radio.presentation.screens.radiolist.RadioListScreenVm
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.media3.common.util.Log
import com.istudio.tunify.core.model.RadioStation
import com.istudio.tunify.features.radio.R
import com.istudio.tunify.features.radio.presentation.screens.radiolist.RadioListCountriesScreen
import com.istudio.tunify.features.radio.presentation.screens.radiolist.RadioTabHostScreen
import com.istudio.tunify.features.radio.presentation.screens.radiolist.RadioListLanguageScreen
import kotlinx.coroutines.delay

const val PLAYER_HYDRATION_SYNC_TIME = 250L

@OptIn(UnstableApi::class)
@Composable
fun NavigationRoot(
    isInPipMode: Boolean,
    pipSupported: Boolean,
    onPipClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backStack = remember{ mutableStateListOf<Screen>(Screen.RadioList) }
    val parentEntry = LocalViewModelStoreOwner.current
        ?: error("No ViewModelStoreOwner found. Ensure this is called within a NavHost or other lifecycle-aware scope.")

    val radioListVm: RadioListScreenVm = hiltViewModel(parentEntry)
    val playerVm: PlayerViewModel = hiltViewModel(parentEntry)

    val uiState = playerVm.uiState.collectAsState()
    val currentPlayingStation = uiState.value.radioStation
    val isBuffering = uiState.value.playerState is PlayerState.PlayerBuffering
    val isPlayerError = uiState.value.playerState is PlayerState.PlayerError
    val isPlaying = uiState.value.playerState is PlayerState.PlayerPlaying

    val errorMessage = (uiState.value.playerState as? PlayerState.PlayerError)?.message ?: stringResource(id = R.string.str_something_went_wrong)
    val isLive = uiState.value.isLiveStream
    val volume = uiState.value.volume
    val noConnectivityBySystem = uiState.value.isSystemConnectedToInternet
    val noConnectivityByPlayer = uiState.value.playerState is PlayerState.PlayerError.NoConnectivity
    val playerScreenConnectivityStatus = noConnectivityBySystem || noConnectivityByPlayer
    val isCastingOnSameNetwork = uiState.value.isCastingOnSameNetwork

    // 1) On first composition, hydrate from controller (e.g., launched from notification)
    LaunchedEffect(Unit) {
        playerVm.getCurrentRadioStation()?.let {
            // Initiate refresh when controller is active
            playerVm.refreshFromController()
        }
    }

    // 2) After hydration, if playback is active, push Player screen ONCE (RadioList remains underneath)
    LaunchedEffect(Unit) {
        delay(PLAYER_HYDRATION_SYNC_TIME) // tune 150–400ms as needed
        val alreadyOnPlayer = backStack.lastOrNull() is Screen.RadioPlayer
        if(playerVm.isPlayerActive()){
            val station = playerVm.getCurrentRadioStation()
            // When < -- already the player is not visible --> <-- Station is not null --> <-- Player is active -->
            if (!alreadyOnPlayer && station != null && playerVm.isPlayerActive()) {
                backStack.add(Screen.RadioPlayer(station))
                playerVm.refreshFromController()
            }
        }
    }

    NavDisplay(
        modifier = modifier,
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryDecorators = decorators(),
        entryProvider = entryProvider {
            entry<Screen.RadioList> {
                RadioTabHostScreen(
                    radioListVm = radioListVm,
                    isPlaying = isPlaying,
                    isBuffering = isBuffering,
                    currentPlayingStation = currentPlayingStation,
                    onStationSelected = { station ->
                        playerVm.resetMedia(station)
                        backStack.add(Screen.RadioPlayer(station))
                    },
                    onCountrySelected = { country ->
                        backStack.add(Screen.RadioListByCountry(country))
                    },
                    onLanguageSelected = { language ->
                        backStack.add(Screen.RadioListByLanguage(language))
                    }
                )
            }
            entry<Screen.RadioListByCountry>() { key ->
                Log.d("RadioListByCountry","")
                RadioListCountriesScreen(
                    viewModel = radioListVm,
                    country = key.country.countryName,
                    isBuffering = isBuffering,
                    isPlaying = isPlaying,
                    currentPlayingStation = currentPlayingStation,
                    onStationClick = { station ->
                        playerVm.resetMedia(station)
                        backStack.add(Screen.RadioPlayer(station))
                    },
                    onBackClick = {
                        backStack.removeLastOrNull()
                    }
                )
            }

            entry<Screen.RadioListByLanguage>() { key ->
                Log.d("RadioListByLanguage","")
                RadioListLanguageScreen(
                    viewModel = radioListVm,
                    language = key.language.name,
                    isBuffering = isBuffering,
                    isPlaying = isPlaying,
                    currentPlayingStation = currentPlayingStation,
                    onStationClick = { station ->
                        playerVm.resetMedia(station)
                        backStack.add(Screen.RadioPlayer(station))
                    },
                    onBackClick = {
                        backStack.removeLastOrNull()
                    }
                )
            }

            entry<Screen.RadioPlayer>() { key ->
                LaunchedEffect(key.radioStation.id) {
                    playerVm.setRadioStation(key.radioStation)
                }
                RadioPlayerEntry(
                    radioStation = key.radioStation,
                    isBuffering = isBuffering,
                    isInPipMode = isInPipMode,
                    isPlayerError = isPlayerError,
                    isPlaying = isPlaying,
                    pipSupported = pipSupported,
                    isLive = isLive,
                    isSameNetwork = isCastingOnSameNetwork,
                    isConnectedToInternet = playerScreenConnectivityStatus,
                    errorMessage = errorMessage,
                    volume = volume,
                    onErrorDismiss = { backStack.removeLastOrNull() },
                    onVolumeChange = playerVm::onVolumeChange,
                    onPlayPauseToggle = playerVm::onPlayPauseToggle,
                    onCastClick = playerVm::checkCastingNetwork,
                    onFavouriteChange = {
                        radioListVm.onFavouriteChange(it, key.radioStation)
                    },
                    onClickCarPlay = {  },
                    sleepTimerRemainingMs = uiState.value.sleepTimerRemainingMs,
                    onStartSleepTimer = { durationMs -> playerVm.startSleepTimer(durationMs) },
                    onCancelSleepTimer = { playerVm.cancelSleepTimer() },
                    onPipClick = onPipClick,
                    onNext = playerVm::onNext,
                    onPrevious = playerVm::onPrevious,
                )
            }
        },
    )
}

@OptIn(UnstableApi::class)
@Composable
private fun RadioPlayerEntry(
    radioStation: RadioStation,
    isPlayerError: Boolean,
    isInPipMode: Boolean,
    isBuffering: Boolean,
    isPlaying: Boolean,
    isLive: Boolean,
    isSameNetwork: Boolean,
    isConnectedToInternet: Boolean,
    pipSupported: Boolean,
    errorMessage: String?,
    volume: Float,
    onErrorDismiss: () -> Unit,
    onVolumeChange: (Float) -> Unit = {},
    onPlayPauseToggle: () -> Unit,
    onClickCarPlay: () -> Unit,
    onCastClick: () -> Unit,
    onFavouriteChange: (Boolean) -> Unit,
    sleepTimerRemainingMs: Long?,
    onStartSleepTimer: (Long) -> Unit,
    onCancelSleepTimer: () -> Unit,
    onPipClick: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
) {
    // It is displayed on top of the screen if there is an error in playback
    TunifyErrorDialog(
        isPlayerError = isPlayerError,
        errorMessage = errorMessage,
        nextActionMessage = stringResource(id = R.string.str_try_another_station),
        onDismiss = onErrorDismiss
    )

    PlayerScreen(
        data = radioStation,
        isPlaying = isPlaying,
        isInPipMode = isInPipMode,
        isBuffering = isBuffering,
        pipSupported = pipSupported,
        isLiveStream = isLive,
        isSameNetwork = isSameNetwork,
        volume = volume,
        isConnectedToInternet = isConnectedToInternet,
        onVolumeChange = onVolumeChange,
        onPlayPauseToggle = onPlayPauseToggle,
        onClickCarPlay = onClickCarPlay,
        onCastClick = onCastClick,
        onFavouriteChange = onFavouriteChange,
        sleepTimerRemainingMs = sleepTimerRemainingMs,
        onStartSleepTimer = onStartSleepTimer,
        onCancelSleepTimer = onCancelSleepTimer,
        onPipClick = onPipClick,
        onPrevious = onPrevious,
        onNext = onNext
    )
}



@Composable
private fun decorators() = listOf(
    rememberSavedStateNavEntryDecorator(),
    rememberViewModelStoreNavEntryDecorator(),
    rememberSceneSetupNavEntryDecorator()
)