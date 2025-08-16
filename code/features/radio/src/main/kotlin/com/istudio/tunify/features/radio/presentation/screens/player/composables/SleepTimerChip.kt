@file:OptIn(ExperimentalMaterial3Api::class)

package com.istudio.tunify.features.radio.presentation.screens.player.composables

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.AssistChip
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.times
import com.istudio.tunify.core.presentation.designsystem.theme.dimen.TunifyDimen
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.absoluteValue
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

/* ----------------------------------------------------------
 * SleepTimerChip — premium look, same API
 * ---------------------------------------------------------- */
@Composable
fun SleepTimerChip(
    remainingMs: Long?,
    onStart: (Long) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showSheet by remember { mutableStateOf(false) }
    var lastSetTotalMs by remember { mutableStateOf<Long?>(null) }

    val isRunning = (remainingMs ?: 0L) > 0L

    // Idle vs Running background (animated)
    val bg by animateColorAsState(
        targetValue = if (isRunning)
            MaterialTheme.colorScheme.secondaryContainer
        else
            Color.Transparent,
        label = "chipBg"
    )

    // Gentle halo + prism phase (for progress & sheen)
    val infinite = rememberInfiniteTransition(label = "sleepChip")
    val phase by infinite.animateFloat(
        initialValue = 0f, targetValue = 1200f,
        animationSpec = infiniteRepeatable(tween(4200, easing = FastOutSlowInEasing)),
        label = "phase"
    )
    val breath by infinite.animateFloat(
        initialValue = 0.92f, targetValue = 1.06f,
        animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing)),
        label = "breath"
    )

    Box(
        modifier = modifier
            .height(TunifyDimen.current.dimen48)
            .wrapContentWidth(),
        contentAlignment = Alignment.Center
    ) {
        Crossfade(targetState = isRunning, label = "chipMorph") { running ->
            if (!running) {
                // IDLE: compact circular icon with subtle glass
                IconButton(
                    onClick = { showSheet = true },
                    modifier = Modifier
                        .height(TunifyDimen.current.dimen48)
                        .wrapContentWidth()
                        .clip(CircleShape)
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                    MaterialTheme.colorScheme.surface.copy(alpha = 0.35f)
                                )
                            ),
                            CircleShape
                        )
                        .border(
                            BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.22f)),
                            CircleShape
                        )
                ) {
                    Icon(Icons.Outlined.Timer, contentDescription = "Set sleep timer")
                }
            } else {
                // RUNNING: glassy pill with gradient border + breathing halo + progress ring
                val colors = listOf(
                    MaterialTheme.colorScheme.secondary.copy(alpha = 0.28f),
                    Color.Transparent
                )
                Box(
                    contentAlignment = Alignment.Center
                ) {
                    // Breathing halo behind the pill
                    Canvas(
                        Modifier
                            .height(TunifyDimen.current.dimen40 * 1.6f)
                            .wrapContentWidth()
                    ) {
                        val w = size.width
                        val h = size.height
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = colors
                            ),
                            radius = min(w, h) / 2f * breath
                        )
                    }

                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(bg)
                            .border(
                                BorderStroke(
                                    width = 1.dp,
                                    brush = Brush.horizontalGradient(
                                        listOf(
                                            MaterialTheme.colorScheme.secondary,
                                            MaterialTheme.colorScheme.tertiary
                                        )
                                    )
                                ),
                                CircleShape
                            )
                            .padding(
                                horizontal = TunifyDimen.current.dimen12,
                                vertical = TunifyDimen.current.dimen8
                            )
                            .wrapContentWidth()
                            .height(TunifyDimen.current.dimen40),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // progress 0..1 based on last set
                        val progress = remember(remainingMs, lastSetTotalMs) {
                            val total = lastSetTotalMs
                            if (total != null && total > 0) {
                                (1f - (remainingMs ?: 0L).coerceAtLeast(0L) / total.toFloat())
                                    .coerceIn(0f, 1f)
                            } else null
                        }

                        TimerIconWithPrismProgress(
                            progress = progress,
                            phase = phase,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer
                        )

                        Spacer(Modifier.width(TunifyDimen.current.dimen6))

                        // mm:ss with upward tick animation
                        AnimatedContent(
                            targetState = formatMmSs(remainingMs ?: 0L),
                            transitionSpec = {
                                (slideInVertically { it / 2 } + fadeIn())
                                    .togetherWith(slideOutVertically { -it / 2 } + fadeOut())
                            },
                            label = "timeTick"
                        ) { value ->
                            Text(
                                text = value,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Medium
                                ),
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }

                        Spacer(Modifier.width(TunifyDimen.current.dimen4))

                        // Cancel (dense)
                        CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
                            IconButton(
                                onClick = onCancel,
                                modifier = Modifier
                                    .height(TunifyDimen.current.dimen24)
                                    .wrapContentWidth()
                                    .clip(CircleShape)
                                    .background(
                                        MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.10f),
                                        CircleShape
                                    )
                            ) {
                                Icon(
                                    Icons.Filled.Close,
                                    contentDescription = "Cancel timer",
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSheet) {
        SleepTimerPickerSheet(
            initialMinutes = minutesFromMs(remainingMs) ?: 15,
            running = isRunning,
            onConfirm = { min ->
                val total = min * 60_000L
                lastSetTotalMs = total
                onStart(total)
            },
            onCancelRunning = onCancel,
            onDismiss = { showSheet = false }
        )
    }
}

