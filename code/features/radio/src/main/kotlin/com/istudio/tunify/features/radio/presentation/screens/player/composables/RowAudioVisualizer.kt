package com.istudio.tunify.features.radio.presentation.screens.player.composables

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

@Composable
fun RowAudioVisualizer(
    modifier: Modifier = Modifier,
    barCount: Int = 10,
    barWidth: Dp = 8.dp,
    barMaxHeight: Dp = 40.dp,
    barCornerRadius: Dp = 4.dp,
    isPlaying: Boolean = false
) {
    if (!isPlaying) return
    val shadowColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f)

    val colors = listOf(MaterialTheme.colorScheme.secondary, MaterialTheme.colorScheme.primary)

    val animatedHeights = remember { mutableStateListOf<Animatable<Float, *>>() }
    val density = LocalDensity.current

    // Init Anima table holders
    LaunchedEffect(Unit) {
        repeat(barCount) {
            animatedHeights.add(Animatable(0f))
        }
    }

    // Animate bars
    LaunchedEffect(animatedHeights) {
        if (animatedHeights.isEmpty()) return@LaunchedEffect
        while (true) {
            animatedHeights.forEachIndexed { index, animatable ->
                launch {
                    delay(index * 50L)
                    animatable.animateTo(
                        targetValue = Random.nextFloat(),
                        animationSpec = spring(dampingRatio = 0.4f, stiffness = 200f)
                    )
                }
            }
            delay(800)
        }
    }

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(barWidth / 2)
        ) {
            animatedHeights.forEach { animatable ->
                val heightFraction = animatable.value
                val barHeight = barMaxHeight * heightFraction

                val barWidthPx = with(density) { barWidth.toPx() }
                val barHeightPx = with(density) { barHeight.toPx() }
                val cornerRadiusPx = with(density) { barCornerRadius.toPx() }

                Canvas(
                    modifier = Modifier
                        .width(barWidth)
                        .height(barMaxHeight)
                ) {
                    drawContext.canvas.nativeCanvas.apply {
                        val nativePaint = android.graphics.Paint().apply {
                            isAntiAlias = true
                            setShadowLayer(
                                cornerRadiusPx * 2,
                                0f,
                                0f,
                                shadowColor.toArgb()
                            )
                        }

                        val brush = Brush.verticalGradient(
                            colors = colors,
                            startY = size.height - barHeightPx,
                            endY = size.height
                        )

                        drawRoundRect(
                            brush = brush,
                            topLeft = Offset(x = 0f, y = size.height - barHeightPx),
                            size = Size(width = barWidthPx, height = barHeightPx),
                            cornerRadius = CornerRadius(cornerRadiusPx)
                        )

                        if (barHeightPx > 0) {
                            drawRoundRect(
                                0f,
                                size.height - barHeightPx,
                                barWidthPx,
                                size.height,
                                cornerRadiusPx,
                                cornerRadiusPx,
                                nativePaint
                            )
                        }
                    }
                }
            }
        }
    }
}
