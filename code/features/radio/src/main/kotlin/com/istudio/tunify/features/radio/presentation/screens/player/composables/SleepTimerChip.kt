package com.istudio.tunify.features.radio.presentation.screens.player.composables

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.istudio.tunify.core.presentation.designsystem.theme.dimen.TunifyDimen
import kotlin.time.Duration
import kotlin.time.DurationUnit
import kotlin.time.toDuration
import androidx.compose.material3.LocalMinimumInteractiveComponentEnforcement
import androidx.compose.ui.unit.Dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SleepTimerChip(
    remainingMs: Long?,
    onStart: (Long) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showMenu by remember { mutableStateOf(false) }

    // Use a Box as a stable anchor for DropdownMenu in both states
    Box(
        modifier = modifier
            .height(TunifyDimen.current.dimen48)
            .wrapContentWidth(),
        contentAlignment = Alignment.Center
    ) {
        if (remainingMs == null || remainingMs <= 0L) {
            // IDLE: compact icon button
            IconButton(onClick = { showMenu = true }) {
                Icon(Icons.Outlined.Timer, contentDescription = "Set sleep timer")
            }
        } else {
            // RUNNING: expandable pill
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondaryContainer)
                    .clickable { showMenu = true }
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

        // Menu available in BOTH states (anchored to the Box)
        DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
            listOf(5, 10, 15, 30, 45, 60).forEach { min ->
                DropdownMenuItem(
                    text = { Text("$min min") },
                    onClick = {
                        showMenu = false
                        onStart(min * 60_000L)
                    }
                )
            }
            if (remainingMs != null && remainingMs > 0L) {
                DropdownMenuItem(
                    text = { Text("Cancel") },
                    onClick = {
                        showMenu = false
                        onCancel()
                    }
                )
            }
        }
    }
}

private fun formatMmSs(ms: Long): String {
    val totalSec = (ms / 1000).coerceAtLeast(0)
    val m = totalSec / 60
    val s = totalSec % 60
    return "%02d:%02d".format(m, s)
}
