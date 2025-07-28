package com.istudio.tunify.features.radio.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entry
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberSavedStateNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import androidx.navigation3.ui.rememberSceneSetupNavEntryDecorator
import com.istudio.tunify.core.player.playerblocks.callbacks.PlayerState
import com.istudio.tunify.features.radio.presentation.screens.player.PlayerScreen
import com.istudio.tunify.features.radio.presentation.screens.player.PlayerViewModel
import com.istudio.tunify.features.radio.presentation.screens.radiolist.RadioListScreen
import com.istudio.tunify.features.radio.presentation.screens.radiolist.RadioListScreenVm

@Composable
fun NavigationRoot(
    modifier: Modifier = Modifier
) {
    val backStack = remember{ mutableStateListOf<Screen>(Screen.RadioList) }
    NavDisplay(
        modifier = modifier,
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryDecorators = decorators(),
        entryProvider = entryProvider {
            entry<Screen.RadioList> {
                val viewModel: RadioListScreenVm = hiltViewModel()
                RadioListScreen(
                    viewModel = viewModel
                ) { backStack.add(Screen.RadioPlayer(it)) }
            }
            entry<Screen.RadioPlayer>() { key ->
                RadioPlayerEntry(key)
            }
        },
    )
}

@Composable
private fun RadioPlayerEntry(key: Screen.RadioPlayer) {
    val data = key.radioStation
    val viewModel: PlayerViewModel = hiltViewModel()
    viewModel.setRadioStation(data)
    val uiState = viewModel.uiState.collectAsState()
    val isBuffering = uiState.value.playerState is PlayerState.PlayerBuffering
    val isLive = uiState.value.isLiveStream
    PlayerScreen(
        data = data,
        viewModel = viewModel,
        isPlaying = uiState.value.isPlaying,
        isBuffering = isBuffering,
        isLiveStream = isLive,
        volume = uiState.value.volume,
        onVolumeChange = viewModel::onVolumeChange,
        onPlayPauseToggle = viewModel::onPlayPauseToggle
    )
}

@Composable
private fun decorators() = listOf(
    rememberSavedStateNavEntryDecorator(),
    rememberViewModelStoreNavEntryDecorator(),
    rememberSceneSetupNavEntryDecorator()
)