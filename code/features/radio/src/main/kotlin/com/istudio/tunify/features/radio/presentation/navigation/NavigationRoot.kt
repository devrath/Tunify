package com.istudio.tunify.features.radio.presentation.navigation

import androidx.annotation.OptIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.media3.common.util.Log
import androidx.media3.common.util.UnstableApi
import androidx.navigation3.runtime.entry
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSavedStateNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import androidx.navigation3.ui.rememberSceneSetupNavEntryDecorator
import com.istudio.tunify.core.model.RadioStation
import com.istudio.tunify.core.player.playerblocks.callbacks.PlayerState
import com.istudio.tunify.features.radio.R
import com.istudio.tunify.features.radio.presentation.screens.player.PlayerScreen
import com.istudio.tunify.features.radio.presentation.screens.player.PlayerViewModel
import com.istudio.tunify.features.radio.presentation.screens.player.composables.TunifyErrorDialog
import com.istudio.tunify.features.radio.presentation.screens.radiolist.DiscoverScreenVm
import com.istudio.tunify.features.radio.presentation.screens.radiolist.RadioListCountriesScreen
import com.istudio.tunify.features.radio.presentation.screens.radiolist.RadioListLanguageScreen
import com.istudio.tunify.features.radio.presentation.screens.radiolist.RadioListScreenVm
import com.istudio.tunify.features.radio.presentation.screens.radiolist.RadioTabHostScreen
import kotlinx.coroutines.delay

private const val PLAYER_HYDRATION_SYNC_MS = 250L
private const val VM_OWNER_ERROR =
    "No ViewModelStoreOwner found. Ensure this is called within a NavHost or other lifecycle-aware scope."