/* -------------------------- Picker Sheet -------------------------- */

@Composable
private fun SleepTimerPickerSheet(
    initialMinutes: Int,
    running: Boolean,
    onConfirm: (Int) -> Unit,
    onCancelRunning: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = { BottomSheetDefaults.DragHandle() }
    ) {
        Column(
            Modifier
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = TunifyDimen.current.dimen16, vertical = TunifyDimen.current.dimen8),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "Sleep timer",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(bottom = TunifyDimen.current.dimen8)
            )

            // Quick presets
            val presets = listOf(5, 10, 15, 30, 45, 60)
            Row(
                horizontalArrangement = Arrangement.spacedBy(TunifyDimen.current.dimen8),
                modifier = Modifier
                    .wrapContentWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(vertical = TunifyDimen.current.dimen8)
            ) {
                presets.forEach { min ->
                    AssistChip(
                        onClick = {
                            onConfirm(min)
                            scope.launch { sheetState.hide(); onDismiss() }
                        },
                        label = { Text("$min min") }
                    )
                }
            }

            Spacer(Modifier.height(TunifyDimen.current.dimen4))

            // Wheel picker (1..120 min)
            var selected by remember { mutableStateOf(initialMinutes.coerceIn(1, 120)) }
            MinutesWheelPicker(
                range = 1..120,
                initial = selected,
                onChanged = { selected = it }
            )

            Spacer(Modifier.height(TunifyDimen.current.dimen12))

            // Actions
            Row(
                horizontalArrangement = Arrangement.spacedBy(TunifyDimen.current.dimen12),
                modifier = Modifier
                    .wrapContentWidth()
                    .padding(vertical = TunifyDimen.current.dimen8)
            ) {
                if (running) {
                    OutlinedButton(
                        onClick = {
                            onCancelRunning()
                            scope.launch { sheetState.hide(); onDismiss() }
                        },
                        modifier = Modifier.weight(1f)
                    ) { Text("Stop timer") }
                }
                Button(
                    onClick = {
                        onConfirm(selected)
                        scope.launch { sheetState.hide(); onDismiss() }
                    },
                    modifier = Modifier.weight(1f)
                ) { Text("Start ${selected}m") }
            }

            Spacer(Modifier.height(TunifyDimen.current.dimen8))
        }
    }
}

/* -------------------------- Wheel Picker -------------------------- */

