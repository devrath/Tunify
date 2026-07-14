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
 *  - Centre: Vote pill (Radio Browser community votes)
 *  - Right: Favourite toggle
 *
 * External deps you already have:
 *  - SleepTimerChip(...)
 *  - VoteButton(...)
 *  - FavoriteHeartButton(...)
 *  - PremiumPlayPauseButton(...)
 *  - PremiumPreviousButton(...)
 *  - PremiumNextButton(...)
 */
@Composable
fun PlayerAddOns(
    data: RadioStation,
    isPlaying: Boolean,
    isBuffering: Boolean,
    isConnectedToInternet: Boolean,
    onFavouriteChange: (Boolean) -> Unit,
    voteCount: Int,
    hasVoted: Boolean,
    onVoteClick: () -> Unit,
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

        Row(
            modifier = Modifier.fillMaxWidth().fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left: Sleep timer
            Box(
                modifier = Modifier
                    .wrapContentHeight().weight(1f),
                contentAlignment = Alignment.Center
            ) {
                SleepTimerChip(
                    remainingMs = sleepTimerRemainingMs,
                    onStart = onStartSleepTimer,
                    onCancel = onCancelSleepTimer,
                    modifier = Modifier.height(chipHeight)
                )
            }

            // Centre: Community vote
            Box(
                modifier = Modifier
                    .wrapContentHeight().weight(1f),
                contentAlignment = Alignment.Center
            ) {
                VoteButton(
                    voteCount = voteCount,
                    hasVoted = hasVoted,
                    isEnabled = isConnectedToInternet,
                    onVoteClick = onVoteClick
                )
            }

            // Right: Favourite
            Box(
                modifier = Modifier
                    .wrapContentHeight().weight(1f),
                contentAlignment = Alignment.Center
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