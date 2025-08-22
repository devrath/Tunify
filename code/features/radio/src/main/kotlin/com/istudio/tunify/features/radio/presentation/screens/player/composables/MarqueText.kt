package com.istudio.tunify.features.radio.presentation.screens.player.composables

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import kotlinx.coroutines.delay

@Composable
fun MarqueText(
    stationName: String,
    modifier: Modifier = Modifier,
    textStyle: TextStyle = MaterialTheme.typography.headlineMedium,
    textColor: Color = Color.White,
    speed: Int = 30 // pixels per second (upper bound; scaled down on compact)
) {
    if (stationName.isBlank()) return

    BoxWithConstraints(modifier = modifier) {
        // Use available width to scale typography and speed for compact screens.
        val scale = when {
            maxWidth < 320.dp -> 0.82f
            maxWidth < 360.dp -> 0.90f
            maxWidth < 400.dp -> 0.95f
            else -> 1.0f
        }

        val actualStyle = remember(textStyle, scale) {
            // Only adjust if size is specified
            if (textStyle.fontSize.isSpecified) {
                textStyle.copy(fontSize = textStyle.fontSize * scale)
            } else {
                textStyle
            }
        }

        val scrollState = rememberScrollState()
        val effectiveSpeed = (speed * scale).coerceIn(18f, 60f) // px/sec, clamped

        // Start scrolling animation when there's something to scroll
        LaunchedEffect(stationName, maxWidth, effectiveSpeed) {
            // Wait for layout to produce a non-zero maxValue (try a few frames)
            var tries = 0
            while (scrollState.maxValue == 0 && tries < 12) {
                tries++
                delay(16L)
            }
            if (scrollState.maxValue == 0) return@LaunchedEffect // no overflow, no marquee

            while (true) {
                val maxScroll = scrollState.maxValue
                scrollState.scrollTo(0)
                delay(800L)
                val durationMillis = ((maxScroll / effectiveSpeed) * 1000f)
                    .toInt()
                    .coerceAtLeast(300)
                scrollState.animateScrollTo(
                    value = maxScroll,
                    animationSpec = tween(
                        durationMillis = durationMillis,
                        easing = LinearEasing
                    )
                )
                delay(400L)
            }
        }

        Row(
            modifier = Modifier.horizontalScroll(scrollState, enabled = false)
        ) {
            Text(
                text = stationName,
                style = actualStyle,
                color = textColor,
                maxLines = 1
            )
        }
    }
}
