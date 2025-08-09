package com.istudio.tunify.features.radio.presentation.screens.player.composables

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

// --- Color palette for a premium feel ---
val calmBlue = Color(0xFF5B86E5)
val vibrantMagenta = Color(0xFF36D1DC)

/**
 * A premium, intuitive audio visualizer with glowing bars, dynamic gradients,
 * and spring-based animations.
 *
 * @param modifier The modifier to be applied to the visualizer container.
 * @param barCount The number of bars to display in the visualizer.
 * @param barWidth The width of each individual bar.
 * @param barMaxHeight The maximum height a bar can animate to.
 * @param barCornerRadius The corner radius for each bar.
 * @param isConnectedToInternet Connectivity status
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AudioVisualizer(
    modifier: Modifier = Modifier,
    barCount: Int = 10,
    barWidth: Dp = 8.dp,
    barMaxHeight: Dp = 40.dp,
    barCornerRadius: Dp = 4.dp,
    isPlaying: Boolean = false,
    isConnectedToInternet: Boolean = false
) {
    // Check if the visualizer should be displayed (only show if connected to the internet)
    if (!isConnectedToInternet) {
        return // If not connected, do not render the visualizer
    }

    // Use Material 3 colors for a premium, consistent feel
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary

    Box(
        modifier = Modifier.height(50.dp),
        contentAlignment = Alignment.Center
    ) {
        if (isPlaying) {
            val animatedHeights = remember { mutableStateListOf<Animatable<Float, *>>() }
            val density = LocalDensity.current

            // Initialize Animatable holders for each bar once.
            LaunchedEffect(Unit) {
                repeat(barCount) {
                    animatedHeights.add(Animatable(0f))
                }
            }

            // This LaunchedEffect will endlessly animate the bars to random heights.
            LaunchedEffect(animatedHeights) {
                if (animatedHeights.isEmpty()) return@LaunchedEffect
                while (true) {
                    animatedHeights.forEachIndexed { index, animatable ->
                        launch {
                            // Stagger the animation start for a more organic, wave-like feel.
                            delay(index * 50L)
                            animatable.animateTo(
                                targetValue = Random.nextFloat(), // Animate to a random fraction of max height.
                                animationSpec = spring(dampingRatio = 0.4f, stiffness = 200f)
                            )
                        }
                    }
                    // Wait before starting the next wave of animations.
                    delay(800)
                }
            }

            Row(
                modifier = modifier.height(barMaxHeight),
                horizontalArrangement = Arrangement.spacedBy(barWidth / 2)
            ) {
                if (animatedHeights.isNotEmpty()) {
                    animatedHeights.forEach { animatable ->
                        val heightFraction = animatable.value
                        val barHeight = barMaxHeight * heightFraction

                        // Convert Dp to Px for Canvas drawing
                        val barWidthPx = with(density) { barWidth.toPx() }
                        val barHeightPx = with(density) { barHeight.toPx() }
                        val cornerRadiusPx = with(density) { barCornerRadius.toPx() }

                        Canvas(
                            modifier = Modifier
                                .width(barWidth)
                                .fillMaxHeight()
                        ) {
                            // Draw the glow and the bar in one step
                            drawContext.canvas.nativeCanvas.apply {
                                val nativePaint = android.graphics.Paint().apply {
                                    isAntiAlias = true
                                    // Set the glow color and shadow layer
                                    setShadowLayer(
                                        cornerRadiusPx * 2,
                                        0f,
                                        0f,
                                        secondaryColor.copy(alpha = 0.4f).toArgb() // Glow with secondary color
                                    )
                                }

                                val brush = Brush.verticalGradient(
                                    colors = listOf(primaryColor, secondaryColor),
                                    startY = size.height - barHeightPx,
                                    endY = size.height
                                )

                                // First, draw the main bar shape using the brush
                                drawRoundRect(
                                    brush = brush,
                                    topLeft = Offset(x = 0f, y = size.height - barHeightPx),
                                    size = Size(width = barWidthPx, height = barHeightPx),
                                    cornerRadius = CornerRadius(cornerRadiusPx)
                                )

                                // Then, draw the same shape again using the native paint to create the glow
                                if (barHeightPx > 0) {
                                    drawRoundRect(
                                        0f,                         // left
                                        size.height-barHeightPx,  // top
                                        barWidthPx,                 // right
                                        size.height,                // bottom
                                        cornerRadiusPx,             // rx
                                        cornerRadiusPx,             // ry
                                        nativePaint
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- Preview Function ---
@Preview(showBackground = true, backgroundColor = 0xFF1A1A1A)
@Composable
fun PremiumVisualizerPreview() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp),
        contentAlignment = Alignment.Center
    ) {
        AudioVisualizer(isConnectedToInternet = true) // Set to true to show the visualizer
    }
}