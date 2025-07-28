@file:OptIn(ExperimentalMaterial3Api::class)

package com.istudio.tunify.features.radio.presentation.screens.player

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.istudio.tunify.core.model.RadioStation
import com.istudio.tunify.features.radio.presentation.screens.player.composables.AudioVisualizer
import com.istudio.tunify.features.radio.presentation.screens.player.composables.PlayerControls
import com.istudio.tunify.features.radio.presentation.screens.player.composables.PlayerCoverArt
import com.istudio.tunify.features.radio.presentation.screens.player.composables.VolumeSlider
import com.istudio.tunify.features.radio.presentation.screens.player.composables.randomGradientBackground

@Composable
fun PlayerScreen(
    modifier: Modifier = Modifier,
    data: RadioStation,
    viewModel: PlayerViewModel,
    isPlaying: Boolean = true,
    isBuffering: Boolean = false,
    volume: Float = 0.7f,
    onVolumeChange: (Float) -> Unit = {},
    onPlayPauseToggle: () -> Unit,
) {

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(randomGradientBackground())
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {

            Spacer(modifier = Modifier.height(16.dp))

            Box(
                modifier = Modifier.height(64.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                if(data.bitrate!=0){
                    Text(
                        text = "(${data.bitrate})",
                        style = MaterialTheme.typography.bodySmall.copy(color = Color.White)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier.height(64.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                if (isBuffering) {
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.size(32.dp),
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }

            PlayerCoverArt(data)

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = data.name,
                style = MaterialTheme.typography.labelLarge,
                color = Color.White
            )

            Box(
                modifier = Modifier.height(64.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                if (isPlaying) {
                    // The visualizer will only be composed and drawn when playing
                    AudioVisualizer()
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            VolumeSlider(volume = volume, onVolumeChange = onVolumeChange)

            Spacer(modifier = Modifier.height(24.dp))

            PlayerControls(onPlayPauseToggle, isPlaying)
        }
    }
}