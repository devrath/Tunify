package com.istudio.tunify.features.radio.presentation.screens.player.composables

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
import kotlin.time.Duration
import kotlin.time.DurationUnit
import kotlin.time.toDuration

@Composable
fun SleepTimerChip(
    remainingMs: Long?,
    onStart: (Long) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showMenu by remember { mutableStateOf(false) }

    // Idle: show a small icon that opens a preset menu
    if (remainingMs == null || remainingMs <= 0L) {
        Box(modifier, contentAlignment = Alignment.Center) {
            IconButton(onClick = { showMenu = true }) {
                Icon(Icons.Outlined.Timer, contentDescription = "Set sleep timer")
            }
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
                // You can add a "Cancel" here too if you want symmetry when idle
            }
        }
    } else {
        // Running: show a little pill with the countdown and an X to cancel
        Row(
            modifier = modifier
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .clickable { showMenu = true }
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Outlined.Timer, contentDescription = null)
            Spacer(Modifier.width(6.dp))
            Text(
                text = formatMmSs(remainingMs),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.width(4.dp))
            IconButton(onClick = onCancel, modifier = Modifier.size(24.dp)) {
                Icon(Icons.Filled.Close, contentDescription = "Cancel timer")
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
