@file:Suppress("UnusedImport")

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
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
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

enum class MediaButtonKind { PlayPause, Previous, Next }

data class MediaButtonIcons(
    val play: ImageVector = Icons.Filled.PlayArrow,
    val pause: ImageVector = Icons.Filled.Pause,
    val previous: ImageVector = Icons.Filled.SkipPrevious,
    val next: ImageVector = Icons.Filled.SkipNext
)

/**
 * One premium circular media button for Play/Pause, Previous, and Next.
 * - Play/Pause shows a breathing halo while playing (if enabled).
 * - Previous/Next share the same glossy gradient style.
 */
@Composable
fun PremiumMediaButton(
    kind: MediaButtonKind,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    // State
    isPlaying: Boolean = false,
    isBuffering: Boolean = false,
    isConnectedToInternet: Boolean = true,
    // Sizing
    buttonSize: Dp = TunifyDimen.current.dimen64,
    iconSize: Dp = TunifyDimen.current.dimen36,
    // Icons
    icons: MediaButtonIcons = MediaButtonIcons(),
) {
    val enabled = isConnectedToInternet && !isBuffering

    // Animations shared with your original style
    val anim = rememberInfiniteTransition(label = "mediaBtn")
    val phase by anim.animateFloat(
        initialValue = 0f,
        targetValue = 600f,
        animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing)),
        label = "phase"
    )
    val breath by anim.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breath"
    )
    val scale by animateFloatAsState(
        targetValue = if (enabled) 1f else 0.98f,
        animationSpec = tween(220, easing = FastOutSlowInEasing),
        label = "btnScale"
    )
    val elevation = if (enabled) 12.dp else 2.dp

    // Colors
    val primary = MaterialTheme.colorScheme.primary
    val onPrimary = MaterialTheme.colorScheme.onPrimary
    val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant
    val onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant
    val outline = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.18f)

    // Animated gradient fill when enabled; flat when disabled
    val fillBrush =
        if (enabled) {
            Brush.linearGradient(
                colors = listOf(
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

    // Pick icon & content description
    val icon: ImageVector = when (kind) {
        MediaButtonKind.PlayPause -> if (isPlaying) icons.pause else icons.play
        MediaButtonKind.Previous -> icons.previous
        MediaButtonKind.Next -> icons.next
    }
    val contentDescription: String = when (kind) {
        MediaButtonKind.PlayPause -> stringResource(
            if (isPlaying) R.string.str_action_pause else R.string.str_action_play
        )
        MediaButtonKind.Previous -> stringResource(R.string.str_action_previous)
        MediaButtonKind.Next -> stringResource(R.string.str_action_next)
    }

    Box(
        modifier = modifier.size(buttonSize + 16.dp),
        contentAlignment = Alignment.Center
    ) {
        // Breathing halo only for Play/Pause while actually playing
        if (enabled && kind == MediaButtonKind.PlayPause && isPlaying) {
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

        // Button
        IconButton(
            onClick = onClick,
            enabled = enabled,
            modifier = Modifier
                .size(buttonSize)
                .shadow(elevation, CircleShape, clip = false) // circular shadow
                .clip(CircleShape)                             // clip contents to circle
                .background(fillBrush, CircleShape)
                .border(1.dp, outline, CircleShape)
                .then(Modifier),
            colors = IconButtonDefaults.iconButtonColors(
                containerColor = Color.Transparent,
                contentColor = if (enabled) onPrimary else onSurfaceVariant,
                disabledContentColor = onSurfaceVariant
            )
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (enabled) onPrimary else onSurfaceVariant,
                modifier = Modifier.size(iconSize * scale)
            )
        }

        // Glossy top sheen (clipped to circle)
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

/* ---------------- Convenience wrappers (optional) ---------------- */

@Composable
fun PremiumPlayPauseButton(
    isPlaying: Boolean,
    isBuffering: Boolean,
    isConnectedToInternet: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    buttonSize: Dp = TunifyDimen.current.dimen64,
    iconSize: Dp = TunifyDimen.current.dimen36,
    icons: MediaButtonIcons = MediaButtonIcons(),
) = PremiumMediaButton(
    kind = MediaButtonKind.PlayPause,
    onClick = onClick,
    modifier = modifier,
    isPlaying = isPlaying,
    isBuffering = isBuffering,
    isConnectedToInternet = isConnectedToInternet,
    buttonSize = buttonSize,
    iconSize = iconSize,
    icons = icons
)

@Composable
fun PremiumPreviousButton(
    enabled: Boolean,
    isBuffering: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    buttonSize: Dp = TunifyDimen.current.dimen64,
    iconSize: Dp = TunifyDimen.current.dimen36,
    icons: MediaButtonIcons = MediaButtonIcons(),
) = PremiumMediaButton(
    kind = MediaButtonKind.Previous,
    onClick = onClick,
    modifier = modifier,
    isPlaying = false,
    isBuffering = isBuffering,
    isConnectedToInternet = enabled,
    buttonSize = buttonSize,
    iconSize = iconSize,
    icons = icons
)

@Composable
fun PremiumNextButton(
    enabled: Boolean,
    isBuffering: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    buttonSize: Dp = TunifyDimen.current.dimen64,
    iconSize: Dp = TunifyDimen.current.dimen36,
    icons: MediaButtonIcons = MediaButtonIcons(),
) = PremiumMediaButton(
    kind = MediaButtonKind.Next,
    onClick = onClick,
    modifier = modifier,
    isPlaying = false,
    isBuffering = isBuffering,
    isConnectedToInternet = enabled,
    buttonSize = buttonSize,
    iconSize = iconSize,
    icons = icons
)
