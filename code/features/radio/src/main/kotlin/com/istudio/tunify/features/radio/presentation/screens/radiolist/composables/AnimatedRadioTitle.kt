package com.istudio.tunify.features.radio.presentation.screens.radiolist.composables

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.sin

/**
 * Animated, theme-aware radio title.
 *
 * - Uses MaterialTheme.typography.titleLarge
 * - Shimmering gradient text (primary → secondary → tertiary)
 * - Subtle heartbeat scale when [isPlaying] = true
 * - Minimal 5-bar underline equaliser
 */
@Composable
fun AnimatedRadioTitle(
    text: String,
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
    underlineHeight: Dp = 6.dp,
    shimmer: Boolean = true,
    heartbeat: Boolean = true
) {
    val colors = MaterialTheme.colorScheme
    val type = MaterialTheme.typography.titleLarge

    // Time bases
    val infinite = rememberInfiniteTransition(label = "radio-title")
    // Horizontal shift for shimmer
    val phaseX by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 600f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer-phase-x"
    )
    // Heartbeat scale (lub-dub cadence)
    val scale by infinite.animateFloat(
        initialValue = 1f,
        targetValue = 1f,
        animationSpec = if (heartbeat && isPlaying) {
            infiniteRepeatable(
                animation = keyframes {
                    durationMillis = 1100
                    1.00f at 0
                    1.08f at 120
                    0.98f at 240
                    1.00f at 360
                    1.07f at 480
                    0.99f at 600
                    1.00f at 750
                    1.00f at 1100
                },
                repeatMode = RepeatMode.Restart
            )
        } else {
            // Static scale when paused
            infiniteRepeatable(animation = tween(1), repeatMode = RepeatMode.Restart)
        },
        label = "title-heartbeat"
    )

    //Equaliser driver (0..2π)
    val t by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (isPlaying) 1200 else 1),
            repeatMode = RepeatMode.Restart
        ),
        label = "eq-phase"
    )

    // Animated gradient for the text (falls back to solid when shimmer=false)
    val gradientBrush: Brush = if (shimmer) {
        Brush.linearGradient(
            colors = listOf(colors.primary, colors.secondary, colors.tertiary, colors.primary),
            start = Offset(-phaseX, 0f),
            end = Offset(300f - phaseX, 0f)
        )
    } else {
        SolidColor(colors.onSurface)
    }

    val styled = buildAnnotatedString {
        withStyle(SpanStyle(brush = gradientBrush)) { append(text) }
    }

    Box(
        modifier = modifier
            .wrapContentSize()
            .graphicsLayer {
                // Offscreen composition avoids any edge artefacts with gradients
                compositingStrategy = CompositingStrategy.Offscreen
                scaleX = if (heartbeat) scale else 1f
                scaleY = if (heartbeat) scale else 1f
            },
        contentAlignment = Alignment.BottomStart
    ) {
        androidx.compose.material3.Text(
            text = styled,
            style = type
        )

        // Underline equaliser (5 bars) — draws within the text box, at the bottom
        Canvas(
            Modifier
                .matchParentSize()
                .padding(top = 2.dp) // tiny separation from glyphs
                .height(underlineHeight)
        ) {
            val w = size.width
            val h = underlineHeight.toPx().coerceAtMost(max(2f, size.height * 0.25f))
            val yBase = size.height - h

            // Bar layout
            val barCount = 5
            val gapPx = max(2f, w * 0.01f)
            val barWidth = ((w - (gapPx * (barCount - 1))) / barCount).coerceAtLeast(2f)

            // Animate each bar height by phase-shifted sines
            val amps = FloatArray(barCount) { i ->
                // amplitude between 40%..100% of h
                (0.4f + 0.6f * abs(sin(t + i * 0.7f))).toFloat()
            }

            val barColor = if (isPlaying) colors.primary else colors.outlineVariant
            repeat(barCount) { i ->
                val x = i * (barWidth + gapPx)
                val bh = h * amps[i]
                // Optional: slight head/tail rounding impression with top-down gradient
                val brush = Brush.verticalGradient(
                    colors = listOf(
                        barColor,
                        barColor.copy(alpha = 0.75f),
                        barColor.copy(alpha = 0.55f)
                    )
                )
                drawRect(
                    brush = brush,
                    topLeft = Offset(x, yBase + (h - bh)),
                    size = Size(barWidth, bh)
                )
            }
        }
    }
}