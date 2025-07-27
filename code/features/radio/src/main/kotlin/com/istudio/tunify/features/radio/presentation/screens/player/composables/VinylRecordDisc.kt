package com.istudio.tunify.features.radio.presentation.screens.player.composables

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke

@Composable
fun VinylRecordDisc(
    modifier: Modifier = Modifier,
    isPlaying: Boolean = true
) {
    // Rotation Animation
    val infiniteTransition = rememberInfiniteTransition(label = "vinyl_rotation_transition")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "vinyl_rotation_angle"
    )

    val centerBrush = remember {
        Brush.radialGradient(
            colors = listOf(Color.White, Color.LightGray, Color.DarkGray),
            radius = 20f
        )
    }

    // Final Modifier: Rotation if playing
    val animatedModifier = modifier
        .then(if (isPlaying) Modifier.rotate(rotation) else Modifier)
        .aspectRatio(1f)

    Canvas(modifier = animatedModifier) {
        val outerRadius = size.minDimension / 2f
        val labelRadius = outerRadius * 0.45f
        val centerRadius = labelRadius * 0.35f
        val baseColor = Color(0xFF1a1a1a)
        val grooveColor = Color(0xFF2e2e2e)
        val labelColor = Color(0xFF111111)

        // Outer black disc
        drawCircle(color = baseColor, radius = outerRadius)

        // Grooves
        val ringCount = 60
        val ringSpacing = (outerRadius - labelRadius) / ringCount
        for (i in 1..ringCount) {
            drawCircle(
                color = grooveColor.copy(alpha = 0.3f),
                radius = labelRadius + (i * ringSpacing),
                style = Stroke(width = 1f)
            )
        }

        // Label
        drawCircle(color = labelColor, radius = labelRadius)

        // Center pin area
        drawCircle(brush = centerBrush, radius = centerRadius)
    }
}