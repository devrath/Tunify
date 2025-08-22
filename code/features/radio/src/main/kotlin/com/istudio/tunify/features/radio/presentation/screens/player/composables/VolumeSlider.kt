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
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import androidx.compose.ui.graphics.lerp as colorLerp

@Composable
fun VolumeSlider(
    volume: Float,
    isConnectedToInternet: Boolean,
    onVolumeChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    onValueChangeFinished: (() -> Unit)? = null,
    // Nominal tunables (upper bounds; responsive scaling will shrink on compact)
    trackHeight: Dp = 50.dp,
    thumbSize: Dp = 28.dp,
    steps: Int = 20,
    showTicks: Boolean = true,
    snapOnRelease: Boolean = true
) {
    val enabled = isConnectedToInternet
    val disabledAlpha = 0.45f
    val haptics = LocalHapticFeedback.current

    // Animated prism + micro-oscillation
    val shimmer = rememberInfiniteTransition(label = "prism")
    val phase by shimmer.animateFloat(
        initialValue = 0f,
        targetValue = 1200f,
        animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing)),
        label = "phase"
    )
    val twinkle by shimmer.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(1600, easing = LinearEasing)),
        label = "twinkle"
    )

    // Bubble while adjusting
    var showBubble by remember { mutableStateOf(false) }
    LaunchedEffect(showBubble, volume) {
        if (showBubble) {
            delay(900)
            showBubble = false
        }
    }

    // Colors
    val baseTrackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f)
    val prismA = MaterialTheme.colorScheme.primary
    val prismB = colorLerp(MaterialTheme.colorScheme.secondary, MaterialTheme.colorScheme.tertiary, volume)
    val prism = Brush.linearGradient(
        colors = listOf(prismA, prismB, prismA),
        start = Offset(-phase, 0f),
        end = Offset(600f - phase, 0f),
        tileMode = TileMode.Mirror
    )
    val edgeGlowAlpha = (0.20f + 0.35f * volume).coerceIn(0f, 0.6f)
    val glowColor = MaterialTheme.colorScheme.primary.copy(alpha = if (enabled) edgeGlowAlpha else 0f)

    // Width-aware scaling wrapper — BoxWithConstraints scope is used here
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else disabledAlpha)
            .semantics {
                val pct = (volume * 100).toInt()
                contentDescription = if (pct == 0) "Muted" else "Volume $pct percent"
            }
    ) {
        // Scale UI by available width; clamp to keep compact phones comfy
        val scale = when {
            maxWidth < 340.dp -> 0.78f
            maxWidth < 380.dp -> 0.88f
            maxWidth < 420.dp -> 0.95f
            else -> 1.0f
        }

        val actualTrackHeight = (trackHeight * scale).coerceIn(32.dp, trackHeight)
        val actualThumbSize = (thumbSize * scale).coerceIn(20.dp, thumbSize)
        val iconButtonSize = (40.dp * scale).coerceIn(32.dp, 40.dp)
        val horizontalPadding = (16.dp * scale).coerceIn(8.dp, 16.dp)
        val slotSpacing = (14.dp * scale).coerceIn(8.dp, 14.dp)
        val sidePad = (8.dp * scale).coerceIn(6.dp, 10.dp)

        Column(
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(slotSpacing),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = horizontalPadding, vertical = 8.dp)
            ) {
                GlassIconButton(
                    icon = Icons.Filled.VolumeDown,
                    contentDescription = "Volume down",
                    enabled = enabled,
                    size = iconButtonSize
                ) {
                    val new = (volume - 0.05f).coerceIn(0f, 1f)
                    if (stepIndex(new, steps) != stepIndex(volume, steps)) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    onVolumeChange(new)
                }

                // Width-aware track container
                BoxWithConstraints(
                    modifier = Modifier
                        .weight(1f)
                        .height(actualTrackHeight)
                        .clip(RoundedCornerShape(999.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.22f))
                ) {
                    val density = LocalDensity.current
                    val trackWidthPx = with(density) { maxWidth.toPx() } // scope used
                    val sidePadPx = with(density) { sidePad.toPx() }
                    val thumbRadiusPx = with(density) { (actualThumbSize / 2f).toPx() }

                    // Subtle inner shadow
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

                    // Track visuals
                    PremiumTrack(
                        volume = volume,
                        baseTrackColor = baseTrackColor,
                        prism = prism,
                        glowColor = glowColor,
                        showTicks = showTicks,
                        tickCount = steps,
                        twinkle = twinkle
                    )

                    // Slider interaction layer (custom visuals underneath)
                    Slider(
                        value = volume,
                        onValueChange = {
                            onVolumeChange(it)
                            showBubble = true
                            if (stepIndex(it, steps) != stepIndex(volume, steps)) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                        },
                        valueRange = 0f..1f,
                        steps = steps,
                        onValueChangeFinished = {
                            if (snapOnRelease) {
                                val snapped = snap(volume, steps)
                                if (snapped != volume) onVolumeChange(snapped)
                            }
                            onValueChangeFinished?.invoke()
                        },
                        enabled = enabled,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = sidePad),
                        colors = SliderDefaults.colors(
                            activeTrackColor = Color.Transparent,
                            inactiveTrackColor = Color.Transparent,
                            thumbColor = Color.Transparent
                        ),
                        thumb = {
                            PremiumThumb(
                                enabled = enabled,
                                size = actualThumbSize,
                                pulsing = showBubble
                            )
                        }
                    )

                    // Floating bubble
                    if (enabled && showBubble) {
                        val usable = (trackWidthPx - 2 * sidePadPx).coerceAtLeast(0f)
                        val xPx = (sidePadPx + (usable * volume)).roundToInt()
                        Bubble(
                            text = "${(volume * 100).toInt()}%",
                            modifier = Modifier.offset {
                                IntOffset(
                                    (xPx - thumbRadiusPx).roundToInt(),
                                    (with(density) { -(actualThumbSize * 2.0f).toPx() }).roundToInt()
                                )
                            }
                        )
                    }
                }

                GlassIconButton(
                    icon = Icons.Filled.VolumeUp,
                    contentDescription = "Volume up",
                    enabled = enabled,
                    size = iconButtonSize
                ) {
                    val new = (volume + 0.05f).coerceIn(0f, 1f)
                    if (stepIndex(new, steps) != stepIndex(volume, steps)) {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    onVolumeChange(new)
                }
            }
        }
    }
}

