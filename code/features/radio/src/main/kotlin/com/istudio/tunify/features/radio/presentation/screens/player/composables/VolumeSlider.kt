@file:OptIn(ExperimentalMaterial3Api::class)

package com.istudio.tunify.features.radio.presentation.screens.player.composables

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.VolumeDown
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun VolumeSlider(
    volume: Float,
    isConnectedToInternet: Boolean,
    onVolumeChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    onValueChangeFinished: (() -> Unit)? = null,
    // Tunables
    trackHeight: Dp = 48.dp,
    thumbSize: Dp = 28.dp,
    steps: Int = 20,                  // visible ticks also mirror this (10 looks classy too)
    showTicks: Boolean = true,
    snapOnRelease: Boolean = true,    // snap to the nearest step when the user lets go
) {
    val enabled = isConnectedToInternet
    val disabledAlpha = 0.45f
    val haptics = LocalHapticFeedback.current

    // Animated sweep for the active track
    val shimmer = rememberInfiniteTransition(label = "volume-sweep")
    val phase by shimmer.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(animation = tween(durationMillis = 4200, easing = LinearEasing)),
        label = "phase"
    )

    // Floating bubble visibility while adjusting
    var showBubble by remember { mutableStateOf(false) }
    LaunchedEffect(showBubble, volume) {
        if (showBubble) {
            delay(900) // auto-hide shortly after last move
            showBubble = false
        }
    }

    // Discrete-step haptics
    var lastStep by remember { mutableIntStateOf((volume * steps).roundToInt()) }

    // Colors & brushes
    val baseTrackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f)
    val edgeGlowAlpha = (0.18f + 0.32f * volume).coerceIn(0f, 0.55f)
    val glowColor = MaterialTheme.colorScheme.primary.copy(alpha = if (enabled) edgeGlowAlpha else 0f)

    // Richer prism: slight color shift with volume
    val prism = Brush.linearGradient(
        colors = listOf(
            MaterialTheme.colorScheme.primary,
            Color(
                red = MaterialTheme.colorScheme.secondary.red,
                green = (MaterialTheme.colorScheme.secondary.green * (0.9f + 0.1f * volume)),
                blue = MaterialTheme.colorScheme.secondary.blue
            ),
            MaterialTheme.colorScheme.tertiary,
            MaterialTheme.colorScheme.primary
        ),
        start = Offset(-phase, 0f),
        end = Offset(600f - phase, 0f),
        tileMode = TileMode.Mirror
    )

    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .alpha(if (enabled) 1f else disabledAlpha)
            .semantics {
                val pct = (volume * 100).toInt()
                contentDescription = if (pct == 0) "Muted" else "Volume $pct percent"
            }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            GlassIconButton(
                icon = Icons.Filled.VolumeDown,
                contentDescription = "Volume down",
                enabled = enabled,
                onClick = {
                    val new = (volume - 0.05f).coerceIn(0f, 1f)
                    if (((new * steps).roundToInt()) != lastStep) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    onVolumeChange(new)
                }
            )

            // Width-aware container for bubble positioning
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .height(trackHeight)
                    .clip(RoundedCornerShape(999.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.22f))
            ) {
                val density = LocalDensity.current
                val trackWidthPx = with(density) { maxWidth.toPx() }
                val sidePadPx = with(density) { 8.dp.toPx() }
                val thumbRadiusPx = with(density) { (thumbSize / 2f).toPx() }

                // Draw depth (inner shadow) under everything for a “milled” look
                Canvas(Modifier.fillMaxSize()) {
                    val r = size.height / 2f
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            listOf(
                                Color.Black.copy(alpha = 0.10f),
                                Color.Transparent
                            )
                        ),
                        cornerRadius = CornerRadius(r, r),
                        blendMode = BlendMode.Multiply
                    )
                }

                // Base visuals
                PremiumTrack(
                    volume = volume,
                    baseTrackColor = baseTrackColor,
                    prism = prism,
                    glowColor = glowColor,
                    showTicks = showTicks,
                    tickCount = steps
                )

                // Interaction layer: Slider (visuals are custom; slider keeps a11y/focus)
                Slider(
                    value = volume,
                    onValueChange = {
                        onVolumeChange(it)
                        showBubble = true
                        val stepNow = (it * steps).roundToInt()
                        if (stepNow != lastStep) {
                            lastStep = stepNow
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                    },
                    valueRange = 0f..1f,
                    steps = steps,
                    onValueChangeFinished = {
                        if (snapOnRelease) {
                            val snapped = (volume * steps).roundToInt() / steps.toFloat()
                            if (snapped != volume) onVolumeChange(snapped)
                        }
                        onValueChangeFinished?.invoke()
                    },
                    enabled = enabled,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 8.dp),
                    colors = SliderDefaults.colors(
                        activeTrackColor = Color.Transparent,
                        inactiveTrackColor = Color.Transparent,
                        thumbColor = Color.Transparent
                    ),
                    thumb = {
                        PremiumThumb(
                            enabled = enabled,
                            size = thumbSize,
                            pulsing = showBubble // pulse while the user is dragging/moving
                        )
                    }
                )

                // Floating value bubble (centered over thumb)
                if (enabled && showBubble) {
                    val usable = (trackWidthPx - 2 * sidePadPx).coerceAtLeast(0f)
                    val xPx = (sidePadPx + (usable * volume)).roundToInt()
                    Bubble(
                        text = "${(volume * 100).toInt()}%",
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    (xPx - thumbRadiusPx).roundToInt(),
                                    (with(density) { -(thumbSize * 1.9f).toPx() }).roundToInt()
                                )
                            }
                    )
                }
            }

            GlassIconButton(
                icon = Icons.Filled.VolumeUp,
                contentDescription = "Volume up",
                enabled = enabled,
                onClick = {
                    val new = (volume + 0.05f).coerceIn(0f, 1f)
                    if (((new * steps).roundToInt()) != lastStep) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    onVolumeChange(new)
                }
            )
        }
    }
}

