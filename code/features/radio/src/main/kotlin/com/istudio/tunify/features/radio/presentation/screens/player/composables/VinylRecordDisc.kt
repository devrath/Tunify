package com.istudio.tunify.features.radio.presentation.screens.player.composables

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import kotlinx.coroutines.isActive
import kotlinx.coroutines.yield
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Premium vinyl record disc:
 * - 33⅓ RPM by default (configurable)
 * - Smooth spin-up and spin-down
 * - Stationary specular sheen so the disc appears to move under light
 * - Concentric groove bands and faint “dust ticks” for motion cues
 */
@Composable
fun VinylRecordDisc(
    modifier: Modifier = Modifier,
    isPlaying: Boolean = true,
    rpm: Float = 33.33f,      // 45f for singles, 78f for shellac, etc.
    grooveBands: Int = 48,    // number of visible groove bands
    dustTickCount: Int = 36   // tiny orbiting specks for motion cue
) {
    // Angle in degrees; we let it grow (mod applied in rotate)
    val angle = remember { Animatable(0f) }
    val msPerRev = remember(rpm) { (60_000f / rpm).toInt().coerceAtLeast(200) } // ~1800ms @ 33⅓

    LaunchedEffect(isPlaying, msPerRev) {
        if (isPlaying) {
            // Spin-up nudge
            angle.animateTo(
                targetValue = angle.value + 90f,
                animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing)
            )
            // Steady loop: +360° per revolution
            while (isActive) {
                angle.animateTo(
                    targetValue = angle.value + 360f,
                    animationSpec = tween(durationMillis = msPerRev, easing = LinearEasing)
                )
                yield()
            }
        } else {
            // Spin-down glide
            angle.animateTo(
                targetValue = angle.value + 90f,
                animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing)
            )
        }
    }

    // Materials
    val baseVinyl = Color(0xFF151515)
    val vinylMid = Color(0xFF1F1F1F)
    val vinylLight = Color(0xFF2A2A2A)

    // Stationary specular sheen (does NOT rotate with disc)
    val sheen = remember {
        Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.10f),
                Color.Transparent,
                Color.Transparent,
                Color.White.copy(alpha = 0.08f)
            ),
            start = Offset.Zero,
            end = Offset(900f, 900f),
            tileMode = TileMode.Clamp
        )
    }

    // Label + spindle materials (rotate with disc)
    val labelBrush = remember {
        Brush.radialGradient(
            colors = listOf(Color(0xFF101010), Color(0xFF0B0B0B))
        )
    }
    val spindleBrush = remember {
        Brush.radialGradient(
            colors = listOf(Color(0xFFE6E6E6), Color(0xFF9F9F9F), Color(0xFF5A5A5A))
        )
    }

    // Apply rotation to the whole canvas (simpler a11y / focus)
    val rotated = modifier
        .rotate(angle.value % 360f)
        .aspectRatio(1f)

    Canvas(modifier = rotated) {
        val outerR = size.minDimension / 2f
        val center = Offset(size.width / 2f, size.height / 2f)

        val labelR = outerR * 0.43f
        val centerHoleR = outerR * 0.025f
        val spindleR = centerHoleR * 1.8f

        // Base disc + subtle vignette
        drawCircle(color = baseVinyl, radius = outerR, center = center)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.40f))
            ),
            radius = outerR,
            center = center
        )

        // Groove bands (alternating faint rings)
        val ringStart = labelR * 1.04f
        val ringEnd = outerR * 0.98f
        val span = (ringEnd - ringStart).coerceAtLeast(1f)
        val step = (span / grooveBands.coerceAtLeast(1)).coerceAtLeast(0.8f)

        var r = ringStart
        var toggle = true
        while (r <= ringEnd) {
            val ringCol = if (toggle) vinylLight.copy(alpha = 0.18f) else vinylMid.copy(alpha = 0.18f)
            drawCircle(color = ringCol, radius = r, center = center, style = Stroke(width = 0.9f))
            r += step
            toggle = !toggle
        }

        // Label (rotates with disc)
        drawCircle(brush = labelBrush, radius = labelR, center = center)

        // Label spokes to sell motion
        val spokeCount = 12
        val spokeStroke = 2f
        repeat(spokeCount) { i ->
            val theta = (i * (360f / spokeCount)) * (PI / 180f).toFloat()
            val inner = Offset(center.x + cos(theta) * (labelR * 0.20f), center.y + sin(theta) * (labelR * 0.20f))
            val outer = Offset(center.x + cos(theta) * (labelR * 0.92f), center.y + sin(theta) * (labelR * 0.92f))
            drawLine(
                color = Color.White.copy(alpha = 0.06f),
                start = inner,
                end = outer,
                strokeWidth = spokeStroke
            )
        }

        // Dust ticks (very faint dashes near the rim)
        val tickAlpha = 0.10f
        val tickInner = outerR * 0.78f
        val tickOuter = outerR * 0.90f
        val tickStroke = 2f
        repeat(dustTickCount) { i ->
            val theta = (i * (360f / dustTickCount)) * (PI / 180f).toFloat()
            val inner = Offset(center.x + cos(theta) * tickInner, center.y + sin(theta) * tickInner)
            val outer = Offset(center.x + cos(theta) * tickOuter, center.y + sin(theta) * tickOuter)
            drawLine(
                color = Color.White.copy(alpha = tickAlpha),
                start = inner,
                end = outer,
                strokeWidth = tickStroke
            )
        }

        // Stationary specular sheen: counter-rotate so it stays put
        withTransform({
            rotate(degrees = -(angle.value % 360f), pivot = center)
        }) {
            drawCircle(
                brush = sheen,
                radius = outerR * 1.05f,
                center = center,
                blendMode = BlendMode.Softlight
            )
        }

        // Spindle + center hole
        drawCircle(brush = spindleBrush, radius = spindleR, center = center)
        drawCircle(color = Color.Black.copy(alpha = 0.7f), radius = centerHoleR, center = center)
        drawCircle(
            color = Color.White.copy(alpha = 0.30f),
            radius = spindleR * 0.35f,
            center = Offset(center.x, center.y - spindleR * 0.25f),
            blendMode = BlendMode.Plus
        )
    }
}
