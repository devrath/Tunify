package com.istudio.tunify.features.radio.presentation.screens.player.composables

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

/**
 * AuroraAudioOrb — a circular, premium-feel audio visualizer.
 *
 * - Radial bars with spring-based motion
 * - Rotating sweep highlight around the ring
 * - Breathing central glow
 * - Hides entirely when not connected to internet (to mirror your earlier behavior)
 */
@Composable
fun AudioVisualizer(
    modifier: Modifier = Modifier,
    isPlaying: Boolean,
    isConnectedToInternet: Boolean,
    barCount: Int = 48,
    innerRadius: Dp = 28.dp,
    barMaxLength: Dp = 20.dp,
    barWidth: Dp = 3.dp,
    barCornerRadius: Dp = 2.dp,
    glowRadius: Dp = 56.dp
) {
    if (!isConnectedToInternet) return

    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.tertiary
    val outline = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)

    val density = LocalDensity.current
    val scope = rememberCoroutineScope()

    val barWidthPx = with(density) { barWidth.toPx() }
    val innerPx = with(density) { innerRadius.toPx() }
    val maxLenPx = with(density) { barMaxLength.toPx() }
    val cornerPx = with(density) { barCornerRadius.toPx() }
    val glowPx = with(density) { glowRadius.toPx() }

    // Overall size = inner radius + bar length + extra padding (both sides)
    val edgePadding = 12.dp
    val canvasRadius = innerRadius + barMaxLength + edgePadding
    val canvasSize = canvasRadius * 2

    // Animated heights for each bar (0..1 fraction)
    val heights = remember(barCount) { List(barCount) { Animatable(0f) } }

    // Rotating sweep highlight + breathing center glow
    val infinite = rememberInfiniteTransition(label = "orbInfinite")
    val sweepRotation by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            tween(durationMillis = 4000, easing = LinearEasing)
        ),
        label = "sweepRotation"
    )
    val breath by infinite.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breath"
    )

    // Animate bars while playing; collapse bars when paused.
    LaunchedEffect(isPlaying, barCount) {
        if (isPlaying) {
            while (true) {
                heights.forEachIndexed { i, anim ->
                    // Target random but smooth; bias a little to create subtle waves
                    val target = (0.15f + 0.85f * Random.nextFloat())
                    scope.launch {
                        anim.animateTo(
                            targetValue = target,
                            animationSpec = spring(
                                dampingRatio = 0.55f,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        )
                    }
                }
                delay(500)
            }
        } else {
            // Collapse bars quickly on pause
            heights.forEach { anim ->
                scope.launch {
                    anim.animateTo(
                        targetValue = 0f,
                        animationSpec = tween(320, easing = FastOutSlowInEasing)
                    )
                }
            }
        }
    }

    // Draw
    Box(modifier = modifier.size(canvasSize), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(canvasSize)) {
            val center = Offset(size.width / 2f, size.height / 2f)

            // 1) Subtle base ring
            drawCircle(
                color = outline,
                center = center,
                radius = innerPx,
                style = Stroke(width = max(1f, barWidthPx / 2f))
            )

            // 2) Breathing central glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(primary.copy(alpha = 0.35f), Color.Transparent),
                    center = center,
                    radius = glowPx * breath
                ),
                center = center,
                radius = glowPx * breath
            )

            // 3) Radial bars
            val angleStep = 360f / barCount.coerceAtLeast(1)
            val barGradient = listOf(primary, secondary)

            for (i in 0 until barCount) {
                val angleDeg = i * angleStep
                val fraction = heights.getOrNull(i)?.value ?: 0f
                val clamped = min(1f, max(0f, fraction))
                val len = max(1f, maxLenPx * (0.12f + 0.88f * clamped))

                // Draw each bar as a rounded rect, oriented outward from the center
                withTransform({
                    rotate(degrees = angleDeg, pivot = center)
                }) {
                    val topLeft = Offset(
                        x = center.x - (barWidthPx / 2f),
                        y = center.y - innerPx - len
                    )
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = barGradient,
                            startY = topLeft.y,
                            endY = topLeft.y + len
                        ),
                        topLeft = topLeft,
                        size = Size(width = barWidthPx, height = len),
                        cornerRadius = CornerRadius(cornerPx, cornerPx)
                    )
                }
            }

            // 4) Rotating sweep highlight around the ring
            val sweepBrush = Brush.sweepGradient(
                colors = listOf(
                    Color.Transparent,
                    secondary.copy(alpha = 0.6f),
                    Color.Transparent
                ),
                center = center
            )
            withTransform({
                rotate(sweepRotation, center)
            }) {
                drawCircle(
                    brush = sweepBrush,
                    center = center,
                    radius = innerPx + (maxLenPx * 0.6f),
                    style = Stroke(width = max(2f, barWidthPx))
                )
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF121212)
@Composable
private fun AuroraAudioOrbPlayingPreview() {
    Box(Modifier.size(180.dp), contentAlignment = Alignment.Center) {
        AudioVisualizer(
            isPlaying = true,
            isConnectedToInternet = true
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF121212)
@Composable
private fun AuroraAudioOrbPausedPreview() {
    Box(Modifier.size(180.dp), contentAlignment = Alignment.Center) {
        AudioVisualizer(
            isPlaying = false,
            isConnectedToInternet = true
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF121212)
@Composable
private fun AuroraAudioOrbOfflinePreview() {
    Box(Modifier.size(180.dp), contentAlignment = Alignment.Center) {
        AudioVisualizer(
            isPlaying = true,
            isConnectedToInternet = false // hidden
        )
    }
}
