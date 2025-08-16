package com.istudio.tunify.core.presentation.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.vector.ImageVector
import com.istudio.tunify.core.presentation.designsystem.theme.TunifyAppTheme
import com.istudio.tunify.core.presentation.designsystem.theme.previews.CompletePreviews

@Composable
fun TunifyErrorScreen(
    modifier: Modifier = Modifier,
    title: String = "Something went wrong",
    message: String = "An unexpected error occurred. Please try again.",
    icon: ImageVector = Icons.Filled.Warning,

    // Optional diagnostics
    errorCode: String? = null,          // e.g., "ERR-42"
    details: String? = null,            // e.g., throwable.message (safe string)

    // Actions (null = hide)
    primaryActionLabel: String = "Retry",
    onRetryAction: (() -> Unit)? = null,

    // Visuals
    useErrorContainer: Boolean = true,  // true = errorContainer/onErrorContainer background
    testTag: String? = null
) {
    val bg = if (useErrorContainer) MaterialTheme.colorScheme.errorContainer
    else MaterialTheme.colorScheme.background
    val fg = if (useErrorContainer) MaterialTheme.colorScheme.onErrorContainer
    else MaterialTheme.colorScheme.onBackground

    var showDetails by remember { mutableStateOf(false) }
    val onPrimaryState = rememberUpdatedState(onRetryAction)

    Surface(
        modifier = modifier
            .fillMaxSize()
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
        color = bg,
        contentColor = fg
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(72.dp)
            )

            Spacer(Modifier.height(16.dp))

            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                color = fg,
                textAlign = TextAlign.Center,
                modifier = Modifier.semantics { heading() }
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = if (useErrorContainer)
                    MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.9f)
                else
                    MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            if (errorCode != null) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Error code: $errorCode",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (useErrorContainer)
                        MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.8f)
                    else
                        MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (!details.isNullOrBlank()) {
                Spacer(Modifier.height(4.dp))
                TextButton(onClick = { showDetails = !showDetails }) {
                    Text(if (showDetails) "Hide details" else "Show details")
                }
                AnimatedVisibility(visible = showDetails) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp)
                            .defaultMinSize(minHeight = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = details!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (useErrorContainer)
                                MaterialTheme.colorScheme.onErrorContainer
                            else
                                MaterialTheme.colorScheme.onBackground,
                            fontFamily = FontFamily.Monospace,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .padding(12.dp)
                                .fillMaxWidth().align(Alignment.Center)
                        )
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (onPrimaryState.value != null) {
                    Button(
                        onClick = { onPrimaryState.value?.invoke() }
                    ) { Text(primaryActionLabel) }
                }
            }
        }
    }
}

@CompletePreviews
@Composable
private fun TunifyErrorScreenPreview() {
    TunifyAppTheme {
        TunifyErrorScreen(
            title = "Something went wrong",
            message = "We couldn't load the stations. Please try again.",
            errorCode = "RADIO-LOAD-001",
            details = "Timeout while fetching /stations (504)",
            onRetryAction = {},
            useErrorContainer = true
        )
    }
}
