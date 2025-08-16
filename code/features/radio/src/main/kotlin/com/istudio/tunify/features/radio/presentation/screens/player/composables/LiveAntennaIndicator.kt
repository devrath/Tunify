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
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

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

    // Tooltip state + scope
    val tooltipState = rememberTooltipState(isPersistent = false)
    val scope = rememberCoroutineScope()
    val showTip: () -> Unit = { scope.launch { tooltipState.show() } }

    // Common tooltip content text
    val tipText = if (isLive) "Live" else "Not live"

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

                TooltipBox(
                    positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
                    state = tooltipState,
                    tooltip = {
                        PlainTooltip {
                            Text(
                                text = tipText,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .height(pillHeight)
                            .clip(CircleShape)
                            .background(red)
                            .padding(horizontal = 3.dp)
                            .clickable(
                                role = Role.Button,
                                onClick = showTip
                            )
                            .semantics {
                                onClick(label = "Show live status") { showTip(); true }
                            }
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
            }
        } else {
            // Neutral pill matching the LIVE chip geometry/feel
            TooltipBox(
                positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
                state = tooltipState,
                tooltip = {
                    PlainTooltip {
                        Text(
                            text = tipText,
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(0.dp),
                    modifier = Modifier
                        .height(pillHeight)
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f),
                                    MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
                                )
                            )
                        )
                        .border(
                            1.dp,
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.20f),
                            CircleShape
                        )
                        .padding(horizontal = 10.dp)
                        .clickable(role = Role.Button, onClick = showTip)
                        .semantics { onClick(label = "Show live status") { showTip(); true } }
                ) {
                    Icon(
                        imageVector = Icons.Filled.NetworkCell,
                        contentDescription = "Not Live",
                        tint = idle,
                        modifier = Modifier
                            .size(iconSize - 2.dp)
                            .graphicsLayer {
                                scaleX = 1.08f
                                scaleY = 1.08f
                            }
                    )
                }
            }
        }
    }
}
