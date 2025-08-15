package com.istudio.tunify.features.radio.presentation.screens.player.composables

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import com.istudio.tunify.core.model.RadioStation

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
    onFavouriteChange: (Boolean) -> Unit
) {
    // Keep favourite state in sync with upstream
    var fav by rememberSaveable(data.id) { mutableStateOf(data.isFavourite) }
    LaunchedEffect(data.isFavourite) { fav = data.isFavourite }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // ---- Play/Pause (unchanged) ----
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(72.dp)
        ) {
            if (isBuffering) {
                CircularProgressIndicator(
                    modifier = Modifier.size(72.dp),
                    strokeWidth = 4.dp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }

            IconButton(
                onClick = onPlayPauseToggle,
                enabled = isConnectedToInternet && !isBuffering,
                modifier = Modifier
                    .size(64.dp)
                    .background(
                        if (isConnectedToInternet) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.surfaceVariant,
                        CircleShape
                    )
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = if (isPlaying) "Pause" else "Play",
                    tint = if (isConnectedToInternet) MaterialTheme.colorScheme.onPrimary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(36.dp)
                )
            }
        }

        // ---- Favourite (same logic, clearer structure) ----
        FavoriteHeartButton(
            selected = fav,
            onToggle = { newVal ->
                fav = newVal
                onFavouriteChange(newVal)
            },
            modifier = Modifier.size(48.dp)
        )
    }
}

/* ----------------------------------------------------------
 * Favorite Heart — clean, readable, self-contained
 * ---------------------------------------------------------- */
@Composable
private fun FavoriteHeartButton(
    selected: Boolean,
    onToggle: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()

    // Colors (animated)
    val bgColor by rememberFavBackground(selected)
    val iconTint by rememberFavIconTint(selected)

    // Scales (animated)
    val bounce = rememberToggleBounceScale(selected)          // one-shot bounce on toggle
    val press = rememberPressScale(pressed)                   // subtle shrink on press
    val heartbeat = if (selected) rememberHeartbeatScale() else 1f // lub-dub while selected
    val totalScale = bounce * press * heartbeat

    IconButton(
        onClick = { onToggle(!selected) },
        interactionSource = interaction,
        modifier = modifier
            .background(bgColor, CircleShape)
            .graphicsLayer {
                scaleX = totalScale
                scaleY = totalScale
            }
    ) {
        val icon = if (selected) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder
        Icon(
            imageVector = icon,
            contentDescription = if (selected) "Remove from favourites" else "Add to favourites",
            tint = iconTint,
            modifier = Modifier.size(28.dp)
        )
    }
}

/* ----------------------------------------------------------
 * Animation pieces (small, focused, easy to tweak)
 * ---------------------------------------------------------- */

@Composable
private fun rememberFavBackground(selected: Boolean) =
    animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primaryContainer
        else MaterialTheme.colorScheme.surfaceVariant,
        label = "fav-bg"
    )

@Composable
private fun rememberFavIconTint(selected: Boolean) =
    animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "fav-tint"
    )

@Composable
private fun rememberToggleBounceScale(selected: Boolean): Float {
    val pop = remember { Animatable(1f) }
    LaunchedEffect(selected) {
        if (selected) {
            pop.snapTo(0.85f) // quick dip
            pop.animateTo(
                1.12f,
                animationSpec = spring(dampingRatio = 0.45f, stiffness = 500f)
            )
            pop.animateTo(
                1f,
                animationSpec = spring(dampingRatio = 0.9f, stiffness = 300f)
            )
        } else {
            pop.animateTo(0.97f, animationSpec = spring())
            pop.animateTo(1f, animationSpec = spring())
        }
    }
    return pop.value
}

@Composable
private fun rememberPressScale(pressed: Boolean): Float {
    val press by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        label = "fav-press"
    )
    return press
}

@Composable
private fun rememberHeartbeatScale(): Float {
    // Lub-dub rhythm defined as keyframes
    val infinite = rememberInfiniteTransition(label = "fav-heartbeat")
    val scale by infinite.animateFloat(
        initialValue = 1f,
        targetValue = 1f, // keyframes below shape the curve
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = HeartbeatSpec.durationMs
                1.00f at 0
                1.13f at 120   // up (lub)
                0.98f at 240   // recoil
                1.00f at 360
                1.12f at 480   // up (dub)
                0.99f at 600
                1.00f at 750
                1.00f at 1100  // rest plateau
            },
            repeatMode = RepeatMode.Restart
        ),
        label = "fav-heartbeat-scale"
    )
    return scale
}

/* ----------------------------------------------------------
 * Tweakables in one place
 * ---------------------------------------------------------- */
private object HeartbeatSpec {
    const val durationMs = 1100 // slower = larger value, faster = smaller
}