/* ------------------------------- Pieces ------------------------------------ */

@Composable
private fun PremiumTrack(
    volume: Float,
    baseTrackColor: Color,
    prism: Brush,
    glowColor: Color,
    showTicks: Boolean,
    tickCount: Int
) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val radius = size.height / 2f

        // Base capsule
        drawRoundRect(
            color = baseTrackColor,
            cornerRadius = CornerRadius(radius, radius)
        )

        // Optional tick marks (match steps for consistency)
        if (showTicks && tickCount > 0) {
            val tickColor = baseTrackColor.copy(alpha = 0.9f)
            val tickHeight = size.height * 0.36f
            val step = size.width / tickCount.toFloat()
            for (i in 0..tickCount) {
                val x = step * i
                drawRoundRect(
                    color = tickColor,
                    topLeft = Offset(x - 0.75f, (size.height - tickHeight) / 2f),
                    size = Size(1.5f, tickHeight),
                    cornerRadius = CornerRadius(1.5f, 1.5f)
                )
            }
        }

        // Active prism fill
        val activeWidth = max(0.0001f, size.width * volume)
        drawRoundRect(
            brush = prism,
            size = Size(activeWidth, size.height),
            cornerRadius = CornerRadius(radius, radius)
        )

        // Edge glow
        val edgeX = activeWidth
        if (edgeX > 0f) {
            withTransform({
                translate(left = edgeX - (size.height / 2f))
            }) {
                drawRoundRect(
                    color = glowColor,
                    size = Size(size.height, size.height),
                    cornerRadius = CornerRadius(radius, radius),
                    blendMode = BlendMode.Plus
                )
            }

            // Subtle “sparkles” near the edge (ultra-light; premium feel)
            val t = edgeX / size.width
            val sparkleBase = 6f
            for (i in 0 until 3) {
                val angle = (t * 2f * PI + i * (2f * PI / 3f)).toFloat()
                val dx = cos(angle) * sparkleBase
                val dy = sin(angle) * (sparkleBase / 1.8f)
                val cx = (edgeX - 6f + dx).coerceIn(2f, size.width - 2f)
                val cy = (size.height / 2f + dy).coerceIn(2f, size.height - 2f)
                drawCircle(
                    color = glowColor.copy(alpha = 0.45f),
                    radius = 1.6f,
                    center = Offset(cx, cy),
                    blendMode = BlendMode.Plus
                )
            }
        }

        // Top highlight sheen for depth
        drawIntoCanvas {
            drawRoundRect(
                brush = Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = 0.18f),
                        Color.Transparent
                    )
                ),
                size = Size(size.width, size.height / 2.7f),
                cornerRadius = CornerRadius(radius, radius),
                blendMode = BlendMode.Softlight
            )
        }
    }
}

