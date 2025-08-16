@file:OptIn(ExperimentalMaterial3Api::class)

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
import androidx.compose.ui.graphics.drawscope.withTransform
import kotlinx.coroutines.isActive
import kotlinx.coroutines.yield
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/* ============================================================
 * Public API
 * ============================================================ */
@Composable
fun VinylRecordDisc(
    modifier: Modifier = Modifier,
    isPlaying: Boolean = true,
    rpm: Float = 33.33f,
    grooveBands: Int = 48,
    dustTickCount: Int = 36
) {
    val angle = remember { Animatable(0f) }
    val msPerRev = remember(rpm) { (60_000f / rpm).toInt().coerceAtLeast(200) }

    LaunchedEffect(isPlaying, msPerRev) {
        if (isPlaying) {
            angle.animateTo(
                targetValue = angle.value + 90f,
                animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing)
            )
            while (isActive) {
                angle.animateTo(
                    targetValue = angle.value + 360f,
                    animationSpec = tween(durationMillis = msPerRev, easing = LinearEasing)
                )
                yield()
            }
        } else {
            angle.animateTo(
                targetValue = angle.value + 90f,
                animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing)
            )
        }
    }

    val baseVinyl = Color(0xFF151515)
    val vinylMid = Color(0xFF1F1F1F)
    val vinylLight = Color(0xFF2A2A2A)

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
    val labelBrush = remember { Brush.radialGradient(listOf(Color(0xFFED6F7A), Color(0xFFD14D59))) }
    val spindleBrush = remember { Brush.radialGradient(listOf(Color(0xFFE6E6E6), Color(0xFF9F9F9F), Color(0xFF5A5A5A))) }

    Canvas(
        modifier
            .rotate(angle.value % 360f)
            .aspectRatio(1f)
    ) {
        val outerR = this.size.minDimension / 2f
        val center = Offset(this.size.width / 2f, this.size.height / 2f)
        val labelR = outerR * 0.43f
        val centerHoleR = outerR * 0.025f
        val spindleR = centerHoleR * 1.8f

        drawCircle(color = baseVinyl, radius = outerR, center = center)
        drawCircle(
            brush = Brush.radialGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.40f))),
            radius = outerR, center = center
        )

        val ringStart = labelR * 1.04f
        val ringEnd = outerR * 0.98f
        val span = (ringEnd - ringStart).coerceAtLeast(1f)
        val step = (span / grooveBands.coerceAtLeast(1)).coerceAtLeast(0.8f)
        var r = ringStart
        var toggle = true
        while (r <= ringEnd) {
            val ringCol = if (toggle) vinylLight.copy(alpha = 0.18f) else vinylMid.copy(alpha = 0.18f)
            drawCircle(color = ringCol, radius = r, center = center, style = Stroke(width = 0.9f))
            r += step; toggle = !toggle
        }

        drawCircle(brush = labelBrush, radius = labelR, center = center)

        // dust ticks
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

        // stationary sheen
        withTransform({
            rotate(degrees = -(angle.value % 360f), pivot = center)
        }) {
            drawCircle(brush = sheen, radius = outerR * 1.05f, center = center, blendMode = BlendMode.Softlight)
        }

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