@Composable
private fun MinutesWheelPicker(
    range: IntRange,
    initial: Int,
    onChanged: (Int) -> Unit
) {
    val itemHeight = 44.dp
    val visibleSlots = 5
    val contentPadding = (visibleSlots / 2) * itemHeight
    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = (initial - range.first).coerceIn(0, range.count() - 1)
    )
    val flingBehavior = rememberSnapFlingBehavior(lazyListState = listState)
    val density = LocalDensity.current
    val haptics = LocalHapticFeedback.current

    val selectedIndex by remember {
        derivedStateOf {
            val offsetPx = listState.firstVisibleItemScrollOffset
            val itemHeightPx = with(density) { itemHeight.toPx() }
            val fractional = offsetPx / itemHeightPx
            val candidate = listState.firstVisibleItemIndex + fractional.roundToInt()
            candidate.coerceIn(0, range.count() - 1)
        }
    }

    LaunchedEffect(selectedIndex, listState.isScrollInProgress) {
        if (!listState.isScrollInProgress) {
            onChanged(range.elementAt(selectedIndex))
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    Box(
        modifier = Modifier
            .height(itemHeight * visibleSlots)
            .wrapContentWidth()
    ) {
        LazyColumn(
            state = listState,
            flingBehavior = flingBehavior,
            contentPadding = PaddingValues(vertical = contentPadding),
            modifier = Modifier.align(Alignment.Center)
        ) {
            items(range.count()) { idx ->
                val minute = range.elementAt(idx)
                val distance = (idx - selectedIndex).absoluteValue

                // Depth effect
                val targetScale = when (distance) {
                    0 -> 1f
                    1 -> 0.94f
                    2 -> 0.88f
                    else -> 0.84f
                }
                val targetAlpha = when (distance) {
                    0 -> 1f
                    1 -> 0.8f
                    2 -> 0.6f
                    else -> 0.45f
                }
                val scale by animateFloatAsState(
                    targetValue = targetScale,
                    animationSpec = spring(stiffness = Spring.StiffnessLow, dampingRatio = 0.8f),
                    label = "wheelScale"
                )
                val alpha by animateFloatAsState(
                    targetValue = targetAlpha,
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                    label = "wheelAlpha"
                )

                Box(
                    modifier = Modifier
                        .height(itemHeight)
                        .wrapContentWidth()
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                            this.alpha = alpha
                        },
                    contentAlignment = Alignment.Center
                ) {
                    val isSelected = distance == 0
                    Text(
                        text = "$minute min",
                        style = if (isSelected)
                            MaterialTheme.typography.titleMedium.copy(
                                fontSize = 22.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        else
                            MaterialTheme.typography.bodyLarge,
                        color = if (isSelected)
                            MaterialTheme.colorScheme.onSurface
                        else
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }
        }

        // Center highlight bar (glassy)
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .wrapContentWidth()
                .height(itemHeight)
                .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.22f), CircleShape)
                .border(
                    BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.18f)
                    ),
                    CircleShape
                )
        )

        // Top/Bottom fades
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        0f to MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                        0.18f to MaterialTheme.colorScheme.surface.copy(alpha = 0f),
                        0.82f to MaterialTheme.colorScheme.surface.copy(alpha = 0f),
                        1f to MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                    )
                )
        )
    }
}

/* -------------------------- Bits & Pieces -------------------------- */

@Composable
private fun TimerIconWithPrismProgress(
    progress: Float?,
    phase: Float,
    tint: Color
) {
    val secondary = MaterialTheme.colorScheme.secondary
    val tertiary = MaterialTheme.colorScheme.tertiary

    val ringSize = TunifyDimen.current.dimen20
    val strokeWidth = 3.dp

    // Spark size & heartbeat if near completion (<10s glow idea can be added with remainingMs)
    val pulse by animateFloatAsState(
        targetValue = if (progress != null) 1.0f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessVeryLow),
        label = "pulse"
    )

    Box(
        modifier = Modifier
            .height(ringSize + (pulse * 2f).dp)
            .wrapContentWidth(),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val s: Size = this.size
            val w = s.width
            val h = s.height
            val r = min(w, h) / 2f

            val stroke = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)

            // Base ring
            drawArc(
                color = tint.copy(alpha = 0.25f),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = stroke
            )

            if (progress != null) {
                val p = progress.coerceIn(0f, 1f)
                val sweep = 360f * p

                // Prism sweep brush shifts with phase
                val prism = Brush.sweepGradient(
                    colors = listOf(secondary, tertiary, secondary),
                    center = Offset(w / 2f, h / 2f)
                )

                // Progress arc
                rotate(phase / 6f) { // slow drift
                    drawArc(
                        brush = prism,
                        startAngle = -90f,
                        sweepAngle = sweep,
                        useCenter = false,
                        style = stroke
                    )
                }

                // Orbiting spark at arc end (tiny dot)
                val endAngle = Math.toRadians((sweep - 90f + phase / 6f).toDouble())
                val sparkX = (w / 2f + (r - strokeWidth.toPx() / 2f) * cos(endAngle)).toFloat()
                val sparkY = (h / 2f + (r - strokeWidth.toPx() / 2f) * sin(endAngle)).toFloat()
                drawCircle(
                    color = tertiary.copy(alpha = 0.65f),
                    radius = strokeWidth.toPx() * 0.65f,
                    center = Offset(sparkX, sparkY),
                    blendMode = BlendMode.Plus
                )
            }
        }

        Icon(
            imageVector = Icons.Outlined.Timer,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.height(TunifyDimen.current.dimen18)
        )
    }
}

/* -------------------------- Utils -------------------------- */

private fun minutesFromMs(ms: Long?): Int? =
    ms?.takeIf { it > 0L }?.let { (it / 60_000L).toInt().coerceAtLeast(1) }

private fun formatMmSs(ms: Long): String {
    val totalSec = (ms / 1000).coerceAtLeast(0)
    val m = totalSec / 60
    val s = totalSec % 60
    return "%02d:%02d".format(m, s)
}
