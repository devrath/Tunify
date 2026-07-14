package com.istudio.tunify.features.radio.presentation.screens.player.composables

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.istudio.tunify.features.radio.R
import java.util.Locale

/**
 * Pill-shaped vote control for the player. Shows the community vote count and
 * lets the listener push one vote to the Radio Browser directory. Once a vote
 * is accepted the pill locks into the "voted" state for this station.
 */
@Composable
fun VoteButton(
    voteCount: Int,
    hasVoted: Boolean,
    isEnabled: Boolean,
    onVoteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pop = remember { Animatable(1f) }
    LaunchedEffect(hasVoted) {
        if (hasVoted) {
            pop.snapTo(0.85f)
            pop.animateTo(1.1f, animationSpec = spring(dampingRatio = 0.45f, stiffness = 500f))
            pop.animateTo(1f, animationSpec = spring(dampingRatio = 0.9f, stiffness = 300f))
        }
    }

    val containerColor by animateColorAsState(
        targetValue = if (hasVoted) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.surfaceVariant,
        label = "vote-container"
    )
    val contentColor by animateColorAsState(
        targetValue = if (hasVoted) MaterialTheme.colorScheme.onPrimary
        else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "vote-content"
    )

    Surface(
        onClick = onVoteClick,
        enabled = isEnabled && !hasVoted,
        shape = CircleShape,
        color = containerColor,
        contentColor = contentColor,
        modifier = modifier
            .graphicsLayer {
                scaleX = pop.value
                scaleY = pop.value
            }
            .border(
                1.dp,
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.20f),
                CircleShape
            )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Icon(
                imageVector = if (hasVoted) Icons.Filled.ThumbUp else Icons.Outlined.ThumbUp,
                contentDescription = stringResource(
                    if (hasVoted) R.string.str_voted else R.string.str_vote_for_station
                ),
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = formatVoteCount(voteCount),
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(start = 6.dp)
            )
        }
    }
}

private fun formatVoteCount(count: Int): String = when {
    count >= 1_000_000 -> String.format(Locale.getDefault(), "%.1fM", count / 1_000_000f)
    count >= 1_000 -> String.format(Locale.getDefault(), "%.1fK", count / 1_000f)
    else -> count.toString()
}