@Composable
private fun PremiumThumb(
    enabled: Boolean,
    size: Dp,
    pulsing: Boolean
) {
    val baseScale by animateFloatAsState(
        targetValue = if (enabled) 1.0f else 0.98f,
        animationSpec = tween(260),
        label = "thumb-base-scale"
    )

    // Gentle pulse while user is interacting
    val pulse = rememberInfiniteTransition(label = "thumb-pulse")
    val pulseScale by pulse.animateFloat(
        initialValue = 1f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = LinearEasing)
        ),
        label = "pulse"
    )
    val finalScale = if (pulsing && enabled) pulseScale else baseScale

    val outer = Brush.radialGradient(
        listOf(
            MaterialTheme.colorScheme.primary.copy(alpha = 0.65f),
            MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
        )
    )
    val inner = Brush.linearGradient(
        listOf(
            MaterialTheme.colorScheme.surface,
            MaterialTheme.colorScheme.surface.copy(alpha = 0.6f)
        )
    )
    val border = MaterialTheme.colorScheme.primary.copy(alpha = if (enabled) 0.55f else 0.25f)

    Box(
        modifier = Modifier
            .size(size)
            .graphicsLayer {
                scaleX = finalScale
                scaleY = finalScale
                shadowElevation = if (enabled) 8f else 2f
            }
            .clip(CircleShape)
            .background(outer)
            .border(BorderStroke(1.dp, border), CircleShape)
            .padding(2.dp)
            .background(inner, CircleShape)
            .padding(2.dp)
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = 0.48f),
                        Color.Transparent
                    )
                ),
                CircleShape
            )
    )
}

@Composable
private fun GlassIconButton(
    icon: ImageVector,
    contentDescription: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val borderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
    val tint =
        if (enabled) MaterialTheme.colorScheme.onSurface
        else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)

    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(
                Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f)
                    )
                )
            )
            .border(BorderStroke(1.dp, borderColor), CircleShape),
        colors = IconButtonDefaults.iconButtonColors(
            containerColor = Color.Transparent,
            contentColor = tint,
            disabledContentColor = tint
        )
    ) {
        Icon(icon, contentDescription = contentDescription, tint = tint)
    }
}

/* --------------------------- Floating Bubble ------------------------------- */

@Composable
private fun Bubble(
    text: String,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        // Capsule
        Box(
            modifier = Modifier
                .background(
                    brush = Brush.verticalGradient(
                        listOf(
                            MaterialTheme.colorScheme.inverseSurface.copy(alpha = 0.95f),
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.90f)
                        )
                    ),
                    shape = RoundedCornerShape(12.dp)
                )
                .border(
                    BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f)),
                    shape = RoundedCornerShape(12.dp)
                )
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        // Pointer (rotated square)
        Box(
            modifier = Modifier
                .size(8.dp)
                .graphicsLayer { rotationZ = 45f }
                .background(
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.90f),
                    shape = RoundedCornerShape(2.dp)
                )
                .border(
                    BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f)),
                    shape = RoundedCornerShape(2.dp)
                )
        )
    }
}
