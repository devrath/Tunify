package com.istudio.tunify.features.radio.presentation.screens.player.composables

import android.os.Build
import androidx.annotation.RequiresApi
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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

/**
 * RowAudioVisualizer — premium linear visualizer with:
 * - Organic, wave-like motion with subtle randomness
 * - Breathing glow (pulse) and glossy highlight on each bar
 * - Smooth collapse when paused
 * - Minimal allocations + adapts to barCount changes
 */
@RequiresApi(Build.VERSION_CODES.VANILLA_ICE_CREAM)
@Composable
fun RowAudioVisualizer(
    modifier: Modifier = Modifier,
    barCount: Int = 16,
    barWidth: Dp = 6.dp,
    barSpacing: Dp = 4.dp,
    barMaxHeight: Dp = 48.dp,
    barCornerRadius: Dp = 3.dp,
    minIdleFraction: Float = 0.08f, // how tall bars stay when paused
    isPlaying: Boolean = false
) {
    // If not playing, we still render (for a subtle idle line), but collapse bars.
    val density = LocalDensity.current
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.tertiary
    val trackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.20f)
    val shadowBaseColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.40f)

    val barWidthPx = with(density) { barWidth.toPx() }
    val barMaxHeightPx = with(density) { barMaxHeight.toPx() }
    val cornerRadiusPx = with(density) { barCornerRadius.toPx() }

    // Animated heights 0..1 for each bar
    val heights = remember(barCount) { mutableStateListOf<Animatable<Float, *>>().apply {
        repeat(barCount) { add(Animatable(if (isPlaying) 0f else minIdleFraction)) }
    } }

    // Adjust list size when barCount changes
    LaunchedEffect(barCount) {
        when {
            heights.size < barCount -> repeat(barCount - heights.size) { heights.add(Animatable(minIdleFraction)) }
            heights.size > barCount -> repeat(heights.size - barCount) { heights.removeAt(heights.lastIndex) }
        }
    }

    // Pulse for glow (breathing)
    val infinite = rememberInfiniteTransition(label = "visualizerInfinite")
    val glowPulse by infinite.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowPulse"
    )

    // A slow phase used to bias targets so bars animate in waves, not pure random
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 2f * PI.toFloat(),
        animationSpec = infiniteRepeatable(
            tween(4200, easing = LinearEasing)
        ),
        label = "wavePhase"
    )

    // Animate bars: while playing we keep nudging to new targets; when paused collapse to idle
    LaunchedEffect(isPlaying, barCount) {
        if (isPlaying) {
            while (true) {
                // Wave-y targets with small randomness
                for (i in 0 until heights.size) {
                    val wave = 0.5f * (1f + sin((i * 0.55f) + phase)) // 0..1
                    val jitter = 0.15f * Random.nextFloat()           // 0..0.15
                    val target = (0.15f + 0.85f * (0.65f * wave + jitter)).coerceIn(0f, 1f)

                    launch {
                        // slight stagger for nicer flow
                        delay((i * 22L))
                        heights[i].animateTo(
                            targetValue = target,
                            animationSpec = spring(
                                dampingRatio = 0.55f,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        )
                    }
                }
                // Start next wave after a short interval
                delay(500L)
            }
        } else {
            // Collapse smoothly to idle fraction
            heights.forEachIndexed { i, anim ->
                launch {
                    delay((i * 12L))
                    anim.animateTo(
                        targetValue = minIdleFraction.coerceIn(0f, 1f),
                        animationSpec = tween(300, easing = FastOutSlowInEasing)
                    )
                }
            }
        }
    }

    Box(
        modifier = modifier
            .height(barMaxHeight)
            .semantics {
                this.contentDescription = if (isPlaying) "Audio visualizer, playing" else "Audio visualizer, paused"
            },
        contentAlignment = Alignment.Center
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(barSpacing),
            verticalAlignment = Alignment.CenterVertically
        ) {
            heights.forEachIndexed { index, anim ->
                val fraction = anim.value.coerceIn(0f, 1f)
                val barHeightPx = max(1f, barMaxHeightPx * fraction)

                Canvas(
                    modifier = Modifier
                        .width(barWidth)
                        .height(barMaxHeight)
                ) {
                    // Background "track" (so low bars still look intentional)
                    val trackTop = size.height - max(2f, barMaxHeightPx * 0.18f)
                    drawRoundRect(
                        color = trackColor,
                        topLeft = Offset(x = 0f, y = trackTop),
                        size = Size(width = barWidthPx, height = size.height - trackTop),
                        cornerRadius = CornerRadius(cornerRadiusPx)
                    )

                    // Gradient fill for the active bar
                    val barTop = size.height - barHeightPx
                    val gradient = Brush.verticalGradient(
                        colors = listOf(
                            secondary.copy(alpha = 0.95f),
                            primary.copy(alpha = 0.95f)
                        ),
                        startY = barTop,
                        endY = size.height
                    )

                    // Main bar
                    drawRoundRect(
                        brush = gradient,
                        topLeft = Offset(x = 0f, y = barTop),
                        size = Size(width = barWidthPx, height = barHeightPx),
                        cornerRadius = CornerRadius(cornerRadiusPx)
                    )

                    // Glossy highlight near the top of the bar for a premium look
                    val glossHeight = min(barHeightPx * 0.25f, cornerRadiusPx * 2f)
                    if (glossHeight > 1f) {
                        drawRoundRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(Color.White.copy(alpha = 0.25f), Color.Transparent),
                                startY = barTop,
                                endY = barTop + glossHeight
                            ),
                            topLeft = Offset(x = 0f, y = barTop),
                            size = Size(width = barWidthPx, height = glossHeight),
                            cornerRadius = CornerRadius(cornerRadiusPx)
                        )
                    }

                    // Soft glow (using native shadow); pulse radius slightly
                    if (barHeightPx > 1f) {
                        val shadowRadius = cornerRadiusPx * 1.6f * glowPulse
                        val canvas = drawContext.canvas.nativeCanvas
                        val paint = android.graphics.Paint().apply {
                            isAntiAlias = true
                            setShadowLayer(shadowRadius, 0f, 0f, shadowBaseColor.toArgb())
                        }
                        // Draw the same rounded rect as glow layer
                        canvas.drawRoundRect(
                            0f,
                            barTop,
                            barWidthPx,
                            size.height,
                            cornerRadiusPx,
                            cornerRadiusPx,
                            paint
                        )
                    }

                    // Tiny “spark” that travels along the row (adds life)
                    val spark = 0.5f * (1f + sin((index * 0.4f) + phase * 2f))
                    if (spark > 0.85f && barHeightPx > 6f) {
                        val sparkHeight = min(6f, barHeightPx * 0.18f)
                        val sparkTop = barTop + (barHeightPx * 0.15f)
                        drawRoundRect(
                            color = Color.White.copy(alpha = (spark - 0.85f) / 0.15f * 0.35f),
                            topLeft = Offset(x = 0f, y = sparkTop),
                            size = Size(width = barWidthPx, height = sparkHeight),
                            cornerRadius = CornerRadius(min(cornerRadiusPx, sparkHeight / 2f))
                        )
                    }
                }
            }
        }
    }
}