/* -------------------------------- Pieces ----------------------------------- */

@Composable
private fun PremiumTrack(
    volume: Float,
    baseTrackColor: Color,
    prism: Brush,
    glowColor: Color,
    showTicks: Boolean,
    tickCount: Int,
    twinkle: Float
) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val radius = size.height / 2f

        // Base capsule
        drawRoundRect(
            color = baseTrackColor,
            cornerRadius = CornerRadius(radius, radius)
        )

        // Animated micro-ticks
        if (showTicks && tickCount > 0) {
            val tickColor = baseTrackColor.copy(alpha = 0.9f)
            val step = if (tickCount == 0) 0f else size.width / tickCount.toFloat()
            val baseH = size.height * 0.32f
            for (i in 0..tickCount) {
                val x = step * i
                val wobble = (sin(twinkle + i * 0.7f) * 0.08f + 0.92f)
                val tickH = baseH * wobble
                drawRoundRect(
                    color = tickColor,
                    topLeft = Offset(x - 0.7f, (size.height - tickH) / 2f),
                    size = Size(1.4f, tickH),
                    cornerRadius = CornerRadius(1.4f, 1.4f)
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

        // Edge glow + sparkles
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

            // Sparkles with safe clamping for tiny tracks
            val sparkleBase = 6f
            val margin = 2f
            for (i in 0 until 3) {
                val angle = (volume * 2f * PI + i * (2f * PI / 3f)).toFloat()
                val dx = cos(angle) * sparkleBase
                val dy = sin(angle) * (sparkleBase / 1.8f)

                val cx = (edgeX - 6f + dx).clampBetween(margin, size.width - margin)
                val cy = (size.height / 2f + dy).clampBetween(margin, size.height - margin)

                drawCircle(
                    color = glowColor.copy(alpha = 0.42f),
                    radius = 1.6f,
                    center = Offset(cx, cy),
                    blendMode = BlendMode.Plus
                )
            }
        }

        // Upper sheen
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
    val pulse = rememberInfiniteTransition(label = "thumb-pulse")
    val pulseScale by pulse.animateFloat(
        initialValue = 1f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing)),
        label = "pulse"
    )
    val scale = if (pulsing && enabled) pulseScale else baseScale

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
                scaleX = scale
                scaleY = scale
                shadowElevation = if (enabled) 10f else 2f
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
    size: Dp = 40.dp,
    onClick: () -> Unit, // last param -> supports trailing lambda
) {
    val borderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
    val tint =
        if (enabled) MaterialTheme.colorScheme.onSurface
        else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)

    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .size(size)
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

/* ----------------------------- Utilities ----------------------------------- */

private fun stepIndex(v: Float, steps: Int): Int = (v * steps).roundToInt()
private fun snap(v: Float, steps: Int): Float = stepIndex(v, steps) / steps.toFloat()

// Safe clamp that tolerates inverted ranges (prevents IllegalArgumentException on tiny sizes)
private fun Float.clampBetween(a: Float, b: Float): Float {
    val lo = min(a, b)
    val hi = max(a, b)
    return this.coerceIn(lo, hi)
}
