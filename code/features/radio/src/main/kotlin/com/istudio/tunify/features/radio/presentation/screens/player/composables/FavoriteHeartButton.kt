package com.istudio.tunify.features.radio.presentation.screens.player.composables

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import kotlin.math.min

/* ----------------------------------------------------------
 * Favorite Heart — premium look, same API
 * ---------------------------------------------------------- */
@Composable
fun FavoriteHeartButton(
    selected: Boolean,
    onToggle: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()

    // Icon tint animates with state
    val iconTint by rememberFavIconTint(selected)

    // Scale system
    val bounce = rememberToggleBounceScale(selected)          // one-shot bounce on toggle
    val press = rememberPressScale(pressed)                   // subtle shrink on press
    val heartbeat = if (selected) rememberHeartbeatScale() else 1f
    val totalScale = bounce * press * heartbeat

    // Animated prism sweep + halo when selected
    val infinite = rememberInfiniteTransition(label = "fav-premium")
    val phase by infinite.animateFloat(
        initialValue = 0f, targetValue = 600f,
        animationSpec = infiniteRepeatable(tween(4800, easing = FastOutSlowInEasing)),
        label = "phase"
    )
    val breath by infinite.animateFloat(
        initialValue = 0.92f, targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breath"
    )

    val outline = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.20f)
    val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val tertiary = MaterialTheme.colorScheme.tertiary

    val fillBrush =
        if (selected) {
            Brush.linearGradient(
                colors = listOf(primary, secondary, tertiary, primary),
                start = Offset(-phase, 0f),
                end = Offset(300f - phase, 0f),
                tileMode = TileMode.Mirror
            )
        } else {
            Brush.verticalGradient(listOf(surfaceVariant, surfaceVariant))
        }

    Box(modifier, contentAlignment = Alignment.Center) {
        // Breathing halo behind when selected
        if (selected) {
            Canvas(Modifier.fillMaxSize()) {
                val s: Size = this.size
                val radius = min(s.width, s.height) / 2f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(primary.copy(alpha = 0.33f), Color.Transparent)
                    ),
                    radius = radius * breath
                )
            }
        }

        // Button core (circular shadow + clip + prism/flat fill)
        IconButton(
            onClick = { onToggle(!selected) },
            interactionSource = interaction,
            modifier = Modifier
                .fillMaxSize()
                .shadow(if (selected) 10.dp else 2.dp, CircleShape, clip = false)
                .clip(CircleShape)
                .background(fillBrush, CircleShape)
                .border(1.dp, outline, CircleShape)
                .graphicsLayer {
                    scaleX = totalScale
                    scaleY = totalScale
                },
            colors = IconButtonDefaults.iconButtonColors(
                containerColor = Color.Transparent,
                contentColor = iconTint,
                disabledContentColor = iconTint
            )
        ) {
            val icon: ImageVector =
                if (selected) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder
            Icon(
                imageVector = icon,
                contentDescription = if (selected) "Remove from favourites" else "Add to favourites",
                tint = iconTint,
                modifier = Modifier.size(28.dp)
            )
        }

        // Glossy top sheen, clipped to circle (no rectangle bleed)
        Canvas(Modifier.fillMaxSize().clip(CircleShape)) {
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

/* ----------------------------------------------------------
 * Animation pieces (small, focused, easy to tweak)
 * ---------------------------------------------------------- */

@Composable
private fun rememberFavIconTint(selected: Boolean) =
    animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.onPrimary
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
        targetValue = if (pressed) 0.95f else 1f,
        label = "fav-press"
    )
    return press
}

@Composable
private fun rememberHeartbeatScale(): Float {
    // Lub-dub keyframes (premium cadence)
    val infinite = rememberInfiniteTransition(label = "fav-heartbeat")
    val scale by infinite.animateFloat(
        initialValue = 1f,
        targetValue = 1f, // shaped by keyframes
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = HeartbeatSpec.durationMs
                1.00f at 0
                1.13f at 120
                0.98f at 240
                1.00f at 360
                1.12f at 480
                0.99f at 600
                1.00f at 750
                1.00f at 1100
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
    const val durationMs = 1100
}