@OptIn(UnstableApi::class)
@Composable
fun NavigationRoot(
    isInPipMode: Boolean,
    pipSupported: Boolean,
    onPipClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Back stack (top = current)
    val backStack = remember { mutableStateListOf<Screen>(Screen.RadioList) }

    // ViewModels
    val parentOwner = LocalViewModelStoreOwner.current ?: error(VM_OWNER_ERROR)
    val radioListVm: RadioListScreenVm = hiltViewModel(parentOwner)
    val discoverVm: DiscoverScreenVm = hiltViewModel(parentOwner)
    val playerVm: PlayerViewModel = hiltViewModel(parentOwner)

    // UI State
    val ui = playerVm.uiState.collectAsState().value

    val currentStation = ui.radioStation
    val isBuffering = ui.playerState is PlayerState.PlayerBuffering
    val isPlayerError = ui.playerState is PlayerState.PlayerError
    val isPlaying = ui.playerState is PlayerState.PlayerPlaying
    val isLive = ui.isLiveStream
    val volume = ui.volume

    // Connectivity
    val systemConnected = ui.isSystemConnectedToInternet
    val playerNoConnectivity = ui.playerState is PlayerState.PlayerError.NoConnectivity
    val isConnectedToInternet = systemConnected && !playerNoConnectivity

    val errorMessage =
        (ui.playerState as? PlayerState.PlayerError)?.message
            ?: stringResource(id = R.string.str_something_went_wrong)

    // ---- Hydration & Post-Hydration keep them separate
    // Hydration: refresh from controller if a session already exists (e.g., launched from notification)
    playerVm.initiateHydration()
    // Post-hydration: if playback is active and we’re not on the player, push it once
    PostHydration(backStack, playerVm)
    // ---- Hydration & Post-Hydration keep them separate

    NavDisplay(
        modifier = modifier,
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryDecorators = navEntryDecorators(),
        entryProvider = entryProvider {
            // Radio List (Tabs)
            entry<Screen.RadioList> {
                RadioTabHostScreen(
                    radioListVm = radioListVm,
                    discoverVm = discoverVm,
                    isPlaying = isPlaying,
                    isBuffering = isBuffering,
                    currentPlayingStation = currentStation,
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

            // List by Country
            entry<Screen.RadioListByCountry> { key ->
                Log.d("RadioListByCountry", "")
                RadioListCountriesScreen(
                    viewModel = radioListVm,
                    country = key.country.countryName,
                    isBuffering = isBuffering,
                    isPlaying = isPlaying,
                    currentPlayingStation = currentStation,
                    onStationClick = { station ->
                        playerVm.resetMedia(station)
                        backStack.add(Screen.RadioPlayer(station))
                    },
                    onBackClick = { backStack.removeLastOrNull() }
                )
            }

            // List by Language
            entry<Screen.RadioListByLanguage> { key ->
                Log.d("RadioListByLanguage", "")
                RadioListLanguageScreen(
                    viewModel = radioListVm,
                    language = key.language.name,
                    isBuffering = isBuffering,
                    isPlaying = isPlaying,
                    currentPlayingStation = currentStation,
                    onStationClick = { station ->
                        playerVm.resetMedia(station)
                        backStack.add(Screen.RadioPlayer(station))
                    },
                    onBackClick = { backStack.removeLastOrNull() }
                )
            }

            // Player
            entry<Screen.RadioPlayer> { key ->
                // Keep VM’s station in sync with entry argument
                LaunchedEffect(key.radioStation.id) {
                    playerVm.setRadioStation(key.radioStation)
                }
                RadioPlayerEntry(
                    radioStation = key.radioStation,
                    isPlayerError = isPlayerError,
                    isInPipMode = isInPipMode,
                    isBuffering = isBuffering,
                    isPlaying = isPlaying,
                    isLive = isLive,
                    isConnectedToInternet = isConnectedToInternet,
                    pipSupported = pipSupported,
                    errorMessage = errorMessage,
                    volume = volume,
                    onErrorDismiss = { backStack.removeLastOrNull() },
                    onVolumeChange = playerVm::onVolumeChange,
                    onPlayPauseToggle = playerVm::onPlayPauseToggle,
                    onCastClick = playerVm::checkCastingNetwork,
                    onFavouriteChange = { fav ->
                        radioListVm.onFavouriteChange(fav, key.radioStation)
                    },
                    voteCount = ui.voteCount,
                    hasVoted = ui.hasVoted,
                    onVoteClick = playerVm::onVoteClick,
                    onClickCarPlay = { /* TODO */ },
                    sleepTimerRemainingMs = ui.sleepTimerRemainingMs,
                    onStartSleepTimer = { durationMs -> playerVm.startSleepTimer(durationMs) },
                    onCancelSleepTimer = { playerVm.cancelSleepTimer() },
                    onPipClick = onPipClick,
                    onNext = playerVm::onNext,
                    onPrevious = playerVm::onPrevious
                )
            }
        }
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
    isConnectedToInternet: Boolean,
    pipSupported: Boolean,
    errorMessage: String?,
    volume: Float,
    onErrorDismiss: () -> Unit,
    onVolumeChange: (Float) -> Unit,
    onPlayPauseToggle: () -> Unit,
    onClickCarPlay: () -> Unit,
    onCastClick: () -> Unit,
    onFavouriteChange: (Boolean) -> Unit,
    voteCount: Int,
    hasVoted: Boolean,
    onVoteClick: () -> Unit,
    sleepTimerRemainingMs: Long?,
    onStartSleepTimer: (Long) -> Unit,
    onCancelSleepTimer: () -> Unit,
    onPipClick: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit
) {
    // Display a transient error dialog over the player if playback failed
    TunifyErrorDialog(
        isPlayerError = isPlayerError,
        errorMessage = stringResource(id = R.string.str_station_not_available),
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
        volume = volume,
        isConnectedToInternet = isConnectedToInternet,
        onVolumeChange = onVolumeChange,
        onPlayPauseToggle = onPlayPauseToggle,
        onClickCarPlay = onClickCarPlay,
        onCastClick = onCastClick,
        onFavouriteChange = onFavouriteChange,
        voteCount = voteCount,
        hasVoted = hasVoted,
        onVoteClick = onVoteClick,
        sleepTimerRemainingMs = sleepTimerRemainingMs,
        onStartSleepTimer = onStartSleepTimer,
        onCancelSleepTimer = onCancelSleepTimer,
        onPipClick = onPipClick,
        onPrevious = onPrevious,
        onNext = onNext
    )
}

@Composable
private fun navEntryDecorators() = listOf(
    rememberSavedStateNavEntryDecorator(),
    rememberViewModelStoreNavEntryDecorator(),
    rememberSceneSetupNavEntryDecorator()
)

@UnstableApi
@Composable
private fun PostHydration(
    backStack: SnapshotStateList<Screen>,
    playerVm: PlayerViewModel
) {
    LaunchedEffect(Unit) {
        delay(PLAYER_HYDRATION_SYNC_MS)
        val alreadyOnPlayer = backStack.lastOrNull() is Screen.RadioPlayer
        val sessionActive = playerVm.isPlayerActive()
        val station = playerVm.getCurrentRadioStation()

        if (!alreadyOnPlayer && sessionActive && station != null) {
            backStack.add(Screen.RadioPlayer(station))
            playerVm.refreshFromController()
        }
    }
}