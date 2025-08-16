@file:OptIn(ExperimentalMaterial3Api::class)

package com.istudio.tunify.features.radio.presentation.screens.player

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.media3.common.util.UnstableApi
import com.istudio.tunify.core.model.RadioStation
import com.istudio.tunify.core.presentation.designsystem.theme.dimen.TunifyDimen
import com.istudio.tunify.features.radio.R
import com.istudio.tunify.features.radio.presentation.screens.player.composables.AudioVisualizer
import com.istudio.tunify.features.radio.presentation.screens.player.composables.PlayerControls
import com.istudio.tunify.features.radio.presentation.screens.player.composables.PlayerCoverArt
import com.istudio.tunify.features.radio.presentation.screens.player.composables.PlayerExtensions
import com.istudio.tunify.features.radio.presentation.screens.player.composables.RadioLanguage
import com.istudio.tunify.features.radio.presentation.screens.player.composables.RadioLocation
import com.istudio.tunify.features.radio.presentation.screens.player.composables.MarqueText
import com.istudio.tunify.features.radio.presentation.screens.player.composables.VolumeSlider
import com.istudio.tunify.features.radio.presentation.screens.player.composables.randomGradientBackground

@androidx.annotation.OptIn(UnstableApi::class)
@Composable
fun PlayerScreen(
    modifier: Modifier = Modifier,
    data: RadioStation,
    isPlaying: Boolean = true,
    isBuffering: Boolean = false,
    isLiveStream: Boolean = false,
    isSameNetwork: Boolean = false,
    isConnectedToInternet: Boolean = false,
    volume: Float = 0.7f,
    onVolumeChange: (Float) -> Unit = {},
    onPlayPauseToggle: () -> Unit,
    onClickCarPlay: () -> Unit,
    onCastClick: () -> Unit,
    onFavouriteChange: (Boolean) -> Unit,
    sleepTimerRemainingMs: Long?,
    onStartSleepTimer: (Long) -> Unit,
    onCancelSleepTimer: () -> Unit
) {

    val gradient = remember { randomGradientBackground() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(gradient)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(TunifyDimen.current.dimen24),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {

            Spacer(modifier = Modifier.height(TunifyDimen.current.dimen16))

            PlayerExtensions(
                isLiveStream = isLiveStream,
                isBuffering = isBuffering,
                isSameNetwork = isSameNetwork,
                onClickCarPlay = onClickCarPlay,
                onCastClick = onCastClick
            )

            Spacer(modifier = Modifier.height(TunifyDimen.current.dimen16))

            PlayerCoverArt(data)

            Spacer(modifier = Modifier.height(TunifyDimen.current.dimen24))

            MarqueText(data.name,textStyle = MaterialTheme.typography.headlineMedium)

            RadioLanguage(data)

            RadioLocation(data)

            MarqueText(data.state, textStyle = MaterialTheme.typography.labelMedium)

            AudioVisualizer(
                isPlaying = isPlaying,
                isConnectedToInternet = isConnectedToInternet
            )

            Spacer(modifier = Modifier.height(TunifyDimen.current.dimen24))

            VolumeSlider(
                volume = volume,
                onVolumeChange = onVolumeChange,
                isConnectedToInternet = isConnectedToInternet
            )

            Spacer(modifier = Modifier.height(TunifyDimen.current.dimen24))

            PlayerControls(
                data = data,
                onPlayPauseToggle = onPlayPauseToggle,
                isPlaying = isPlaying,
                isBuffering = isBuffering,
                isConnectedToInternet = isConnectedToInternet,
                onFavouriteChange = onFavouriteChange,
                sleepTimerRemainingMs = sleepTimerRemainingMs,
                onStartSleepTimer = onStartSleepTimer,
                onCancelSleepTimer = onCancelSleepTimer
            )
        }
        if (!isConnectedToInternet) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .background(MaterialTheme.colorScheme.error)
            ) {
                Text(
                    text = stringResource(R.string.str_no_internet),
                    color = MaterialTheme.colorScheme.onError,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier
                        .padding(TunifyDimen.current.dimen8)
                        .fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF101010)
@Composable
fun PlayerScreenPreview() {
    val mockStation = RadioStation(
        id = "1",
        name = "WION Live",
        streamUrl = "https://example.com/stream",
        homepage = "https://example.com",
        favicon = "https://example.com/favicon.ico",
        countryFlag = "https://example.com/favicon.ico",
        country = "India",
        countryCode = "IN",
        state = "Delhi",
        language = "English",
        tags = "news",
        codec = "MP3",
        bitrate = 128,
        votes = 500,
        latitude = 28.61,
        longitude = 77.20,
        isFavourite = true
    )

    MaterialTheme {
        PlayerScreen(
            data = mockStation,
            isPlaying = true,
            isBuffering = false,
            isLiveStream = true,
            volume = 0.7f,
            onVolumeChange = {},
            onPlayPauseToggle = {},
            onClickCarPlay = {},
            onCastClick = {},
            onFavouriteChange = {},
            isSameNetwork = true,
            isConnectedToInternet = true,
            sleepTimerRemainingMs = 30000L,
            onStartSleepTimer = {},
            onCancelSleepTimer = {}
        )
    }
}