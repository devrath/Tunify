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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.max

@Composable
fun VolumeSlider(
    volume: Float,
    isConnectedToInternet: Boolean,
    onVolumeChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    onValueChangeFinished: (() -> Unit)? = null,
) {
    val enabled = isConnectedToInternet
    val disabledAlpha = 0.45f

    // Animated sweep for the active track
    val shimmer = rememberInfiniteTransition(label = "volume-sweep")
    val phase by shimmer.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(animation = tween(durationMillis = 4500, easing = LinearEasing)),
        label = "phase"
    )

    val baseTrackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.14f)
    val glowColor = MaterialTheme.colorScheme.primary.copy(alpha = if (enabled) 0.40f else 0f)

    val prism = Brush.linearGradient(
        colors = listOf(
            MaterialTheme.colorScheme.primary,
            MaterialTheme.colorScheme.secondary,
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
                contentDescription = "Volume $pct percent"
            }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            GlassTactileIconButton(
                icon = Icons.Filled.VolumeDown,
                contentDescription = "Volume down",
                enabled = enabled,
                onClick = { onVolumeChange((volume - 0.05f).coerceIn(0f, 1f)) }
            )

            // Custom drawn track beneath an invisible Slider (for a11y & focus)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.22f))
            ) {
                PremiumTrack(
                    volume = volume,
                    baseTrackColor = baseTrackColor,
                    prism = prism,
                    glowColor = glowColor
                )

                Slider(
                    value = volume,
                    onValueChange = onVolumeChange,
                    valueRange = 0f..1f,
                    steps = 20,
                    onValueChangeFinished = onValueChangeFinished,
                    enabled = enabled,
                    modifier = Modifier
                        .fillMaxSize() // <-- replaces matchParentSize()
                        .padding(horizontal = 8.dp),
                    colors = SliderDefaults.colors(
                        activeTrackColor = Color.Transparent,
                        inactiveTrackColor = Color.Transparent,
                        thumbColor = Color.Transparent
                    ),
                    thumb = {
                        PremiumThumb(
                            enabled = enabled,
                            size = 24.dp
                        )
                    }
                )
            }

            GlassTactileIconButton(
                icon = Icons.Filled.VolumeUp,
                contentDescription = "Volume up",
                enabled = enabled,
                onClick = { onVolumeChange((volume + 0.05f).coerceIn(0f, 1f)) }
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
) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val radius = size.height / 2f

        // Base track
        drawRoundRect(
            color = baseTrackColor,
            cornerRadius = CornerRadius(radius, radius)
        )

        // Active fill with prism
        val activeWidth = max(0.0001f, size.width * volume)
        drawRoundRect(
            brush = prism,
            size = Size(activeWidth, size.height),
            cornerRadius = CornerRadius(radius, radius)
        )

        // Soft additive glow hugging the active edge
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
        }

        // Top highlight sheen for depth
        drawIntoCanvas {
            drawRoundRect(
                brush = Brush.verticalGradient(
                    listOf(
                        Color.White.copy(alpha = 0.20f),
                        Color.Transparent
                    )
                ),
                size = Size(size.width, size.height / 2.6f),
                cornerRadius = CornerRadius(radius, radius),
                blendMode = BlendMode.Softlight
            )
        }
    }
}

@Composable
private fun PremiumThumb(
    enabled: Boolean,
    size: Dp
) {
    val scale by animateFloatAsState(
        targetValue = if (enabled) 1.0f else 0.98f,
        animationSpec = tween(300),
        label = "thumb-scale"
    )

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
                        Color.White.copy(alpha = 0.50f),
                        Color.Transparent
                    )
                ),
                CircleShape
            ),
        //contentAlignment = Alignment.Center
    )
}

@Composable
private fun GlassTactileIconButton(
    icon: ImageVector,
    contentDescription: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val borderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
    val tint =
        if (enabled) MaterialTheme.colorScheme.onSurface
        else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)

    // Use IconButton so we get Material3's modern ripple (no deprecated rememberRipple)
    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(
                Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.surface.copy(alpha = 0.6f),
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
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
