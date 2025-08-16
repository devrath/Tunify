package com.istudio.tunify.features.radio.presentation.screens.player.composables

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.istudio.tunify.core.presentation.designsystem.theme.dimen.TunifyDimen
import com.istudio.tunify.features.radio.R
import kotlin.math.min

@Composable
fun PremiumPlayPauseButton(
    isPlaying: Boolean,
    isBuffering: Boolean,
    isConnectedToInternet: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    buttonSize: Dp = TunifyDimen.current.dimen64,
    iconSize: Dp = TunifyDimen.current.dimen36,
    iconPlay: ImageVector = Icons.Filled.PlayArrow,
    iconPause: ImageVector = Icons.Filled.Pause
) {
    val enabled = isConnectedToInternet && !isBuffering

    // Animations
    val anim = rememberInfiniteTransition(label = "playBtn")
    val phase by anim.animateFloat(
        0f, 600f, infiniteRepeatable(tween(4200, easing = LinearEasing)), label = "phase"
    )
    val breath by anim.animateFloat(
        0.92f, 1.06f,
        infiniteRepeatable(tween(1600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "breath"
    )
    val scale by animateFloatAsState(
        targetValue = if (enabled) 1f else 0.98f,
        animationSpec = tween(220, easing = FastOutSlowInEasing),
        label = "btnScale"
    )
    val elevation = if (enabled) 12.dp else 2.dp

    val primary = MaterialTheme.colorScheme.primary
    val onPrimary = MaterialTheme.colorScheme.onPrimary
    val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant
    val onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant
    val outline = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.18f)

    val fillBrush =
        if (enabled) {
            Brush.linearGradient(
                listOf(
                    primary,
                    MaterialTheme.colorScheme.secondary,
                    MaterialTheme.colorScheme.tertiary,
                    primary
                ),
                start = Offset(-phase, 0f),
                end = Offset(300f - phase, 0f),
                tileMode = TileMode.Mirror
            )
        } else {
            Brush.verticalGradient(listOf(surfaceVariant, surfaceVariant))
        }

    Box(
        modifier = modifier.size(buttonSize + 16.dp),
        contentAlignment = Alignment.Center
    ) {
        // Breathing halo (behind)
        if (enabled && isPlaying) {
            Canvas(Modifier.size(buttonSize + 12.dp)) {
                val s: Size = this.size
                val radius = min(s.width, s.height) / 2f
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(primary.copy(alpha = 0.36f), Color.Transparent)
                    ),
                    radius = radius * breath
                )
            }
        }

        // The circular button with a circular shadow
        IconButton(
            onClick = onClick,
            enabled = enabled,
            modifier = Modifier
                .size(buttonSize)
                .shadow(elevation, CircleShape, clip = false) // circular shadow
                .clip(CircleShape)                             // clip contents to circle
                .background(fillBrush, CircleShape)
                .border(1.dp, outline, CircleShape)
                .then(Modifier), // keep last for clarity
            colors = IconButtonDefaults.iconButtonColors(
                containerColor = Color.Transparent,
                contentColor = if (enabled) onPrimary else onSurfaceVariant,
                disabledContentColor = onSurfaceVariant
            )
        ) {
            Icon(
                imageVector = if (isPlaying) iconPause else iconPlay,
                contentDescription = if (isPlaying)
                    stringResource(R.string.str_action_pause)
                else
                    stringResource(R.string.str_action_play),
                tint = if (enabled) onPrimary else onSurfaceVariant,
                modifier = Modifier.size(iconSize)
            )
        }

        // Glossy top sheen (clipped to circle so no rectangle shows)
        Canvas(Modifier.size(buttonSize).clip(CircleShape)) {
            drawIntoCanvas {
                val s: Size = this.size
                val w = s.width
                val h = s.height
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.14f), Color.Transparent)
                    ),
                    size = Size(w, h * 0.55f),
                    cornerRadius = CornerRadius(h / 2f, h / 2f),
                    blendMode = BlendMode.Softlight
                )
            }
        }
    }
}
