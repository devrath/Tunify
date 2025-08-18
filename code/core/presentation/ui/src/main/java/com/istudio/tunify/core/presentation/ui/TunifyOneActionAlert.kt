package com.istudio.tunify.core.presentation.ui

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun TunifyOneActionAlert(
    title: String,
    text: String,
    actionText: String,
    onDismissRequest: () -> Unit,
    onConfirmButton: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
            }
        },
        text = {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        confirmButton = {
            TextButton(onClick = onConfirmButton) {
                Text(actionText)
            }
        },
        dismissButton = null
    )
}

@Preview
@Composable
fun TunifyOneActionAlert_Preview() {
    TunifyOneActionAlert(
        title = "Alert Title",
        text = "Alert description",
        actionText = "Action",
        onDismissRequest = {},
        onConfirmButton = {}
    )
}
