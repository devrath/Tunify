@file:OptIn(ExperimentalMaterial3Api::class)

package com.istudio.tunify.features.radio.presentation.screens.player.composables

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NetworkCell
import androidx.compose.material.icons.filled.WifiTethering
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun LiveAntennaIndicator(
    isLive: Boolean,
    isBuffering: Boolean,
    modifier: Modifier = Modifier
) {
    if (isBuffering) return

    val red   = MaterialTheme.colorScheme.error
    val onRed = MaterialTheme.colorScheme.onError
    val idle  = MaterialTheme.colorScheme.onSurfaceVariant

    // Taller pill + near-full icon + slight overscale to compensate icon viewport padding
    val pillHeight = 36.dp
    val iconSize   = pillHeight - 4.dp   // almost full height
    val iconFillScale = 1.12f            // gentle overscale to look "filled"

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        if (isLive) {
            // subtle heartbeat glow (soft)
            val beat = rememberInfiniteTransition(label = "liveBeat")
            val halo by beat.animateFloat(
                initialValue = 0.9f,
                targetValue = 1.05f,
                animationSpec = infiniteRepeatable(
                    tween(900, easing = FastOutSlowInEasing),
                    RepeatMode.Reverse
                ),
                label = "halo"
            )

            Box(contentAlignment = Alignment.Center) {
                Canvas(
                    Modifier
                        .height(pillHeight + 8.dp)
                        .padding(horizontal = 2.dp)
                ) {
                    val w = size.width
                    val h = size.height
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(red.copy(alpha = 0.32f), Color.Transparent)
                        ),
                        radius = (h / 2f) * halo,
                        center = Offset(w / 2f, h / 2f)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .height(pillHeight)
                        .clip(CircleShape)
                        .background(red)
                        .padding(horizontal = 3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.WifiTethering,
                        contentDescription = "Live",
                        tint = onRed,
                        modifier = Modifier
                            .size(iconSize)
                            .graphicsLayer {
                                // make the glyph visually fill the pill
                                scaleX = iconFillScale
                                scaleY = iconFillScale
                            }
                    )
                    // Optional: if you want JUST the icon, remove this Text
                    Text(
                        text = "LIVE",
                        color = onRed,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.6.sp
                        )
                    )
                }
            }
        } else {
            Icon(
                imageVector = Icons.Default.NetworkCell,
                contentDescription = "Not Live",
                tint = idle,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}
