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
import androidx.compose.ui.res.stringResource
import com.istudio.tunify.core.presentation.designsystem.theme.TunifyAppTheme
import com.istudio.tunify.core.presentation.designsystem.theme.dimen.TunifyDimen
import com.istudio.tunify.core.presentation.designsystem.theme.previews.CompletePreviews

@Composable
fun TunifyErrorScreen(
    modifier: Modifier = Modifier,
    title: String? = null,                       // falls back to R.string.tunify_error_default_title
    message: String? = null,                     // falls back to R.string.tunify_error_default_message
    icon: ImageVector = Icons.Filled.Warning,

    // Optional diagnostics
    errorCode: String? = null,                   // e.g., "ERR-42"
    details: String? = null,                     // throwable.message (safe string)

    // Actions (null = hide)
    primaryActionLabel: String? = null,          // falls back to R.string.tunify_retry
    onRetryAction: (() -> Unit)? = null,

    // Visuals
    useErrorContainer: Boolean = true,           // true = errorContainer/onErrorContainer background
    testTag: String? = null,

    // Flags
    showMessageDetails: Boolean = false
) {
    val bg = if (useErrorContainer) MaterialTheme.colorScheme.errorContainer
    else MaterialTheme.colorScheme.background
    val fg = if (useErrorContainer) MaterialTheme.colorScheme.onErrorContainer
    else MaterialTheme.colorScheme.onBackground

    var showDetails by remember { mutableStateOf(false) }
    val onPrimaryState = rememberUpdatedState(onRetryAction)

    // Resolve strings from resources when caller didn't provide custom text
    val resolvedTitle = title ?: stringResource(R.string.tunify_error_default_title)
    val resolvedMessage = message ?: stringResource(R.string.tunify_error_default_message)
    val resolvedPrimary = primaryActionLabel ?: stringResource(R.string.tunify_retry)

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
                .padding(TunifyDimen.current.dimen24),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null, // decorative
                tint = fg,
                modifier = Modifier.size(TunifyDimen.current.dimen72)
            )

            Spacer(Modifier.height(TunifyDimen.current.dimen16))

            Text(
                text = resolvedTitle,
                style = MaterialTheme.typography.headlineSmall,
                color = fg,
                textAlign = TextAlign.Center,
                modifier = Modifier.semantics { heading() }
            )

            Spacer(Modifier.height(TunifyDimen.current.dimen8))

            Text(
                text = resolvedMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = if (useErrorContainer)
                    MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.9f)
                else
                    MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            if (errorCode != null) {
                Spacer(Modifier.height(TunifyDimen.current.dimen8))
                Text(
                    text = stringResource(R.string.tunify_error_code_label, errorCode),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (useErrorContainer)
                        MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.8f)
                    else
                        MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (!details.isNullOrBlank() && showMessageDetails) {
                Spacer(Modifier.height(TunifyDimen.current.dimen4))
                TextButton(onClick = { showDetails = !showDetails }) {
                    Text(
                        if (showDetails)
                            stringResource(R.string.tunify_hide_details)
                        else
                            stringResource(R.string.tunify_show_details)
                    )
                }
                AnimatedVisibility(visible = showDetails) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .padding(top = TunifyDimen.current.dimen4)
                            .defaultMinSize(minHeight = TunifyDimen.current.dimen48),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = details,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (useErrorContainer)
                                MaterialTheme.colorScheme.onErrorContainer
                            else
                                MaterialTheme.colorScheme.onBackground,
                            fontFamily = FontFamily.Monospace,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .padding(TunifyDimen.current.dimen12)
                                .fillMaxWidth()
                                .align(Alignment.Center)
                        )
                    }
                }
            }

            Spacer(Modifier.height(TunifyDimen.current.dimen24))

            Row(
                horizontalArrangement = Arrangement.spacedBy(TunifyDimen.current.dimen12),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (onPrimaryState.value != null) {
                    Button(onClick = { onPrimaryState.value?.invoke() }) {
                        Text(resolvedPrimary)
                    }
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
            // Example: override with screen-specific strings if desired
            title = stringResource(R.string.tunify_radio_error_title),
            message = stringResource(R.string.tunify_radio_error_message),
            errorCode = "RADIO-LOAD-001",
            details = "Timeout while fetching /stations (504)",
            onRetryAction = {},
            useErrorContainer = true
        )
    }
}
