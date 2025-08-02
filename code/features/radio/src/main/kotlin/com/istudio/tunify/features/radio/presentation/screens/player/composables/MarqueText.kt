package com.istudio.tunify.features.radio.presentation.screens.player.composables

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import kotlinx.coroutines.delay

@Composable
fun MarqueText(
    stationName: String,
    modifier: Modifier = Modifier,
    textStyle: TextStyle = MaterialTheme.typography.headlineMedium,
    textColor: Color = Color.White,
    speed: Int = 30 // pixels per second
) {
    if(stationName.isNotBlank()){
        val scrollState = rememberScrollState()
        val coroutineScope = rememberCoroutineScope()

        // Start scrolling animation
        LaunchedEffect(key1 = stationName) {
            while (true) {
                val maxScroll = scrollState.maxValue
                scrollState.scrollTo(0)
                delay(1000L)
                scrollState.animateScrollTo(
                    value = maxScroll,
                    animationSpec = tween(
                        durationMillis = (maxScroll * 1000 / speed).coerceAtLeast(300),
                        easing = LinearEasing
                    )
                )
                delay(500L)
            }
        }

        Row(
            modifier = modifier
                .horizontalScroll(scrollState, enabled = false) // disable manual scroll
        ) {
            Text(
                text = stationName,
                style = textStyle,
                color = textColor
            )
        }
    }
}
