package com.istudio.tunify.features.radio.presentation.screens.player.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.istudio.tunify.core.model.RadioStation
import com.istudio.tunify.core.presentation.designsystem.theme.dimen.TunifyDimen

/**
 * Player controls bar:
 *  - Left: Sleep timer chip
 *  - Center: Previous | [ Play/Pause with buffering ring ] | Next
 *  - Right: Favorite toggle
 *
 * External deps you already have:
 *  - SleepTimerChip(...)
 *  - FavoriteHeartButton(...)
 *  - PremiumPlayPauseButton(...)
 *  - PremiumPreviousButton(...)
 *  - PremiumNextButton(...)
 */
@Composable
fun PlayerControls(
    onPlayPauseToggle: () -> Unit,
    data: RadioStation,
    isPlaying: Boolean,
    isBuffering: Boolean,
    isConnectedToInternet: Boolean,
    onFavouriteChange: (Boolean) -> Unit,
    sleepTimerRemainingMs: Long?,
    onStartSleepTimer: (Long) -> Unit,
    onCancelSleepTimer: () -> Unit,
    modifier: Modifier = Modifier
) {
    var fav by rememberSaveable(data.id) { mutableStateOf(data.isFavourite) }
    LaunchedEffect(data.isFavourite) { fav = data.isFavourite }

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        // Width-aware scaling to keep controls comfy on compact widths
        val scale = when {
            maxWidth < 320.dp -> 0.80f
            maxWidth < 360.dp -> 0.88f
            maxWidth < 400.dp -> 0.94f
            else -> 1.0f
        }

        val d = TunifyDimen.current
        val sideButtonSize = (d.dimen48 * scale).coerceIn(36.dp, d.dimen48)
        val chipHeight = (d.dimen48 * scale).coerceIn(36.dp, d.dimen48)

        // Central play/pause target sizes
        val centerButtonSize: Dp = (d.dimen64 * scale).coerceIn(48.dp, d.dimen64)
        val centerIconSize: Dp = (d.dimen36 * scale).coerceIn(24.dp, d.dimen36)

        // Ring params: ring hugs the outside of the button (Material3 indicator: inner = size - stroke)
        val ringGap: Dp = (d.dimen4 * 0.5f * scale).coerceIn(1.dp, 6.dp)
        val ringStroke: Dp = (d.dimen4 * scale).coerceIn(2.dp, d.dimen4)
        val ringDiameter: Dp = centerButtonSize + (ringGap * 2) + ringStroke

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: Sleep timer
            Box(
                modifier = Modifier
                    .weight(1f)
                    .wrapContentHeight(),
                contentAlignment = Alignment.CenterStart
            ) {
                SleepTimerChip(
                    remainingMs = sleepTimerRemainingMs,
                    onStart = onStartSleepTimer,
                    onCancel = onCancelSleepTimer,
                    modifier = Modifier.height(chipHeight)
                )
            }

            // Center cluster: Previous | [ ring + play/pause ] | Next
            MediaControlsRow(
                isPlaying = isPlaying,
                isBuffering = isBuffering,
                isConnectedToInternet = isConnectedToInternet,
                onPrevious = { /* hook up if you support prev */ },
                onPlayPause = onPlayPauseToggle,
                onNext = { /* hook up if you support next */ },
                centerButtonSize = centerButtonSize,
                centerIconSize = centerIconSize,
                ringDiameter = ringDiameter,
                ringStroke = ringStroke
            )

            // Right: Favourite
            Box(
                modifier = Modifier
                    .weight(1f)
                    .wrapContentHeight(),
                contentAlignment = Alignment.CenterEnd
            ) {
                FavoriteHeartButton(
                    selected = fav,
                    onToggle = { newVal ->
                        fav = newVal
                        onFavouriteChange(newVal)
                    },
                    modifier = Modifier.size(sideButtonSize)
                )
            }
        }
    }
}

@Composable
private fun MediaControlsRow(
    isPlaying: Boolean,
    isBuffering: Boolean,
    isConnectedToInternet: Boolean,
    onPrevious: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    centerButtonSize: Dp,
    centerIconSize: Dp,
    ringDiameter: Dp,
    ringStroke: Dp,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.wrapContentHeight(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        PremiumPreviousButton(
            enabled = isConnectedToInternet,
            isBuffering = isBuffering,
            onClick = onPrevious,
            buttonSize = TunifyDimen.current.dimen52,
            iconSize = TunifyDimen.current.dimen28
        )

        // Center stack: indeterminate spinner *around* the play/pause button
        Box(
            modifier = Modifier.size(ringDiameter),
            contentAlignment = Alignment.Center
        ) {
            if (isBuffering) {
                // Indeterminate -> animates/rotates automatically
                CircularProgressIndicator(
                    modifier = Modifier.size(ringDiameter), // occupy full ring
                    strokeWidth = ringStroke,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }

            PremiumPlayPauseButton(
                isPlaying = isPlaying,
                isBuffering = isBuffering,
                isConnectedToInternet = isConnectedToInternet,
                onClick = onPlayPause,
                buttonSize = centerButtonSize,
                iconSize = centerIconSize
            )
        }

        PremiumNextButton(
            enabled = isConnectedToInternet,
            isBuffering = isBuffering,
            onClick = onNext,
            buttonSize = TunifyDimen.current.dimen52,
            iconSize = TunifyDimen.current.dimen28
        )
    }
}
