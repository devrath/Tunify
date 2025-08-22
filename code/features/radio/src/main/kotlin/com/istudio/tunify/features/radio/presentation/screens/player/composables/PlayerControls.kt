package com.istudio.tunify.features.radio.presentation.screens.player.composables

import androidx.compose.foundation.layout.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.istudio.tunify.core.model.RadioStation
import com.istudio.tunify.core.presentation.designsystem.theme.dimen.TunifyDimen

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
        val density = LocalDensity.current

        // Width-aware scale; shrink controls on compact devices
        val scale = when {
            maxWidth < 320.dp -> 0.80f
            maxWidth < 360.dp -> 0.88f
            maxWidth < 400.dp -> 0.94f
            else -> 1.0f
        }

        val d = TunifyDimen.current
        val sideButtonSize = (d.dimen48 * scale).coerceIn(36.dp, d.dimen48)
        val chipHeight = (d.dimen48 * scale).coerceIn(36.dp, d.dimen48)

        // Target sizes we *ask* the play button to use…
        val targetButtonSize = (d.dimen64 * scale).coerceIn(48.dp, d.dimen64)
        val playIconSize = (d.dimen36 * scale).coerceIn(24.dp, d.dimen36)

        // …but we also MEASURE its *actual* laid-out size to derive the ring.
        var measuredButtonSize: Dp? by remember { mutableStateOf(null) }
        val buttonOuterSize = measuredButtonSize ?: targetButtonSize

        // Ring params derived from the measured button
        val ringGap = (d.dimen4 * 0.5f * scale).coerceIn(1.dp, 6.dp)   // space between ring and button
        val ringStroke = (d.dimen4 * scale).coerceIn(2.dp, d.dimen4)
        // For Material3 indicator: inner diameter = (size - stroke), so:
        // size = button + 2*gap + stroke  -> ring hugs the outside precisely.
        val ringDiameter = buttonOuterSize + (ringGap * 2) + ringStroke

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: Sleep timer chip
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

            // Center: Play/Pause with buffering ring that hugs the measured button size
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .width(ringDiameter) // ensure no clipping of the ring
                    .wrapContentHeight()
            ) {
                if (isBuffering) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(ringDiameter),
                        strokeWidth = ringStroke,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }

                // We enforce a concrete size for the button, but still measure it to be exact
                Box(
                    modifier = Modifier
                        .size(targetButtonSize)
                        .onGloballyPositioned { coords ->
                            val px = maxOf(coords.size.width, coords.size.height)
                            measuredButtonSize = with(density) { px.toDp() }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    PremiumPlayPauseButton(
                        isPlaying = isPlaying,
                        isBuffering = isBuffering,
                        isConnectedToInternet = isConnectedToInternet,
                        onClick = onPlayPauseToggle,
                        buttonSize = targetButtonSize,
                        iconSize = playIconSize
                    )
                }
            }

            // Right: Favourite button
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
