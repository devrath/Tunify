package com.istudio.tunify.features.radio.presentation.screens.player.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.istudio.tunify.core.model.RadioStation
import com.istudio.tunify.core.presentation.designsystem.theme.TunifyAppTheme
import com.istudio.tunify.core.presentation.designsystem.theme.dimen.TunifyDimen
import com.istudio.tunify.core.presentation.designsystem.theme.previews.CompletePreviews
import com.istudio.tunify.features.radio.R

/* ----------------------------------------------------------
 * Public API (unchanged)
 * ---------------------------------------------------------- */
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

    Row(
        modifier = modifier.fillMaxWidth().wrapContentHeight(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {

        SleepTimerChip(
            remainingMs = sleepTimerRemainingMs,
            onStart = onStartSleepTimer,
            onCancel = onCancelSleepTimer,
            modifier = Modifier
                .wrapContentWidth()
                .height(TunifyDimen.current.dimen48)
        )


        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(TunifyDimen.current.dimen72)
        ) {
            if (isBuffering) {
                CircularProgressIndicator(
                    modifier = Modifier.size(TunifyDimen.current.dimen72),
                    strokeWidth = TunifyDimen.current.dimen4,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }

            IconButton(
                onClick = onPlayPauseToggle,
                enabled = isConnectedToInternet && !isBuffering,
                modifier = Modifier
                    .size(TunifyDimen.current.dimen64)
                    .background(
                        if (isConnectedToInternet) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.surfaceVariant,
                        CircleShape
                    )
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = if (isPlaying) stringResource(R.string.str_action_pause) else stringResource(R.string.str_action_play),
                    tint = if (isConnectedToInternet) MaterialTheme.colorScheme.onPrimary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(TunifyDimen.current.dimen36)
                )
            }
        }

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


@CompletePreviews
@Composable
private fun PlayerControlsPreview() {
    TunifyAppTheme {
        PlayerControls(
            onPlayPauseToggle = {},
            data = RadioStation(
                id = "station-001",
                name = "BBC World Service",
                streamUrl = "https://example.com/stream.m3u8",
                homepage = "https://www.bbc.co.uk/worldserviceradio",
                favicon = "https://example.com/favicon.ico",
                country = "United Kingdom",
                countryCode = "GB",
                countryFlag = "🇬🇧",
                state = "England",
                language = "English",
                tags = "news,world,public radio",
                codec = "AAC",
                bitrate = 128,
                votes = 5234,
                latitude = 51.5074,
                longitude = -0.1278,
                isFavourite = false
            ),
            isPlaying = true,
            isBuffering = false,
            isConnectedToInternet = true,
            onFavouriteChange = {},
            sleepTimerRemainingMs = null,
            onStartSleepTimer = {},
            onCancelSleepTimer = {}
        )
    }
}