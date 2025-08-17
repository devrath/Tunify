package com.istudio.tunify.features.radio.presentation.screens.player.composables

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.istudio.tunify.core.model.RadioStation
import com.istudio.tunify.core.presentation.designsystem.theme.TunifyAppTheme
import com.istudio.tunify.core.presentation.designsystem.theme.dimen.TunifyDimen
import com.istudio.tunify.core.presentation.designsystem.theme.previews.CompletePreviews
import com.istudio.tunify.features.radio.R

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

    val buttonArea = TunifyDimen.current.dimen72

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left slot (flex): Sleep timer chip stays on the left; centre won't move.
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
                modifier = Modifier.height(TunifyDimen.current.dimen48)
            )
        }

        //Centre slot (fixed): Play/Pause & buffering overlay always centred.
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .width(buttonArea)
                .wrapContentHeight()
        ) {
            if (isBuffering) {
                CircularProgressIndicator(
                    modifier = Modifier.size(TunifyDimen.current.dimen72),
                    strokeWidth = TunifyDimen.current.dimen4,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }

            PremiumPlayPauseButton(
                isPlaying = isPlaying,
                isBuffering = isBuffering,
                isConnectedToInternet = isConnectedToInternet,
                onClick = onPlayPauseToggle,
                buttonSize = TunifyDimen.current.dimen64,
                iconSize = TunifyDimen.current.dimen36
            )
        }

        // Right slot (flex): Favourite button pinned to the right; centre won't move.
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
                modifier = Modifier.size(TunifyDimen.current.dimen48)
            )
        }
    }
}
