@file:OptIn(ExperimentalMaterial3Api::class)

package com.istudio.tunify.features.radio.presentation.screens.player

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.media3.common.util.UnstableApi
import com.istudio.tunify.core.model.RadioStation
import com.istudio.tunify.core.presentation.designsystem.theme.dimen.TunifyDimen
import com.istudio.tunify.features.radio.R
import com.istudio.tunify.features.radio.presentation.screens.player.composables.AudioVisualizer
import com.istudio.tunify.features.radio.presentation.screens.player.composables.MarqueText
import com.istudio.tunify.features.radio.presentation.screens.player.composables.PlayerAddOns
import com.istudio.tunify.features.radio.presentation.screens.player.composables.PlayerControls
import com.istudio.tunify.features.radio.presentation.screens.player.composables.PlayerCoverArt
import com.istudio.tunify.features.radio.presentation.screens.player.composables.PlayerExtensions
import com.istudio.tunify.features.radio.presentation.screens.player.composables.PremiumNextButton
import com.istudio.tunify.features.radio.presentation.screens.player.composables.PremiumPlayPauseButton
import com.istudio.tunify.features.radio.presentation.screens.player.composables.PremiumPreviousButton
import com.istudio.tunify.features.radio.presentation.screens.player.composables.RadioLanguage
import com.istudio.tunify.features.radio.presentation.screens.player.composables.RadioLocation
import com.istudio.tunify.features.radio.presentation.screens.player.composables.VolumeSlider
import com.istudio.tunify.features.radio.presentation.screens.player.composables.randomGradientBackground

@androidx.annotation.OptIn(UnstableApi::class)
@Composable
fun PlayerScreen(
    modifier: Modifier = Modifier,
    data: RadioStation,
    isPlaying: Boolean = true,
    isInPipMode: Boolean = false,
    isBuffering: Boolean = false,
    isLiveStream: Boolean = false,
    isSameNetwork: Boolean = false,
    isConnectedToInternet: Boolean = false,
    pipSupported: Boolean,
    volume: Float = 0.7f,
    onVolumeChange: (Float) -> Unit = {},
    onPlayPauseToggle: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onClickCarPlay: () -> Unit, // retained for API parity
    onCastClick: () -> Unit,
    onFavouriteChange: (Boolean) -> Unit,
    voteCount: Int = 0,
    hasVoted: Boolean = false,
    onVoteClick: () -> Unit = {},
    sleepTimerRemainingMs: Long?,
    onStartSleepTimer: (Long) -> Unit,
    onCancelSleepTimer: () -> Unit,
    onPipClick: () -> Unit
) {
    val gradient = remember { randomGradientBackground() }
    val d = TunifyDimen.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(gradient)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    top = TunifyDimen.current.dimen50,
                    start = TunifyDimen.current.dimen20,
                    end = TunifyDimen.current.dimen20,
                    bottom = TunifyDimen.current.dimen50
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            /* -------------------- TOP: Info block -------------------- */
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Top,
                modifier = Modifier.fillMaxWidth()
            ) {
                Spacer(modifier = Modifier.height(d.dimen16))

                if(!isInPipMode){
                    PlayerExtensions(
                        isLiveStream = isLiveStream,
                        isBuffering = isBuffering,
                        pipSupported = pipSupported,
                        isSameNetwork = isSameNetwork,
                        onCastClick = onCastClick,
                        onPipClick = onPipClick
                    )
                }

                if(!isInPipMode){
                    Spacer(modifier = Modifier.height(d.dimen16))
                }

                PlayerCoverArt(data)

                if(!isInPipMode){
                    Spacer(modifier = Modifier.height(d.dimen24))

                    MarqueText(
                        stationName = data.name,
                        textStyle = MaterialTheme.typography.headlineMedium
                    )

                    RadioLanguage(data)
                    RadioLocation(data)

                    MarqueText(
                        stationName = data.state,
                        textStyle = MaterialTheme.typography.labelMedium
                    )
                }
            }

            if(!isInPipMode){
                /* -------------------- MIDDLE: Visualizer (flex, height-safe) -------------------- */
                BoxWithConstraints(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    val safeGap = d.dimen12
                    val diameter = (minOf(maxWidth, maxHeight) - safeGap * 2).coerceAtLeast(0.dp)

                    Box(
                        modifier = Modifier
                            .size(diameter),
                        contentAlignment = Alignment.Center
                    ) {
                        AudioVisualizer(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(d.dimen24)
                                .aspectRatio(1f)
                                .wrapContentSize(Alignment.Center),
                            isPlaying = isPlaying,
                            isConnectedToInternet = isConnectedToInternet
                        )
                    }
                }

                /* -------------------- BOTTOM: Volume + Controls -------------------- */
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Spacer(modifier = Modifier.height(d.dimen24))

                    PlayerAddOns(
                        data = data,
                        isPlaying = isPlaying,
                        isBuffering = isBuffering,
                        isConnectedToInternet = isConnectedToInternet,
                        onFavouriteChange = onFavouriteChange,
                        voteCount = voteCount,
                        hasVoted = hasVoted,
                        onVoteClick = onVoteClick,
                        sleepTimerRemainingMs = sleepTimerRemainingMs,
                        onStartSleepTimer = onStartSleepTimer,
                        onCancelSleepTimer = onCancelSleepTimer
                    )

                    Spacer(modifier = Modifier.height(d.dimen10))

                    VolumeSlider(
                        volume = volume,
                        onVolumeChange = onVolumeChange,
                        isConnectedToInternet = isConnectedToInternet
                    )

                    Spacer(modifier = Modifier.height(d.dimen24))

                    PlayerControls(
                        onPlayPauseToggle = onPlayPauseToggle,
                        onPrevious = onPrevious,
                        onNext = onNext,
                        isPlaying = isPlaying,
                        isBuffering = isBuffering,
                        isConnectedToInternet = isConnectedToInternet,
                        sleepTimerRemainingMs = sleepTimerRemainingMs,
                        onStartSleepTimer = onStartSleepTimer,
                        onCancelSleepTimer = onCancelSleepTimer
                    )
                }
            }
        }

        // Bottom connectivity bar overlay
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
                        .padding(d.dimen8)
                        .fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

/* -------------------------------- Preview -------------------------------- */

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
            pipSupported = true,
            volume = 0.7f,
            onVolumeChange = {},
            onPlayPauseToggle = {},
            onClickCarPlay = {},
            onCastClick = {},
            onFavouriteChange = {},
            isConnectedToInternet = true,
            sleepTimerRemainingMs = 30000L,
            onStartSleepTimer = {},
            onCancelSleepTimer = {},
            onPipClick = {},
            onPrevious = {},
            onNext = {}
        )
    }
}
