@file:OptIn(ExperimentalMaterial3Api::class)

package com.istudio.tunify.features.radio.presentation.screens.player

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.media3.common.util.UnstableApi
import com.istudio.tunify.core.model.RadioStation
import com.istudio.tunify.features.radio.presentation.screens.player.composables.AudioVisualizer
import com.istudio.tunify.features.radio.presentation.screens.player.composables.CastButton
import com.istudio.tunify.features.radio.presentation.screens.player.composables.LiveAntennaIndicator
import com.istudio.tunify.features.radio.presentation.screens.player.composables.PlayerControls
import com.istudio.tunify.features.radio.presentation.screens.player.composables.PlayerCoverArt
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
    isBuffering: Boolean = false,
    isLiveStream: Boolean = false,
    volume: Float = 0.7f,
    onVolumeChange: (Float) -> Unit = {},
    onPlayPauseToggle: () -> Unit,
    onClickCarPlay: () -> Unit,
) {

    val gradient = remember { randomGradientBackground() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(gradient)
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                LiveAntennaIndicator(
                    modifier = Modifier.size(32.dp),
                    isLive = isLiveStream,
                    isBuffering = isBuffering
                )

                Spacer(modifier = Modifier.width(16.dp))

                CastButton(
                    modifier = Modifier.size(32.dp)
                )

                Spacer(modifier = Modifier.width(16.dp))

                IconButton(onClick = onClickCarPlay) {
                    Icon(
                        imageVector = Icons.Default.DirectionsCar,
                        contentDescription = "Connect to Android Auto",
                        modifier = Modifier.size(32.dp),
                        tint = MaterialTheme.colorScheme.onBackground
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            PlayerCoverArt(data)

            Spacer(modifier = Modifier.height(24.dp))

            if(data.name.isNotBlank()){
                Text(
                    text = data.name,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                )
            }
            if(data.language.isNotBlank()){
                RadioLanguage(data)
            }
            if(data.country.isNotBlank()){
                RadioLocation(data)
            }
            if(data.state.isNotBlank()){
                Text(
                    text = data.state,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White
                )
            }

            AudioVisualizer(isPlaying = isPlaying)

            Spacer(modifier = Modifier.height(24.dp))

            VolumeSlider(volume = volume, onVolumeChange = onVolumeChange)

            Spacer(modifier = Modifier.height(24.dp))

            PlayerControls(onPlayPauseToggle, isPlaying, isBuffering)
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
        longitude = 77.20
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
            onClickCarPlay = {}
        )
    }
}