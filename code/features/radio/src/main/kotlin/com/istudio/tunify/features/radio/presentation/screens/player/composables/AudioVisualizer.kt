@file:OptIn(ExperimentalMaterial3Api::class)

package com.istudio.tunify.features.radio.presentation.screens.player.composables

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

/**
 * NebulaOrb — flagship-grade circular audio visualizer (responsive).
 *
 * It auto-scales to the available width using BoxWithConstraints, so it won’t
 * push other widgets off-screen on compact devices.
 */
@Composable
fun AudioVisualizer(
    modifier: Modifier = Modifier,
    isPlaying: Boolean,
    isConnectedToInternet: Boolean,
    barCount: Int = 64,
    innerRadius: Dp = 30.dp,
    barMaxLength: Dp = 24.dp,
    barWidth: Dp = 3.dp,
    barCornerRadius: Dp = 2.dp,
    glowRadius: Dp = 64.dp,
    edgePadding: Dp = 12.dp,
    showParticles: Boolean = true,
    particleCount: Int = 22
) {
    if (!isConnectedToInternet) return

    BoxWithConstraints(modifier = modifier) {
        // --- Responsive scale based on available width (scope used) ---
        val baseDiameter = (innerRadius + barMaxLength + edgePadding) * 2
        // Scale down if our "ideal" diameter is wider than the available width.
        val rawScale = (maxWidth.value / baseDiameter.value).coerceAtMost(1f)
        val scale = rawScale.coerceIn(0.6f, 1f) // don’t get too tiny

        // Apply scale to all tunables; clamp minimums for visibility
        val sInnerRadius = max(16.dp, innerRadius * scale)
        val sBarMaxLength = max(8.dp, barMaxLength * scale)
        val sBarWidth = max(1.dp, barWidth * scale)
        val sCorner = max(1.dp, barCornerRadius * scale)
        val sGlow = max(24.dp, glowRadius * scale)
        val sEdge = max(8.dp, edgePadding * scale)

        // Optionally thin out bars a bit on compact widths (keeps it readable)
        val effectiveBarCount = max(24, (barCount * (0.85f + 0.15f * scale)).toInt())

        // Final canvas size respecting width
        val canvasSize = (sInnerRadius + sBarMaxLength + sEdge) * 2

        val density = LocalDensity.current
        val innerPx = with(density) { sInnerRadius.toPx() }
        val maxLenPx = with(density) { sBarMaxLength.toPx() }
        val barWidthPx = with(density) { sBarWidth.toPx() }
        val cornerPx = with(density) { sCorner.toPx() }
        val glowPx = with(density) { sGlow.toPx() }
        val paddingPx = with(density) { sEdge.toPx() }

        // Theme colors
        val primary = MaterialTheme.colorScheme.primary
        val secondary = MaterialTheme.colorScheme.secondary
        val tertiary = MaterialTheme.colorScheme.tertiary
        val outline = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.26f)

        // Animate a "play factor" for smooth pause/resume collapse
        val playFactor by animateFloatAsState(
            targetValue = if (isPlaying) 1f else 0f,
            animationSpec = tween(420, easing = FastOutSlowInEasing),
            label = "play-factor"
        )

        // Time bases
        val infinite = rememberInfiniteTransition(label = "nebula-orb")
        val tWave by infinite.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing)),
            label = "tWave"
        )
        val tRot by infinite.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing)),
            label = "tRot"
        )
        val tParticles by infinite.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(tween(6000, easing = LinearEasing)),
            label = "tParticles"
        )
        val breath by infinite.animateFloat(
            initialValue = 0.92f,
            targetValue = 1.05f,
            animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing)),
            label = "breath"
        )

        // Precompute per-bar phases (stable across recompositions)
        val phases = remember(effectiveBarCount) {
            List(effectiveBarCount) { i ->
                // Golden-ratio-ish pseudo-random but deterministic per index
                (i * 0.6180339887f % 1f) * 2f * PI.toFloat()
            }
        }

        // Stable particle params
        data class Particle(
            val baseAngle: Float,
            val radiusBiasPx: Float,
            val sizePx: Float,
            val speedMul: Float,
            val alphaBase: Float
        )
        val particles = remember(showParticles, particleCount, maxLenPx) {
            val r = Random(0xB00B135u.toInt())
            List(if (showParticles) particleCount else 0) {
                val angle = r.nextFloat() * 360f
                val radiusBias = r.nextFloat() * (maxLenPx * 0.65f) // how far beyond ring they orbit
                val size = with(density) { (1.25f + r.nextFloat() * 2.25f).dp.toPx() }
                val speed = 0.4f + r.nextFloat() * 1.2f // multiplier on tParticles
                val alpha = 0.25f + r.nextFloat() * 0.5f
                Particle(angle, radiusBias, size, speed, alpha)
            }
        }

        // --- Circular clipping + offscreen compositing to remove rectangular edge ---
        Box(
            Modifier
                .size(canvasSize)
                .graphicsLayer {
                    shape = CircleShape
                    clip = true
                    // Ensures Porter-Duff/BlendMode effects render cleanly at the clipped edge
                    compositingStrategy = CompositingStrategy.Offscreen
                },
            contentAlignment = Alignment.Center
        ) {
            Canvas(Modifier.size(canvasSize)) {
                val center = Offset(size.width / 2f, size.height / 2f)

                // 1) Base ring with inner shadow (milled look)
                drawCircle(
                    color = outline,
                    center = center,
                    radius = innerPx,
                    style = Stroke(width = max(1f, barWidthPx / 2f))
                )
                // inner shadow overlay
                drawCircle(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color.Black.copy(alpha = 0.10f), Color.Transparent)
                    ),
                    center = center,
                    radius = innerPx + maxLenPx + paddingPx,
                    blendMode = BlendMode.Multiply
                )

                // 2) Breathing core glow
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(primary.copy(alpha = 0.35f * playFactor), Color.Transparent),
                        center = center,
                        radius = glowPx * breath
                    ),
                    center = center,
                    radius = glowPx * breath
                )

                // 3) Micro-bars (wave + per-bar phase + interference), scaled by playFactor
                val angleStep = 360f / effectiveBarCount.coerceAtLeast(1)
                for (i in 0 until effectiveBarCount) {
                    val angleDeg = i * angleStep
                    // Two sine waves with slightly different frequencies/phases for interference
                    val p = phases[i]
                    val w1 = 0.5f + 0.5f * sin(tWave * (1.15f) + p + i * 0.18f)
                    val w2 = 0.5f + 0.5f * sin(tWave * (1.73f) + p * 0.7f + i * 0.09f)
                    val mix = (0.56f * w1 + 0.44f * w2)
                    val fraction = (0.12f + 0.86f * mix) * playFactor
                    val len = max(1f, maxLenPx * fraction)

                    // Subtle prism gradient along each bar
                    val barBrush = Brush.verticalGradient(
                        colors = listOf(
                            secondary.copy(alpha = 0.95f),
                            tertiary.copy(alpha = 0.75f)
                        )
                    )

                    withTransform({
                        rotate(degrees = angleDeg, pivot = center)
                    }) {
                        val topLeft = Offset(
                            x = center.x - (barWidthPx / 2f),
                            y = center.y - innerPx - len
                        )
                        drawRoundRect(
                            brush = barBrush,
                            topLeft = topLeft,
                            size = Size(width = barWidthPx, height = len),
                            cornerRadius = CornerRadius(cornerPx, cornerPx)
                        )

                        // Neon glint at the tip
                        drawCircle(
                            color = tertiary.copy(alpha = 0.28f * playFactor),
                            radius = min(3.2f, barWidthPx * 1.6f),
                            center = Offset(center.x, topLeft.y),
                            blendMode = BlendMode.Plus
                        )
                    }
                }

                // 4) Rotating sweep highlight around the ring
                val sweepBrush = Brush.sweepGradient(
                    colors = listOf(
                        Color.Transparent,
                        secondary.copy(alpha = 0.6f * playFactor),
                        Color.Transparent
                    ),
                    center = center
                )
                withTransform({
                    rotate(tRot, center)
                }) {
                    drawCircle(
                        brush = sweepBrush,
                        center = center,
                        radius = innerPx + (maxLenPx * 0.62f),
                        style = Stroke(width = max(2f, barWidthPx))
                    )
                }

                // 5) Orbiting spark particles
                if (particles.isNotEmpty()) {
                    particles.forEachIndexed { idx, p ->
                        val theta = (p.baseAngle + tParticles * p.speedMul) % 360f
                        val rad = deg2rad(theta)
                        val orbitR =
                            innerPx + maxLenPx * (0.65f + 0.35f * playFactor) + p.radiusBiasPx
                        val cx = center.x + orbitR * cos(rad)
                        val cy = center.y + orbitR * sin(rad)
                        // gentle alpha shimmer
                        val a =
                            p.alphaBase * (0.6f + 0.4f * (0.5f + 0.5f * sin((tWave * 2f) + idx)))
                        drawCircle(
                            color = primary.copy(alpha = a * playFactor),
                            radius = p.sizePx,
                            center = Offset(cx, cy),
                            blendMode = BlendMode.Plus
                        )
                    }
                }

                // 6) Subtle top sheen (now safely clipped to circle)
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(
                            Color.White.copy(alpha = 0.11f * playFactor),
                            Color.Transparent
                        ),
                        tileMode = TileMode.Clamp
                    ),
                    topLeft = Offset(0f, 0f),
                    size = Size(size.width, size.height * 0.5f),
                    blendMode = BlendMode.Softlight
                )
            }
        }
    }
}

/* ----------------------------- Utilities ----------------------------------- */

private fun deg2rad(deg: Float): Float = (deg * PI / 180f).toFloat()

/* -------------------------------- Previews --------------------------------- */

@Preview(showBackground = true, backgroundColor = 0xFF121212)
@Composable
private fun NebulaOrbPlayingPreview() {
    Box(Modifier.size(200.dp), contentAlignment = Alignment.Center) {
        AudioVisualizer(
            isPlaying = true,
            isConnectedToInternet = true
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF121212)
@Composable
private fun NebulaOrbPausedPreview() {
    Box(Modifier.size(200.dp), contentAlignment = Alignment.Center) {
        AudioVisualizer(
            isPlaying = false,
            isConnectedToInternet = true
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF121212, widthDp = 320)
@Composable
private fun NebulaOrbCompactPreview() {
    // Demonstrates auto-scaling on a narrow width
    Box(Modifier.size(200.dp), contentAlignment = Alignment.Center) {
        AudioVisualizer(
            isPlaying = true,
            isConnectedToInternet = true
        )
    }
}
