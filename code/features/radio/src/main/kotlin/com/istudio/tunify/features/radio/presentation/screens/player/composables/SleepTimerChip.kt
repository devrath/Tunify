@file:OptIn(ExperimentalMaterial3Api::class)

package com.istudio.tunify.features.radio.presentation.screens.player.composables

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.*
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
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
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
import kotlin.math.absoluteValue
import kotlin.math.roundToInt

@Composable
fun SleepTimerChip(
    remainingMs: Long?,
    onStart: (Long) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showSheet by remember { mutableStateOf(false) }
    // We remember the last total set inside this chip so we can draw a progress ring.
    var lastSetTotalMs by remember { mutableStateOf<Long?>(null) }

    // Idle vs Running background tint with a little motion
    val isRunning = (remainingMs ?: 0L) > 0L
    val bg by animateColorAsState(
        targetValue = if (isRunning)
            MaterialTheme.colorScheme.secondaryContainer
        else
            Color.Transparent,
        label = "chipBg"
    )

    Box(
        modifier = modifier
            .height(TunifyDimen.current.dimen48)
            .wrapContentWidth(),
        contentAlignment = Alignment.Center
    ) {
        Crossfade(targetState = isRunning, label = "chipMorph") { running ->
            if (!running) {
                // IDLE: compact icon button
                IconButton(onClick = { showSheet = true }) {
                    Icon(Icons.Outlined.Timer, contentDescription = "Set sleep timer")
                }
            } else {
                // RUNNING: expandable pill with gradient border + progress ring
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
                    val progress = remember(remainingMs, lastSetTotalMs) {
                        val total = lastSetTotalMs
                        if (total != null && total > 0) {
                            (1f - (remainingMs ?: 0L).coerceAtLeast(0L) / total.toFloat())
                                .coerceIn(0f, 1f)
                        } else null
                    }
                    TimerIconWithProgress(
                        progress = progress,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer
                    )

                    Spacer(Modifier.width(TunifyDimen.current.dimen6))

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

                    // Keep the cancel affordance small without 48dp enforcement
                    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
                        IconButton(
                            onClick = onCancel,
                            modifier = Modifier.size(TunifyDimen.current.dimen24)
                        ) {
                            Icon(Icons.Filled.Close, contentDescription = "Cancel timer")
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

            // Quick presets row
            val presets = listOf(5, 10, 15, 30, 45, 60)
            Row(
                horizontalArrangement = Arrangement.spacedBy(TunifyDimen.current.dimen8),
                modifier = Modifier
                    .fillMaxWidth()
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
                    .fillMaxWidth()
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
    val visibleSlots = 5 // must be odd for a clear centre
    val contentPadding = (visibleSlots / 2) * itemHeight
    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = (initial - range.first).coerceIn(0, range.count() - 1)
    )
    val flingBehavior = rememberSnapFlingBehavior(lazyListState = listState)
    val density = LocalDensity.current
    val haptics = LocalHapticFeedback.current

    // Compute current centred index
    val selectedIndex by remember {
        derivedStateOf {
            val offsetPx = listState.firstVisibleItemScrollOffset
            val itemHeightPx = with(density) { itemHeight.toPx() }
            val fractional = offsetPx / itemHeightPx
            val candidate = listState.firstVisibleItemIndex + fractional.roundToInt()
            candidate.coerceIn(0, range.count() - 1)
        }
    }

    // Notify when selection settles
    LaunchedEffect(selectedIndex, listState.isScrollInProgress) {
        if (!listState.isScrollInProgress) {
            onChanged(range.elementAt(selectedIndex))
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(itemHeight * visibleSlots)
    ) {
        // The list
        LazyColumn(
            state = listState,
            flingBehavior = flingBehavior,
            contentPadding = PaddingValues(vertical = contentPadding),
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
        ) {
            items(range.count()) { idx ->
                val minute = range.elementAt(idx)
                val distance = (idx - selectedIndex).absoluteValue

                // Depth effect: scale + alpha by distance from center (animated)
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
                        .fillMaxWidth()
                        .height(itemHeight)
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
                            MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Normal),
                        color = if (isSelected)
                            MaterialTheme.colorScheme.onSurface
                        else
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }
        }

        // Center highlight bar
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .height(itemHeight)
                .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.25f))
        )

        // Top/Bottom fade for a “wheel” look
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
private fun TimerIconWithProgress(
    progress: Float?,
    tint: Color
) {
    // Read theme colors here (composable scope), not inside Canvas
    val secondary = MaterialTheme.colorScheme.secondary
    val tertiary = MaterialTheme.colorScheme.tertiary
    // Build and remember the gradient brush from those colors
    val gradientBrush = remember(secondary, tertiary) {
        Brush.sweepGradient(listOf(secondary, tertiary))
    }

    val pulse by animateFloatAsState(
        targetValue = if (progress != null) 1.0f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessVeryLow),
        label = "pulse"
    )

    Box(
        modifier = Modifier
            .size(TunifyDimen.current.dimen20 + (pulse * 2f).dp),
        contentAlignment = Alignment.Center
    ) {
        if (progress != null) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val stroke = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                // background ring
                drawArc(
                    color = tint.copy(alpha = 0.25f),
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = stroke
                )
                // progress ring
                val sweep = 360f * progress.coerceIn(0f, 1f)
                drawArc(
                    brush = gradientBrush,
                    startAngle = -90f,
                    sweepAngle = sweep,
                    useCenter = false,
                    style = stroke
                )
            }
        }

        Icon(
            imageVector = Icons.Outlined.Timer,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(TunifyDimen.current.dimen18)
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
