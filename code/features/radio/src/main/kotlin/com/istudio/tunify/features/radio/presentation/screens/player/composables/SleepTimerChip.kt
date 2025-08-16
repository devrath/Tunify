@file:OptIn(ExperimentalMaterial3Api::class)

package com.istudio.tunify.features.radio.presentation.screens.player.composables

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.times
import com.istudio.tunify.core.presentation.designsystem.theme.dimen.TunifyDimen
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun SleepTimerChip(
    remainingMs: Long?,
    onStart: (Long) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showSheet by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .height(TunifyDimen.current.dimen48)
            .wrapContentWidth(),
        contentAlignment = Alignment.Center
    ) {
        if (remainingMs == null || remainingMs <= 0L) {
            IconButton(onClick = { showSheet = true }) {
                Icon(Icons.Outlined.Timer, contentDescription = "Set sleep timer")
            }
        } else {
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondaryContainer)
                    .clickable { showSheet = true }
                    .padding(
                        horizontal = TunifyDimen.current.dimen12,
                        vertical = TunifyDimen.current.dimen8
                    )
                    .wrapContentWidth()
                    .height(TunifyDimen.current.dimen40)
                    .animateContentSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Outlined.Timer,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSecondaryContainer
                )
                Spacer(Modifier.width(TunifyDimen.current.dimen6))
                Text(
                    text = formatMmSs(remainingMs),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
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

    if (showSheet) {
        SleepTimerPickerSheet(
            initialMinutes = minutesFromMs(remainingMs) ?: 15,
            running = (remainingMs ?: 0L) > 0L,
            onConfirm = { min ->
                onStart(min * 60_000L)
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
                        onClick = { onConfirm(min); scope.launch { sheetState.hide(); onDismiss() } },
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
                    ) {
                        Text("Stop timer")
                    }
                }
                Button(
                    onClick = {
                        onConfirm(selected)
                        scope.launch { sheetState.hide(); onDismiss() }
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Start ${selected}m")
                }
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

    // Callbacks when selection settles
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
                val isSelected = idx == selectedIndex
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(itemHeight),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "$minute min",
                        style = if (isSelected)
                            MaterialTheme.typography.titleMedium.copy(fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
                        else
                            MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Normal),
                        color = if (isSelected)
                            MaterialTheme.colorScheme.onSurface
                        else
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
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

        // Top/Bottom fade for a nice “wheel” look
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        0f to MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                        0.2f to MaterialTheme.colorScheme.surface.copy(alpha = 0f),
                        0.8f to MaterialTheme.colorScheme.surface.copy(alpha = 0f),
                        1f to MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                    )
                )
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
